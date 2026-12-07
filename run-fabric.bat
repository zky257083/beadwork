@echo off
cd /d "%~dp0"
echo Starting Fabric dev client...
gradlew.bat :fabric:runClient
pause
