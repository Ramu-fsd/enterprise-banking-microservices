$ErrorActionPreference = "Stop"
$baseUrl = "http://localhost:8889"
Write-Host "Config Server health:"
Invoke-RestMethod "$baseUrl/actuator/health" | ConvertTo-Json -Depth 8
Write-Host "`nAccount service configuration:"
Invoke-RestMethod "$baseUrl/account-service/default" | ConvertTo-Json -Depth 12
Write-Host "`nPayment production configuration:"
Invoke-RestMethod "$baseUrl/payment-service/prod" | ConvertTo-Json -Depth 12
