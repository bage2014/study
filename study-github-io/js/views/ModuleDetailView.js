import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import AppIcon from '../components/AppIcon.js'
import { getModule } from '../config/navigation.js'
import { useAuth } from '../store/auth.js'
import { notify } from '../store/toast.js'
import { loadArticles, loadArticle } from '../services/articles.js'
import { formatDate } from '../utils/format.js'

/** 面试 / 软考等模块共用的文章详情页，差异全部来自 navigation.js 的模块配置 */
export default {
  name: 'ModuleDetailView',
  components: { AppIcon },
  setup() {
    const { t, locale } = useI18n()
    const route = useRoute()
    const auth = useAuth()

    const module = getModule(route.meta.module)
    const categories = module.categories || []

    const articles = ref([])
    const article = ref(null)
    const loading = ref(true)
    const failed = ref(false)
    const activeId = ref('')
    const progress = ref(0)

    const locked = computed(() => article.value?.access === 'member' && !auth.isMember.value)
    const tocHeadings = computed(() => article.value?.headings || [])

    const title = computed(() => {
      if (!article.value) return ''
      return locale.value === 'en-US' && article.value.titleEn ? article.value.titleEn : article.value.title
    })

    const summary = computed(() => {
      if (!article.value) return ''
      return locale.value === 'en-US' && article.value.summaryEn ? article.value.summaryEn : article.value.summary
    })

    const date = computed(() => (article.value ? formatDate(article.value.date, locale.value) : ''))

    const categoryLabel = computed(() => {
      const matched = categories.find((item) => item.id === article.value?.category)
      return matched ? t(matched.labelKey) : article.value?.category || ''
    })

    const currentIndex = computed(() => articles.value.findIndex((item) => item.slug === article.value?.slug))
    const prevArticle = computed(() => (currentIndex.value > 0 ? articles.value[currentIndex.value - 1] : null))
    const nextArticle = computed(() => {
      const index = currentIndex.value
      return index > -1 && index < articles.value.length - 1 ? articles.value[index + 1] : null
    })

    function displayTitle(item) {
      if (!item) return ''
      return locale.value === 'en-US' && item.titleEn ? item.titleEn : item.title
    }

    async function load() {
      loading.value = true
      failed.value = false
      try {
        articles.value = await loadArticles(module.id)
        article.value = await loadArticle(module.id, route.params.slug)
        if (article.value) {
          document.title = `${displayTitle(article.value)} · ${t('app.name')}`
        }
      } catch (error) {
        console.error(`[${module.id}] 文章加载失败`, error)
        failed.value = true
      } finally {
        loading.value = false
        await nextTick()
        handleScroll()
      }
    }

    function updateActiveHeading() {
      if (!tocHeadings.value.length || locked.value) return
      const offset = 120
      let current = tocHeadings.value[0].id
      for (const heading of tocHeadings.value) {
        const node = document.getElementById(heading.id)
        if (!node) continue
        if (node.getBoundingClientRect().top <= offset) {
          current = heading.id
        } else {
          break
        }
      }
      activeId.value = current
    }

    function handleScroll() {
      const doc = document.documentElement
      const max = doc.scrollHeight - window.innerHeight
      progress.value = max > 0 ? Math.min(1, Math.max(0, window.scrollY / max)) : 0
      updateActiveHeading()
    }

    function scrollToHeading(id) {
      const node = document.getElementById(id)
      if (!node) return
      const top = node.getBoundingClientRect().top + window.scrollY - 88
      window.scrollTo({ top, behavior: 'smooth' })
      activeId.value = id
    }

    async function handleContentClick(event) {
      const button = event.target.closest('[data-copy-code]')
      if (!button) return
      const code = button.closest('.code-block')?.querySelector('pre code')
      if (!code) return
      try {
        await navigator.clipboard.writeText(code.textContent)
        notify(t('common.copied'))
      } catch (error) {
        notify(t('common.copyFailed'), 'error')
      }
    }

    onMounted(() => {
      load()
      window.addEventListener('scroll', handleScroll, { passive: true })
    })

    onBeforeUnmount(() => {
      window.removeEventListener('scroll', handleScroll)
    })

    watch(
      () => route.params.slug,
      () => load()
    )

    watch([article, locale], () => {
      if (article.value) {
        document.title = `${displayTitle(article.value)} · ${t('app.name')}`
      }
    })

    return {
      t,
      route,
      module,
      article,
      loading,
      failed,
      locked,
      tocHeadings,
      activeId,
      progress,
      title,
      summary,
      date,
      categoryLabel,
      prevArticle,
      nextArticle,
      displayTitle,
      load,
      scrollToHeading,
      handleContentClick
    }
  },
  template: `
    <div class="article-page">
      <div class="reading-progress" :style="{ transform: 'scaleX(' + progress + ')' }"></div>

      <div class="container">
        <div v-if="loading" class="article-loading">
          <span class="skeleton skeleton--title"></span>
          <span class="skeleton skeleton--line"></span>
          <span class="skeleton skeleton--line"></span>
          <span class="skeleton skeleton--line skeleton--line-short"></span>
        </div>

        <div v-else-if="failed" class="state-card state-card--page">
          <span class="state-card__icon"><AppIcon name="alert" :size="22" /></span>
          <h2 class="state-card__title">{{ t('articles.errorTitle') }}</h2>
          <p class="state-card__desc">{{ t('articles.errorDesc') }}</p>
          <button type="button" class="btn btn--outline btn--sm" @click="load">
            <AppIcon name="refresh" :size="15" />
            {{ t('common.retry') }}
          </button>
        </div>

        <div v-else-if="!article" class="state-card state-card--page">
          <span class="state-card__icon"><AppIcon name="alert" :size="22" /></span>
          <h2 class="state-card__title">{{ t('articles.notFoundTitle') }}</h2>
          <p class="state-card__desc">{{ t('articles.notFoundDesc') }}</p>
          <RouterLink :to="module.path" class="btn btn--outline btn--sm">
            <AppIcon name="arrow-left" :size="15" />
            {{ t('articles.backToList') }}
          </RouterLink>
        </div>

        <div v-else class="article-layout">
          <article class="article">
            <nav class="crumbs" :aria-label="t(module.labelKey)">
              <RouterLink to="/">{{ t('nav.home') }}</RouterLink>
              <AppIcon name="chevron-right" :size="13" />
              <RouterLink :to="module.path">{{ t(module.labelKey) }}</RouterLink>
              <AppIcon name="chevron-right" :size="13" />
              <span class="crumbs__current">{{ title }}</span>
            </nav>

            <header class="article-head">
              <div class="article-head__chips">
                <span class="chip chip--soft">{{ categoryLabel }}</span>
                <span class="badge" :class="article.level === 'advanced' ? 'badge--advanced' : 'badge--basic'">
                  {{ t('levels.' + article.level) }}
                </span>
              </div>
              <h1 class="article-head__title">{{ title }}</h1>
              <p class="article-head__summary">{{ summary }}</p>
              <div class="article-head__meta">
                <span>
                  <AppIcon name="calendar" :size="14" />
                  {{ date }}
                </span>
                <span>
                  <AppIcon name="clock" :size="14" />
                  {{ t('articles.readTime', { n: article.readTime }) }}
                </span>
                <span v-if="article.tags.length" class="article-head__tags">
                  <AppIcon name="tag" :size="14" />
                  {{ article.tags.join(' · ') }}
                </span>
              </div>
            </header>

            <div v-if="locked" class="gate">
              <span class="gate__icon"><AppIcon name="lock" :size="22" /></span>
              <h2 class="gate__title">{{ t('articles.gateTitle') }}</h2>
              <p class="gate__desc">{{ t('articles.gateDesc') }}</p>
              <div class="gate__actions">
                <RouterLink
                  :to="{ name: 'login', query: { redirect: route.fullPath } }"
                  class="btn btn--primary"
                >
                  {{ t('articles.gateLogin') }}
                </RouterLink>
                <RouterLink :to="module.path" class="btn btn--outline">
                  {{ t('articles.gateBack') }}
                </RouterLink>
              </div>
            </div>

            <div
              v-else
              class="prose"
              v-html="article.html"
              @click="handleContentClick"
            ></div>

            <footer class="article-foot">
              <div v-if="article.tags.length" class="article-foot__tags">
                <span v-for="tag in article.tags" :key="tag" class="tag">{{ tag }}</span>
              </div>

              <div class="article-nav">
                <RouterLink
                  v-if="prevArticle"
                  :to="{ name: module.articleRoute, params: { slug: prevArticle.slug } }"
                  class="article-nav__item"
                >
                  <span class="article-nav__label">
                    <AppIcon name="arrow-left" :size="14" />
                    {{ t('articles.prev') }}
                  </span>
                  <span class="article-nav__title">{{ displayTitle(prevArticle) }}</span>
                </RouterLink>

                <RouterLink
                  v-if="nextArticle"
                  :to="{ name: module.articleRoute, params: { slug: nextArticle.slug } }"
                  class="article-nav__item article-nav__item--next"
                >
                  <span class="article-nav__label">
                    {{ t('articles.next') }}
                    <AppIcon name="arrow-right" :size="14" />
                  </span>
                  <span class="article-nav__title">{{ displayTitle(nextArticle) }}</span>
                </RouterLink>
              </div>

              <RouterLink :to="module.path" class="link-btn article-foot__back">
                <AppIcon name="arrow-left" :size="14" />
                {{ t('articles.backToList') }}
              </RouterLink>
            </footer>
          </article>

          <aside class="toc">
            <p class="toc__title">{{ t('articles.toc') }}</p>
            <ul v-if="tocHeadings.length && !locked" class="toc__list">
              <li
                v-for="heading in tocHeadings"
                :key="heading.id"
                class="toc__item"
                :class="['toc__item--level-' + heading.level, { 'is-active': activeId === heading.id }]"
              >
                <button type="button" @click="scrollToHeading(heading.id)">{{ heading.text }}</button>
              </li>
            </ul>
            <p v-else-if="!locked" class="toc__empty">{{ t('articles.tocEmpty') }}</p>
          </aside>
        </div>
      </div>
    </div>
  `
}
