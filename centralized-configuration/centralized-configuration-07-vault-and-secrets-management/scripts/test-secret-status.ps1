$ErrorActionPreference = "Stop"
Invoke-RestMethod -Uri "http://localhost:8094/api/accounts/secret-status" | ConvertTo-Json -Depth 4
