$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "initialize-config-repo.ps1")
$repo = Join-Path $root "config-repo"
$env:CONFIG_REPO_URI = ([System.Uri]::new(($repo + [IO.Path]::DirectorySeparatorChar))).AbsoluteUri
if (-not $env:CONFIG_SERVER_USERNAME) { $env:CONFIG_SERVER_USERNAME = "config-client" }
if (-not $env:CONFIG_SERVER_PASSWORD) { $env:CONFIG_SERVER_PASSWORD = "local-demo-password" }
Push-Location (Join-Path $root "config-server")
try { mvn spring-boot:run; if ($LASTEXITCODE -ne 0) { throw "Config Server failed." } }
finally { Pop-Location }
