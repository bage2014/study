import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import AppHeader from './components/AppHeader.js'
import AppFooter from './components/AppFooter.js'
import ToastHost from './components/ToastHost.js'
import AppIcon from './components/AppIcon.js'

export default {
  name: 'App',
  components: { AppHeader, AppFooter, ToastHost, AppIcon },
  setup() {
    const { t, locale } = useI18n()
    const route = useRoute()
    const showBackToTop = ref(false)

    function handleScroll() {
      showBackToTop.value = window.scrollY > 720
    }

    function backToTop() {
      window.scrollTo({ top: 0, behavior: 'smooth' })
    }

    watch(
      [() => route.meta.titleKey, () => route.name, locale],
      () => {
        const key = route.meta.titleKey
        if (key) {
          document.title = `${t(key)} · ${t('app.name')}`
        } else if (route.name !== 'article') {
          document.title = `${t('app.name')} · ${t('app.tagline')}`
        }
      },
      { immediate: true }
    )

    onMounted(() => window.addEventListener('scroll', handleScroll, { passive: true }))
    onBeforeUnmount(() => window.removeEventListener('scroll', handleScroll))

    return { t, route, showBackToTop, backToTop }
  },
  template: `
    <div class="app-shell">
      <AppHeader />

      <main class="app-main">
        <RouterView v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" :key="route.path" />
          </transition>
        </RouterView>
      </main>

      <AppFooter />
      <ToastHost />

      <transition name="fade">
        <button
          v-if="showBackToTop"
          type="button"
          class="back-to-top"
          :aria-label="t('common.backToTop')"
          @click="backToTop"
        >
          <AppIcon name="arrow-up" :size="18" />
        </button>
      </transition>
    </div>
  `
}
