# Builds the React app and packs it into target\jinadasa-pos.war.
# The backend tests need a MySQL test database, so run them separately with: .\mvnw.cmd test
param([string]$Frontend)
$ErrorActionPreference = 'Stop'
$backend = Resolve-Path "$PSScriptRoot\.."
if (-not $Frontend) { $Frontend = "$PSScriptRoot\..\..\Jinadasa-pos" }
$Frontend = Resolve-Path $Frontend

Push-Location $Frontend
try {
    if (-not (Test-Path 'node_modules')) { npm.cmd ci; if ($LASTEXITCODE) { throw 'npm ci failed' } }
    npm.cmd run build
    if ($LASTEXITCODE) { throw 'The frontend build failed' }
} finally { Pop-Location }

Push-Location $backend
try {
    .\mvnw.cmd -q clean package -Pproduction -DskipTests "-Dfrontend.dist=$Frontend\dist"
    if ($LASTEXITCODE) { throw 'The backend build failed' }
} finally { Pop-Location }
Write-Host "Ready: $backend\target\jinadasa-pos.war"
