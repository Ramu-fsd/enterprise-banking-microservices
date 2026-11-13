$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
if (-not $env:VAULT_TOKEN) { $env:VAULT_TOKEN = "root" }
Push-Location (Join-Path $root "vault-account-service")
try { mvn spring-boot:run; if ($LASTEXITCODE -ne 0) { throw "Vault Account Service failed." } }
finally { Pop-Location }
