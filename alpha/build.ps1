param([Parameter(Mandatory)][string]$Jdk)
$ErrorActionPreference = 'Stop'
$root = Join-Path $PSScriptRoot 'local'
$bin = Join-Path (Resolve-Path -LiteralPath $Jdk).Path 'bin'
$classes = Join-Path $root "build/$([guid]::NewGuid())"
New-Item -ItemType Directory -Path $classes -Force | Out-Null
$jars = Get-Content "$root/classpath.txt" | ForEach-Object { Join-Path "$root/cache" $_ }
$sources = (Get-ChildItem "$PSScriptRoot/src" -Filter '*.java').FullName
& "$bin/javac.exe" -encoding UTF-8 -cp ($jars -join ';') -d $classes @sources
if ($LASTEXITCODE) { throw 'Realmite compilation failed' }
'Premain-Class: RealmiteAgent' | Set-Content "$root/manifest.mf" -Encoding ASCII
& "$bin/jar.exe" cfm "$root/realmite.jar" "$root/manifest.mf" -C $classes .
if ($LASTEXITCODE) { throw 'Realmite packaging failed' }
& "$bin/java.exe" -cp $classes RealmiteArt "$root/realmite/.minecraft/resources/icons"
if ($LASTEXITCODE) { throw 'Realmite icon generation failed' }
