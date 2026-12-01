@echo off
setlocal
cd /d "%~dp0"

echo Compiling with WhatsApp added, but not permitted by Contact...
echo This build is EXPECTED to fail.
echo.

if exist out-broken rmdir /s /q out-broken
mkdir out-broken

javac -d out-broken ^
  src\main\java\demo\ApiPattern.java ^
  src\main\java\demo\Patterns.java ^
  src\main\java\demo\Contact.java ^
  src\main\java\demo\Email.java ^
  src\main\java\demo\Phone.java ^
  src\main\java\demo\PostalAddress.java ^
  broken\WhatsApp.java 2>&1
echo.
echo Exit code: %ERRORLEVEL%
