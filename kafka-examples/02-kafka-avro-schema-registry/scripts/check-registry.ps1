$ErrorActionPreference = "Stop"

Write-Host "Schema Registry subjects:"
Invoke-RestMethod -Method Get -Uri "http://localhost:8081/subjects"

Write-Host "`nPayment event value subject versions:"
Invoke-RestMethod -Method Get -Uri "http://localhost:8081/subjects/payment-events-avro-value/versions"
