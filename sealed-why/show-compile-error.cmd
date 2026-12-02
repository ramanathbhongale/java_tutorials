@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt >nul 2>&1
del sources.txt

echo Attempt 1: add a fourth type outside the permits clause.
echo This build is EXPECTED to fail.
echo.
if exist out-broken rmdir /s /q out-broken
mkdir out-broken
javac -cp out -d out-broken broken\extend\Fax.java 2>&1
echo Exit code: %ERRORLEVEL%
echo.

echo Attempt 2: add Wallet to permits, forget it in a switch.
echo This build is EXPECTED to fail.
echo.
if exist out-broken2 rmdir /s /q out-broken2
mkdir out-broken2
javac -d out-broken2 broken\exhaustive\*.java 2>&1
echo Exit code: %ERRORLEVEL%
