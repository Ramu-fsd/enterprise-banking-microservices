$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Push-Location (Join-Path $root "config-client")
try { mvn spring-boot:run; if ($LASTEXITCODE -ne 0) { throw "Config Client failed." } }
finally { Pop-Location }
