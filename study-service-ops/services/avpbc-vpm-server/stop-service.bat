@echo off
setlocal
set APP=avpbc-vpm-server
echo [%date% %time%] %APP% stop >> run.log
echo [%APP%] stopping...
if exist %APP%.pid del %APP%.pid
echo [%APP%] stopped ok
endlocal
