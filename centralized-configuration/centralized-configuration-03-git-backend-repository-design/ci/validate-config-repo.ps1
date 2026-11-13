$ErrorActionPreference = "Stop"
$sectionRoot = Split-Path -Parent $PSScriptRoot
$configRepo = Join-Path $sectionRoot "config-repo"
$yamlFiles = Get-ChildItem -Path $configRepo -Filter "*.yml" -File
if (-not $yamlFiles) { throw "No YAML files found." }
foreach ($file in $yamlFiles) {
    if ($file.Length -eq 0) { throw "Empty file: $($file.Name)" }
    $text = Get-Content $file.FullName -Raw
    if ($text -match "(?im)^\s*(password|secret|client-secret|private-key)\s*:") {
        throw "Potential secret property found in $($file.Name). Move secret material to Vault."
    }
}
Write-Host "Basic checks passed. Add a YAML parser and enterprise policy checks in CI."
