@echo off
setlocal
set SERVICE=web-portal
echo [%date% %time%] %SERVICE% stop >> run.log
echo [%SERVICE%] stopping...
echo [%SERVICE%] stopped ok
endlocal
