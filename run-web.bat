@echo off
title ApexDrive Auto Systems - Web Server
cd /d "%~dp0"


echo ======================================================================
echo    APEXDRIVE AUTO SYSTEMS - ENTERPRISE WORKSHOP PLATFORM
echo ======================================================================
echo.
echo [1/2] Launching Java DSA Backend ^& REST Server on port 8080...
echo [2/2] Opening Web Portal in your default browser...
echo.

set "JAVA_CMD=C:\Program Files\Java\jdk-25.0.4.1\bin\java.exe"
if not exist "%JAVA_CMD%" (
    if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
)
if not exist "%JAVA_CMD%" set "JAVA_CMD=java"

:: Wait 1 second then open browser
start "" cmd /c "timeout /t 1 /nobreak >nul & start http://localhost:8080/login.html"

:: Run the Java Web Server
"%JAVA_CMD%" -cp "lib\mysql-connector-j-8.3.0.jar;bin" service.WebServer

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Failed to start Java server. Please ensure Java is installed.
    pause
)
