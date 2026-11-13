$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "initialize-config-repo.ps1")
$repo = Join-Path $root "config-repo"
$env:CONFIG_REPO_URI = ([System.Uri]::new(($repo + [IO.Path]::DirectorySeparatorChar))).AbsoluteUri
Push-Location (Join-Path $root "config-server")
try { mvn spring-boot:run; if ($LASTEXITCODE -ne 0) { throw "Config Server failed." } }
finally { Pop-Location }
