@echo off
setlocal
set SERVICE=web-portal
echo [%date% %time%] %SERVICE% start >> run.log
echo [%SERVICE%] starting...
echo [%SERVICE%] npm run preview -- --port 8081
echo [%SERVICE%] started ok
endlocal
