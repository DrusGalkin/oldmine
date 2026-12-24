@echo off
setlocal
cd /d "%~dp0" || exit /b 1

set "JAVA_EXE=java.exe"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if defined OLDMINE_JAVA_HOME set "JAVA_EXE=%OLDMINE_JAVA_HOME%\bin\java.exe"
"%JAVA_EXE%" -version 2>&1 | findstr /L /C:"1.8." >nul
if errorlevel 1 (
    echo Install Java 8 and set OLDMINE_JAVA_HOME to its installation directory.
    exit /b 1
)

set "NICKNAME=%~1"
if not defined NICKNAME set "NICKNAME=Player"
"%JAVA_EXE%" -Xms512M -Xmx1024M ^
    "-Dminecraft.applet.TargetDirectory=%CD%" ^
    "-Djava.library.path=%CD%\bin\natives" ^
    -cp "bin\oldmine-window.jar;bin\minecraft.jar;bin\lwjgl.jar;bin\lwjgl_util.jar;bin\jinput.jar" ^
    oldmine.ClientWindow "%NICKNAME%" 0
exit /b %ERRORLEVEL%
