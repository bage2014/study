# 服务管理台（cidi-shell）

一个面向 AVPBC 现场部署的「应用启停管理台」：运维人员打开浏览器，就能对服务器上各个应用执行启动、停止、清理 PID 文件，并查看脚本输出，不必每次都 SSH 登录敲命令。

本文档按当前代码实现编写，包含业务介绍、核心原理与流程图、注意事项和参考资料。

---

## 一、业务介绍与基本功能

### 1.1 解决什么问题

现场应用统一部署在 `/data/avpbc/` 下，每个应用目录里都有 `start-service.sh`、`stop-service.sh` 和 `<应用名>.pid`。过去启停需要：

1. SSH 登录服务器；
2. 进入对应应用目录；
3. 手动执行脚本，并回看输出判断成败；
4. 出问题时还要人工翻日志、确认是谁在什么时间操作过。

本工具把这些动作收敛到一个网页里：目录扫描自动发现应用、按钮化启停、结果实时回显、每次操作留有审计记录。

### 1.2 基本功能

| 功能 | 说明 |
| --- | --- |
| 登录认证 | 账号密码登录，未登录无法访问页面与接口；登录成功/失败都写审计日志 |
| 应用发现 | 自动列出根路径（默认 `/data/avpbc`）下的每个一级目录，作为可管理的应用，无需逐个登记 |
| 启动应用 | 执行应用目录下的 `start-service.sh`，回显脚本输出与退出码 |
| 停止应用 | 执行应用目录下的 `stop-service.sh`，回显脚本输出与退出码 |
| 删除 PID | 只清理匹配规则（默认 `<应用名>.pid`）的进程号文件，启停脚本永远不会被误删 |
| 状态提示 | 列表中标记每个应用启停脚本是否存在；详情页显示当前实际存在的 PID 文件名；无 PID 时删除按钮自动禁用 |
| 配置管理 | 页面内可修改根路径、执行环境、脚本超时、PID 规则、各环境脚本名，保存后立即生效并写入 `config.yml`，重启后自动加载 |
| 多环境适配 | Linux / macOS 使用 `.sh`，Windows 使用 `.bat`（本地调试用），脚本名可配置 |
| 操作审计 | 每次启停、删 PID、改配置、登录都会落到 `operation.yyyy-MM-dd.log`，包含操作人、IP、动作、目标、退出码、耗时 |

> 说明：工具**不保存应用的运行状态**。页面上的“启动成功”代表“脚本执行完成且退出码为 0”，是否真的拉起进程由应用自身的启动脚本决定。

### 1.3 目录约定

```
/data/avpbc/                        ← 根路径（可配置）
├── avpbc-pdm-server/               ← 一个应用 = 根下一级目录
│   ├── start-service.sh            ← 启动脚本（有执行权限）
│   ├── stop-service.sh             ← 停止脚本
│   ├── avpbc-pdm-server.pid        ← PID 文件（启动脚本生成，删除PID 会清理它）
│   ├── avpbc-pdm-server-1.1.3-SNAPSHOT.jar
│   └── logs/ ...
└── avpbc-vpm-server/
    ├── start-service.sh
    ├── stop-service.sh
    └── avpbc-vpm-server.pid
```

- 根路径下**每一个一级目录就是一个应用**，没有“模块”这一层。
- 应用目录里必须有配置中指定名字的启停脚本，否则页面会提示“无脚本”并禁用按钮。

---

## 二、核心原理与核心过程

### 2.1 整体原理（一句话版）

浏览器点按钮 → 后端接口收到请求 → 后端用 Java 起一个子进程去执行该应用目录下的 shell 脚本 → 把脚本输出和退出码原样返回给页面 → 同时写一条审计日志。

```mermaid
flowchart LR
    A["浏览器页面<br/>Vue 单页（jar 内静态文件）"] -->|"JSON + X-XSRF-TOKEN"| B["Spring Boot 后端<br/>登录校验 / 路径校验"]
    B -->|"ProcessBuilder 执行脚本"| C["应用目录下的脚本<br/>start-service.sh / stop-service.sh"]
    C -->|"stdout + stderr + 退出码"| B
    B -->|"结果回显"| A
    B -->|"审计日志"| D["logs/operation.yyyy-MM-dd.log"]
```

技术栈：Java 21 + Spring Boot 3.3.5 + Spring Security（登录、CSRF）；页面为 jar 内置的 Vue 3 单页（CDN 引入，无需 npm 构建）。

关键代码位置：

| 能力 | 所在位置 |
| --- | --- |
| 登录、CSRF、登录 JSON 返回 | `src/main/java/com/example/cidi/config/SecurityConfig.java` |
| 登录页 / 主页面 | `src/main/resources/static/login.html`、`static/index.html` |
| 配置项定义与默认值 | `config/ShellConfig.java`、`src/main/resources/application.yml` |
| 配置持久化（config.yml 读写） | `config/ConfigStore.java` |
| 目录扫描、启停、删 PID、路径校验 | `service/ServiceManager.java` |
| 子进程执行与输出采集 | `service/ShellExecutor.java` |
| 审计日志 | `support/OperationLogger.java` |
| REST 接口与出入参 | `web/ShellController.java`、`web/ShellDtos.java` |
| 日志落盘规则 | `src/main/resources/logback-spring.xml` |

