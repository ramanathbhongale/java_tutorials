@echo off
setlocal
cd /d "%~dp0"

rem StructuredTaskScope is a preview API on JDK 21: compile and run with --enable-preview.
if exist out rmdir /s /q out
mkdir out

dir /s /b src\main\java\*.java > sources.txt
javac --release 21 --enable-preview -d out @sources.txt 2>&1
if errorlevel 1 exit /b 1

java --enable-preview -cp out demo.Main
echo.
java --enable-preview -cp out demo.Check
del sources.txt
