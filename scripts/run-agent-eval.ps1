param(
    [string]$BaseUrl = "http://localhost:8080/api/v1",
    [string]$OutputDir = "experiments/agent",
    [string]$RunName = "latest"
)

$ErrorActionPreference = "Stop"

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

$stamp = [DateTimeOffset]::UtcNow.ToString("yyyyMMdd-HHmmss")
$runDir = Join-Path $OutputDir $RunName
New-Item -ItemType Directory -Force -Path $runDir | Out-Null

Write-Output "[agent-eval] preparing learner and course context"
$unique = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
$learner = Register-User -Username "agent_eval_learner_$unique" -Email "agent-eval-$unique@example.com"
$token = $learner.token
$courses = Invoke-Json -Method Get -Path "/courses" -Token $token
Assert-ApiSuccess $courses "List courses"
$course = $courses.data | Select-Object -First 1
$courseDetail = Invoke-Json -Method Get -Path "/courses/$($course.id)" -Token $token
Assert-ApiSuccess $courseDetail "Get course"
$chapter = $courseDetail.data.chapters | Select-Object -First 1

$replies = Import-Csv "datasets/agent/user_replies.csv"
$expectedActions = Import-Csv "datasets/agent/expected_actions.csv"
$rows = @()
$actionMatches = 0
$stateMatches = 0

Write-Output "[agent-eval] running expected-action cases"
foreach ($reply in $replies) {
    $expected = $expectedActions | Where-Object { $_.reply_id -eq $reply.id } | Select-Object -First 1
    if (-not $expected) {
        throw "Missing expected action for $($reply.id)"
    }
    $session = Invoke-Json -Method Post -Path "/practice-sessions" -Token $token -Body @{
        courseId = [long]$course.id
        chapterId = [long]$chapter.id
        scenarioCode = $reply.scenario_code
    }
    Assert-ApiSuccess $session "Create session $($reply.id)"
    $sessionId = [long]$session.data.practiceSessionId

    $attemptsBefore = [int]$reply.attempts_before
    for ($i = 0; $i -lt $attemptsBefore; $i++) {
        $warmup = Invoke-Json -Method Post -Path "/practice-sessions/$sessionId/messages" -Token $token -Body @{
            content = "wrong answer"
        }
        Assert-ApiSuccess $warmup "Warmup attempt $($reply.id)"
    }

    $started = Get-Date
    $turn = Invoke-Json -Method Post -Path "/practice-sessions/$sessionId/messages" -Token $token -Body @{
        content = $reply.user_reply
    }
    $latencyMs = [int](((Get-Date) - $started).TotalMilliseconds)
    Assert-ApiSuccess $turn "Evaluate reply $($reply.id)"
    $actualAction = $turn.data.evaluation.nextAction
    $actualState = $turn.data.state
    $actionMatch = $actualAction -eq $expected.expected_next_action
    $stateMatch = $actualState -eq $expected.expected_state
    if ($actionMatch) {
        $actionMatches++
    }
    if ($stateMatch) {
        $stateMatches++
    }
    $rows += [pscustomobject]@{
        replyId = $reply.id
        scenarioCode = $reply.scenario_code
        attemptsBefore = $attemptsBefore
        expectedNextAction = $expected.expected_next_action
        actualNextAction = $actualAction
        actionMatch = $actionMatch
        expectedState = $expected.expected_state
        actualState = $actualState
        stateMatch = $stateMatch
        latencyMs = $latencyMs
    }
}

$count = [double]$replies.Count
$metrics = [pscustomobject]@{
    runId = $stamp
    dataset = "datasets/agent/user_replies.csv"
    runName = $RunName
    model = "mock"
    caseCount = $replies.Count
    expectedActionAccuracy = $actionMatches / $count
    expectedStateAccuracy = $stateMatches / $count
}

$rows | Export-Csv -NoTypeInformation -Encoding UTF8 (Join-Path $runDir "results.csv")
$metrics | ConvertTo-Json -Depth 8 | Set-Content -Encoding UTF8 (Join-Path $runDir "metrics.json")

Write-Output "Agent evaluation PASS"
Write-Output ($metrics | ConvertTo-Json -Depth 8)
