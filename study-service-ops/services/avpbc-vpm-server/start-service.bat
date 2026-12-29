@echo off
setlocal
set APP=avpbc-vpm-server
echo [%date% %time%] %APP% start >> run.log
echo [%APP%] starting...
echo [%APP%] started ok
> %APP%.pid echo 12345
endlocal
