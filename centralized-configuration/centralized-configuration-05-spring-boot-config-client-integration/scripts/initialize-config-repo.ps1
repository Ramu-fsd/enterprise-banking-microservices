$ErrorActionPreference = "Stop"
$sectionRoot = Split-Path -Parent $PSScriptRoot
$configRepo = Join-Path $sectionRoot "config-repo"

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw "Git is required. Install Git for Windows and reopen PowerShell."
}

if (-not (Test-Path (Join-Path $configRepo ".git"))) {
    git -C $configRepo init -b main
    if ($LASTEXITCODE -ne 0) { throw "git init failed." }
    git -C $configRepo -c user.name="Ramu Boya" -c user.email="ramu@example.com" add .
    if ($LASTEXITCODE -ne 0) { throw "git add failed." }
    git -C $configRepo -c user.name="Ramu Boya" -c user.email="ramu@example.com" commit -m "Add account service configuration"
    if ($LASTEXITCODE -ne 0) { throw "git commit failed." }
} else {
    Write-Host "Config repository already initialized."
}
