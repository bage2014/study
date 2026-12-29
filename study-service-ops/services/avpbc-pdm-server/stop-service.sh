#!/bin/bash
# 示例停止脚本：输出日志并清理 pid 文件
cd "$(dirname "$0")" || exit 1
APP_NAME="$(basename "$PWD")"
echo "[$(date '+%F %T')] ${APP_NAME} stop" >> run.log
echo "[${APP_NAME}] stopping..."
rm -f "${APP_NAME}.pid"
echo "[${APP_NAME}] stopped ok"
