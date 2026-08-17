param(
    [switch]$SkipDockerBuild,
    [switch]$SkipApiSmoke
)

$ErrorActionPreference = "Stop"

function Invoke-Step {
    param(
        [string]$Name,
        [scriptblock]$Command
    )

    Write-Output ""
    Write-Output "==> $Name"
    $started = Get-Date
    try {
        & $Command
        $elapsed = (Get-Date) - $started
        Write-Output "PASS: $Name ($([math]::Round($elapsed.TotalSeconds, 1))s)"
    } catch {
        Write-Error "FAIL: $Name"
        throw
    }
}

$root = Split-Path -Parent $PSScriptRoot

Invoke-Step "Backend unit and integration tests" {
    Push-Location $root
    try {
        docker run --rm -v maven-repo:/root/.m2 -v "${PWD}\backend:/app" -w /app maven:3.9.9-eclipse-temurin-21 mvn -q test
    } finally {
        Pop-Location
    }
}

Invoke-Step "Frontend lint" {
    Push-Location (Join-Path $root "frontend")
    try {
        npm run lint
    } finally {
        Pop-Location
    }
}

Invoke-Step "Frontend production build" {
    Push-Location (Join-Path $root "frontend")
    try {
        npm run build
    } finally {
        Pop-Location
    }
}

Invoke-Step "Docker Compose startup" {
    Push-Location $root
    try {
        if ($SkipDockerBuild) {
            docker compose -f infra/docker-compose.yml --env-file .env.example up -d
        } else {
            docker compose -f infra/docker-compose.yml --env-file .env.example up -d --build
        }
    } finally {
        Pop-Location
    }
}

Invoke-Step "Health smoke test" {
    & (Join-Path $PSScriptRoot "smoke-test.ps1")
}

if (-not $SkipApiSmoke) {
    Invoke-Step "API smoke test" {
        & (Join-Path $PSScriptRoot "api-smoke-test.ps1")
    }
}

Write-Output ""
Write-Output "All core checks PASS"
