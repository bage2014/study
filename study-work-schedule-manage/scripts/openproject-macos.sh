#!/usr/bin/env bash
# OpenProject Docker 一键安装/启动脚本（macOS）
#
# 用法：
#   chmod +x scripts/openproject-macos.sh
#   ./scripts/openproject-macos.sh
#   OP_PORT=8082 OP_DATA_DIR=$HOME/op-data ./scripts/openproject-macos.sh
#   OP_FORCE_RECREATE=1 ./scripts/openproject-macos.sh    # 重建容器（数据保留）
#
# 环境变量：OP_PORT / OP_DATA_DIR / OP_IMAGE / OP_CONTAINER_NAME / OP_FORCE_RECREATE
# 说明：Apple Silicon（M 系列）可直接用官方镜像（12.5.6 起提供 ARM64）；需先启动 Docker Desktop。
# 行为：首次创建容器；再次执行只启动已有容器；SECRET_KEY_BASE 只生成一次并复用。

set -euo pipefail

PORT="${OP_PORT:-8081}"
DATA_DIR="${OP_DATA_DIR:-$HOME/openproject-data}"
IMAGE="${OP_IMAGE:-openproject/openproject:18}"
CONTAINER_NAME="${OP_CONTAINER_NAME:-openproject}"
FORCE_RECREATE="${OP_FORCE_RECREATE:-0}"

log() { printf '\033[36m[openproject] %s\033[0m\n' "$*"; }
fail() { printf '\033[31m[openproject] 错误：%s\033[0m\n' "$*" >&2; exit 1; }

[ "$(uname -s)" = "Darwin" ] || fail "此脚本用于 macOS；Linux 请用 openproject-linux.sh"
command -v docker >/dev/null 2>&1 || fail "未安装 Docker，请先安装并启动 Docker Desktop"
docker info >/dev/null 2>&1 || fail "Docker 未运行，请先打开 Docker Desktop 并等待其就绪"

mkdir -p "$DATA_DIR/pgdata" "$DATA_DIR/assets"

KEY_FILE="$DATA_DIR/secret_key_base"
if [ -f "$KEY_FILE" ]; then
  KEY="$(tr -d '\r\n' < "$KEY_FILE")"
  log "复用已有 SECRET_KEY_BASE：$KEY_FILE"
else
  KEY="$(openssl rand -hex 64)"
  printf '%s' "$KEY" > "$KEY_FILE"
  chmod 600 "$KEY_FILE"
  log "已生成 SECRET_KEY_BASE 并保存到：$KEY_FILE（请勿删除）"
fi

if docker ps -a --format '{{.Names}}' | grep -qx "$CONTAINER_NAME"; then
  if [ "$FORCE_RECREATE" = "1" ]; then
    log "删除旧容器（数据保留在 $DATA_DIR）"
    docker rm -f "$CONTAINER_NAME" >/dev/null
    EXISTS=0
  else
    EXISTS=1
  fi
else
  EXISTS=0
fi

if [ "$EXISTS" = "1" ]; then
  if docker ps --format '{{.Names}}' | grep -qx "$CONTAINER_NAME"; then
    log "容器已在运行"
  else
    log "启动已有容器"
    docker start "$CONTAINER_NAME" >/dev/null
  fi
  log "注意：端口与环境变量沿用首次创建时的设置（要改端口请设 OP_FORCE_RECREATE=1）"
else
  log "创建并启动容器（端口 $PORT，镜像 $IMAGE）"
  docker run -d --name "$CONTAINER_NAME" -p "$PORT:80" \
    -e "OPENPROJECT_HOST__NAME=localhost:$PORT" \
    -e "OPENPROJECT_HTTPS=false" \
    -e "OPENPROJECT_DEFAULT__LANGUAGE=zh-CN" \
    -e "SECRET_KEY_BASE=$KEY" \
    -v "$DATA_DIR/pgdata:/var/openproject/pgdata" \
    -v "$DATA_DIR/assets:/var/openproject/assets" \
    "$IMAGE" >/dev/null || fail "docker run 失败，请执行：docker logs $CONTAINER_NAME"
fi

log "查看初始化日志：docker logs -f $CONTAINER_NAME"
log "访问地址：http://localhost:$PORT （admin / admin，首次登录改密）"
log "数据目录：$DATA_DIR"
