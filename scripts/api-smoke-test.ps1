param(
    [string]$BaseUrl = "http://localhost:8080/api/v1",
    [string]$FrontendUrl = "http://localhost:5173"
)

$ErrorActionPreference = "Stop"

Add-Type -AssemblyName System.Net.Http

function Write-Step {
    param([string]$Message)
    Write-Output "[api-smoke] $Message"
}

function Invoke-Json {
    param(
        [ValidateSet("Get", "Post", "Put", "Delete")]
        [string]$Method,
        [string]$Path,
        [object]$Body = $null,
        [string]$Token = $null
    )

    $headers = @{}
    if ($Token) {
        $headers["Authorization"] = "Bearer $Token"
    }

    $uri = "$BaseUrl$Path"
    if ($null -eq $Body) {
        return Invoke-RestMethod -Uri $uri -Method $Method -Headers $headers -TimeoutSec 30
    }

    $json = $Body | ConvertTo-Json -Depth 12
    return Invoke-RestMethod -Uri $uri -Method $Method -Headers $headers -ContentType "application/json" -Body $json -TimeoutSec 30
}

function Assert-ApiSuccess {
    param(
        [object]$Response,
        [string]$Context
    )

    if (-not $Response.success) {
        $errorCode = $Response.error.code
        $errorMessage = $Response.error.message
        throw "$Context failed: $errorCode $errorMessage"
    }
}

function New-UniqueEmail {
    param([string]$Prefix)
    $stamp = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
    return "$Prefix-$stamp@example.com"
}

function Register-User {
    param(
        [string]$Username,
        [string]$Email
    )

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

    $container = "frenchmentor-postgres"
    $db = $env:POSTGRES_DB
    $user = $env:POSTGRES_USER
    if ([string]::IsNullOrWhiteSpace($db)) {
        $db = "frenchmentor"
    }
    if ([string]::IsNullOrWhiteSpace($user)) {
        $user = "frenchmentor"
    }

    $sql = "update users set role = 'ADMIN' where email = '$Email';"
    docker exec $container psql -U $user -d $db -c $sql | Out-Null
    if ($LASTEXITCODE -ne 0) {
        throw "Unable to promote $Email to ADMIN through Docker Compose PostgreSQL"
    }
}

function Upload-TextDocument {
    param(
        [string]$Token,
        [long]$CourseId,
        [long]$ChapterId
    )

    $tempFile = Join-Path $env:TEMP ("frenchmentor-smoke-" + [Guid]::NewGuid().ToString("N") + ".txt")
    Set-Content -LiteralPath $tempFile -Value "Bonjour means hello. Je m'appelle Marie means my name is Marie." -Encoding UTF8

    $httpClient = [System.Net.Http.HttpClient]::new()
    $content = [System.Net.Http.MultipartFormDataContent]::new()
    try {
        $httpClient.DefaultRequestHeaders.Authorization = [System.Net.Http.Headers.AuthenticationHeaderValue]::new("Bearer", $Token)
        $content.Add([System.Net.Http.StringContent]::new($CourseId.ToString()), "courseId")
        $content.Add([System.Net.Http.StringContent]::new($ChapterId.ToString()), "chapterId")
        $bytes = [System.IO.File]::ReadAllBytes($tempFile)
        $fileContent = [System.Net.Http.ByteArrayContent]::new($bytes)
        $fileContent.Headers.ContentType = [System.Net.Http.Headers.MediaTypeHeaderValue]::Parse("text/plain")
        $content.Add($fileContent, "file", "smoke.txt")

        $response = $httpClient.PostAsync("$BaseUrl/admin/documents", $content).GetAwaiter().GetResult()
        $body = $response.Content.ReadAsStringAsync().GetAwaiter().GetResult()
        if (-not $response.IsSuccessStatusCode) {
            throw "Upload document failed: HTTP $([int]$response.StatusCode) $body"
        }
        $parsed = $body | ConvertFrom-Json
        Assert-ApiSuccess $parsed "Upload document"
        return $parsed.data
    } finally {
        $httpClient.Dispose()
        $content.Dispose()
        Remove-Item -LiteralPath $tempFile -Force -ErrorAction SilentlyContinue
    }
}

Write-Step "checking health"
$health = Invoke-Json -Method Get -Path "/health"
Assert-ApiSuccess $health "Health"
if ($health.data.status -ne "OK") {
    throw "Health status was $($health.data.status)"
}

Write-Step "registering learner"
$learnerEmail = New-UniqueEmail "smoke-learner"
$learner = Register-User -Username ("smoke_learner_" + [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()) -Email $learnerEmail
$learnerToken = $learner.token

Write-Step "checking learner auth and course APIs"
$me = Invoke-Json -Method Get -Path "/auth/me" -Token $learnerToken
Assert-ApiSuccess $me "Current user"
$courses = Invoke-Json -Method Get -Path "/courses" -Token $learnerToken
Assert-ApiSuccess $courses "List courses"
if ($courses.data.Count -lt 1) {
    throw "Expected at least one seeded course"
}
$courseId = [long]$courses.data[0].id
$course = Invoke-Json -Method Get -Path "/courses/$courseId" -Token $learnerToken
Assert-ApiSuccess $course "Get course"
if ($course.data.chapters.Count -lt 1) {
    throw "Expected seeded course to contain chapters"
}
$chapterId = [long]$course.data.chapters[0].id
$chapter = Invoke-Json -Method Get -Path "/chapters/$chapterId" -Token $learnerToken
Assert-ApiSuccess $chapter "Get chapter"

Write-Step "checking admin authorization"
$forbidden = $false
try {
    Invoke-Json -Method Get -Path "/admin/courses" -Token $learnerToken | Out-Null
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 403) {
        $forbidden = $true
    } else {
        throw
    }
}
if (-not $forbidden) {
    throw "Expected learner admin access to be forbidden"
}