### 2.2 应用列表是怎么来的

后端不是读取“注册表”，而是**实时扫描目录**：列出根路径下的所有子目录，并对每个目录检查当前环境对应的启停脚本是否存在、当前是否存在 PID 文件。所以新增一个应用只需要在服务器上建目录、放脚本，刷新页面即可看到。

### 2.3 核心流程一：登录

页面不再整页提交表单，而是用 `fetch` 请求 `/login`：

```mermaid
flowchart TD
    A["打开 /login.html"] --> B["输入账号密码，点击登录"]
    B --> C["fetch POST /login<br/>带 X-Requested-With 头"]
    C --> D{"账号密码正确?"}
    D -- "正确" --> E["返回 200 JSON<br/>跳转首页 /"]
    D -- "错误" --> F["返回 401 JSON<br/>页面不刷新"]
    F --> G["红色提示 + 清空密码<br/>账号保留并聚焦密码框"]
    E --> H["写审计：LOGIN_SUCCESS"]
    F --> I["写审计：LOGIN_FAILED"]
```

要点：

- 登录失败**不刷新页面**，只清空密码、保留账号，避免用户重复输入；
- 登录成功后会话默认 8 小时（`server.servlet.session.timeout=8h`）；
- 之后所有 `/api/**` 请求都要带 `X-XSRF-TOKEN` 请求头（值取自 `XSRF-TOKEN` Cookie），防止跨站请求伪造。

### 2.4 核心流程二：启动 / 停止应用

```mermaid
flowchart TD
    A["在左侧点击应用<br/>加载详情"] --> B["点击 启动 或 停止"]
    B --> C["页面内确认弹框<br/>（取消则什么都不发）"]
    C -- "确定" --> D["POST /api/action<br/>path=应用相对路径, action=start/stop"]
    D --> E["校验路径<br/>不允许 .. 越界"]
    E --> F{"脚本存在?"}
    F -- "不存在" --> G["返回错误：未找到脚本<br/>按钮本身会被禁用"]
    F -- "存在" --> H["以脚本所在目录为工作目录<br/>启动子进程执行脚本"]
    H --> I{"超时?"}
    I -- "是" --> J["强制终止，返回超时提示"]
    I -- "否" --> K["收集输出 + 退出码"]
    K --> L["写审计日志"]
    L --> M["页面显示输出、退出码、耗时<br/>状态标记 成功/失败"]
```

执行细节（`ShellExecutor`）：

- 解释器按环境选择：Linux/macOS 用 `/bin/bash`；Windows 下 `.bat/.cmd` 用 `cmd.exe /c`，`.ps1` 用 PowerShell，`.sh` 用 bash；
- **工作目录 = 脚本所在目录**，所以脚本里可以放心写相对路径（如 `>> run.log`）；
- 标准输出与错误输出合并采集，超过 20000 字符只保留尾部；
- 默认超时 60 秒（可配置），超时强制杀进程并在输出里注明。

### 2.5 核心流程三：删除 PID

```mermaid
flowchart TD
    A["点击 删除PID"] --> B{"该应用当前有 PID 文件?"}
    B -- "没有" --> C["按钮禁用<br/>显示 无 pid 文件"]
    B -- "有" --> D["确认弹框显示具体文件名"]
    D -- "确定" --> E["按规则匹配文件<br/>{name} 替换为应用目录名"]
    E --> F{"是启停脚本吗?"}
    F -- "是" --> G["跳过，绝不删除"]
    F -- "否" --> H["删除文件并写审计"]
    H --> I["刷新详情，按钮回到禁用态"]
```

安全设计：删除只作用于“匹配 PID 规则的文件”，并且启停脚本被硬编码保护，即使规则写错也不会删脚本。

### 2.6 核心流程四：配置保存与加载

配置有两个来源，后者覆盖前者：

1. **内置默认值**：`src/main/resources/application.yml`（打进 jar）；
2. **现场配置**：启动目录下的 `config.yml`（页面保存时生成，可手工编辑）。

```mermaid
flowchart TD
    A["启动应用"] --> B{"启动目录有 config.yml?"}
    B -- "有" --> C["读取并覆盖内存配置<br/>根路径/环境/超时/脚本名/PID规则"]
    B -- "没有" --> D["使用 application.yml 默认值"]
    C --> E["打开页面，展示当前配置"]
    D --> E
    E --> F["点击 配置，修改后保存"]
    F --> G["PUT /api/config"]
    G --> H["校验：超时>0、环境合法、PID 规则非空"]
    H --> I["立即生效 + 写入 config.yml"]
    I --> J["写审计：CONFIG_SAVE"]
```

`config.yml` 示例：

