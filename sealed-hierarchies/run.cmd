@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out

javac -d out src\main\java\demo\Payment.java src\main\java\demo\Card.java src\main\java\demo\Visa.java src\main\java\demo\Mastercard.java src\main\java\demo\Upi.java src\main\java\demo\Checkout.java 2>&1
if errorlevel 1 exit /b 1

java -cp out demo.Checkout
