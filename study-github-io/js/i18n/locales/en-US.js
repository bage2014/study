export default {
  app: {
    name: 'bage2014',
    tagline: 'Technology driven',
    description: 'Interview and certification topics organized by menu, so scattered notes become answers you can explain.'
  },
  nav: {
    home: 'Home',
    about: 'About',
    login: 'Sign in',
    logout: 'Sign out',
    openMenu: 'Open menu',
    closeMenu: 'Close menu',
    language: 'Language',
    switchLanguage: 'Switch to English',
    switchLanguageZh: '切换为中文'
  },
  common: {
    loading: 'Loading…',
    retry: 'Retry',
    backHome: 'Back to home',
    backToTop: 'Back to top',
    viewAll: 'View all',
    all: 'All',
    search: 'Search',
    reset: 'Reset filters',
    read: 'Read article',
    copied: 'Code copied',
    copyFailed: 'Copy failed, please select manually',
    copyCode: 'Copy code',
    minutes: '{n} min read',
    articles: '{n} articles',
    soon: 'Planned',
    updated: 'Updated {date}',
    memberOnly: 'Sign in required',
    close: 'Close'
  },
  role: {
    member: 'Member',
    guest: 'Guest'
  },
  levels: {
    basic: 'Basic',
    advanced: 'Advanced'
  },
  sort: {
    label: 'Sort',
    latest: 'Newest first',
    oldest: 'Oldest first',
    title: 'By title'
  },
  categories: {
    java: 'Java',
    spring: 'Spring',
    database: 'Database',
    middleware: 'Middleware',
    network: 'Networking',
    distributed: 'Distributed systems',
    algorithm: 'Algorithms',
    ai: 'AI and tools',
    other: 'Others'
  },
  examCategories: {
    overview: 'Exam overview',
    planning: 'Study plan',
    architecture: 'Architecture and modeling',
    engineering: 'Engineering basics',
    emerging: 'Emerging tech and security',
    papers: 'Past papers',
    essay: 'Essay writing'
  },
  modules: {
    interview: {
      name: 'Interview knowledge base',
      short: 'Interview knowledge base',
      eyebrow: 'Menu · 01',
      desc: 'High-frequency topics organized by theme: principles, comparisons, follow-up questions and code samples.',
      pageDesc: 'High-frequency topics organized by theme: principles, comparisons, follow-up questions and code samples, all free to read.'
    },
    exam: {
      name: 'Certification knowledge base',
      short: 'Certification knowledge base',
      eyebrow: 'Menu · 02',
      desc: 'System architect exam prep: architecture styles, past papers and essay templates.',
      pageDesc: 'Notes for the senior system architect exam: architecture and modeling, past paper analysis, essay templates and cheat sheets, all free to read.'
    },
    systemDesign: {
      name: 'System design cases',
      desc: 'End-to-end design walkthroughs: requirement breakdown, capacity estimation and storage choices.'
    },
    coding: {
      name: 'Coding and algorithms',
      desc: 'Common whiteboard problems with reusable templates and complexity analysis.'
    },
    toolkit: {
      name: 'Productivity toolkit',
      desc: 'Debug scripts, handy tools and quick reference sheets.'
    }
  },
  home: {
    modules: {
      title: 'Knowledge menu'
    }
  },
  articles: {
    searchPlaceholder: 'Search titles, tags or summaries…',
    levelFilter: 'Level',
    resultCount: '{n} articles',
    filteredCount: '{n} of {total} articles match',
    sidebarTitle: 'Categories',
    sidebarAll: 'All articles',
    sidebarTip: 'Content keeps growing, new categories will appear here automatically.',
    emptyTitle: 'No matching articles',
    emptyDesc: 'Try another keyword, or reset the filters.',
    toc: 'On this page',
    tocEmpty: 'No sections on this page',
    prev: 'Previous',
    next: 'Next',
    readTime: '{n} min',
    backToList: 'Back to list',
    gateTitle: 'Sign in to read this article',
    gateDesc: 'Advanced notes are available to signed-in readers only.',
    gateLogin: 'Sign in',
    gateBack: 'Back to list',
    errorTitle: 'Failed to load content',
    errorDesc: 'Check that the Markdown files and manifest under content are reachable, then retry.',
    notFoundTitle: 'Article not found',
    notFoundDesc: 'This article may have been renamed or removed.'
  },
  auth: {
    loginTitle: 'Welcome back',
    loginSubtitle: 'Sign in to keep your reading preferences and history.',
    registerTitle: 'Create an account',
    registerSubtitle: 'Account details are stored in this browser only, for demonstration purposes.',
    tabLogin: 'Sign in',
    tabRegister: 'Register',
    name: 'Name',
    namePlaceholder: 'e.g. Alex',
    email: 'Email',
    emailPlaceholder: 'you{\'@\'}example.com',
    password: 'Password',
    passwordPlaceholder: 'At least 6 characters',
    submitLogin: 'Sign in',
    submitRegister: 'Register and sign in',
    guest: 'Continue as guest',
    guestHint: 'Guests can read public articles, advanced notes require sign-in.',
    demoTitle: 'Demo account',
    demoDesc: 'Use the built-in account to preview the signed-in state.',
    demoFill: 'Fill demo account',
    showPassword: 'Show password',
    hidePassword: 'Hide password',
    benefits: {
      title: 'Signed in you can',
      one: 'Keep your reading history and language preference',
      two: 'Early access to practice and quiz features',
      three: 'Sync study progress across devices'
    },
    note: 'This is a front-end only demo. Your session lives in browser storage and nothing is uploaded.',
    errors: {
      emailRequired: 'Email is required',
      emailInvalid: 'Please enter a valid email',
      passwordRequired: 'Password is required',
      passwordShort: 'Password must be at least 6 characters',
      nameRequired: 'Name is required',
      invalidCredentials: 'Incorrect email or password',
      emailTaken: 'This email is already registered, please sign in',
      notFound: 'Account not found, please register first'
    },
    success: {
      login: 'Signed in successfully',
      register: 'Account created and signed in',
      logout: 'Signed out',
      guest: 'Browsing as guest'
    }
  },
  about: {
    title: 'About me',
    desc: 'Java engineer with 10 years of experience in internet backend systems.',
    role: 'Java Engineer · 10 years of experience',
    bio: 'Ten years building internet backend services, with hands-on work in high concurrency and distributed systems. I care about stability, performance and middleware practice, and keep my interview notes on this site.',
    tagsTitle: 'Focus areas',
    tags: {
      java: 'Java',
      spring: 'Spring',
      mysql: 'MySQL',
      redis: 'Redis',
      concurrency: 'High concurrency',
      distributed: 'Distributed systems',
      microservice: 'Microservices',
      performance: 'Performance tuning'
    },
    contactTitle: 'Get in touch',
    githubLabel: 'GitHub profile',
    emailLabel: '893542907@qq.com',
    donateTitle: 'Buy me a coffee',
    donateDesc: 'If these notes helped you, feel free to scan the code and support the site.',
    donatePending: 'QR code coming soon',
    donateHint: 'Alipay'
  },
  notFound: {
    code: '404',
    title: 'Page not found',
    desc: 'The link may be broken, or the address was typed incorrectly.',
    back: 'Back to home'
  },
  footer: {
    copyright: '© {year} bage2014 · AI Coding'
  }
}
