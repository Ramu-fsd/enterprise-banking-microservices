$ErrorActionPreference = "Stop"
$sectionRoot = Split-Path -Parent $PSScriptRoot
$configRepo = Join-Path $sectionRoot "config-repo"
$serverProject = Join-Path $sectionRoot "config-server-git"

if (-not (Test-Path (Join-Path $configRepo ".git"))) {
    throw "Run .\scripts\initialize-config-repo.ps1 first."
}

$repoUri = ([System.Uri]$configRepo).AbsoluteUri
$env:CONFIG_REPO_URI = $repoUri
Push-Location $serverProject
try { mvn spring-boot:run } finally { Pop-Location }
