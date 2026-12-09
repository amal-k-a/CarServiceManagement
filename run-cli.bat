@echo off
title Smart Car Service Center - Data Structures Console
cd /d "%~dp0"

echo ======================================================================
echo    SMART CAR SERVICE CENTER - DATA STRUCTURES ^& ALGORITHMS CONSOLE
echo ======================================================================
echo.

set "JAVA_CMD=C:\Program Files\Java\jdk-25.0.4.1\bin\java.exe"
if not exist "%JAVA_CMD%" (
    if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
)
if not exist "%JAVA_CMD%" set "JAVA_CMD=java"

"%JAVA_CMD%" -cp "lib\mysql-connector-j-8.3.0.jar;bin" Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Application exited with error code %ERRORLEVEL%.
)
echo.
echo Console session ended.
pause
