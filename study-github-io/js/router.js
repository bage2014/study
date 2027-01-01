import { createRouter, createWebHashHistory } from 'vue-router'
import HomeView from './views/HomeView.js'
import ModuleListView from './views/ModuleListView.js'
import ModuleDetailView from './views/ModuleDetailView.js'
import AboutView from './views/AboutView.js'
import LoginView from './views/LoginView.js'
import NotFoundView from './views/NotFoundView.js'
import { useAuth } from './store/auth.js'

const routes = [
  { path: '/', name: 'home', component: HomeView, meta: { titleKey: 'nav.home' } },
  {
    path: '/interview',
    name: 'interview',
    component: ModuleListView,
    meta: { module: 'interview', titleKey: 'modules.interview.name' }
  },
  { path: '/interview/:slug', name: 'article', component: ModuleDetailView, meta: { module: 'interview' } },
  {
    path: '/exam',
    name: 'exam',
    component: ModuleListView,
    meta: { module: 'exam', titleKey: 'modules.exam.name' }
  },
  { path: '/exam/:slug', name: 'exam-article', component: ModuleDetailView, meta: { module: 'exam' } },
  { path: '/about', name: 'about', component: AboutView, meta: { titleKey: 'about.title' } },
  { path: '/login', name: 'login', component: LoginView, meta: { titleKey: 'nav.login' } },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: NotFoundView, meta: { titleKey: 'notFound.title' } }
]

export const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

/**
 * 路由守卫：
 * 1. meta.requiresAuth 的页面需要登录后访问（后续模块可直接复用）。
 * 2. 已登录用户访问登录页时回到首页。
 */
router.beforeEach((to) => {
  const { state, isMember } = useAuth()

  if (to.meta.requiresAuth && !state.user) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.name === 'login' && isMember.value) {
    return { name: 'home' }
  }
  return true
})
