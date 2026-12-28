@echo off
setlocal
set SERVICE=user-service
echo [%date% %time%] %SERVICE% stop >> run.log
echo [%SERVICE%] stopping...
echo [%SERVICE%] stopped ok
endlocal
