import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import AppIcon from './AppIcon.js'
import { modules, primaryNav } from '../config/navigation.js'
import { useAuth } from '../store/auth.js'
import { notify } from '../store/toast.js'
import { setLocale } from '../i18n/index.js'

export default {
  name: 'AppHeader',
  components: { AppIcon },
  setup() {
    const { t, locale } = useI18n()
    const route = useRoute()
    const router = useRouter()
    const auth = useAuth()

    const menuOpen = ref(false)
    const drawerOpen = ref(false)
    const menuRef = ref(null)

    const initials = computed(() => {
      if (!auth.state.user) return ''
      if (auth.isGuest.value) return 'G'
      const name = auth.state.user.name || auth.state.user.email || ''
      return name.trim().slice(0, 1).toUpperCase()
    })

    const userLabel = computed(() => {
      if (!auth.state.user) return ''
      return auth.isGuest.value ? t('role.guest') : auth.state.user.name
    })

    const roleLabel = computed(() => (auth.isGuest.value ? t('role.guest') : t('role.member')))

    const languageLabel = computed(() => (locale.value === 'zh-CN' ? 'EN' : '中文'))

    const languageTitle = computed(() =>
      locale.value === 'zh-CN' ? t('nav.switchLanguage') : t('nav.switchLanguageZh')
    )

    function isActive(item) {
      if (item.name === 'home') return route.name === 'home'
      return route.name === item.name || route.path.startsWith(`${item.to}/`)
    }

    function toggleLanguage() {
      setLocale(locale.value === 'zh-CN' ? 'en-US' : 'zh-CN')
      menuOpen.value = false
    }

    function closeAll() {
      menuOpen.value = false
      drawerOpen.value = false
    }

    function handleLogout() {
      auth.logout()
      closeAll()
      notify(t('auth.success.logout'))
      router.push('/')
    }

    function onDocumentClick(event) {
      if (menuRef.value && !menuRef.value.contains(event.target)) {
        menuOpen.value = false
      }
    }

    function onKeydown(event) {
      if (event.key === 'Escape') closeAll()
    }

    watch(
      () => route.fullPath,
      () => closeAll()
    )

    watch(drawerOpen, (open) => {
      document.body.style.overflow = open ? 'hidden' : ''
    })

    onMounted(() => {
      document.addEventListener('click', onDocumentClick)
      document.addEventListener('keydown', onKeydown)
    })

    onBeforeUnmount(() => {
      document.removeEventListener('click', onDocumentClick)
      document.removeEventListener('keydown', onKeydown)
      document.body.style.overflow = ''
    })

    return {
      t,
      auth,
      primaryNav,
      modules,
      menuOpen,
      drawerOpen,
      menuRef,
      initials,
      userLabel,
      roleLabel,
      languageLabel,
      languageTitle,
      isActive,
      toggleLanguage,
      handleLogout,
      closeAll
    }
  },
  template: `
    <header class="site-header">
      <div class="container site-header__inner">
        <RouterLink to="/" class="brand" @click="closeAll">
          <span class="brand__mark">B</span>
          <span class="brand__text">
            <strong>{{ t('app.name') }}</strong>
            <small>{{ t('app.tagline') }}</small>
          </span>
        </RouterLink>

        <nav class="site-nav" aria-label="primary">
          <RouterLink
            v-for="item in primaryNav"
            :key="item.name"
            :to="item.to"
            class="site-nav__link"
            :class="{ 'is-active': isActive(item) }"
          >
            {{ t(item.labelKey) }}
          </RouterLink>
        </nav>

        <div class="site-header__actions">
          <button type="button" class="lang-switch" :title="languageTitle" @click="toggleLanguage">
            <AppIcon name="globe" :size="15" />
            <span>{{ languageLabel }}</span>
          </button>

          <div v-if="auth.state.user" ref="menuRef" class="user-menu">
            <button type="button" class="user-menu__trigger" @click.stop="menuOpen = !menuOpen">
              <span class="avatar" :class="{ 'avatar--guest': auth.isGuest.value }">{{ initials }}</span>
              <span class="user-menu__name">{{ userLabel }}</span>
              <AppIcon name="chevron-down" :size="14" />
            </button>
            <transition name="pop">
              <div v-if="menuOpen" class="user-menu__panel">
                <div class="user-menu__head">
                  <span class="user-menu__head-name">{{ userLabel }}</span>
                  <span class="badge" :class="auth.isGuest.value ? 'badge--basic' : 'badge--success'">{{ roleLabel }}</span>
                </div>
                <p v-if="auth.state.user.email" class="user-menu__email">{{ auth.state.user.email }}</p>
                <RouterLink
                  v-if="auth.isGuest.value"
                  to="/login"
                  class="user-menu__item"
                  @click="menuOpen = false"
                >
                  <AppIcon name="user" :size="16" />
                  {{ t('nav.login') }}
                </RouterLink>
                <button type="button" class="user-menu__item" @click="handleLogout">
                  <AppIcon name="logout" :size="16" />
                  {{ t('nav.logout') }}
                </button>
              </div>
            </transition>
          </div>

          <RouterLink v-else to="/login" class="btn btn--primary btn--sm header-login">
            {{ t('nav.login') }}
          </RouterLink>

          <button
            type="button"
            class="icon-btn header-burger"
            :aria-label="t('nav.openMenu')"
            @click.stop="drawerOpen = true"
          >
            <AppIcon name="menu" :size="20" />
          </button>
        </div>
      </div>

      <transition name="drawer">
        <div v-if="drawerOpen" class="drawer">
          <div class="drawer__backdrop" @click="drawerOpen = false"></div>
          <div class="drawer__panel">
            <div class="drawer__head">
              <span class="brand__text">
                <strong>{{ t('app.name') }}</strong>
                <small>{{ t('app.tagline') }}</small>
              </span>
              <button type="button" class="icon-btn" :aria-label="t('nav.closeMenu')" @click="drawerOpen = false">
                <AppIcon name="close" :size="18" />
              </button>
            </div>

            <nav class="drawer__nav">
              <RouterLink
                v-for="item in primaryNav"
                :key="item.name"
                :to="item.to"
                class="drawer__link"
                :class="{ 'is-active': isActive(item) }"
                @click="drawerOpen = false"
              >
                {{ t(item.labelKey) }}
              </RouterLink>
            </nav>

            <p class="drawer__label">{{ t('home.modules.title') }}</p>
            <ul class="drawer__modules">
              <li v-for="item in modules" :key="item.id">
                <RouterLink
                  v-if="item.status === 'active'"
                  :to="item.path"
                  class="drawer__module is-active"
                  @click="drawerOpen = false"
                >
                  <AppIcon :name="item.icon" :size="16" />
                  <span>{{ t(item.labelKey) }}</span>
                  <AppIcon name="chevron-right" :size="14" class="drawer__module-arrow" />
                </RouterLink>
                <span v-else class="drawer__module is-disabled">
                  <AppIcon :name="item.icon" :size="16" />
                  <span>{{ t(item.labelKey) }}</span>
                  <em>{{ t('common.soon') }}</em>
                </span>
              </li>
            </ul>

            <div class="drawer__foot">
              <button type="button" class="btn btn--outline btn--sm" @click="toggleLanguage">
                <AppIcon name="globe" :size="15" />
                {{ languageTitle }}
              </button>
              <RouterLink
                v-if="auth.isGuest.value"
                to="/login"
                class="btn btn--primary btn--sm"
                @click="drawerOpen = false"
              >
                {{ t('nav.login') }}
              </RouterLink>
              <button
                v-if="auth.state.user"
                type="button"
                class="btn btn--outline btn--sm"
                @click="handleLogout"
              >
                <AppIcon name="logout" :size="15" />
                {{ t('nav.logout') }}
              </button>
              <RouterLink v-else to="/login" class="btn btn--primary btn--sm" @click="drawerOpen = false">
                {{ t('nav.login') }}
              </RouterLink>
            </div>
          </div>
        </div>
      </transition>
    </header>
  `
}
