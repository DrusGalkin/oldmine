param([Parameter(Mandatory)][string]$Jdk, [switch]$Stage)
$ErrorActionPreference = 'Stop'
$root = Join-Path $PSScriptRoot 'local'
$bin = Join-Path (Resolve-Path -LiteralPath $Jdk).Path 'bin'
$build = Join-Path $root "build/$([guid]::NewGuid())"
$classes = Join-Path $build 'classes'
New-Item -ItemType Directory -Path $classes -Force | Out-Null
$jars = Get-Content "$root/classpath.txt" | ForEach-Object { Join-Path "$root/cache" $_ }
$sources = (Get-ChildItem "$PSScriptRoot/src" -Filter '*.java').FullName
& "$bin/javac.exe" -encoding UTF-8 -cp ($jars -join ';') -d $classes @sources
if ($LASTEXITCODE) { throw 'Realmite compilation failed' }
'Premain-Class: RealmiteAgent' | Set-Content "$root/manifest.mf" -Encoding ASCII
& "$bin/java.exe" -cp $classes RealmiteArt "$build/icons" "$classes/armor"
if ($LASTEXITCODE) { throw 'Realmite resource generation failed' }
& "$bin/jar.exe" cfm "$build/realmite.jar" "$root/manifest.mf" -C $classes .
if ($LASTEXITCODE) { throw 'Realmite packaging failed' }
if ($Stage) { return $build }
& "$PSScriptRoot/install-mod.ps1" -Build $build
