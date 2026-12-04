@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out

dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt 2>&1
if errorlevel 1 exit /b 1

echo PINNED: one carrier, 8 virtual threads, monitor lock
java -Djdk.virtualThreadScheduler.parallelism=1 -cp out demo.Main sync
echo.
echo FREE: one carrier, 8 virtual threads, ReentrantLock
java -Djdk.virtualThreadScheduler.parallelism=1 -cp out demo.Main lock
echo.
echo FAN-OUT: 500 calls, no bound
java -cp out demo.Main fanout
echo.
echo FAN-OUT: 500 calls, Semaphore(10)
java -cp out demo.Main fanout-bounded
echo.
java -cp out demo.Check
del sources.txt
