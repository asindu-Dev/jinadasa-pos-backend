# Run once in the folder that holds jinadasa-pos.war and local.properties.
# Starts the POS when the current user signs in to Windows, and makes a backup every day.
# Add -WhatIf to see what it would do.
[CmdletBinding(SupportsShouldProcess)]
param(
    [Parameter(Mandatory)][string]$BackupDestination,
    [string]$BackupTime = '22:30',
    [string]$Javaw = (Get-Command javaw.exe).Source
)
$ErrorActionPreference = 'Stop'
foreach ($name in 'jinadasa-pos.war', 'local.properties', 'backup.ps1') {
    if (-not (Test-Path "$PSScriptRoot\$name")) { throw "$name must be in $PSScriptRoot" }
}
$user = "$env:USERDOMAIN\$env:USERNAME"
$always = @{ AllowStartIfOnBatteries = $true; DontStopIfGoingOnBatteries = $true; StartWhenAvailable = $true }

# The retries give MySQL time to start first.
$start = New-ScheduledTaskAction -Execute $Javaw -WorkingDirectory $PSScriptRoot -Argument `
    '-Xmx512m -jar jinadasa-pos.war --spring.flyway.connect-retries=20 --spring.flyway.connect-retries-interval=5s --logging.file.name=logs/pos.log'
$settings = New-ScheduledTaskSettingsSet @always -ExecutionTimeLimit ([TimeSpan]::Zero) -MultipleInstances IgnoreNew
if ($PSCmdlet.ShouldProcess('Jinadasa POS', "Start $PSScriptRoot\jinadasa-pos.war when $user signs in")) {
    Register-ScheduledTask 'Jinadasa POS' -Action $start -Settings $settings -Trigger (New-ScheduledTaskTrigger -AtLogOn -User $user) -Force | Out-Null
}

# A backup missed while the computer was off runs at the next start.
$backup = New-ScheduledTaskAction -Execute 'powershell.exe' -WorkingDirectory $PSScriptRoot -Argument `
    "-NoProfile -WindowStyle Hidden -ExecutionPolicy Bypass -File `"$PSScriptRoot\backup.ps1`" -Destination `"$BackupDestination`""
if ($PSCmdlet.ShouldProcess('Jinadasa POS backup', "Back up to $BackupDestination every day at $BackupTime")) {
    Register-ScheduledTask 'Jinadasa POS backup' -Action $backup -Settings (New-ScheduledTaskSettingsSet @always) -Trigger (New-ScheduledTaskTrigger -Daily -At $BackupTime) -Force | Out-Null
}
