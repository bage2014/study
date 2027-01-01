/**
 * 站点导航与模块配置。
 * 新增模块时在这里追加一项，并在 router.js 中注册对应路由即可。
 */

/** 面试知识库分类，顺序即侧边栏展示顺序 */
const interviewCategories = [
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

/** 软考知识库分类，顺序即侧边栏展示顺序 */
const examCategories = [
  { id: 'overview', labelKey: 'examCategories.overview' },
  { id: 'planning', labelKey: 'examCategories.planning' },
  { id: 'architecture', labelKey: 'examCategories.architecture' },
  { id: 'engineering', labelKey: 'examCategories.engineering' },
  { id: 'emerging', labelKey: 'examCategories.emerging' },
  { id: 'papers', labelKey: 'examCategories.papers' },
  { id: 'essay', labelKey: 'examCategories.essay' }
]

/**
 * 模块即首页的知识菜单。active 的模块会渲染为可点击卡片，
 * 并复用同一套列表页 / 详情页，靠 contentDir、listRoute、articleRoute 区分。
 */
export const modules = [
  {
    id: 'interview',
    icon: 'book',
    path: '/interview',
    labelKey: 'modules.interview.name',
    descKey: 'modules.interview.desc',
    pageDescKey: 'modules.interview.pageDesc',
    eyebrowKey: 'modules.interview.eyebrow',
    status: 'active',
    contentDir: 'content/interview/',
    listRoute: 'interview',
    articleRoute: 'article',
    categories: interviewCategories
  },
  {
    id: 'exam',
    icon: 'layers',
    path: '/exam',
    labelKey: 'modules.exam.name',
    descKey: 'modules.exam.desc',
    pageDescKey: 'modules.exam.pageDesc',
    eyebrowKey: 'modules.exam.eyebrow',
    status: 'active',
    contentDir: 'content/exam/',
    listRoute: 'exam',
    articleRoute: 'exam-article',
    categories: examCategories
  },
  {
    id: 'system-design',
    icon: 'grid',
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
    icon: 'spark',
    labelKey: 'modules.toolkit.name',
    descKey: 'modules.toolkit.desc',
    status: 'soon'
  }
]

/** 按模块 id 取配置，未知 id 回退到面试知识库 */
export function getModule(id) {
  return modules.find((item) => item.id === id) || modules[0]
}

export const primaryNav = [
  { name: 'home', to: '/', labelKey: 'nav.home' },
  { name: 'about', to: '/about', labelKey: 'nav.about' }
]
