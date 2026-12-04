@echo off
setlocal
cd /d "%~dp0"

rem Act 1 only: the thread local that outlives its request.
cd /d "%~dp0..\threadlocal-leak"
call run.cmd
