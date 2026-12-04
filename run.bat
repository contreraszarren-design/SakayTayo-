@echo off
setlocal enabledelayedexpansion
rem Compiles the Java backend and starts the server. Just double-click this file.
cd /d "%~dp0"
if not exist out mkdir out
if exist out\sources.txt del out\sources.txt
rem Write every .java path in quotes with forward slashes, so folders with spaces work.
for /r backend\src %%f in (*.java) do (
  set "p=%%f"
  echo "!p:\=/!">> out\sources.txt
)
javac -encoding UTF-8 -cp backend\lib\gson.jar -d out @out\sources.txt
if errorlevel 1 goto failed
java -cp "out;backend\lib\gson.jar" sakaytayo.Main
pause
exit /b 0

:failed
echo.
echo Compile failed. Is Java 17 or newer installed? Try: java -version
echo Also make sure you extracted the zip first and are not running it from inside the zip.
pause
exit /b 1
