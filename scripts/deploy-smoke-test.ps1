param(
    [string]$BackendUrl = "http://localhost:8080",
    [string]$FrontendUrl = "http://localhost:5173"
)

$ErrorActionPreference = "Stop"

function Assert-HttpOk {
    param([string]$Url, [string]$Name)
    try {
        $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 20
        if ($response.StatusCode -lt 200 -or $response.StatusCode -ge 300) {
            throw "$Name returned HTTP $($response.StatusCode)"
        }
    } catch {
        throw "$Name failed at $Url`: $($_.Exception.Message)"
    }
}

function Assert-ApiHealth {
    param([string]$Url, [string]$Name)
    $response = Invoke-RestMethod -Uri $Url -Method Get -TimeoutSec 20
    if ($Name -eq "Backend health" -and (-not $response.success -or $response.data.status -ne "OK")) {
        throw "$Name returned an unexpected response"
    }
    if ($Name -eq "Actuator health" -and $response.status -ne "UP") {
        throw "$Name returned an unexpected response"
    }
}

Write-Output "[deploy-smoke] checking backend health"
Assert-ApiHealth "$BackendUrl/api/v1/health" "Backend health"
Assert-ApiHealth "$BackendUrl/actuator/health" "Actuator health"

Write-Output "[deploy-smoke] checking frontend static routes"
Assert-HttpOk "$FrontendUrl/" "Frontend root"
Assert-HttpOk "$FrontendUrl/admin" "Frontend admin route"

Write-Output "[deploy-smoke] checking frontend API proxy"
Assert-ApiHealth "$FrontendUrl/api/v1/health" "Backend health"

Write-Output "Deploy smoke test PASS"
