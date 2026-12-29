# Saves the whole database to one .sql file. Old backups are kept.
# Example: .\backup.ps1 -Destination E:\pos-backups
param(
    [Parameter(Mandatory)][string]$Destination,
    [string]$Settings,
    [string]$MySqlDump = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe'
)
$ErrorActionPreference = 'Stop'
# Windows PowerShell 5.1 does not always know $PSScriptRoot inside param().
if (-not $Settings) { $Settings = "$PSScriptRoot\local.properties" }

$values = @{}
foreach ($line in Get-Content $Settings) {
    if ($line -match '^\s*([A-Z_]+)\s*=(.*)$') { $values[$Matches[1]] = $Matches[2].Trim() }
}
if ($values.DB_URL -notmatch '^jdbc:mysql://([^:/]+):?(\d*)/([^?]+)') { throw "DB_URL in $Settings is not correct" }
$server = $Matches[1]; $database = $Matches[3]
$port = if ($Matches[2]) { $Matches[2] } else { '3306' }

New-Item -ItemType Directory -Force $Destination | Out-Null
$file = Join-Path $Destination "$database-$(Get-Date -Format 'yyyy-MM-dd-HHmmss').sql"
# Written under another name first, so an interrupted backup never looks complete.
$partial = "$file.partial"
try {
    # The environment keeps the password out of the list of running programs.
    $env:MYSQL_PWD = $values.DB_PASSWORD
    & $MySqlDump --host=$server --port=$port --user=$($values.DB_USERNAME) --single-transaction --no-tablespaces `
        --set-gtid-purged=OFF --default-character-set=utf8mb4 --result-file=$partial $database
    if ($LASTEXITCODE) { throw "mysqldump failed with code $LASTEXITCODE" }
} finally { $env:MYSQL_PWD = $null }
Move-Item $partial $file
Write-Host "Saved $file"
