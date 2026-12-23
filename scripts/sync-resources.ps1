$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$src = Join-Path $root "src\main\resources"
$dest = Join-Path $root "target\classes"

if (-not (Test-Path $src)) {
    throw "Missing resources directory: $src"
}

New-Item -ItemType Directory -Force -Path $dest | Out-Null
Copy-Item -Path (Join-Path $src "*") -Destination $dest -Recurse -Force

$props = Join-Path $dest "application.properties"
if (-not (Test-Path $props)) {
    throw "Failed to copy application.properties to $dest"
}

Write-Host "Synced resources to target/classes"
