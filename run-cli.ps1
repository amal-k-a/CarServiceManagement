$host.UI.RawUI.WindowTitle = "Smart Car Service Center - Data Structures Console"
Set-Location -Path $PSScriptRoot

Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host "   SMART CAR SERVICE CENTER - DATA STRUCTURES & ALGORITHMS CONSOLE" -ForegroundColor Cyan
Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host ""

$javaCmd = "C:\Program Files\Java\jdk-25.0.4.1\bin\java.exe"
if (-not (Test-Path $javaCmd)) {
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
        $javaCmd = "$env:JAVA_HOME\bin\java.exe"
    } else {
        $javaCmd = "java"
    }
}

& $javaCmd -cp "lib\mysql-connector-j-8.3.0.jar;bin" Main

Write-Host ""
Write-Host "Console session ended. Press any key to exit..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

