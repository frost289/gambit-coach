$ErrorActionPreference = "Stop"
Set-Location "$PSScriptRoot\.."

# Run from a Windows 11/10 developer terminal with JDK 17 and WiX Toolset installed.
.\gradlew.bat :desktopApp:packageMsi :desktopApp:packageExe

Write-Host "Windows installers: desktopApp\build\compose\binaries\main\" 
