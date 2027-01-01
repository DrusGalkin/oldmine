param([Parameter(Mandatory)][string]$Jdk)
$ErrorActionPreference='Stop'
$root=Join-Path (Split-Path $PSScriptRoot) 'local'
$bin=Join-Path (Resolve-Path -LiteralPath $Jdk).Path 'bin'
$build="$root/loader/$([guid]::NewGuid())"
$cp=(Get-Content "$root/classpath.txt" | ForEach-Object {Join-Path "$root/cache" $_}) -join ';'
function Invoke-LoaderBuildTool($name) {
    & "$bin/$name.exe" @args | Out-Host
    if ($LASTEXITCODE) {throw "$name failed ($LASTEXITCODE)"}
}
New-Item -ItemType Directory -Force -Path "$build/classes","$build/bridge","$build/tools","$build/tests" | Out-Null
$src=(Get-ChildItem "$PSScriptRoot/src" -Recurse -Filter *.java).FullName
$api=(Get-ChildItem "$PSScriptRoot/forge147" -Recurse -Filter *.java).FullName
Invoke-LoaderBuildTool javac -encoding UTF-8 -cp "$root/realmite.jar;$cp" -d "$build/classes" @src
Invoke-LoaderBuildTool javac -encoding UTF-8 -cp $cp -d "$build/tools" "$PSScriptRoot/tools/RegistryBridge.java"
Invoke-LoaderBuildTool java -cp "$build/tools;$cp" RegistryBridge "$build/bridge"
Invoke-LoaderBuildTool javac -encoding UTF-8 -cp "$build/bridge;$build/classes;$root/realmite.jar;$cp" -d "$build/bridge" @api
Invoke-LoaderBuildTool jar cf "$build/forge147.jar" -C "$build/bridge" .
'Premain-Class: LoaderAgent' | Set-Content "$build/manifest.mf" -Encoding ASCII
Invoke-LoaderBuildTool jar cfm "$build/loader.jar" "$build/manifest.mf" -C "$build/classes" .
$tests=(Get-ChildItem "$PSScriptRoot/test" -Filter *.java).FullName
Invoke-LoaderBuildTool javac -encoding UTF-8 -cp "$build/loader.jar;$root/realmite.jar;$cp" -d "$build/tests" @tests
return $build
