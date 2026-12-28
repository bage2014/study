@echo off
setlocal
set SERVICE=order-service
echo [%date% %time%] %SERVICE% start >> run.log
echo [%SERVICE%] starting...
echo [%SERVICE%] java -jar order-service.jar --server.port=9001
echo [%SERVICE%] started ok
endlocal
