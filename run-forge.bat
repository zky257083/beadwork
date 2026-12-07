@echo off
cd /d "%~dp0"
echo Starting Forge dev client...
gradlew.bat :forge:runClient
pause
