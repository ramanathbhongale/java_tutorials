@echo off
setlocal
cd /d "%~dp0"

rem Act 1 only: the request that fails without clearing its thread local.
if exist out rmdir /s /q out
mkdir out

dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt 2>&1
if errorlevel 1 exit /b 1

java -cp out demo.Main
del sources.txt
