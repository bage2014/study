#!/usr/bin/env bash
# Linux 启动脚本：一条命令准备目录并启动发布平台
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ACTION="${1:-start}"
DATA_DIR="${CIDI_HOST_DATA_DIR:-$HOME/cidi-data}"
COMPOSE=(docker compose -f "$ROOT/release-service/docker-compose.yml")

export CIDI_HOST_DATA_DIR="$DATA_DIR"
export CIDI_CONTAINER_DATA_DIR="${CIDI_CONTAINER_DATA_DIR:-/srv/cidi-data}"
export CIDI_HOST_ADDRESS="${CIDI_HOST_ADDRESS:-host.docker.internal}"

if ! docker info >/dev/null 2>&1; then
  echo "Docker 未运行或当前用户没有权限（可尝试 sudo 或将用户加入 docker 组）" >&2
  exit 1
fi

mkdir -p "$DATA_DIR/db" "$DATA_DIR/workspace" "$DATA_DIR/stacks" "$DATA_DIR/logs"

case "$ACTION" in
  start)
    if [ "${WITH_GITLAB:-0}" = "1" ]; then
      docker compose -f "$ROOT/platform/docker-compose.yml" up -d
    fi
    "${COMPOSE[@]}" up -d --build
    ;;
  restart)
    "${COMPOSE[@]}" up -d --build --force-recreate
    ;;
  stop)
    "${COMPOSE[@]}" down
    ;;
  logs)
    "${COMPOSE[@]}" logs -f release-service
    ;;
  *)
    echo "用法: $0 [start|stop|logs|restart]（WITH_GITLAB=1 可同时启动 GitLab）" >&2
    exit 1
    ;;
esac

echo "发布平台：http://127.0.0.1:${RELEASE_PORT:-8090}  数据目录：$DATA_DIR"
