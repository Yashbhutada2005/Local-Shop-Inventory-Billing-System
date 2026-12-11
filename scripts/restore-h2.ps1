param([Parameter(Mandatory=$true)][string]$BackupFile)
$ErrorActionPreference = 'Stop'
$projectDir = Split-Path -Parent $PSScriptRoot
$backupPath = (Resolve-Path -LiteralPath $BackupFile).Path
$databaseBase = Join-Path $projectDir 'restored-shopdb'
if (Test-Path -LiteralPath ($databaseBase + '.mv.db')) { throw 'restored-shopdb already exists. Keep it safe before restoring another backup.' }
$h2Jar = Get-ChildItem -Path (Join-Path $env:USERPROFILE '.m2/repository/com/h2database/h2/*/h2-*.jar') | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $h2Jar) { throw 'Run the project once to download the H2 library first.' }
& java -cp $h2Jar.FullName org.h2.tools.RunScript -url ('jdbc:h2:file:' + $databaseBase.Replace('\','/')) -user sa -script $backupPath
if ($LASTEXITCODE -ne 0) { throw 'Restore failed. The original database was not changed.' }
Write-Output 'Restored into restored-shopdb.mv.db. The original database was not changed.'
Write-Output 'To inspect it, set SPRING_DATASOURCE_URL=jdbc:h2:file:./restored-shopdb before starting the app.'
