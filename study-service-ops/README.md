# 服务管理台（study-service-ops）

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

本工具把这些动作收敛到一个网页里：目录扫描自动发现应用、按钮化启停、结果弹框查看、每次操作留有审计记录。

### 1.2 基本功能

| 功能 | 说明 |
| --- | --- |
| 登录认证 | 账号密码登录，未登录无法访问页面与接口；登录成功/失败都写审计日志 |
| 应用发现 | 自动列出根路径（默认 `/data/avpbc`）下的每个一级目录，作为可管理的应用，无需逐个登记 |
| 应用搜索 | 列表上方输入关键词即时过滤（匹配应用目录名/相对路径，不区分大小写），Esc 或“清空”恢复全部，标题计数显示“匹配数 / 总数” |
| 启动应用 | 执行应用目录下的 `start-service.sh`，弹框显示脚本输出与退出码 |
| 停止应用 | 执行应用目录下的 `stop-service.sh`，弹框显示脚本输出与退出码 |
| 删除 PID | 只清理匹配规则（默认 `<应用名>.pid`）的进程号文件，启停脚本永远不会被误删 |
| 状态提示 | 列表中标记每个应用启停脚本是否存在；详情页显示当前实际存在的 PID 文件名；无 PID 时删除按钮自动禁用 |
| 配置管理 | 页面内可修改根路径、执行环境、脚本超时、PID 规则、各环境脚本名，保存后立即生效并写入 `config.yml`，重启后自动加载；所有字段自带默认值，`config.yml` 缺失项自动补齐 |
| 操作记录 | 应用详情页读取 `logs/operation.yyyy-MM-dd.log`，按当前应用过滤展示当天操作（启动/停止/删除PID 等），每条记录含完整日期时间，可切换查看近 7 天 |
| 日志清理 | 顶栏“清理日志”先统计 7 天前的 `operation.*.log` / `study-service-ops.*.log` 数量与大小，弹框确认后删除，近 7 天日志保留 |
| 交互反馈 | 列表与操作记录加载时显示“加载中”；执行结果以弹框展示（可 Esc / 点遮罩 / 关闭按钮关闭），失败同样弹框并显示错误信息 |
| 多环境适配 | Linux / macOS 使用 `.sh`，Windows 使用 `.bat`（本地调试用），脚本名可配置 |
| 操作审计 | 每次启停、删 PID、改配置、清理日志、登录都会落到 `operation.yyyy-MM-dd.log`，包含操作人、IP、动作、应用、退出码、耗时 |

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

### 1.4 项目结构（代码地图）

```
study-service-ops/                      ← Maven 坐标 com.bage.study:study-service-ops:1.0.0
├── pom.xml
├── deploy/                             ← start-service.sh / stop-service.sh（与 jar 同目录部署）
├── services/                           ← 本地调试用示例应用（avpbc-pdm-server / avpbc-vpm-server）
└── src/main/
    ├── java/com/bage/study/service/ops/
    │   ├── ServiceOpsApplication.java  ← 启动类（@ConfigurationPropertiesScan）
    │   ├── config/                     ← ShellConfig / ConfigStore / SecurityConfig / AuthProperties
    │   ├── service/                    ← ServiceManager / ShellExecutor / OperationLogService
    │   ├── support/                    ← OperationLogger（审计日志）
    │   └── web/                        ← ShellController / ShellDtos / ApiResult / ApiExceptionHandler
    └── resources/
        ├── application.yml             ← 内置默认配置（前缀 study-service-ops）
        ├── logback-spring.xml          ← operation / study-service-ops 按天日志
        └── static/                     ← index.html / login.html（Vue 3 单页）
```

---

## 二、核心原理与核心过程

### 2.1 整体原理（一句话版）

浏览器点按钮 → 后端接口收到请求 → 后端用 Java 起一个子进程去执行该应用目录下的 shell 脚本 → 把脚本输出和退出码原样返回给页面 → 同时写一条审计日志。

```mermaid
flowchart LR
    A["浏览器页面<br/>Vue 单页（jar 内静态文件）"] -->|"JSON + X-XSRF-TOKEN"| B["Spring Boot 后端<br/>登录校验 / 路径校验"]
    B -->|"ProcessBuilder 执行脚本"| C["应用目录下的脚本<br/>start-service.sh / stop-service.sh"]
    C -->|"stdout + stderr + 退出码"| B
    B -->|"结果以弹框返回"| A
    B -->|"审计日志"| D["logs/operation.yyyy-MM-dd.log"]
```

