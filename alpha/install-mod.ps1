param([Parameter(Mandatory)][string]$Build)
$ErrorActionPreference = 'Stop'
$root = Join-Path $PSScriptRoot 'local'
$icons = Join-Path $root 'realmite/.minecraft/resources/icons'
New-Item -ItemType Directory -Force -Path $icons | Out-Null
# Use the same exclusive lock as the local game. Never rewrite a live agent JAR.
try {
    $lock = [IO.File]::Open("$root/realmite/client.lock", 'OpenOrCreate', 'ReadWrite', 'None')
} catch [IO.IOException] {
    Write-Warning "Close the game and run .\install-mod.ps1 -Build '$Build' to activate the staged JAR."
    return
}
try {
    Copy-Item "$Build/icons/*.png" -Destination $icons -Force
    Move-Item -LiteralPath "$Build/realmite.jar" -Destination "$root/realmite.jar" -Force
    Write-Host "Installed $root/realmite.jar"
    if (Test-Path -LiteralPath "$Build/demo/saves") {
        $saves = Join-Path $root 'realmite/.minecraft/saves'
        New-Item -ItemType Directory -Force -Path $saves | Out-Null
        foreach ($world in Get-ChildItem -LiteralPath "$Build/demo/saves" -Directory) {
            if ($world.Name -notmatch '^World[1-5]$') { continue }
            $destination = Join-Path $saves $world.Name
            if (Test-Path -LiteralPath $destination) {
                Write-Warning "Kept existing $destination. Demo remains in $Build/demo/saves"
                continue
            }
            [IO.Directory]::Move($world.FullName, $destination)
            Write-Host "Created $destination"
        }
    }
} finally {
    $lock.Dispose()
}
