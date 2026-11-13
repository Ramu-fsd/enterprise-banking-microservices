$ErrorActionPreference = "Stop"
if (-not (Get-Command k6 -ErrorAction SilentlyContinue)) {
    throw "k6 is not installed or not on PATH. Install k6, then rerun this script."
}
k6 run .\scripts\load-test-k6.js
