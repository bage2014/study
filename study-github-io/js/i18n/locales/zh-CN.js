export default {
  app: {
    name: 'bage2014',
    tagline: '技术驱动',
    description: '按菜单模块整理面试与软考要点，把零散的知识串成可以复述的答案。'
  },
  nav: {
    home: '首页',
    about: '关于',
    login: '登录',
    logout: '退出登录',
    openMenu: '打开菜单',
    closeMenu: '关闭菜单',
    language: '语言',
    switchLanguage: 'Switch to English',
    switchLanguageZh: '切换为中文'
  },
  common: {
    loading: '加载中…',
    retry: '重试',
    backHome: '返回首页',
    backToTop: '回到顶部',
    viewAll: '查看全部',
    all: '全部',
    search: '搜索',
    reset: '重置筛选',
    read: '阅读文章',
    copied: '代码已复制',
    copyFailed: '复制失败，请手动选择',
    copyCode: '复制代码',
    minutes: '{n} 分钟阅读',
    articles: '{n} 篇文章',
    soon: '规划中',
    updated: '更新于 {date}',
    memberOnly: '登录可见',
    close: '关闭'
  },
  role: {
    member: '正式用户',
    guest: '游客'
  },
  levels: {
    basic: '基础',
    advanced: '进阶'
  },
  sort: {
    label: '排序',
    latest: '最新优先',
    oldest: '最早优先',
    title: '按标题排序'
  },
  categories: {
    java: 'Java 基础',
    spring: 'Spring 生态',
    database: '数据库',
    middleware: '中间件',
    network: '计算机网络',
    distributed: '分布式与微服务',
    algorithm: '算法与数据结构',
    ai: 'AI 与效率工具',
    other: '其他'
  },
  examCategories: {
    overview: '考试总览',
    planning: '备考计划',
    architecture: '架构与建模',
    engineering: '软工与基础',
    emerging: '新技术与安全',
    papers: '真题演练',
    essay: '论文写作'
  },
  modules: {
    interview: {
      name: '面试知识库',
      short: '面试知识库',
      eyebrow: '知识菜单 · 01',
      desc: '按主题整理的高频面试要点：原理、对比、常见追问与代码示例。',
      pageDesc: '按主题整理的高频面试要点：原理、对比、常见追问与代码示例，全部免费阅读。'
    },
    exam: {
      name: '软考知识库',
      short: '软考知识库',
      eyebrow: '知识菜单 · 02',
      desc: '系统架构设计师三科备考：架构风格、真题解析与论文模板。',
      pageDesc: '软考高级 · 系统架构设计师备考笔记：架构与建模、真题解析、论文模板与速记表，全部免费阅读。'
    },
    systemDesign: {
      name: '系统设计案例',
      desc: '从需求拆分、容量估算到存储选型的完整设计过程拆解。'
    },
    coding: {
      name: '手写代码与算法',
      desc: '常见手写题与数据结构模板，配套复杂度分析。'
    },
    toolkit: {
      name: '效率工具箱',
      desc: '调试脚本、效率工具与常用速查表。'
    }
  },
  home: {
    modules: {
      title: '知识菜单'
    }
  },
  articles: {
    searchPlaceholder: '搜索标题、标签或摘要…',
    levelFilter: '难度',
    resultCount: '共 {n} 篇文章',
    filteredCount: '筛选出 {n} 篇，共 {total} 篇',
    sidebarTitle: '知识分类',
    sidebarAll: '全部文章',
    sidebarTip: '内容会持续补充，新增的分类会自动出现在这里。',
    emptyTitle: '没有找到匹配的文章',
    emptyDesc: '换个关键词，或者重置筛选条件再试试。',
    toc: '本页目录',
    tocEmpty: '本页暂无小节',
    prev: '上一篇',
    next: '下一篇',
    readTime: '{n} 分钟',
    backToList: '返回列表',
    gateTitle: '该文章需要登录后阅读',
    gateDesc: '进阶内容仅对已登录用户开放，登录后即可继续阅读完整内容。',
    gateLogin: '立即登录',
    gateBack: '返回列表',
    errorTitle: '内容加载失败',
    errorDesc: '请检查 content 目录下的 Markdown 文件与 manifest 是否可访问，然后重试。',
    notFoundTitle: '文章不存在',
    notFoundDesc: '这篇文章可能被重命名或已经移除。'
  },
  auth: {
    loginTitle: '欢迎回来',
    loginSubtitle: '登录后可以保存阅读偏好与学习记录。',
    registerTitle: '创建账号',
    registerSubtitle: '账号信息仅保存在当前浏览器的本地存储中，用于演示登录流程。',
    tabLogin: '登录',
    tabRegister: '注册',
    name: '昵称',
    namePlaceholder: '例如：Alex',
    email: '邮箱',
    emailPlaceholder: 'you{\'@\'}example.com',
    password: '密码',
    passwordPlaceholder: '至少 6 位字符',
    submitLogin: '登录',
    submitRegister: '注册并登录',
    guest: '以游客身份浏览',
    guestHint: '游客可以阅读公开文章，进阶文章需要登录后查看。',
    demoTitle: '演示账号',
    demoDesc: '使用内置账号快速体验登录后的状态。',
    demoFill: '填入演示账号',
    showPassword: '显示密码',
    hidePassword: '隐藏密码',
    benefits: {
      title: '登录后你可以',
      one: '保存阅读记录与语言偏好',
      two: '后续练习与测验功能优先体验',
      three: '学习进度在多设备同步'
    },
    note: '本站为纯前端演示项目，登录态保存在浏览器本地，不会上传任何数据。',
    errors: {
      emailRequired: '请输入邮箱',
      emailInvalid: '邮箱格式不正确',
      passwordRequired: '请输入密码',
      passwordShort: '密码至少 6 位字符',
      nameRequired: '请输入昵称',
      invalidCredentials: '邮箱或密码不正确',
      emailTaken: '该邮箱已注册，请直接登录',
      notFound: '账号不存在，请先注册'
    },
    success: {
      login: '登录成功，欢迎回来',
      register: '注册成功，已为你登录',
      logout: '已退出登录',
      guest: '已进入游客模式'
    }
  },
  about: {
    title: '关于我',
    desc: 'Java 研发工程师，10 年互联网后端经验。',
    role: 'Java 研发工程师 · 10 年经验',
    bio: '从事互联网后端研发 10 年，长期参与高并发、分布式系统的设计与落地，关注服务稳定性、性能优化与中间件实践。业余时间把面试与工作中的知识整理成这个站点。',
    tagsTitle: '技术方向',
    tags: {
      java: 'Java',
      spring: 'Spring',
      mysql: 'MySQL',
      redis: 'Redis',
      concurrency: '高并发',
      distributed: '分布式',
      microservice: '微服务',
      performance: '性能优化'
    },
    contactTitle: '联系我',
    githubLabel: 'GitHub 主页',
    emailLabel: '893542907@qq.com',
    donateTitle: '赞赏支持',
    donateDesc: '如果这些内容对你有帮助，可以扫码请我喝杯咖啡。',
    donatePending: '二维码准备中',
    donateHint: '支付宝'
  },
  notFound: {
    code: '404',
    title: '页面不存在',
    desc: '链接可能已经失效，或者地址输入有误。',
    back: '回到首页'
  },
  footer: {
    copyright: '© {year} bage2014 · AI Coding'
  }
}
