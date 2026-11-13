$ErrorActionPreference = "Stop"
foreach ($port in @("8092", "8093")) {
    $url = "http://localhost:$port/api/accounts/config"
    Write-Host "`nInstance $port"
    Invoke-RestMethod -Uri $url | ConvertTo-Json -Depth 4
}
Write-Host "`nTrigger a refresh with: Invoke-RestMethod -Method Post -Uri http://localhost:8891/actuator/busrefresh"
