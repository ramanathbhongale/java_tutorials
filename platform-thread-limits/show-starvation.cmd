@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out

dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt 2>&1
if errorlevel 1 exit /b 1
del sources.txt

echo The build is green. Watch one request hold the only thread.
echo.
java -cp out demo.Starvation
