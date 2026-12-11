param([switch]$Demo)
$ErrorActionPreference = 'Stop'
$projectDir = Split-Path -Parent $PSScriptRoot
$securePassword = Read-Host 'Owner password (8+ characters)' -AsSecureString
$plainPassword = [System.Net.NetworkCredential]::new('', $securePassword).Password
if ($plainPassword.Length -lt 8) { throw 'Use at least 8 characters.' }
$previousPassword = $env:SHOP_ADMIN_PASSWORD
$previousProfile = $env:SPRING_PROFILES_ACTIVE
try {
    $env:SHOP_ADMIN_PASSWORD = $plainPassword
    $env:SPRING_PROFILES_ACTIVE = if ($Demo) { 'demo' } else { '' }
    Push-Location $projectDir
    try { & .\mvnw.cmd spring-boot:run } finally { Pop-Location }
} finally {
    $env:SHOP_ADMIN_PASSWORD = $previousPassword
    $env:SPRING_PROFILES_ACTIVE = $previousProfile
    $plainPassword = $null
}