```yaml
cidi-shell:
  root-path: /data/avpbc
  platform: linux
  timeout-seconds: 60
  scripts:
    linux: {start: start-service.sh, stop: stop-service.sh}
    mac: {start: start-service.sh, stop: stop-service.sh}
    windows: {start: start-service.bat, stop: stop-service.bat}
  pid-files:
    - '{name}.pid'
```

> 页面保存的是“运行配置”；登录账号来自 `application.yml` 的 `cidi-shell.auth`，不在页面里修改。

### 2.7 页面用到的接口

| 方法 | 路径 | 页面传入的参数 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/config` | 无 | 当前配置、根路径是否存在、配置文件路径、登录用户 |
| PUT | `/api/config` | `rootPath`、`platform`、`timeoutSeconds`、`pidFiles`、`scripts` | 保存配置并写 `config.yml` |
| GET | `/api/list` | `path`（空串表示根路径） | 列出根路径下的应用及脚本/PID 情况 |
| GET | `/api/detail` | `path` | 单个应用的脚本可用情况与当前 PID 文件 |
| POST | `/api/action` | `path`、`action`（`start` / `stop` / `delete-pid`） | 执行操作，返回脚本、环境、退出码、耗时、输出 |

---

## 三、注意事项

### 3.1 部署与运行

- **运行环境**：需要 Java 21；打包命令 `mvn -DskipTests clean package`，产物为 `target/cidi-shell-1.0.0.jar`。
- **启动示例**：
  ```bash
  nohup java -jar cidi-shell-1.0.0.jar --server.port=8080 > start-service.log 2>&1 &
  ```
- **启动目录必须可写**：页面保存配置会在启动目录生成 `config.yml`，日志默认写入启动目录下的 `logs/`。
- **日志目录可覆盖**：`java -DLOG_DIR=/data/avpbc/logs -jar ...`。
- **页面依赖外网 CDN** 加载 Vue：默认 `cdn.staticfile.net`，失败回退 `cdn.jsdelivr.net`。内网环境请把 `vue.global.prod.js` 下载到 `static/` 并改为本地引用，否则页面打不开（后端接口不受影响）。
- **端口冲突**：默认 8080；被占用时用 `--server.port=xxxx` 换端口。

### 3.2 脚本与权限

- Linux 下脚本必须有执行权限：`chmod +x start-service.sh stop-service.sh`。
- 脚本应尽量**非交互**：本工具以子进程方式执行并等待结束，脚本里不要等待人工输入。
- 启停脚本须在超时（默认 60 秒）内结束；如果启动脚本是前台阻塞运行（如直接 `java -jar` 不转后台），会被判定超时并强制终止，请在脚本内部用 `nohup ... &` 自行转后台。
- 工具不判断进程是否真的存活，请让脚本用退出码表达成败（成功 `exit 0`，失败非 0）。

### 3.3 配置相关

- `config.yml` **优先于** jar 内 `application.yml`；想恢复内置默认值，删除启动目录的 `config.yml` 后重启即可。
- 手工编辑 `config.yml` 后需重启才生效；页面保存则是立即生效。
- PID 规则支持 `*` 通配与 `{name}` 占位符（替换为应用目录名）；启停脚本永不可删。
- 登录账号密码在 `application.yml` 的 `cidi-shell.auth` 中，默认 `admin / Acbd123456`，生产环境务必修改。

### 3.4 安全建议

- 本工具能执行服务器脚本，**只应部署在内网并限制访问来源**；建议前置 Nginx/网关做 HTTPS 与 IP 白名单。
- 使用权限最小化的系统账号运行（仅对应用目录有脚本执行与 PID 文件删除权限）。
- 定期检查 `logs/operation.yyyy-MM-dd.log`（保留 90 天），应用日志 `cidi-shell.yyyy-MM-dd.log` 保留 30 天。
- 路径中不允许出现 `..`，且脚本路径必须落在应用目录内，防止越权执行。

### 3.5 本地调试

仓库自带 `services/` 示例应用（`avpbc-pdm-server`、`avpbc-vpm-server`，含 `.sh` 与 `.bat`），Windows 本机可这样跑：

```powershell
java -jar target/cidi-shell-1.0.0.jar --server.port=18080 `
  --cidi-shell.platform=windows --cidi-shell.root-path=./services
```

---

## 四、参考链接

- Spring Boot 外部化配置：https://docs.spring.io/spring-boot/reference/features/external-config.html
- Spring Security 表单登录 / CSRF：https://docs.spring.io/spring-security/reference/servlet/authentication/passing-credentials.html 、https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html
- Java `ProcessBuilder`：https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ProcessBuilder.html
- Java `PathMatcher`（glob 通配）：https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/FileSystem.html#getPathMatcher(java.lang.String)
- SnakeYAML（config.yml 读写）：https://bitbucket.org/snakeyaml/snakeyaml
- Vue 3 快速上手：https://cn.vuejs.org/guide/quick-start.html
- Logback 日志滚动：https://logback.qos.ch/manual/appenders.html
