param([Parameter(Mandatory)][string]$Jdk, [switch]$Realmite, [switch]$AutoProfile, [string]$LoaderBuild)
$ErrorActionPreference = 'Stop'
$root = Join-Path $PSScriptRoot 'local'
$instanceName = if ($Realmite -or $AutoProfile) { 'realmite' } else { 'vanilla' }
$donor = "$root/DivineRPG.jar"
if ($AutoProfile -and (Test-Path -LiteralPath $donor)) { $instanceName = 'divine' }
$loaderEnabled = ![string]::IsNullOrWhiteSpace($LoaderBuild)
if ($loaderEnabled) {
    if ($Realmite -or $AutoProfile) { throw 'Conflicting client profiles' }
    $instanceName = 'four-mods'
    $LoaderBuild = (Resolve-Path -LiteralPath $LoaderBuild).Path
}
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
if ($loaderEnabled) { $jars += "$LoaderBuild/loader.jar" }
$cp = $jars -join ';'
New-Item -ItemType Directory -Force -Path "$game/resources" | Out-Null
# The original client's online services are obsolete. Keep this single-player test local.
$options = @('-Xss16m', '-Djava.util.Arrays.useLegacyMergeSort=true', '-Xms128m', '-Xmx768m', '-Dhttp.proxyHost=127.0.0.1', '-Dhttp.proxyPort=1',
    "-Djava.library.path=`"$root/natives`"", "-Duser.home=`"$instance`"",
    "-Dminecraft.applet.TargetDirectory=`"$game`"", '-cp', "`"$cp`"",
    'net.minecraft.launchwrapper.Launch', 'AlphaTest', '0',
    '--gameDir', "`"$game`"", '--assetsDir', "`"$game/resources`"")
if ($loaderEnabled) {
    $options = @("-javaagent:`"$mod`"=vanilla","-javaagent:`"$LoaderBuild/loader.jar`"",
        "-Doldmine.pack=`"$root/mods`"","-Doldmine.bridge=`"$LoaderBuild/forge147.jar`"") + $options +
        @('--tweakClass','oldmine.launch.LoaderTweaker')
} else {
    $options = @("-javaagent:`"$mod`"=$instanceName") + $options
}
if ($instanceName -eq 'divine') { $options = @("-Doldmine.divine=`"$donor`"") + $options }
$previous = $env:APPDATA
$lock = [IO.File]::Open("$instance/client.lock", 'OpenOrCreate', 'ReadWrite', 'None')
try {
    $env:APPDATA = $instance
    if ($loaderEnabled) {
        New-Item -ItemType Directory -Force -Path "$game/resources/icons" | Out-Null
        Copy-Item "$root/realmite/.minecraft/resources/icons/*.png" -Destination "$game/resources/icons" -Force
    }
    $process = Start-Process -FilePath $java -ArgumentList $options -WorkingDirectory $game -PassThru `
        -RedirectStandardOutput "$instance/stdout.log" -RedirectStandardError "$instance/stderr.log"
    # Windows PowerShell needs to retain the native handle for ExitCode after WaitForExit.
    $null = $process.Handle
    Write-Host "PID $($process.Id) - $game"
    $process.WaitForExit()
    if ($process.ExitCode -ne 0) { throw "Java failed (exit $($process.ExitCode)). Check $instance/stderr.log" }
    if ($loaderEnabled -and (Select-String -Quiet -Path "$instance/stderr.log" -Pattern '^java\.lang\.\w*Error:')) {
        throw "Loader runtime error. Check $instance/stderr.log"
    }
} finally {
    $env:APPDATA = $previous
    $lock.Dispose()
}
