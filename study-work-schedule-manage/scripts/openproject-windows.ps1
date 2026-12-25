# OpenProject Docker 一键安装/启动脚本（Windows PowerShell）
#
# 用法：
#   powershell -ExecutionPolicy Bypass -File .\scripts\openproject-windows.ps1
#   powershell -ExecutionPolicy Bypass -File .\scripts\openproject-windows.ps1 -Port 8082 -DataDir D:\op-data
#   powershell -ExecutionPolicy Bypass -File .\scripts\openproject-windows.ps1 -ForceRecreate   # 重建容器（数据保留）
#
# 行为：首次创建容器；再次执行只启动已有容器；SECRET_KEY_BASE 只生成一次并复用。

param(
    [int]$Port = 8081,
    [string]$DataDir = (Join-Path $env:USERPROFILE "openproject-data"),
    [string]$Image = "openproject/openproject:18",
    [string]$ContainerName = "openproject",
    [switch]$ForceRecreate
)

$ErrorActionPreference = "Stop"

function Write-Step([string]$msg) { Write-Host "[openproject] $msg" -ForegroundColor Cyan }
function Fail([string]$msg) { Write-Host "[openproject] 错误：$msg" -ForegroundColor Red; exit 1 }

Write-Step "检查 Docker..."
docker version --format "{{.Server.Version}}" 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) { Fail "Docker 未安装或未运行，请先启动 Docker Desktop" }

$pgData = Join-Path $DataDir "pgdata"
$assetsData = Join-Path $DataDir "assets"
New-Item -ItemType Directory -Force -Path $pgData, $assetsData | Out-Null

$keyFile = Join-Path $DataDir "secret_key_base.txt"
if (Test-Path $keyFile) {
    $key = (Get-Content $keyFile -Raw).Trim()
    Write-Step "复用已有 SECRET_KEY_BASE：$keyFile"
} else {
    $bytes = New-Object byte[] 64
    [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $key = ($bytes | ForEach-Object { $_.ToString("x2") }) -join ""
    Set-Content -Path $keyFile -Value $key -NoNewline -Encoding ascii
    Write-Step "已生成 SECRET_KEY_BASE 并保存到：$keyFile（请勿删除）"
}

$exists = docker ps -a --filter "name=^/$ContainerName$" --format "{{.Names}}"
if ($exists -and $ForceRecreate) {
    Write-Step "删除旧容器（数据保留在 $DataDir）"
    docker rm -f $ContainerName | Out-Null
    $exists = $null
}

if ($exists) {
    $running = docker ps --filter "name=^/$ContainerName$" --format "{{.Names}}"
    if ($running) {
        Write-Step "容器已在运行"
    } else {
        Write-Step "启动已有容器"
        docker start $ContainerName | Out-Null
    }
    Write-Step "注意：端口与环境变量沿用首次创建时的设置（要改端口请加 -ForceRecreate）"
} else {
    Write-Step "创建并启动容器（端口 $Port，镜像 $Image）"
    docker run -d --name $ContainerName -p "$($Port):80" `
        -e "OPENPROJECT_HOST__NAME=localhost:$Port" `
        -e "OPENPROJECT_HTTPS=false" `
        -e "OPENPROJECT_DEFAULT__LANGUAGE=zh-CN" `
        -e "SECRET_KEY_BASE=$key" `
        -v "${pgData}:/var/openproject/pgdata" `
        -v "${assetsData}:/var/openproject/assets" `
        $Image | Out-Null
    if ($LASTEXITCODE -ne 0) { Fail "docker run 失败，请执行：docker logs $ContainerName" }
}

Write-Step "查看初始化日志：docker logs -f $ContainerName"
Write-Step "访问地址：http://localhost:$Port （admin / admin，首次登录改密）"
Write-Step "数据目录：$DataDir"
