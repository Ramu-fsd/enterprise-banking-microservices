$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot

Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$projectRoot'; mvn -pl account-service spring-boot:run"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$projectRoot'; mvn -pl customer-service spring-boot:run"
Write-Host "Backend services started. Start the gateway in a separate terminal after setting issuer/audience environment variables."
