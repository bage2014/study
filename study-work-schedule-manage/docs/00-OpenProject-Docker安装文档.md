# 00 · OpenProject Docker 安装（简单模式 · Windows / Linux / macOS）

> 目标：用一条命令拉起一套真实 OpenProject，给薄层提供数据源。
> 方式：官方 **all-in-one 单容器**（容器内自带 PostgreSQL，最省事）。反代、TLS、独立数据库等生产化配置不做，需要时再看官方文档。
> 三种系统都提供现成脚本：`scripts/openproject-windows.ps1`、`scripts/openproject-linux.sh`、`scripts/openproject-macos.sh`。
> 官方参考：https://www.openproject.org/docs/installation-and-operations/installation/docker/

---

## 一、准备（三系统通用）

| 项 | 要求 |
|---|---|
| Docker | Windows / macOS 用 Docker Desktop；Linux 用 Docker Engine（含 `docker` CLI） |
| 资源 | 最低 2C4G，建议 4C8G，磁盘 ≥ 20GB |
| 端口 | 默认 **8081**（薄层占用 8080，避免冲突） |
| 网络 | 需能拉取 Docker Hub 镜像；受限网络请配镜像加速 |

先确认 Docker 可用（三系统命令一致）：

```bash
docker version
```

---

## 二、一键安装（推荐）

脚本都在项目 `scripts/` 目录，行为一致：**首次创建容器；再次执行只启动已有容器；`SECRET_KEY_BASE` 只生成一次并复用**。

### 2.1 Windows（PowerShell）

```powershell
cd d:\workspace-github\study\study-work-schedule-manage
powershell -ExecutionPolicy Bypass -File .\scripts\openproject-windows.ps1

# 自定义端口 / 数据目录
powershell -ExecutionPolicy Bypass -File .\scripts\openproject-windows.ps1 -Port 8082 -DataDir D:\op-data

# 改了端口或想重建容器（数据保留）
powershell -ExecutionPolicy Bypass -File .\scripts\openproject-windows.ps1 -ForceRecreate
```

默认数据目录：`%USERPROFILE%\openproject-data`（即 `C:\Users\<你>\openproject-data`）。

### 2.2 Linux（bash）

```bash
cd /path/to/study-work-schedule-manage
chmod +x scripts/openproject-linux.sh
./scripts/openproject-linux.sh

# 自定义端口 / 数据目录
OP_PORT=8082 OP_DATA_DIR=/data/openproject ./scripts/openproject-linux.sh

# 重建容器
OP_FORCE_RECREATE=1 ./scripts/openproject-linux.sh
```

默认数据目录：`~/openproject-data`（放在家目录，**不需要 sudo**；要用 `/var/lib/openproject` 自行创建并授权）。

### 2.3 macOS（bash）

```bash
cd /path/to/study-work-schedule-manage
chmod +x scripts/openproject-macos.sh
./scripts/openproject-macos.sh

# 自定义端口 / 数据目录
OP_PORT=8082 OP_DATA_DIR=$HOME/op-data ./scripts/openproject-macos.sh
```

- 需先启动 Docker Desktop 并等它就绪；
- **Apple Silicon（M 系列）原生支持**：官方镜像自 12.5.6 起提供 ARM64，无需加 `--platform`；
- 数据目录默认在家目录，Docker Desktop 默认已共享 `$HOME`，避免「Operation not permitted」。

### 2.4 脚本参数对照

| 作用 | Windows 参数 | Linux / macOS 环境变量 | 默认值 |
|---|---|---|---|
| 端口 | `-Port` | `OP_PORT` | `8081` |
| 数据目录 | `-DataDir` | `OP_DATA_DIR` | Win：`%USERPROFILE%\openproject-data`；Unix：`~/openproject-data` |
| 镜像 | `-Image` | `OP_IMAGE` | `openproject/openproject:18` |
| 容器名 | `-ContainerName` | `OP_CONTAINER_NAME` | `openproject` |
| 重建容器（数据保留） | `-ForceRecreate` | `OP_FORCE_RECREATE=1` | 关闭 |

### 2.5 不想用脚本：手动命令（三系统等价）

把 `<数据目录>` 换成实际路径（Windows 形如 `D:\op-data`，Linux/macOS 形如 `/home/you/op-data`），`<KEY>` 换成固定保存的密钥：

```bash
docker run -d --name openproject -p 8081:80 \
  -e OPENPROJECT_HOST__NAME=localhost:8081 \
  -e OPENPROJECT_HTTPS=false \
  -e OPENPROJECT_DEFAULT__LANGUAGE=zh-CN \
  -e SECRET_KEY_BASE=<KEY> \
  -v <数据目录>/pgdata:/var/openproject/pgdata \
  -v <数据目录>/assets:/var/openproject/assets \
  openproject/openproject:18
```

密钥生成：Windows PowerShell 用 `-join ((1..64) | ForEach-Object { '{0:x2}' -f (Get-Random -Minimum 0 -Maximum 256) })`；Linux/macOS 用 `openssl rand -hex 64`。

> `SECRET_KEY_BASE` 一经使用不可更换，否则会话与加密数据失效；建议像密码一样保存（脚本已自动落盘到 `<数据目录>/secret_key_base`）。

---

## 三、等待初始化并登录

```bash
docker ps --filter name=openproject
docker logs -f openproject
```

首次启动要建库+初始化，通常几分钟。日志出现**默认管理员密码**提示后即可：

