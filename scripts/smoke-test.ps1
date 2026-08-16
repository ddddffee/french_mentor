$ErrorActionPreference = "Stop"

$backendHealth = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/health" -Method Get -TimeoutSec 10
if (-not $backendHealth.success -or $backendHealth.data.status -ne "OK") {
    throw "Backend health check failed"
}

Write-Output "Backend health OK"

