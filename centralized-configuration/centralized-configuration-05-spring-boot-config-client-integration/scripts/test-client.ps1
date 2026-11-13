$ErrorActionPreference = "Stop"
$configUrl = "http://localhost:8890/account-service/dev"
$clientUrl = "http://localhost:8091/api/accounts/config"

Write-Host "Checking Config Server..."
$config = Invoke-RestMethod -Uri $configUrl
Write-Host "Config Server returned application: $($config.name), profiles: $($config.profiles -join ', ')"

Write-Host "`nChecking Account Service..."
$result = Invoke-RestMethod -Uri $clientUrl
$result | ConvertTo-Json -Depth 5

if ($result.dailyTransferLimit -ne 250000) {
    throw "Expected dev dailyTransferLimit=250000, got $($result.dailyTransferLimit)"
}
if ($result.platformDefaultPageSize -ne 25) {
    throw "Expected platformDefaultPageSize=25, got $($result.platformDefaultPageSize)"
}
Write-Host "`nPASS: remote configuration was loaded and bound."
