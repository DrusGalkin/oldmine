param([Parameter(Mandatory)][string]$Jdk, [switch]$CreateDemo)
$ErrorActionPreference = 'Stop'
$root = Join-Path $PSScriptRoot 'local'
$bin = Join-Path (Resolve-Path -LiteralPath $Jdk).Path 'bin'
$check = Join-Path $root "tests/$([guid]::NewGuid())"
New-Item -ItemType Directory -Path $check -Force | Out-Null
$jars = Get-Content "$root/classpath.txt" | ForEach-Object { Join-Path "$root/cache" $_ }
$cp = $jars -join ';'
& "$bin/javac.exe" -encoding UTF-8 -cp $cp -d $check "$PSScriptRoot/test/WorldCheck.java"
if ($LASTEXITCODE) { throw 'WorldCheck compilation failed' }
foreach ($phase in 'write','read') {
    & "$bin/java.exe" -Xmx512m -cp "$check;$cp" WorldCheck $phase $check 41
    if ($LASTEXITCODE) { throw "WorldCheck $phase failed" }
}
& "$PSScriptRoot/build.ps1" -Jdk $Jdk
$mod = "$root/realmite.jar"
& "$bin/javac.exe" -encoding UTF-8 -cp "$cp;$mod" -d $check "$PSScriptRoot/test/RealmiteCheck.java" "$PSScriptRoot/test/RealmiteDemo.java"
if ($LASTEXITCODE) { throw 'RealmiteCheck compilation failed' }
$params = @('-Xmx512m', "-javaagent:$mod", '-cp', "$check;$cp;$mod")
& "$bin/java.exe" @params RealmiteCheck $check
if ($LASTEXITCODE) { throw 'RealmiteCheck failed' }
foreach ($phase in 'write','read') {
    & "$bin/java.exe" @params WorldCheck $phase "$check/rpg" 100
    if ($LASTEXITCODE) { throw "Realmite $phase failed" }
}
$demo = if ($CreateDemo) { "$root/realmite/.minecraft" } else { "$check/demo" }
foreach ($phase in 'create','read') {
    & "$bin/java.exe" @params RealmiteDemo $demo $phase
    if ($LASTEXITCODE) { throw "World5 $phase failed" }
}
Write-Host "PASS $check"
