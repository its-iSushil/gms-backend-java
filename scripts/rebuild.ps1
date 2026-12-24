$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$jdk21 = "C:\Program Files\Java\jdk-21.0.12"
if (-not (Test-Path "$jdk21\bin\java.exe")) {
    throw "JDK 21 not found at $jdk21. Update JAVA_HOME path in scripts/rebuild.ps1"
}

$env:JAVA_HOME = $jdk21
$env:Path = "$jdk21\bin;C:\apache-maven-3.9.9\bin;" + $env:Path

Write-Host "JAVA_HOME=$env:JAVA_HOME"
& "$env:JAVA_HOME\bin\java.exe" -version

Write-Host "`nRunning: mvn clean compile (full rebuild, no incremental) ..."
& mvn.cmd -B clean compile "-Dmaven.compiler.useIncrementalCompilation=false"
if ($LASTEXITCODE -ne 0) {
    throw "mvn clean compile failed with exit code $LASTEXITCODE"
}

# Always ensure resources are present (IDE runs often skip this)
& powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot "sync-resources.ps1")

$memberController = Join-Path $root "target\classes\com\example\gym_management_system\Member\controller\MemberController.class"
$props = Join-Path $root "target\classes\application.properties"

if (-not (Test-Path $props)) {
    throw "Build incomplete: application.properties missing from target/classes"
}
if (-not (Test-Path $memberController)) {
    throw "Build incomplete: MemberController.class missing. Maven did not compile Member package."
}

$classCount = (Get-ChildItem (Join-Path $root "target\classes") -Recurse -Filter "*.class").Count
Write-Host ""
Write-Host "Build OK. Compiled $classCount classes."
Write-Host "Verified: MemberController.class + application.properties"
Write-Host ""
Write-Host "Next: restart the app from IDE, or run:"
Write-Host "  `$env:JAVA_HOME='C:\Program Files\Java\jdk-21.0.12'; mvn spring-boot:run"
