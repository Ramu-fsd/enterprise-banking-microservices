$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
if (-not $env:CONFIG_SERVER_USERNAME) { $env:CONFIG_SERVER_USERNAME = "config-client" }
if (-not $env:CONFIG_SERVER_PASSWORD) { $env:CONFIG_SERVER_PASSWORD = "local-demo-password" }
Push-Location (Join-Path $root "config-client")
try { mvn spring-boot:run; if ($LASTEXITCODE -ne 0) { throw "Config Client failed." } }
finally { Pop-Location }
