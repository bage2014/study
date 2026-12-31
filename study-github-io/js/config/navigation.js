/**
 * 站点导航与模块配置。
 * 新增模块时在这里追加一项，并在 router.js 中注册对应路由即可。
 */
export const primaryNav = [
  { name: 'home', to: '/', labelKey: 'nav.home' },
  { name: 'about', to: '/about', labelKey: 'nav.about' }
]

export const modules = [
  {
    id: 'interview',
    icon: 'book',
    path: '/interview',
    labelKey: 'modules.interview.name',
    descKey: 'modules.interview.desc',
    status: 'active'
  },
  {
    id: 'system-design',
    icon: 'layers',
    labelKey: 'modules.systemDesign.name',
    descKey: 'modules.systemDesign.desc',
    status: 'soon'
  },
  {
    id: 'coding',
    icon: 'code',
    labelKey: 'modules.coding.name',
    descKey: 'modules.coding.desc',
    status: 'soon'
  },
  {
    id: 'toolkit',
    icon: 'grid',
    labelKey: 'modules.toolkit.name',
    descKey: 'modules.toolkit.desc',
    status: 'soon'
  }
]

/** 面试文章分类，顺序即侧边栏展示顺序 */
export const categories = [
  { id: 'java', labelKey: 'categories.java' },
  { id: 'spring', labelKey: 'categories.spring' },
  { id: 'database', labelKey: 'categories.database' },
  { id: 'middleware', labelKey: 'categories.middleware' },
  { id: 'network', labelKey: 'categories.network' },
  { id: 'distributed', labelKey: 'categories.distributed' },
  { id: 'algorithm', labelKey: 'categories.algorithm' },
  { id: 'ai', labelKey: 'categories.ai' },
  { id: 'other', labelKey: 'categories.other' }
]
