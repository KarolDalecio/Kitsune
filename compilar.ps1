$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force build | Out-Null
javac --release 17 -d build src/Kitsune.java
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
jar cfe KITSUNE.jar Kitsune -C build . -C assets frames.gz
