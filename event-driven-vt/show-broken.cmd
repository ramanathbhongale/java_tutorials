@echo off
setlocal
cd /d "%~dp0"

rem Act 1 only: publish() runs every listener on the caller's thread.
if exist out rmdir /s /q out
mkdir out

dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt 2>&1
if errorlevel 1 exit /b 1

java -cp out demo.Main inline
del sources.txt
