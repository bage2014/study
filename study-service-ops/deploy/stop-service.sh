#!/bin/bash
# study-service-ops 关闭脚本
# 用法：./stop-service.sh（或 sh stop-service.sh）
# 说明：优先按 pid 文件停止；pid 文件缺失/失效时按 jar 名兜底查找进程；
#       先发 SIGTERM 等待 30 秒，未退出再强制结束，最后清理 pid 文件

set -u

APP_HOME=$(cd "$(dirname "$0")" && pwd)
APP_NAME="study-service-ops"
JAR_NAME="study-service-ops-1.0.0.jar"
PID_FILE="$APP_HOME/$APP_NAME.pid"

# 按 jar 名查找进程（兼容手工 nohup 启动、pid 文件丢失）
find_running_pid() {
    if command -v pgrep >/dev/null 2>&1; then
        pgrep -f "$JAR_NAME" 2>/dev/null | head -n 1
    else
        ps -ef 2>/dev/null | grep "$JAR_NAME" | grep -v grep | awk '{print $2}' | head -n 1
    fi
}

PID=""
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE" 2>/dev/null)
    if [ -z "$PID" ] || ! kill -0 "$PID" 2>/dev/null; then
        echo "pid 文件中的进程不存在，清理残留 pid 文件"
        PID=""
        rm -f "$PID_FILE"
    fi
fi

if [ -z "$PID" ]; then
    PID=$(find_running_pid)
    if [ -z "$PID" ]; then
        echo "$APP_NAME 未运行"
        exit 0
    fi
    echo "未找到有效 pid 文件，但检测到 $APP_NAME 进程，pid=$PID"
    echo "$PID" > "$PID_FILE"
fi

echo "正在停止 $APP_NAME，pid=$PID"
kill "$PID" 2>/dev/null

for i in $(seq 1 30); do
    if ! kill -0 "$PID" 2>/dev/null; then
        rm -f "$PID_FILE"
        echo "$APP_NAME 已停止"
        exit 0
    fi
    sleep 1
done

echo "30 秒内未退出，强制结束 pid=$PID"
kill -9 "$PID" 2>/dev/null
sleep 1
rm -f "$PID_FILE"
echo "$APP_NAME 已强制停止"
