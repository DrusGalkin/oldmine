param([Parameter(Mandatory)][string]$Jdk, [switch]$CreateDemo, [ValidateRange(1,5)][int]$DemoSlot = 5)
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
$build = & "$PSScriptRoot/build.ps1" -Jdk $Jdk -Stage
$mod = "$build/realmite.jar"
# The distributable module contains only OldMine code and the two generated armor layers.
$expected = @('META-INF/MANIFEST.MF', 'Realmite.class', 'RealmiteAgent.class', 'RealmiteArt.class',
              'Divine.class', 'DivineNames.class', 'ItemHints.class', 'DivineBlocks.class', 'DivineSummon.class', 'DivineRecipes.class', 'LanguageHooks.class', 'Russian.class', 'OldmineSkins.class', 'Tutorial.class',
              'armor/realmite_1.png', 'armor/realmite_2.png')
$files = & "$bin/jar.exe" tf $mod | Where-Object { !$_.EndsWith('/') }
if ($LASTEXITCODE -or (Compare-Object $expected $files -CaseSensitive)) {
    throw 'Unexpected content in realmite.jar'
}
& "$bin/javac.exe" -encoding UTF-8 -cp "$cp;$mod" -d $check "$PSScriptRoot/test/RealmiteCheck.java" "$PSScriptRoot/test/RealmiteDemo.java" "$PSScriptRoot/test/GearCheck.java" "$PSScriptRoot/test/TutorialCheck.java" "$PSScriptRoot/test/WeaponCheck.java" "$PSScriptRoot/test/SkinCheck.java"
if ($LASTEXITCODE) { throw 'RealmiteCheck compilation failed' }
$params = @('-Xmx512m', "-javaagent:$mod", '-cp', "$check;$cp;$mod")
& "$bin/java.exe" -cp "$check;$cp;$mod" SkinCheck $check
if ($LASTEXITCODE) { throw 'SkinCheck failed' }
& "$bin/java.exe" @params RealmiteCheck $check
if ($LASTEXITCODE) { throw 'RealmiteCheck failed' }
foreach ($phase in 'write','read') {
    & "$bin/java.exe" @params WorldCheck $phase "$check/rpg" 100
    if ($LASTEXITCODE) { throw "Realmite $phase failed" }
    & "$bin/java.exe" @params GearCheck $phase "$check/gear"
    if ($LASTEXITCODE) { throw "GearCheck $phase failed" }
}
$demo = if ($CreateDemo) { "$build/demo" } else { "$check/demo" }
foreach ($phase in 'create','read') {
    & "$bin/java.exe" @params RealmiteDemo $demo $phase "World$DemoSlot"
    if ($LASTEXITCODE) { throw "World$DemoSlot $phase failed" }
}
$tutorialArgs = @('-Xss16m') + $params
if (Test-Path -LiteralPath "$root/DivineRPG.jar") { $tutorialArgs += "-Doldmine.divine=$root/DivineRPG.jar" }
& "$bin/java.exe" @tutorialArgs TutorialCheck "$check/tutorial"
if ($LASTEXITCODE) { throw "TutorialCheck failed" }
if (Test-Path -LiteralPath "$root/DivineRPG.jar") {
    & "$bin/java.exe" @tutorialArgs WeaponCheck "$check/weapons" "$PSScriptRoot/test/weapons.txt"
    if ($LASTEXITCODE) { throw 'WeaponCheck failed' }
}
Write-Host "PASS $check"
& "$PSScriptRoot/install-mod.ps1" -Build $build