技术栈：Java 8 + Spring Boot 2.7.18 + Spring Security 5.7（登录、CSRF）；页面为 jar 内置的 Vue 3 单页（CDN 引入，无需 npm 构建）。Maven 坐标 `com.bage.study:study-service-ops:1.0.0`，Java 包 `com.bage.study.service.ops`，配置前缀 `study-service-ops`。

关键代码位置：

| 能力 | 所在位置 |
| --- | --- |
| 登录、CSRF、登录 JSON 返回 | `src/main/java/com/bage/study/service/ops/config/SecurityConfig.java` |
| 登录页 / 主页面 | `src/main/resources/static/login.html`、`static/index.html` |
| 配置项定义与默认值 | `config/ShellConfig.java`、`src/main/resources/application.yml` |
| 配置持久化（config.yml 读写） | `config/ConfigStore.java` |
| 目录扫描、启停、删 PID、路径校验 | `service/ServiceManager.java` |
| 子进程执行与输出采集 | `service/ShellExecutor.java` |
| 操作日志查询与日志清理 | `service/OperationLogService.java` |
| 审计日志 | `support/OperationLogger.java` |
| REST 接口与出入参 | `web/ShellController.java`、`web/ShellDtos.java` |
| 日志落盘规则 | `src/main/resources/logback-spring.xml` |

### 2.2 应用列表是怎么来的

后端不是读取“注册表”，而是**实时扫描目录**：列出根路径下的所有子目录，并对每个目录检查当前环境对应的启停脚本是否存在、统计文件数量。PID 文件的存在性在打开应用详情时实时检查。所以新增一个应用只需要在服务器上建目录、放脚本，刷新页面即可看到。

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
    L --> M["弹出结果框：输出、退出码、耗时<br/>状态标记 成功/失败"]
```

执行细节（`ShellExecutor`）：

- 解释器按环境选择：Linux/macOS 用 `/bin/bash`；Windows 下 `.bat/.cmd` 用 `cmd.exe /c`，`.ps1` 用 PowerShell，`.sh` 用 bash；
- **工作目录 = 脚本所在目录**，所以脚本里可以放心写相对路径（如 `>> run.log`）；
- 标准输出与错误输出合并采集，超过 20000 字符只保留尾部；
- 默认超时 60 秒（可配置），超时强制杀进程并在输出里注明；
- 执行结束后页面弹出结果框（动作 + 成功/失败徽标 + 环境/脚本/退出码/耗时 + 完整输出），点击“关闭”、点遮罩或按 Esc 关闭；接口异常（如登录失效、参数错误）也会以弹框展示错误信息；
- 页面不常驻输出区，关闭弹框后操作记录区域占满详情页剩余空间。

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
    C --> C2["缺失项自动补齐默认值<br/>（三套环境脚本、PID 规则、超时等）"]
    C2 --> E["打开页面，展示当前配置"]
    D --> E
    E --> F["点击 配置，修改后保存"]
    F --> G["PUT /api/config"]
    G --> H["校验：超时>0、环境合法、PID 规则非空"]
    H --> I["立即生效 + 写入 config.yml"]
    I --> J["写审计：CONFIG_SAVE"]
```

`config.yml` 示例：

```yaml
study-service-ops:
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

> 页面保存的是“运行配置”；登录账号来自 `application.yml` 的 `study-service-ops.auth`，不在页面里修改。

> 配置弹层里所有字段都带默认值：`config.yml` 即使只写了一部分（例如只有 windows 脚本），未写的环境、操作、超时、PID 规则也会自动补成默认值，不会出现空输入框；保存时同样补齐后再落盘。

### 2.7 核心流程五：操作记录查看与日志清理

```mermaid
flowchart TD
    A["打开应用详情"] --> B["GET /api/logs<br/>app=应用路径，date=今天"]
    B --> C["读取 logs/operation.日期.log"]
    C --> D["逐行解析 app=（兼容历史 target=）"]
    D --> E{"app 匹配当前应用?"}
    E -- "否" --> F["跳过该行"]
    E -- "是" --> G["返回记录（最新在前，含完整日期时间）"]
    G --> H["页面展示；可切换近 7 天日期"]
    H --> I["点击 清理日志"]
    I --> J["GET /api/logs/cleanup<br/>统计旧文件数量 / 总大小 / 文件名清单"]
    J --> K["确认弹框：数量、总大小、文件名、截止日期"]
    K -- "取消" --> L["不做任何删除"]
    K -- "确认删除" --> M["POST /api/logs/cleanup<br/>删除早于 今天-6 天的 operation / study-service-ops 日志"]
    M --> N["写审计：CLEANUP_LOGS<br/>刷新当前应用操作记录"]
