$ErrorActionPreference = "Stop"

$containerName = "redis-dr-lab"
$backupDir = Join-Path $PSScriptRoot "backups"
New-Item -ItemType Directory -Force -Path $backupDir | Out-Null

$running = docker ps --format "{{.Names}}" | Where-Object { $_ -eq $containerName }
if (-not $running) {
    throw "Container '$containerName' is not running. Start the lab container first."
}

Write-Host "Redis persistence configuration:"
docker exec $containerName redis-cli CONFIG GET dir
docker exec $containerName redis-cli CONFIG GET dbfilename

Write-Host "Starting background RDB snapshot..."
docker exec $containerName redis-cli BGSAVE | Out-Host

do {
    Start-Sleep -Seconds 1
    $info = docker exec $containerName redis-cli INFO persistence
    $inProgress = ($info | Select-String "^rdb_bgsave_in_progress:").ToString().Split(":")[1].Trim()
    $statusLine = $info | Select-String "^rdb_last_bgsave_status:"
} while ($inProgress -ne "0")

if (-not $statusLine -or $statusLine.ToString().Split(":")[1].Trim() -ne "ok") {
    throw "RDB background save did not report success."
}

$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$backupFile = Join-Path $backupDir "dump-$timestamp.rdb"
docker cp "${containerName}:/data/dump.rdb" $backupFile

if (-not (Test-Path $backupFile) -or (Get-Item $backupFile).Length -eq 0) {
    throw "Backup file is missing or empty. Check Redis CONFIG GET dir/dbfilename and container mount."
}

$hash = Get-FileHash -Path $backupFile -Algorithm SHA256
$metadata = [PSCustomObject]@{
    backupFile = (Split-Path $backupFile -Leaf)
    createdAt = (Get-Date).ToString("o")
    redisContainer = $containerName
    sha256 = $hash.Hash
    bytes = (Get-Item $backupFile).Length
}
$metadata | ConvertTo-Json | Set-Content -Encoding UTF8 "$backupFile.json"

Write-Host "Backup and checksum metadata created:"
Write-Host $backupFile
Write-Host $hash.Hash
