param([Parameter(Mandatory)][string]$Jdk, [switch]$Realmite)
$ErrorActionPreference = 'Stop'
$root = Join-Path $PSScriptRoot 'local'
$instanceName = if ($Realmite) { 'realmite' } else { 'vanilla' }
$instance = Join-Path $root $instanceName
$game = Join-Path $instance '.minecraft'
$java = Join-Path (Resolve-Path -LiteralPath $Jdk).Path 'bin/javaw.exe'
$jars = Get-Content "$root/classpath.txt" | ForEach-Object { Join-Path "$root/cache" $_ }
if ((Get-FileHash "$root/cache/a1.1.0.jar" -Algorithm SHA1).Hash -ne 'd58d1db929994ff383bdbe6fed31887e04b965c3') {
    throw 'Unexpected a1.1.0 client. Run prepare.ps1.'
}
if ($Realmite) {
    $mod = (Resolve-Path "$root/realmite.jar").Path
    $jars += $mod
}
$cp = $jars -join ';'
New-Item -ItemType Directory -Force -Path "$game/resources" | Out-Null
# The original client's online services are obsolete. Keep this single-player test local.
$options = @('-Xms128m', '-Xmx768m', '-Dhttp.proxyHost=127.0.0.1', '-Dhttp.proxyPort=1',
    "-Djava.library.path=`"$root/natives`"", "-Duser.home=`"$instance`"",
    "-Dminecraft.applet.TargetDirectory=`"$game`"", '-cp', "`"$cp`"",
    'net.minecraft.launchwrapper.Launch', 'AlphaTest', '0',
    '--gameDir', "`"$game`"", '--assetsDir', "`"$game/resources`"")
if ($Realmite) { $options = @("-javaagent:`"$mod`"") + $options }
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