Write-Step "registering and promoting admin"
$adminEmail = New-UniqueEmail "smoke-admin"
$adminLoginEmail = $adminEmail
$adminUsername = "smoke_admin_" + [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
Register-User -Username $adminUsername -Email $adminLoginEmail | Out-Null
Promote-ToAdmin -Email $adminLoginEmail
$adminLogin = Invoke-Json -Method Post -Path "/auth/login" -Body @{
    email = $adminLoginEmail
    password = "password123"
}
Assert-ApiSuccess $adminLogin "Admin login"
$adminToken = $adminLogin.data.token

Write-Step "checking admin course CRUD"
$adminCourses = Invoke-Json -Method Get -Path "/admin/courses" -Token $adminToken
Assert-ApiSuccess $adminCourses "Admin list courses"
$newCourse = Invoke-Json -Method Post -Path "/admin/courses" -Token $adminToken -Body @{
    code = "SMOKE-" + [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
    title = "Smoke Course"
    level = "A1"
    description = "Created by API smoke test"
    status = "DRAFT"
}
Assert-ApiSuccess $newCourse "Admin create course"
$newCourseId = [long]$newCourse.data.id
$newChapter = Invoke-Json -Method Post -Path "/admin/courses/$newCourseId/chapters" -Token $adminToken -Body @{
    title = "Smoke Chapter"
    description = "Created by API smoke test"
    sortOrder = 1
}
Assert-ApiSuccess $newChapter "Admin create chapter"
$newChapterId = [long]$newChapter.data.id
$newKnowledgePoint = Invoke-Json -Method Post -Path "/admin/chapters/$newChapterId/knowledge-points" -Token $adminToken -Body @{
    code = "SMOKE-KP-1"
    title = "Smoke Knowledge"
    type = "vocabulary"
    description = "Created by API smoke test"
}
Assert-ApiSuccess $newKnowledgePoint "Admin create knowledge point"

Write-Step "checking document, embedding, rag, and tutor APIs"
$document = Upload-TextDocument -Token $adminToken -CourseId $courseId -ChapterId $chapterId
$documentId = [long]$document.id
$embed = Invoke-Json -Method Post -Path "/admin/documents/$documentId/embed" -Token $adminToken
Assert-ApiSuccess $embed "Embed document"
$rag = Invoke-Json -Method Post -Path "/rag/search" -Token $learnerToken -Body @{
    courseId = $courseId
    chapterId = $chapterId
    question = "How do I say hello?"
    similarityThreshold = 0.1
}
Assert-ApiSuccess $rag "RAG search"
$conversation = Invoke-Json -Method Post -Path "/tutor/conversations" -Token $learnerToken -Body @{
    courseId = $courseId
    chapterId = $chapterId
}
Assert-ApiSuccess $conversation "Create tutor conversation"
$conversationId = [long]$conversation.data.id
$answer = Invoke-Json -Method Post -Path "/tutor/conversations/$conversationId/messages" -Token $learnerToken -Body @{
    content = "How do I say hello?"
}
Assert-ApiSuccess $answer "Send tutor message"

Write-Step "checking practice and learning APIs"
$scenarios = Invoke-Json -Method Get -Path "/scenarios?chapterId=$chapterId" -Token $learnerToken
Assert-ApiSuccess $scenarios "List scenarios"
if ($scenarios.data.Count -lt 1) {
    throw "Expected at least one practice scenario"
}
$scenarioCode = $scenarios.data[0].code
$practice = Invoke-Json -Method Post -Path "/practice-sessions" -Token $learnerToken -Body @{
    courseId = $courseId
    chapterId = $chapterId
    scenarioCode = $scenarioCode
}
Assert-ApiSuccess $practice "Create practice session"
$practiceSessionId = [long]$practice.data.practiceSessionId
$turn = Invoke-Json -Method Post -Path "/practice-sessions/$practiceSessionId/messages" -Token $learnerToken -Body @{
    content = "Bonjour"
}
Assert-ApiSuccess $turn "Send practice message"
$finished = Invoke-Json -Method Post -Path "/practice-sessions/$practiceSessionId/finish" -Token $learnerToken
Assert-ApiSuccess $finished "Finish practice"
$records = Invoke-Json -Method Get -Path "/learning-records" -Token $learnerToken
Assert-ApiSuccess $records "List learning records"
$mistakes = Invoke-Json -Method Get -Path "/mistakes" -Token $learnerToken
Assert-ApiSuccess $mistakes "List mistakes"

Write-Step "checking frontend routes"
foreach ($route in @("/", "/tutor", "/scenarios", "/admin", "/admin/courses")) {
    $response = Invoke-WebRequest -Uri "$FrontendUrl$route" -UseBasicParsing -TimeoutSec 30
    if ($response.StatusCode -ne 200) {
        throw "Frontend route $route returned $($response.StatusCode)"
    }
}

Write-Output "API smoke test PASS"
