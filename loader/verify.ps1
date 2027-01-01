param([Parameter(Mandatory)][string]$Jdk,[string]$Build,[switch]$CheckGL)
$ErrorActionPreference='Stop'
$root=Join-Path (Split-Path $PSScriptRoot) 'local'
$bin=Join-Path (Resolve-Path -LiteralPath $Jdk).Path 'bin'
if (!$Build) {
    & "$PSScriptRoot/../prepare.ps1"
    & "$PSScriptRoot/../build.ps1" -Jdk $Jdk
    $Build=& "$PSScriptRoot/build.ps1" -Jdk $Jdk
}
$cp=(Get-Content "$root/classpath.txt" | ForEach-Object {Join-Path "$root/cache" $_}) -join ';'
$instance="$Build/check-$([guid]::NewGuid())"
$game="$instance/.minecraft"
New-Item -ItemType Directory -Force -Path "$game/resources" |Out-Null
$client=if (Test-Path "$Build/realmite.jar") { "$Build/realmite.jar" } else { "$root/realmite.jar" }
$fixture="$instance/fixtures"
New-Item -ItemType Directory -Force -Path $fixture | Out-Null
$sources=(Get-ChildItem "$PSScriptRoot/test/fixtures" -Filter *.java).FullName
& "$bin/javac.exe" -encoding UTF-8 -source 7 -target 7 -Xlint:-options -cp "$Build/forge147.jar;$Build/loader.jar;$client;$cp" -d $fixture @sources
if ($LASTEXITCODE) {throw 'Cannot compile discovery fixtures'}
$runtime=@('-Xss32m','-Xmx768m','-Djava.util.Arrays.useLegacyMergeSort=true','-Dhttp.proxyHost=127.0.0.1','-Dhttp.proxyPort=1',
    "-Djava.library.path=$root/natives","-Doldmine.gl=$([bool]$CheckGL)",
    "-Duser.home=$instance","-Dminecraft.applet.TargetDirectory=$game","-Doldmine.pack=$root/mods","-Doldmine.bridge=$Build/forge147.jar",
    "-javaagent:${client}=vanilla","-javaagent:$Build/loader.jar",'-cp',"$Build/tests;$Build/loader.jar;$client;$cp")
$previous=$env:APPDATA
Push-Location $game
try {
    $env:APPDATA=$instance
    foreach ($phase in 'write','read','extend') {
        & "$bin/java.exe" @runtime "-Doldmine.phase=$phase" net.minecraft.launchwrapper.Launch AlphaTest 0 --gameDir $game --assetsDir "$game/resources" --tweakClass oldmine.test.PackTweaker | Tee-Object -FilePath "$instance/$phase.log"
        if ($LASTEXITCODE -or !(Test-Path -LiteralPath "$game/$phase.ok")) {throw "Loader $phase check failed ($LASTEXITCODE)"}
    }
} finally { Pop-Location; $env:APPDATA=$previous }
Write-Host "Loader build $Build"
