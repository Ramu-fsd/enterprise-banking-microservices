$ErrorActionPreference = "Stop"

$schema = Get-Content ".\src\main\avro\payment-event.avsc" -Raw
$escaped = $schema | ConvertTo-Json -Compress
$payload = "{`"schemaType`":`"AVRO`",`"schema`":$escaped}"

Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8081/compatibility/subjects/payment-events-avro-value/versions/latest" `
  -ContentType "application/vnd.schemaregistry.v1+json" `
  -Body $payload
