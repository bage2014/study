#!/usr/bin/env bash
# macOS 启动脚本：需先启动 Docker Desktop
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ACTION="${1:-start}"
DATA_DIR="${CIDI_HOST_DATA_DIR:-$HOME/cidi-data}"
COMPOSE=(docker compose -f "$ROOT/release-service/docker-compose.yml")

export CIDI_HOST_DATA_DIR="$DATA_DIR"
export CIDI_CONTAINER_DATA_DIR="${CIDI_CONTAINER_DATA_DIR:-/srv/cidi-data}"
export CIDI_HOST_ADDRESS="${CIDI_HOST_ADDRESS:-host.docker.internal}"

if ! docker info >/dev/null 2>&1; then
  echo "Docker Desktop 未启动，或未允许访问当前目录" >&2
  echo "请打开 Docker Desktop → Settings → Resources → File sharing，加入 $DATA_DIR" >&2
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
