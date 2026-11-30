@echo off
setlocal
cd /d "%~dp0"

echo Compiling with Amex added to Card permits...
echo This build is EXPECTED to fail at Checkout.
echo.

if exist out-broken rmdir /s /q out-broken
mkdir out-broken

javac -d out-broken src\main\java\demo\Payment.java broken\Card.java src\main\java\demo\Visa.java src\main\java\demo\Mastercard.java src\main\java\demo\Upi.java broken\Amex.java src\main\java\demo\Checkout.java 2>&1
echo.
echo Exit code: %ERRORLEVEL%
