#!/bin/bash
# 示例启动脚本：输出日志并写入 pid 文件，现场真实脚本由 AVPBC 提供
cd "$(dirname "$0")" || exit 1
APP_NAME="$(basename "$PWD")"
echo "[$(date '+%F %T')] ${APP_NAME} start" >> run.log
echo "[${APP_NAME}] starting..."
echo "[${APP_NAME}] params: $*"
echo "[${APP_NAME}] started ok"
echo 12345 > "${APP_NAME}.pid"
