@echo off
setlocal
cd /d "%~dp0"

if not exist "plugins\OldmineAuth.jar" (
    echo Missing plugins\OldmineAuth.jar. Run build-plugins.sh in Bash.
    exit /b 1
)
if not exist "plugins\OldmineCarry.jar" (
    echo Missing plugins\OldmineCarry.jar. Run build-plugins.sh in Bash.
    exit /b 1
)

set "JAVA_EXE=java.exe"
if exist "%ProgramFiles%\Java\jre-1.8\bin\java.exe" set "JAVA_EXE=%ProgramFiles%\Java\jre-1.8\bin\java.exe"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0server-console.ps1"
set "RESULT=%ERRORLEVEL%"
pause
exit /b %RESULT%
