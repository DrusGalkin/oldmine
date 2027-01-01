param([Parameter(Mandatory)][string]$Jdk, [switch]$Realmite, [switch]$AutoProfile, [string]$Username)
$ErrorActionPreference = 'Stop'
$root = Join-Path $PSScriptRoot 'local'
if (!$Username) { $Username = $env:OLDMINE_USERNAME }
if (!$Username -and (Test-Path -LiteralPath "$root/username.txt")) {
    $Username = (Get-Content -Raw -LiteralPath "$root/username.txt") -replace '[\r\n]', ''
}
if (!$Username) { $Username = 'AlphaTest' }
if ($Username -cnotmatch '\A[A-Za-z0-9_]{3,16}\z') { throw 'Invalid OldMine username' }
$instanceName = if ($Realmite -or $AutoProfile) { 'realmite' } else { 'vanilla' }
$donor = "$root/DivineRPG.jar"
if ($AutoProfile -and (Test-Path -LiteralPath $donor)) { $instanceName = 'divine' }
$instance = Join-Path $root $instanceName
$game = Join-Path $instance '.minecraft'
$java = Join-Path (Resolve-Path -LiteralPath $Jdk).Path 'bin/javaw.exe'
$jars = Get-Content "$root/classpath.txt" | ForEach-Object { Join-Path "$root/cache" $_ }
if ((Get-FileHash "$root/cache/a1.1.0.jar" -Algorithm SHA1).Hash -ne 'd58d1db929994ff383bdbe6fed31887e04b965c3') {
    throw 'Unexpected a1.1.0 client. Run prepare.ps1.'
}
if (!(Test-Path -LiteralPath "$root/realmite.jar")) { & "$PSScriptRoot/build.ps1" -Jdk $Jdk }
$mod = (Resolve-Path "$root/realmite.jar").Path
$jars += $mod
$cp = $jars -join ';'
New-Item -ItemType Directory -Force -Path "$game/resources" | Out-Null
# The original client's online services are obsolete. Keep this single-player test local.
$options = @('-Xss16m', '-Djava.util.Arrays.useLegacyMergeSort=true', '-Xms128m', '-Xmx768m', '-Dhttp.proxyHost=127.0.0.1', '-Dhttp.proxyPort=1',
    "-Djava.library.path=`"$root/natives`"", "-Duser.home=`"$instance`"",
    "-Dminecraft.applet.TargetDirectory=`"$game`"", '-cp', "`"$cp`"",
    'net.minecraft.launchwrapper.Launch', $Username, '0',
    '--gameDir', "`"$game`"", '--assetsDir', "`"$game/resources`"")
$options = @("-javaagent:`"$mod`"=$instanceName") + $options
if ($instanceName -eq 'divine') { $options = @("-Doldmine.divine=`"$donor`"") + $options }
$previous = $env:APPDATA
$lock = [IO.File]::Open("$instance/client.lock", 'OpenOrCreate', 'ReadWrite', 'None')
try {
    $env:APPDATA = $instance
    $process = Start-Process -FilePath $java -ArgumentList $options -WorkingDirectory $game -PassThru `
        -RedirectStandardOutput "$instance/stdout.log" -RedirectStandardError "$instance/stderr.log"
    Write-Host "PID $($process.Id) - $game"
    $process.WaitForExit()
    if ($process.ExitCode -ne 0) { throw "Java failed. Check $instance/stderr.log" }
} finally {
    $env:APPDATA = $previous
    $lock.Dispose()
}
