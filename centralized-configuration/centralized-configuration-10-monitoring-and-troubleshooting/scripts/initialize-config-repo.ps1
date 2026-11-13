$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$repo = Join-Path $root "config-repo"
if (-not (Get-Command git -ErrorAction SilentlyContinue)) { throw "Git for Windows is required." }
if (-not (Test-Path (Join-Path $repo ".git"))) {
    git -C $repo init -b main
    if ($LASTEXITCODE -ne 0) { throw "git init failed." }
    git -C $repo -c user.name="Ramu Boya" -c user.email="ramu@example.com" add .
    git -C $repo -c user.name="Ramu Boya" -c user.email="ramu@example.com" commit -m "Add monitoring config sample"
    if ($LASTEXITCODE -ne 0) { throw "Initial commit failed." }
} else { Write-Host "Config repository already initialized." }
