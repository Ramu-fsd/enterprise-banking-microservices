param(
    [Parameter(Mandatory = $true)]
    [string]$BackupFile,
    [string]$ContainerName = "redis-dr-restore"
)

$ErrorActionPreference = "Stop"
if (-not (Test-Path $BackupFile)) { throw "Backup file not found: $BackupFile" }

$backup = (Resolve-Path $BackupFile).Path
$containerExists = docker ps -a --format "{{.Names}}" | Where-Object { $_ -eq $ContainerName }
if ($containerExists) {
    throw "Container '$ContainerName' already exists. Remove/rename it after checking its data."
}

$restoreDir = Join-Path $PSScriptRoot "restore-data"
New-Item -ItemType Directory -Force -Path $restoreDir | Out-Null
Copy-Item $backup (Join-Path $restoreDir "dump.rdb") -Force

Write-Host "Starting isolated restore container..."
docker run --name $ContainerName -p 6380:6379 `
  -v "${restoreDir}:/data" -d redis:7 redis-server --dir /data --dbfilename dump.rdb

Start-Sleep -Seconds 3
docker exec $ContainerName redis-cli PING
docker exec $ContainerName redis-cli INFO persistence
Write-Host "Inspect restored keys with: docker exec $ContainerName redis-cli --scan"
Write-Host "This is an isolated validation instance on localhost:6380. Do not route production traffic to it."
