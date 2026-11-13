$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot

Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$projectRoot'; mvn -pl account-service spring-boot:run"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$projectRoot'; mvn -pl customer-service spring-boot:run"

Start-Sleep -Seconds 3
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$projectRoot'; mvn -pl gateway-service spring-boot:run"

Write-Host "Started Account Service (8081), Customer Service (8082), and API Gateway (8080) in separate PowerShell windows."