```

要点：

- 查询只允许近 7 天（含今天），超出范围返回 400；`date` 为空默认今天，`app` 为空返回全部；
- 日志目录与 logback 一致：`-DLOG_DIR` → 环境变量 `LOG_DIR` → 默认启动目录下的 `logs/`；
- 清理只匹配 `operation.yyyy-MM-dd.log`、`study-service-ops.yyyy-MM-dd.log` 两种文件，其他文件不动；判定依据是**文件名里的日期**，删除早于“今天 − 6 天”的文件，即保留近 7 天；
- 清理前必先展示预估：文件数量、总大小、完整文件名与截止日期，用户取消则不删除；
- 每行审计格式为 `result= user= ip= action= app= detail=`，页面按 `app` 字段过滤；旧版本日志里的 `target=` 仍可解析。

### 2.8 页面用到的接口

| 方法 | 路径 | 页面传入的参数 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/config` | 无 | 当前配置、根路径是否存在、配置文件路径、登录用户 |
| PUT | `/api/config` | `rootPath`、`platform`、`timeoutSeconds`、`pidFiles`、`scripts` | 保存配置并写 `config.yml` |
| GET | `/api/list` | `path`（空串表示根路径） | 列出根路径下的应用及脚本/PID 情况 |
| GET | `/api/detail` | `path` | 单个应用的脚本可用情况与当前 PID 文件 |
| POST | `/api/action` | `path`、`action`（`start` / `stop` / `delete-pid`） | 执行操作，返回脚本、环境、退出码、耗时、输出 |
| GET | `/api/logs` | `app`（应用相对路径，空表示全部）、`date`（`yyyy-MM-dd`，空表示今天，仅近 7 天） | 返回近 7 天可选日期与该应用当天的操作记录 |
| GET | `/api/logs/cleanup` | 无 | 统计 7 天前可删除的日志文件数量、总大小、文件名与截止日期 |
| POST | `/api/logs/cleanup` | 无 | 删除 7 天前的日志文件，返回实际删除数量与文件名，并记录 `CLEANUP_LOGS` 审计 |

`/api/logs` 每条记录字段：`time`（完整日期时间）、`user`、`ip`、`result`、`action`、`app`、`detail`（超长截断到 500 字符）；清理接口返回 `keepDays`、`cutoffDate`、`count`、`totalBytes`、`files`。

---

## 三、注意事项

### 3.1 部署与运行

- **运行环境**：JDK 8 及以上（产物字节码版本为 52）；打包命令 `mvn -DskipTests clean package`，产物为 `target/study-service-ops-1.0.0.jar`。
- **依赖说明**：为兼容 JDK 8，框架使用 Spring Boot 2.7.18 / Spring Security 5.7（该版本已停止官方维护，新环境建议升级到 Java 17 + Spring Boot 3）。
- **启动示例**：默认端口 8888，直接 `java -jar study-service-ops-1.0.0.jar` 即可；也可显式指定：
  ```bash
  nohup java -jar study-service-ops-1.0.0.jar > start-service.log 2>&1 &
  ```
- **推荐使用仓库自带脚本**：`deploy/start-service.sh` / `deploy/stop-service.sh`，与 jar 放同一目录并 `chmod +x`：
  - `./start-service.sh` 启动（默认 8888，可用 `SERVER_PORT=9090 ./start-service.sh` 覆盖），pid 写入 `study-service-ops.pid`；
  - 已在运行会拦截并提示，端口被占用会提前报错，启动失败自动打印最近日志与所用 Java 版本；
  - `./stop-service.sh` 先 SIGTERM 等 30 秒，超时才 `kill -9`；pid 文件丢失时按 jar 名兜底查找进程。
