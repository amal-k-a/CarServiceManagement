@echo off
title Compile Car Service Management System
cd /d "%~dp0"

echo ======================================================================
echo    COMPILING JAVA SOURCE FILES
echo ======================================================================
echo.

if not exist bin mkdir bin

set "JAVAC_CMD=javac"
if exist "C:\Program Files\Java\jdk-25.0.4.1\bin\javac.exe" set "JAVAC_CMD=C:\Program Files\Java\jdk-25.0.4.1\bin\javac.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"

"%JAVAC_CMD%" -d bin -cp "lib\mysql-connector-j-8.3.0.jar;src" src\model\*.java src\datastructures\*.java src\algorithms\*.java src\service\*.java src\Main.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUCCESS] Build completed successfully into bin/ directory!
) else (
    echo.
    echo [ERROR] Compilation failed.
)
pause
