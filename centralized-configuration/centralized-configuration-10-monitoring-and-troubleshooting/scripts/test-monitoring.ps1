$ErrorActionPreference = "Stop"
$urls = @(
  "http://localhost:8895/actuator/health",
  "http://localhost:8895/actuator/prometheus",
  "http://localhost:8096/actuator/health",
  "http://localhost:8096/actuator/prometheus",
  "http://localhost:8096/api/monitoring/config-status"
)
foreach ($url in $urls) {
  Write-Host "`n$url"
  try {
    $response = Invoke-WebRequest -Uri $url -UseBasicParsing
    Write-Host "HTTP $($response.StatusCode)"
    if ($url.EndsWith("config-status")) { Write-Host $response.Content }
    elseif ($url.EndsWith("prometheus")) { ($response.Content -split "`n" | Select-Object -First 8) -join "`n" }
    else { Write-Host $response.Content }
  } catch { Write-Warning $_ }
}
