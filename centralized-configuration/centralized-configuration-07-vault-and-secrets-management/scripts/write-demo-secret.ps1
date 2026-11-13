$ErrorActionPreference = "Stop"
$env:VAULT_ADDR = "http://127.0.0.1:8200"
$env:VAULT_TOKEN = "root"

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) { throw "Docker is required." }
$secretJson = @{
  data = @{
    banking = @{
      datasource = @{
        url = "jdbc:postgresql://localhost:5432/banking"
        username = "demo_account_user"
        password = "local-learning-only-change-me"
      }
    }
  }
} | ConvertTo-Json -Depth 8 -Compress

$tempFile = Join-Path $env:TEMP "vault-account-service-secret.json"
Set-Content -Path $tempFile -Value $secretJson -Encoding utf8
try {
  docker exec -i centralized-config-vault vault kv put secret/account-service/dev - < $tempFile
  if ($LASTEXITCODE -ne 0) { throw "Failed to write demo secret to Vault." }
} finally {
  Remove-Item $tempFile -ErrorAction SilentlyContinue
}
Write-Host "Demo secret written. Values are local placeholders; never reuse them."
