#!/bin/bash
# study-service-ops 启动脚本
# 用法：./start-service.sh            默认端口 8888
#       SERVER_PORT=9090 ./start-service.sh
# 说明：JAVA_HOME 已配置则使用其 java，否则用 PATH 中的 java（需 JDK 8+）

set -u

APP_HOME=$(cd "$(dirname "$0")" && pwd)
APP_NAME="study-service-ops"
JAR_NAME="study-service-ops-1.0.0.jar"
PID_FILE="$APP_HOME/$APP_NAME.pid"
LOG_FILE="$APP_HOME/start-service.log"
SERVER_PORT="${SERVER_PORT:-8888}"

if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA_BIN="$JAVA_HOME/bin/java"
else
    JAVA_BIN="java"
fi

cd "$APP_HOME" || { echo "进入目录失败：$APP_HOME"; exit 1; }

if [ ! -f "$JAR_NAME" ]; then
    echo "未找到 $JAR_NAME，请把 jar 放到 $APP_HOME"
    exit 1
fi

# 端口占用检查：被占用时 Spring Boot 会直接退出
if command -v ss >/dev/null 2>&1; then
    PORT_USED=$(ss -lnt 2>/dev/null | awk 'NR > 1 {print $4}' | grep -c ":$SERVER_PORT\$")
elif command -v netstat >/dev/null 2>&1; then
    PORT_USED=$(netstat -lnt 2>/dev/null | awk 'NR > 2 {print $4}' | grep -c ":$SERVER_PORT\$")
else
    PORT_USED=0
fi
if [ "${PORT_USED:-0}" -gt 0 ]; then
    echo "端口 $SERVER_PORT 已被占用，请先停止占用进程，或换端口：SERVER_PORT=9090 sh start-service.sh"
    exit 1
fi

# 按 jar 名查找已在运行的进程（兼容手工启动、pid 文件丢失）
find_running_pid() {
    if command -v pgrep >/dev/null 2>&1; then
        pgrep -f "$JAR_NAME" 2>/dev/null | head -n 1
    else
        ps -ef 2>/dev/null | grep "$JAR_NAME" | grep -v grep | awk '{print $2}' | head -n 1
    fi
}

# 已在运行则直接返回
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE" 2>/dev/null)
    if [ -n "$PID" ] && kill -0 "$PID" 2>/dev/null; then
        echo "$APP_NAME 已在运行，pid=$PID"
        exit 0
    fi
    echo "发现残留 pid 文件，已清理"
    rm -f "$PID_FILE"
fi

RUNNING_PID=$(find_running_pid)
if [ -n "$RUNNING_PID" ]; then
    echo "$RUNNING_PID" > "$PID_FILE"
    echo "$APP_NAME 已在运行（进程已存在，补写 pid 文件），pid=$RUNNING_PID"
    exit 0
fi

nohup "$JAVA_BIN" -jar "$JAR_NAME" --server.port="$SERVER_PORT" >> "$LOG_FILE" 2>&1 &
PID=$!
echo "$PID" > "$PID_FILE"

sleep 3
if kill -0 "$PID" 2>/dev/null; then
    echo "$APP_NAME 启动成功，pid=$PID，端口=$SERVER_PORT"
    echo "日志：$LOG_FILE，启动日志目录：$APP_HOME/logs"
    exit 0
fi

echo "$APP_NAME 启动失败，请查看 $LOG_FILE"
echo "---------------- 最近日志 ----------------"
tail -n 20 "$LOG_FILE" 2>/dev/null
echo "------------------------------------------"
echo "使用的 Java：$("$JAVA_BIN" -version 2>&1 | head -n 1)"
rm -f "$PID_FILE"
exit 1
