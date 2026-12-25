# Windows 启动脚本：需先启动 Docker Desktop（Linux 容器模式）
param(
    [ValidateSet('start', 'stop', 'logs', 'restart')]
    [string]$Action = 'start',
    [string]$DataDir = "$env:USERPROFILE\cidi-data",
    [switch]$WithGitlab
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

docker info *> $null
if ($LASTEXITCODE -ne 0) {
    Write-Error 'Docker Desktop 未启动，请先打开并等待其就绪'
    exit 1
}

foreach ($name in 'db', 'workspace', 'stacks', 'logs') {
    New-Item -ItemType Directory -Force -Path (Join-Path $DataDir $name) | Out-Null
}

# Docker Desktop 接受正斜杠路径；容器内固定使用 /srv/cidi-data
$env:CIDI_HOST_DATA_DIR = ($DataDir -replace '\\', '/')
$env:CIDI_CONTAINER_DATA_DIR = '/srv/cidi-data'
$env:CIDI_HOST_ADDRESS = 'host.docker.internal'

$releaseCompose = Join-Path $root 'release-service\docker-compose.yml'
$platformCompose = Join-Path $root 'platform\docker-compose.yml'

switch ($Action) {
    'start' {
        if ($WithGitlab) {
            docker compose -f $platformCompose up -d
            if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
        }
        docker compose -f $releaseCompose up -d --build
    }
    'restart' {
        docker compose -f $releaseCompose up -d --build --force-recreate
    }
    'stop' {
        docker compose -f $releaseCompose down
    }
    'logs' {
        docker compose -f $releaseCompose logs -f release-service
    }
}

if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$port = if ($env:RELEASE_PORT) { $env:RELEASE_PORT } else { '8090' }
Write-Host "发布平台：http://127.0.0.1:$port  数据目录：$DataDir"
