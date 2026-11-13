$ErrorActionPreference = "Stop"
$sectionRoot = Split-Path -Parent $PSScriptRoot
$configRepo = Join-Path $sectionRoot "config-repo"

if (-not (Test-Path (Join-Path $configRepo ".git"))) {
    git -C $configRepo init
    git -C $configRepo branch -M main
    git -C $configRepo add .
    git -C $configRepo -c user.name="Ramu Boya" -c user.email="ramu@example.invalid" commit -m "chore(config): initialize sample banking configuration"
    Write-Host "Initialized local sample config repository."
} else {
    Write-Host "Config repository already initialized."
}
git -C $configRepo status --short