| 项 | 值 |
|---|---|
| 地址 | http://localhost:8081 |
| 账号 | `admin` |
| 密码 | `admin`（首次登录强制修改） |

登录后改密码，并可按需在 **Administration → Users** 建普通账号。

> 要在局域网其他机器访问：把 `OPENPROJECT_HOST__NAME` 改成 `服务器IP:8081` 并重建容器，浏览器用同一地址访问（HOST 名必须与实际访问地址一致）。

---

## 四、给薄层生成 API Token

1. OpenProject 右上角 **My account → Access tokens → 新建**，复制 token（只显示一次）。
2. 填到薄层 `src/main/resources/application.yml`：

```yaml
op:
  base-url: http://localhost:8081
  api-token: 你的token
```

或启动参数：`--op.base-url=http://localhost:8081 --op.api-token=你的token`

3. 重启薄层，日志出现 `启动同步成功：mode=HTTP...`，页面右上角显示 `数据源：OpenProject（http://localhost:8081）`。
4. 验证接口：

```bash
curl -s http://localhost:8080/api/sync/status
```

期望：`"mode":"HTTP"`、`"configured":true`，且项目/工作项/工时条数不为 0。

> 同步只带底座已有字段；计划开始/结束、阶段、成员、台账预估工时要用薄层的「数据导入」Excel 维护。

---

## 五、常用命令

| 操作 | Windows | Linux / macOS |
|---|---|---|
| 日志 | `docker logs -f --tail 200 openproject` | 同左 |
| 停止 | `docker stop openproject` | 同左 |
| 启动 | `docker start openproject`（或重跑脚本） | 同左 |
| 重建容器 | 脚本加 `-ForceRecreate` | `OP_FORCE_RECREATE=1` 重跑脚本 |
| 删除容器 | `docker rm -f openproject` | `docker rm -f openproject` |
| 彻底重置（清数据） | `docker rm -f openproject; Remove-Item -Recurse -Force $env:USERPROFILE\openproject-data` | `docker rm -f openproject; rm -rf ~/openproject-data` |

> 升级：保留数据目录和 `secret_key_base` → `docker rm -f openproject` → 把脚本的镜像改成新 tag 重跑（例如 `-Image openproject/openproject:19`）。

---

## 六、常见问题

| 现象 | 处理 |
|---|---|
| `port is already allocated` | 换端口（如 8082）后加 `-ForceRecreate` / `OP_FORCE_RECREATE=1` 重跑，并同步改薄层 `op.base-url` |
| 启动后马上退出 | `docker logs openproject` 看首屏报错；多为密钥未设/过弱或卷目录权限 |
| 浏览器一直被跳到 https | 漏了 `OPENPROJECT_HTTPS=false`，重建容器 |
| 页面样式/跳转错乱 | `OPENPROJECT_HOST__NAME` 与实际访问地址不一致 |
| 首次启动很久没反应 | 正在初始化，继续 `docker logs -f` 等；机器至少 2C4G |
| 重启后数据没了 | 没挂载卷；用脚本重装（脚本默认带卷） |
| Windows 脚本无法执行 | 用 `powershell -ExecutionPolicy Bypass -File .\scripts\openproject-windows.ps1` 方式调用 |
| Windows 脚本中文乱码 / 报「字符串缺少终止符」 | 脚本必须保存为 **UTF-8 with BOM**（仓库里的版本已带 BOM）；用编辑器另存时请保留该编码 |
| Linux 报权限拒绝 | 把 `OP_DATA_DIR` 换到当前用户可写目录，或 `sudo` 执行并确保目录属主正确 |
| macOS 报 `Operation not permitted` | 数据目录放到 `$HOME` 下（脚本默认就是），Docker Desktop 默认已共享 |
| 薄层同步 401 | token 错/过期，重新生成并更新配置 |
| 薄层提示「未配置 op.base-url」 | 配置为空，填上后重启 |
| 镜像拉不下来 | 配 Docker 镜像加速，或离线 `docker load` |

---

## 七、实测记录（执行后补）

### 7.1 环境

| 项 | 实际值 |
|---|---|
| 执行日期 | 待补充 |
| 操作系统（Windows / Linux / macOS） | 待补充 |
| Docker 版本 | 待补充 |
| 镜像 tag | 待补充 |
| 端口 | 待补充 |
| 数据目录 | 待补充 |
| 初始化耗时 | 待补充 |

### 7.2 过程

| 步骤 | 实际执行/结果 | 问题与解决 |
|---|---|---|
| 环境检查 | 待补充 | |
| 运行安装脚本 | 待补充 | |
| 等待初始化 | 待补充 | |
| 登录改密 | 待补充 | |
| 生成 API Token | 待补充（不贴明文） | |
| 薄层同步验证 | 待补充 | |

### 7.3 三系统验证（跑过哪台填哪台）

| 系统 | 脚本 | 结果 |
|---|---|---|
| Windows | `scripts/openproject-windows.ps1` | 待补充 |
| Linux | `scripts/openproject-linux.sh` | 待补充 |
| macOS | `scripts/openproject-macos.sh` | 待补充 |

### 7.4 验收

| 检查项 | 结论 |
|---|---|
| 浏览器可登录 OpenProject | 待补充 |
| 薄层 `/api/sync/status` 为 `mode=HTTP`、`configured=true` | 待补充 |
| 页面快照数量与底座一致 | 待补充 |
