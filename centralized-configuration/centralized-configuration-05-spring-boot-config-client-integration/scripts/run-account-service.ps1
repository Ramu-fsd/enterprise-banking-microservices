$ErrorActionPreference = "Stop"
$sectionRoot = Split-Path -Parent $PSScriptRoot
Push-Location (Join-Path $sectionRoot "account-service-client")
try {
    mvn spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw "Account Service failed to start." }
} finally {
    Pop-Location
}
