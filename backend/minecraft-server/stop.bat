@echo off
setlocal
cd /d "%~dp0" || exit /b 1
if not exist ".oldmine-running" (
    echo No server started by start64x.bat is running.
    exit /b 0
)
echo stop>".oldmine-stop"
echo Waiting for Minecraft to save worlds...
powershell.exe -NoProfile -Command "$limit = (Get-Date).AddMinutes(2); while (Test-Path -LiteralPath '.oldmine-running') { if ((Get-Date) -ge $limit) { Write-Error 'Check server.log before restarting.'; exit 1 }; Start-Sleep -Milliseconds 500 }; Write-Output 'Minecraft stopped.'"
exit /b %ERRORLEVEL%
