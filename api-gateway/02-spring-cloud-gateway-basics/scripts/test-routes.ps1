$ErrorActionPreference = "Stop"

Write-Host "`n--- Account API through Gateway ---"
Invoke-RestMethod "http://localhost:8080/api/accounts/1001" | ConvertTo-Json -Depth 5

Write-Host "`n--- Customer API through Gateway ---"
Invoke-RestMethod "http://localhost:8080/api/customers/2001" | ConvertTo-Json -Depth 5

Write-Host "`n--- Gateway health ---"
Invoke-RestMethod "http://localhost:8080/actuator/health" | ConvertTo-Json -Depth 5
