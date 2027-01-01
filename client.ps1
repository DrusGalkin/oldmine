param([switch]$Realmite, [string]$Jdk)
$ErrorActionPreference = 'Stop'
if (!$Jdk) { $Jdk = $env:OLDMINE_JAVA_HOME }
if (!$Jdk) { $Jdk = $env:JAVA_HOME }
if (!$Jdk) {
    $java = Get-Command java.exe -ErrorAction SilentlyContinue
    if ($java) { $Jdk = Split-Path (Split-Path $java.Source) }
}
if (!$Jdk -or !(Test-Path -LiteralPath "$Jdk/bin/javaw.exe")) {
    throw 'Set OLDMINE_JAVA_HOME to your Java 8 x64 directory or pass -Jdk.'
}
$info = New-Object System.Diagnostics.ProcessStartInfo
$info.FileName = "$Jdk/bin/java.exe"
$info.Arguments = '-version'
$info.UseShellExecute = $false
$info.RedirectStandardError = $true
$probe = [System.Diagnostics.Process]::Start($info)
$version = $probe.StandardError.ReadToEnd()
$probe.WaitForExit()
$probe.Dispose()
if ($version -notmatch 'version "1\.8\.') { throw 'Java 8 required. Set OLDMINE_JAVA_HOME or pass -Jdk.' }
if ($Realmite -and !(Test-Path -LiteralPath "$Jdk/bin/javac.exe")) {
    throw 'Realmite requires a JDK 8 with javac.exe.'
}
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
& "$PSScriptRoot/prepare.ps1"
if ($Realmite) { & "$PSScriptRoot/build.ps1" -Jdk $Jdk }
& "$PSScriptRoot/test-client.ps1" -Jdk $Jdk -Realmite:$Realmite
