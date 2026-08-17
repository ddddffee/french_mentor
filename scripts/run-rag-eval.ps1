param(
    [string]$BaseUrl = "http://localhost:8080/api/v1",
    [string]$OutputDir = "experiments/rag",
    [string]$RunName = "latest",
    [int]$TopK = 5,
    [double]$SimilarityThreshold = 0.1
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Net.Http

function Invoke-Json {
    param(
        [ValidateSet("Get", "Post")]
        [string]$Method,
        [string]$Path,
        [object]$Body = $null,
        [string]$Token = $null
    )
    $headers = @{}
    if ($Token) {
        $headers["Authorization"] = "Bearer $Token"
    }
    if ($null -eq $Body) {
        return Invoke-RestMethod -Uri "$BaseUrl$Path" -Method $Method -Headers $headers -TimeoutSec 30
    }
    return Invoke-RestMethod -Uri "$BaseUrl$Path" -Method $Method -Headers $headers -ContentType "application/json" -Body ($Body | ConvertTo-Json -Depth 12) -TimeoutSec 30
}

function Assert-ApiSuccess {
    param([object]$Response, [string]$Context)
    if (-not $Response.success) {
        throw "$Context failed: $($Response.error.code) $($Response.error.message)"
    }
}

function Register-User {
    param([string]$Username, [string]$Email)
    $response = Invoke-Json -Method Post -Path "/auth/register" -Body @{
        username = $Username
        email = $Email
        password = "password123"
        level = "A1"
    }
    Assert-ApiSuccess $response "Register $Username"
    return $response.data
}

function Promote-ToAdmin {
    param([string]$Email)
    $db = if ($env:POSTGRES_DB) { $env:POSTGRES_DB } else { "frenchmentor" }
    $user = if ($env:POSTGRES_USER) { $env:POSTGRES_USER } else { "frenchmentor" }
    docker exec frenchmentor-postgres psql -U $user -d $db -c "update users set role = 'ADMIN' where email = '$Email';" | Out-Null
    if ($LASTEXITCODE -ne 0) {
        throw "Unable to promote eval admin user"
    }
}

function Upload-EvalDocument {
    param([string]$Token, [long]$CourseId, [long]$ChapterId)
    $tempFile = Join-Path $env:TEMP ("frenchmentor-rag-eval-" + [Guid]::NewGuid().ToString("N") + ".md")
    @"
# Salutations
Bonjour means hello and is a common greeting. Learners use bonjour in polite everyday situations.

# Presentation
Je m'appelle Marie means my name is Marie. Learners introduce their name with je m'appelle plus their name.
"@ | Set-Content -LiteralPath $tempFile -Encoding UTF8

    $client = [System.Net.Http.HttpClient]::new()
    $content = [System.Net.Http.MultipartFormDataContent]::new()
    try {
        $client.DefaultRequestHeaders.Authorization = [System.Net.Http.Headers.AuthenticationHeaderValue]::new("Bearer", $Token)
        $content.Add([System.Net.Http.StringContent]::new($CourseId.ToString()), "courseId")
        $content.Add([System.Net.Http.StringContent]::new($ChapterId.ToString()), "chapterId")
        $bytes = [System.IO.File]::ReadAllBytes($tempFile)
        $fileContent = [System.Net.Http.ByteArrayContent]::new($bytes)
        $fileContent.Headers.ContentType = [System.Net.Http.Headers.MediaTypeHeaderValue]::Parse("text/markdown")
        $content.Add($fileContent, "file", "rag-eval.md")
        $response = $client.PostAsync("$BaseUrl/admin/documents", $content).GetAwaiter().GetResult()
        $body = $response.Content.ReadAsStringAsync().GetAwaiter().GetResult()
        if (-not $response.IsSuccessStatusCode) {
            throw "Upload eval document failed: HTTP $([int]$response.StatusCode) $body"
        }
        $parsed = $body | ConvertFrom-Json
        Assert-ApiSuccess $parsed "Upload eval document"
        return $parsed.data
    } finally {
        $client.Dispose()
        $content.Dispose()
        Remove-Item -LiteralPath $tempFile -Force -ErrorAction SilentlyContinue
    }
}

$stamp = [DateTimeOffset]::UtcNow.ToString("yyyyMMdd-HHmmss")
$runDir = Join-Path $OutputDir $RunName
New-Item -ItemType Directory -Force -Path $runDir | Out-Null

Write-Output "[rag-eval] preparing users and course data"
$unique = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
$learner = Register-User -Username "rag_eval_learner_$unique" -Email "rag-eval-learner-$unique@example.com"
$learnerToken = $learner.token
$adminEmail = "rag-eval-admin-$unique@example.com"
Register-User -Username "rag_eval_admin_$unique" -Email $adminEmail | Out-Null
Promote-ToAdmin -Email $adminEmail
$adminLogin = Invoke-Json -Method Post -Path "/auth/login" -Body @{ email = $adminEmail; password = "password123" }
Assert-ApiSuccess $adminLogin "Admin login"
$adminToken = $adminLogin.data.token

$questions = Import-Csv "datasets/rag/questions.csv"
$expectedChunks = Import-Csv "datasets/rag/expected_chunks.csv"
$courses = Invoke-Json -Method Get -Path "/courses" -Token $learnerToken
Assert-ApiSuccess $courses "List courses"
$targetCourse = $courses.data | Where-Object { $_.code -eq $questions[0].course_code } | Select-Object -First 1
if (-not $targetCourse) {
    throw "Course $($questions[0].course_code) not found"
}
$course = Invoke-Json -Method Get -Path "/courses/$($targetCourse.id)" -Token $learnerToken
Assert-ApiSuccess $course "Get course"
$targetChapter = $course.data.chapters | Where-Object { $_.title -eq $questions[0].chapter_title } | Select-Object -First 1
if (-not $targetChapter) {
    throw "Chapter $($questions[0].chapter_title) not found"
}

$document = Upload-EvalDocument -Token $adminToken -CourseId ([long]$targetCourse.id) -ChapterId ([long]$targetChapter.id)
$embed = Invoke-Json -Method Post -Path "/admin/documents/$($document.id)/embed" -Token $adminToken
Assert-ApiSuccess $embed "Embed eval document"

Write-Output "[rag-eval] running retrieval metrics"
$rows = @()
$recallSum = 0.0
$precisionSum = 0.0
$rrSum = 0.0

foreach ($question in $questions) {
    $expected = $expectedChunks | Where-Object { $_.question_id -eq $question.id } | Select-Object -First 1
    $terms = $expected.expected_terms -split ";" | ForEach-Object { $_.Trim().ToLowerInvariant() }
    $started = Get-Date
    $result = Invoke-Json -Method Post -Path "/rag/search" -Token $learnerToken -Body @{
        courseId = [long]$targetCourse.id
        chapterId = [long]$targetChapter.id
        question = $question.question
        topK = $TopK
        similarityThreshold = $SimilarityThreshold
    }
    $latencyMs = [int](((Get-Date) - $started).TotalMilliseconds)
    Assert-ApiSuccess $result "RAG search $($question.id)"
    $chunks = @($result.data.chunks)
    $hitRank = 0
    for ($i = 0; $i -lt $chunks.Count; $i++) {
        $chunk = $chunks[$i]
        $contentValue = if ($null -eq $chunk.content) { "" } else { [string]$chunk.content }
        $section = if ($null -eq $chunk.source.section) { "" } else { [string]$chunk.source.section }
        $content = $contentValue.ToLowerInvariant()
        $sectionHit = $section -eq $expected.expected_section
        $termHit = ($terms | Where-Object { $content.Contains($_) }).Count -gt 0
        if ($sectionHit -or $termHit) {
            $hitRank = $i + 1
            break
        }
    }
    $hit = $hitRank -gt 0
    $recall = if ($hit) { 1.0 } else { 0.0 }
    $precision = if ($chunks.Count -gt 0 -and $hit) { 1.0 / [double]$chunks.Count } else { 0.0 }
    $rr = if ($hit) { 1.0 / [double]$hitRank } else { 0.0 }
    $recallSum += $recall
    $precisionSum += $precision
    $rrSum += $rr
    $rows += [pscustomobject]@{
        questionId = $question.id
        question = $question.question
        expectedSection = $expected.expected_section
        retrievedCount = $chunks.Count
        hit = $hit
        hitRank = $hitRank
        recallAtK = $recall
        precisionAtK = $precision
        reciprocalRank = $rr
        latencyMs = $latencyMs
    }
}

$count = [double]$questions.Count
$metrics = [pscustomobject]@{
    runId = $stamp
    dataset = "datasets/rag/questions.csv"
    runName = $RunName
    topK = $TopK
    similarityThreshold = $SimilarityThreshold
    model = "mock"
    recallAtK = $recallSum / $count
    precisionAtK = $precisionSum / $count
    mrr = $rrSum / $count
    questionCount = $questions.Count
}

$rows | Export-Csv -NoTypeInformation -Encoding UTF8 (Join-Path $runDir "results.csv")
$metrics | ConvertTo-Json -Depth 8 | Set-Content -Encoding UTF8 (Join-Path $runDir "metrics.json")

Write-Output "RAG evaluation PASS"
Write-Output ($metrics | ConvertTo-Json -Depth 8)
