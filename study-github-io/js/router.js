import { createRouter, createWebHashHistory } from 'vue-router'
import HomeView from './views/HomeView.js'
import InterviewListView from './views/InterviewListView.js'
import InterviewDetailView from './views/InterviewDetailView.js'
import AboutView from './views/AboutView.js'
import LoginView from './views/LoginView.js'
import NotFoundView from './views/NotFoundView.js'
import { useAuth } from './store/auth.js'

const routes = [
  { path: '/', name: 'home', component: HomeView, meta: { titleKey: 'nav.home' } },
  { path: '/interview', name: 'interview', component: InterviewListView, meta: { titleKey: 'interview.title' } },
  { path: '/interview/:slug', name: 'article', component: InterviewDetailView },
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
