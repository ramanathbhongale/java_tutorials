@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out

javac -d out ^
  src\main\java\demo\ApiPattern.java ^
  src\main\java\demo\Patterns.java ^
  src\main\java\demo\Contact.java ^
  src\main\java\demo\Email.java ^
  src\main\java\demo\Phone.java ^
  src\main\java\demo\PostalAddress.java ^
  src\main\java\demo\OpenApi.java ^
  src\main\java\demo\ApiContract.java ^
  src\main\java\demo\ContractCheck.java ^
  src\main\java\demo\ContactBook.java 2>&1
if errorlevel 1 exit /b 1

java -cp out demo.ApiContract
if errorlevel 1 exit /b 1
java -cp out demo.ContractCheck
if errorlevel 1 exit /b 1
java -cp out demo.ContactBook
