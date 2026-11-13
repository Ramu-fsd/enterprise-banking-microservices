$ErrorActionPreference = "Stop"
$sectionRoot = Split-Path -Parent $PSScriptRoot
$configServer = Join-Path $sectionRoot "config-server"

Push-Location $configServer
try {
    mvn spring-boot:run
}
finally {
    Pop-Location
}
