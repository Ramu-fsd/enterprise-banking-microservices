$ErrorActionPreference = "Stop"
$sectionRoot = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "initialize-config-repo.ps1")
if ($LASTEXITCODE -ne 0) { throw "Config repository initialization failed." }

$configRepo = Join-Path $sectionRoot "config-repo"
$configRepoUri = ([System.Uri]::new(($configRepo + [IO.Path]::DirectorySeparatorChar))).AbsoluteUri
$env:CONFIG_REPO_URI = $configRepoUri

Push-Location (Join-Path $sectionRoot "config-server")
try {
    mvn spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw "Config Server failed to start." }
} finally {
    Pop-Location
}
