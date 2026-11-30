@echo off
setlocal
cd /d "%~dp0"

echo Compiling the sealed project with an extra Wallet variant...
echo This build is EXPECTED to fail.
echo.

if exist out-broken rmdir /s /q out-broken
mkdir out-broken

javac -d out-broken src\main\java\demo\Payment.java src\main\java\demo\Card.java src\main\java\demo\Upi.java src\main\java\demo\Checkout.java broken\Wallet.java 2>&1
echo.
echo Exit code: %ERRORLEVEL%
