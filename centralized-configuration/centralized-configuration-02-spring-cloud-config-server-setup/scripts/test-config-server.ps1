$ErrorActionPreference = "Stop"
$baseUrl = "http://localhost:8888"

Write-Host "Checking Config Server health..."
$health = Invoke-RestMethod -Uri "$baseUrl/actuator/health" -Method Get
$health | ConvertTo-Json -Depth 8

Write-Host "`nChecking default configuration..."
$defaultConfig = Invoke-RestMethod -Uri "$baseUrl/demo-client/default" -Method Get
$defaultConfig | ConvertTo-Json -Depth 12

Write-Host "`nChecking dev profile configuration..."
$devConfig = Invoke-RestMethod -Uri "$baseUrl/demo-client/dev" -Method Get
$devConfig | ConvertTo-Json -Depth 12

Write-Host "`nExpected: dev profile should return the DEV message and page-size 10."
