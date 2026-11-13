$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Push-Location (Join-Path $root "account-service-client")
try { mvn spring-boot:run; if ($LASTEXITCODE -ne 0) { throw "Account client failed" } }
finally { Pop-Location }
