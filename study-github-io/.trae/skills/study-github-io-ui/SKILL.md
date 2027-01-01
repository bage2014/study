---
name: study-github-io-ui
description: Guards the minimal light-theme UI and interaction quality of this static Vue knowledge site (study-github-io). Use when changing its pages, styles, i18n copy, or Markdown rendering, or when reviewing its UI/UX. Do not use for unrelated projects.
---

# study-github-io UI 规范与把关

改动任何页面前先读本文件。目标是「简约 + 浅色调 + 专业交互」，任何新增内容都不得超过现有视觉密度。

## 技术基线

- 无构建、无 npm：`index.html` 用 importmap 引 `vendor/` 下的本地依赖，禁止引 CDN、禁止改成打包工程、禁止引入 UI 框架。
- Vue 3 选项式组件 + template 字符串；hash 路由；所有资源用相对路径（部署在 GitHub Pages 项目页 `/study-github-io/`）。
- 分层：`js/views`（页面）、`js/components`（通用件）、`js/services`（数据）、`js/config/navigation.js`（菜单与模块唯一来源）、`js/i18n`、`js/store`。
- 新增页面：写 view → `js/router.js` 注册 → 若属于模块，在 `navigation.js` 加一项（首页卡片与移动端抽屉自动同步）。

## 设计语言

- 白色基调：`--surface` 为主，`--bg-subtle` 做分区，`--border` 做分隔；颜色只取 `assets/css/base.css` 里的 token，不写死色值。
- 单一强调色：蓝色只用于主按钮、激活态、可点击箭头。一屏高饱和蓝不超过 3 处。
- 圆角层级：卡片 16px、按钮 9px、标签 999px；阴影克制 —— 卡片默认无阴影，hover 用 `--shadow-sm`，浮层才用 `--shadow-lg`。
- 字号层级：h1 34、段落标题 24、卡片标题 15.5、正文 14–15、辅助 12.5；正文行高 1.7–1.85。
- 间距为 4 的倍数；页面上下留白 48/88，区块之间 24/32。
- 版式：header 64px 吸顶，`.container` 1180 宽 + 24 内边距，首页菜单 1080 居中。

## 版式与组件

- 页面结构：`page-head`（标题 + 描述 + 右侧 meta）→ 内容区，不要重复放眉标与标题同义词。
- 首页只保留模块卡片：图标 42px、标题、一句描述、右侧 34px 圆形箭头按钮（上线蓝色实心、规划中灰色）。不要加 hero、统计、CTA 横幅。
- 列表页：左侧分类侧栏 + 顶部搜索/筛选；详情页：正文 760 以内 + 右侧目录 + 阅读进度。
- 页脚只保留一行版权 `© {year} bage2014 · AI Coding`，不要再加链接列或说明。
- 空态用 `state-card`，加载用骨架屏，错误态必须可重试；不要出现裸露的 `undefined` 或空白页。

## 交互底线（每次改动自查）

- 可点击整块卡片，内部不要再嵌套按钮；点击热区高度 ≥ 40px。
- 状态齐全：default / hover / active / focus-visible / disabled / loading / empty / error。全局 `:focus-visible` 蓝色描边不得移除。
- 所有点击要有即时视觉反馈；跳转、提交、复制后给出 toast 或明确状态变化。
- 文案动词化、句子短；按钮写「动词 + 对象」，不要用「确定/提交」这类含糊词。
- 日期、数字用 `js/utils/format.js` 统一，不要各页自己拼。
- 响应式断点 1024 / 900 / 720 / 640；≤900 收进汉堡抽屉，≤640 单列；任何宽度下不允许水平滚动、不允许文字被裁切。

## i18n 规则

- 所有可见文案必须进 `js/i18n/locales/zh-CN.js` 与 `en-US.js`，两端键名对称，禁止硬编码中文或英文。
- 删除功能时同步删除两端失效词条，不留死键。
- 句子级文案按语言习惯重写，不逐字直译；技术名词（Java、Redis）保持原样。
- 品牌名 `bage2014` 不翻译；标语为「技术驱动 / Technology driven」。

## Markdown 内容

- 文章按模块放 `content/<moduleId>/*.md`（现有 `interview`、`exam`），文件名写进同目录 `manifest.json` 的 `articles`；顺序即列表顺序。`content/exam` 由 `scripts/import-exam-bank.mjs` 从 study-exam 仓库生成，不要手改。
- front matter 必填 `title`、`summary`、`category`、`tags`、`date`；可选 `title_en`、`level`（basic/advanced）、`access`（public/member）。
- 正文只用 `##`/`###`（一级标题由 front matter 承担）；新增分类要同时改 `navigation.js` 和两份词条。
- 图片放 `assets/images/`，用 `new URL(path, document.baseURI)` 组装地址，缺失时给占位回退。

## 验收流程（改完必须执行）

1. `python -m http.server 5173` 起本地服务，用 `index.html?v=N` 打开以避免旧模块缓存。
2. 逐页走一遍：首页 → 面试列表 → 软考列表 → 文章详情 → 关于 → 登录；桌面 1440 与窄屏 390 各看一次。
3. 中英文各看一遍，确认 console 无报错、无异常 404（占位资源除外）。
4. 截图核对对齐、间距、字号层级、对比度；长截图拼接可能出现重复 header，属截图伪影，不要据此改代码。
5. 新增静态资源后确认在 `#/...` 路由下相对路径仍正确。

## 已知坑

- 页面级类容易把 `.container` 的左右 padding 覆盖成 0，导致移动端贴边。
- 登录态存 localStorage；会员文章用 `meta.requiresAuth` 与 `access: member` 双保险，两处都要测。
- 浏览器会缓存旧 JS 模块，验证时加 `?v=` 或强刷，避免把缓存当成 bug。
- 二维码、头像等图片缺失时页面必须保持完整（占位或字母回退），不能出现破图或空洞。
