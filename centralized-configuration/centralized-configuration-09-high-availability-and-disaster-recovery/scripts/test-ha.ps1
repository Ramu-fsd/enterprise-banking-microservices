$ErrorActionPreference = "Stop"
foreach ($port in @(8893, 8894)) {
    $url = "http://localhost:$port/account-service/default"
    Write-Host "`nTesting Config Server on port $port"
    $response = Invoke-RestMethod -Uri $url
    [PSCustomObject]@{
        Port = $port
        Application = $response.name
        Profiles = ($response.profiles -join ",")
        PropertySources = $response.propertySources.Count
    } | Format-List
}
Write-Host "Both Config Server instances responded."
