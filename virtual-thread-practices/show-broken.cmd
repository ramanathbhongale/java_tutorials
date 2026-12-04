@echo off
setlocal
cd /d "%~dp0"

rem Act 1 only: one carrier, monitor lock, and the pinning trace.
if exist out rmdir /s /q out
mkdir out

dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt 2>&1
if errorlevel 1 exit /b 1

java -Djdk.virtualThreadScheduler.parallelism=1 -Djdk.tracePinnedThreads=full -cp out demo.Main sync
del sources.txt
