# Windows development fixture for the specific, unmodified a1.1.0 client.
$ErrorActionPreference = 'Stop'
$root = Join-Path $PSScriptRoot 'local'
$cache = Join-Path $root 'cache'
$natives = Join-Path $root 'natives'
New-Item -ItemType Directory -Force -Path $cache,$natives | Out-Null

function Get-VerifiedFile($Url, $Hash, $Name) {
    $target = Join-Path $cache $Name
    if ((Test-Path -LiteralPath $target) -and (Get-FileHash -LiteralPath $target -Algorithm SHA1).Hash -eq $Hash) {
        return $target
    }
    Write-Host "Fetching $Name"
    $part = "$target.part"
    Invoke-WebRequest -Uri $Url -OutFile $part -UseBasicParsing -TimeoutSec 60
    if ((Get-FileHash -LiteralPath $part -Algorithm SHA1).Hash -ne $Hash) {
        throw "Incorrect SHA1 for $Name"
    }
    Move-Item -LiteralPath $part -Destination $target -Force
    return $target
}

$hash = '6054271bd0a275ed3030be97b6e9f81977abdf5d'
$json = Get-VerifiedFile "https://piston-meta.mojang.com/v1/packages/$hash/a1.1.0.json" $hash 'a1.1.0.json'
$version = Get-Content -LiteralPath $json -Raw | ConvertFrom-Json
$client = $version.downloads.client
$jars = @(Get-VerifiedFile $client.url $client.sha1 'a1.1.0.jar')
Add-Type -AssemblyName System.IO.Compression.FileSystem
foreach ($lib in $version.libraries) {
    # The only alternative in this pinned manifest is for OS X 10.5.
    if ($lib.rules | Where-Object { $_.action -eq 'allow' -and $_.os.name -eq 'osx' }) { continue }
    $artifact = $lib.downloads.artifact
    if ($artifact) {
        $jars += Get-VerifiedFile $artifact.url $artifact.sha1 ([IO.Path]::GetFileName($artifact.path))
    }
    $windows = $lib.downloads.classifiers.'natives-windows'
    if (!$windows) { continue }
    $file = Get-VerifiedFile $windows.url $windows.sha1 ([IO.Path]::GetFileName($windows.path))
    $zip = [IO.Compression.ZipFile]::OpenRead($file)
    try {
        foreach ($entry in $zip.Entries) {
            if ($entry.FullName -match '^[a-z0-9_-]+\.dll$') {
                [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, (Join-Path $natives $entry.Name), $true)
            }
        }
    } finally { $zip.Dispose() }
}
$jars | ForEach-Object { [IO.Path]::GetFileName($_) } | Set-Content -LiteralPath "$root/classpath.txt" -Encoding ASCII
Write-Host "Verified $($version.id), $($jars.Count) JARs. No external sound or music assets downloaded."
