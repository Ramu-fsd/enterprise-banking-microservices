$ErrorActionPreference = "Stop"
$user = if ($env:CONFIG_SERVER_USERNAME) { $env:CONFIG_SERVER_USERNAME } else { "config-client" }
$pass = if ($env:CONFIG_SERVER_PASSWORD) { $env:CONFIG_SERVER_PASSWORD } else { "local-demo-password" }

Write-Host "Testing that unauthenticated Config Server access is rejected..."
try {
    Invoke-RestMethod -Uri "http://localhost:8892/account-service/default" -ErrorAction Stop
    throw "Expected unauthenticated request to be rejected."
} catch {
    if ($_.Exception.Response -and [int]$_.Exception.Response.StatusCode -eq 401) {
        Write-Host "PASS: unauthenticated request returned 401."
    } else { throw }
}

Write-Host "`nTesting authenticated client endpoint..."
Invoke-RestMethod -Uri "http://localhost:8095/api/config/security-demo" | ConvertTo-Json -Depth 4
