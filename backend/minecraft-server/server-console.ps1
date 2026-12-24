$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$marker = [IO.Path]::Combine($PSScriptRoot, '.oldmine-running')
$lock = [IO.File]::Open($marker, 'Create', 'Write', 'Read')
try {
    Remove-Item -LiteralPath '.oldmine-stop' -ErrorAction SilentlyContinue
    $server = New-Object System.Diagnostics.Process
    $server.StartInfo.FileName = $env:JAVA_EXE
    $server.StartInfo.WorkingDirectory = $PSScriptRoot
    $server.StartInfo.Arguments = '-Xms512M -Xmx1024M -jar mcpc-plus-191.jar nogui --nojline'
    $server.StartInfo.UseShellExecute = $false
    $server.StartInfo.RedirectStandardInput = $true
    [void]$server.Start()
    $command = ''
    while (-not $server.WaitForExit(300)) {
        if (Test-Path -LiteralPath '.oldmine-stop') {
            $server.StandardInput.WriteLine('stop')
            $server.WaitForExit()
            break
        }
        while (-not [Console]::IsInputRedirected -and [Console]::KeyAvailable) {
            $key = [Console]::ReadKey($true)
            if ($key.Key -eq 'Enter') {
                [Console]::WriteLine()
                $server.StandardInput.WriteLine($command)
                $command = ''
            } elseif ($key.Key -eq 'Backspace' -and $command.Length -gt 0) {
                $command = $command.Substring(0, $command.Length - 1)
                [Console]::Write("`b `b")
            } elseif (-not [char]::IsControl($key.KeyChar)) {
                $command += $key.KeyChar
                [Console]::Write($key.KeyChar)
            }
        }
    }
    exit $server.ExitCode
} finally {
    Remove-Item -LiteralPath '.oldmine-stop' -ErrorAction SilentlyContinue
    $lock.Dispose()
    Remove-Item -LiteralPath $marker
}