- **启动目录必须可写**：页面保存配置会在启动目录生成 `config.yml`，日志默认写入启动目录下的 `logs/`。
- **日志目录可覆盖**：`java -DLOG_DIR=/data/avpbc/logs -jar ...`。
- **页面依赖外网 CDN** 加载 Vue：默认 `cdn.staticfile.net`，失败回退 `cdn.jsdelivr.net`。内网环境请把 `vue.global.prod.js` 下载到 `static/` 并改为本地引用，否则页面打不开（后端接口不受影响）。
- **端口冲突**：默认 8888；被占用时用 `--server.port=xxxx` 换端口。

### 3.2 脚本与权限

- Linux 下脚本必须有执行权限：`chmod +x start-service.sh stop-service.sh`。
- 脚本应尽量**非交互**：本工具以子进程方式执行并等待结束，脚本里不要等待人工输入。
- 启停脚本须在超时（默认 60 秒）内结束；如果启动脚本是前台阻塞运行（如直接 `java -jar` 不转后台），会被判定超时并强制终止，请在脚本内部用 `nohup ... &` 自行转后台。
- 工具不判断进程是否真的存活，请让脚本用退出码表达成败（成功 `exit 0`，失败非 0）。

### 3.3 配置相关

- `config.yml` **优先于** jar 内 `application.yml`；想恢复内置默认值，删除启动目录的 `config.yml` 后重启即可。
- 配置顶层键为 `study-service-ops`（页面保存与手工编辑都用该键）；旧版 `cidi-shell:` 键的配置需要手工改名后才会生效。
- 手工编辑 `config.yml` 后需重启才生效；页面保存则是立即生效。
- PID 规则支持 `*` 通配与 `{name}` 占位符（替换为应用目录名）；启停脚本永不可删。
- 登录账号密码在 `application.yml` 的 `study-service-ops.auth` 中，默认 `admin / Acbd123456`，生产环境务必修改。

### 3.4 安全建议

- 本工具能执行服务器脚本，**只应部署在内网并限制访问来源**；建议前置 Nginx/网关做 HTTPS 与 IP 白名单。
- 使用权限最小化的系统账号运行（仅对应用目录有脚本执行与 PID 文件删除权限）。
- 定期检查 `logs/operation.yyyy-MM-dd.log`（默认保留 90 天），应用日志 `study-service-ops.yyyy-MM-dd.log` 保留 30 天。
- **注意留存冲突**：页面“清理日志”会删除 **7 天前**的审计日志；若现场合规要求审计留存 90 天，请勿直接使用该按钮，应先归档再清理，或调整保留策略。
- 审计日志每行格式：`时间 级别 [线程] OPERATION - result=SUCCESS/FAILED user=账号 ip=来源 action=动作 app=应用 detail=明细`，其中 `app` 为应用目录名（非应用类操作记为 `-`），页面“操作记录”即按该字段过滤；历史日志中的 `target=` 仍可被解析。
- 路径中不允许出现 `..`，且脚本路径必须落在应用目录内，防止越权执行。

### 3.5 本地调试

仓库自带 `services/` 示例应用（`avpbc-pdm-server`、`avpbc-vpm-server`，含 `.sh` 与 `.bat`），Windows 本机可这样跑：

```powershell
java -jar target/study-service-ops-1.0.0.jar --server.port=18080 `
  --study-service-ops.platform=windows --study-service-ops.root-path=./services
```

---

## 四、参考链接

- Spring Boot 外部化配置：https://docs.spring.io/spring-boot/reference/features/external-config.html
- Spring Security 表单登录 / CSRF：https://docs.spring.io/spring-security/reference/servlet/authentication/passing-credentials.html 、https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html
- Java `ProcessBuilder`：https://docs.oracle.com/javase/8/docs/api/java/lang/ProcessBuilder.html
- Java `PathMatcher`（glob 通配）：https://docs.oracle.com/javase/8/docs/api/java/nio/file/FileSystem.html#getPathMatcher-java.lang.String-
- SnakeYAML（config.yml 读写）：https://bitbucket.org/snakeyaml/snakeyaml
- Vue 3 快速上手：https://cn.vuejs.org/guide/quick-start.html
- Logback 日志滚动：https://logback.qos.ch/manual/appenders.html
