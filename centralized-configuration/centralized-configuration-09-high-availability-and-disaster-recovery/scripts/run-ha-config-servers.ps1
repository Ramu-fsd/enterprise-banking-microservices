$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "initialize-config-repo.ps1")
$repo = Join-Path $root "config-repo"
$repoUri = ([System.Uri]::new(($repo + [IO.Path]::DirectorySeparatorChar))).AbsoluteUri

$serverA = Join-Path $root "config-server-a"
$serverB = Join-Path $root "config-server-b"
$commandA = "`$env:CONFIG_REPO_URI='$repoUri'; Set-Location '$serverA'; mvn spring-boot:run"
$commandB = "`$env:CONFIG_REPO_URI='$repoUri'; Set-Location '$serverB'; mvn spring-boot:run"

Start-Process powershell -ArgumentList "-NoExit", "-ExecutionPolicy", "Bypass", "-Command", $commandA
Start-Process powershell -ArgumentList "-NoExit", "-ExecutionPolicy", "Bypass", "-Command", $commandB
Write-Host "Started Config Server A (8893) and B (8894) in separate PowerShell windows."
