$ErrorActionPreference = "Continue"
$client = "portfolio-demo"
1..12 | ForEach-Object {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080/api/accounts/1001" `
            -Headers @{"X-Client-Id"=$client} -UseBasicParsing
        Write-Host "$($_): HTTP $($response.StatusCode) - $($response.Content)"
    } catch {
        $status = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { "ERROR" }
        Write-Host "$($_): HTTP $status"
    }
}
