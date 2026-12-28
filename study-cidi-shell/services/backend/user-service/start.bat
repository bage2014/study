@echo off
setlocal
set SERVICE=user-service
echo [%date% %time%] %SERVICE% start >> run.log
echo [%SERVICE%] starting...
echo [%SERVICE%] java -jar user-service.jar --server.port=9002
echo [%SERVICE%] started ok
endlocal
