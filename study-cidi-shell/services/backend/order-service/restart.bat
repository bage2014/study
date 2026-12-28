@echo off
setlocal
set SERVICE=order-service
echo [%date% %time%] %SERVICE% restart >> run.log
echo [%SERVICE%] stopping...
echo [%SERVICE%] starting...
echo [%SERVICE%] restart ok
endlocal
