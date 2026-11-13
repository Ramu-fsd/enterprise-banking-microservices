param(
    [Parameter(Mandatory = $true)]
    [string]$AccessToken
)

$ErrorActionPreference = "Stop"
$headers = @{ Authorization = "Bearer $AccessToken" }

Write-Host "Calling protected account endpoint..."
Invoke-RestMethod -Headers $headers "http://localhost:8080/api/accounts/1001" |
    ConvertTo-Json -Depth 5

Write-Host "Calling protected customer endpoint..."
Invoke-RestMethod -Headers $headers "http://localhost:8080/api/customers/2001" |
    ConvertTo-Json -Depth 5
