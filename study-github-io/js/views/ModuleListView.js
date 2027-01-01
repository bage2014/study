import { computed, onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import AppIcon from '../components/AppIcon.js'
import ArticleCard from '../components/ArticleCard.js'
import ModuleSidebar from '../components/ModuleSidebar.js'
import { getModule } from '../config/navigation.js'
import { useAuth } from '../store/auth.js'
import { loadArticles } from '../services/articles.js'
import { formatDate } from '../utils/format.js'

/** 面试 / 软考等模块共用的文章列表页，差异全部来自 navigation.js 的模块配置 */
export default {
  name: 'ModuleListView',
  components: { AppIcon, ArticleCard, ModuleSidebar },
  setup() {
    const { t, locale } = useI18n()
    const route = useRoute()
    const auth = useAuth()

    const module = getModule(route.meta.module)
    const categories = module.categories || []

    const articles = ref([])
    const loading = ref(true)
    const failed = ref(false)

    const category = ref('')
    const level = ref('')
    const sort = ref('latest')
    const query = ref('')

    async function load() {
      loading.value = true
      failed.value = false
      try {
        articles.value = await loadArticles(module.id)
      } catch (error) {
        console.error(`[${module.id}] 文章加载失败`, error)
        failed.value = true
      } finally {
        loading.value = false
      }
    }

    onMounted(load)

    function displayTitle(article) {
      return locale.value === 'en-US' && article.titleEn ? article.titleEn : article.title
    }

    const categoryItems = computed(() =>
      categories
        .map((item) => ({
          id: item.id,
          label: t(item.labelKey),
          count: articles.value.filter((article) => article.category === item.id).length
        }))
        .filter((item) => item.count > 0)
    )

    const levelOptions = computed(() => [
      { value: '', label: t('common.all') },
      { value: 'basic', label: t('levels.basic') },
      { value: 'advanced', label: t('levels.advanced') }
    ])

    const sortOptions = computed(() => [
      { value: 'latest', label: t('sort.latest') },
      { value: 'oldest', label: t('sort.oldest') },
      { value: 'title', label: t('sort.title') }
    ])

    const hasFilters = computed(
      () => Boolean(category.value || level.value || query.value.trim() || sort.value !== 'latest')
    )

    const filteredArticles = computed(() => {
      const keyword = query.value.trim().toLowerCase()
      const list = articles.value.filter((article) => {
        if (category.value && article.category !== category.value) return false
        if (level.value && article.level !== level.value) return false
        if (keyword && !article.searchText.includes(keyword)) return false
        return true
      })

      const sorted = [...list]
      if (sort.value === 'oldest') {
        sorted.sort((a, b) => String(a.date).localeCompare(String(b.date)))
      } else if (sort.value === 'title') {
        sorted.sort((a, b) => displayTitle(a).localeCompare(displayTitle(b), locale.value))
      } else {
        sorted.sort((a, b) => String(b.date).localeCompare(String(a.date)))
      }
      return sorted
    })

    const resultLabel = computed(() =>
      hasFilters.value
        ? t('articles.filteredCount', { n: filteredArticles.value.length, total: articles.value.length })
        : t('articles.resultCount', { n: articles.value.length })
    )

    const lastUpdated = computed(() => formatDate(articles.value[0]?.date, locale.value))

    function categoryLabel(id) {
      const matched = categories.find((item) => item.id === id)
      return matched ? t(matched.labelKey) : id
    }

    function isLocked(article) {
      return article.access === 'member' && !auth.isMember.value
    }

    function resetFilters() {
      category.value = ''
      level.value = ''
      sort.value = 'latest'
      query.value = ''
    }

    return {
      t,
      module,
      articles,
      loading,
      failed,
      category,
      level,
      sort,
      query,
      categoryItems,
      levelOptions,
      sortOptions,
      hasFilters,
      filteredArticles,
      resultLabel,
      lastUpdated,
      categoryLabel,
      isLocked,
      resetFilters,
      load
    }
  },
  template: `
    <div class="page">
      <div class="container">
        <header class="page-head">
          <div class="page-head__main">
            <span class="eyebrow">
              <AppIcon :name="module.icon" :size="14" />
              {{ t(module.eyebrowKey) }}
            </span>
            <h1 class="page-head__title">{{ t(module.labelKey) }}</h1>
            <p class="page-head__desc">{{ t(module.pageDescKey) }}</p>
          </div>
          <div class="page-head__meta">
            <span class="page-head__count">{{ t('common.articles', { n: articles.length }) }}</span>
            <span v-if="lastUpdated" class="page-head__count">{{ t('common.updated', { date: lastUpdated }) }}</span>
          </div>
        </header>

        <div class="module-layout">
          <ModuleSidebar
            v-model="category"
            :items="categoryItems"
            :total="articles.length"
            :title="t('articles.sidebarTitle')"
            :all-label="t('articles.sidebarAll')"
            :tip="t('articles.sidebarTip')"
            :eyebrow="t(module.eyebrowKey)"
          />

          <div class="module-content">
            <div class="mobile-cats">
              <button
                type="button"
                class="chip"
                :class="{ 'is-active': category === '' }"
                @click="category = ''"
              >
                {{ t('common.all') }}
                <span class="chip__count">{{ articles.length }}</span>
              </button>
              <button
                v-for="item in categoryItems"
                :key="item.id"
                type="button"
                class="chip"
                :class="{ 'is-active': category === item.id }"
                @click="category = item.id"
              >
                {{ item.label }}
                <span class="chip__count">{{ item.count }}</span>
              </button>
            </div>

            <div class="toolbar">
              <div class="search-field">
                <AppIcon name="search" :size="17" />
                <input
                  v-model="query"
                  type="search"
                  class="search-field__input"
                  :placeholder="t('articles.searchPlaceholder')"
                  :aria-label="t('common.search')"
                />
                <button
                  v-if="query"
                  type="button"
                  class="search-field__clear"
                  :aria-label="t('common.close')"
                  @click="query = ''"
                >
                  <AppIcon name="close" :size="14" />
                </button>
              </div>

              <div class="segmented" role="group" :aria-label="t('articles.levelFilter')">
                <button
                  v-for="item in levelOptions"
                  :key="item.value"
                  type="button"
                  class="segmented__item"
                  :class="{ 'is-active': level === item.value }"
                  @click="level = item.value"
                >
                  {{ item.label }}
                </button>
              </div>

              <label class="select-field">
                <select v-model="sort" :aria-label="t('sort.label')">
                  <option v-for="item in sortOptions" :key="item.value" :value="item.value">{{ item.label }}</option>
                </select>
                <AppIcon name="chevron-down" :size="14" class="select-field__icon" />
              </label>
            </div>

            <div class="result-line">
              <span>{{ resultLabel }}</span>
              <button v-if="hasFilters" type="button" class="link-btn" @click="resetFilters">
                {{ t('common.reset') }}
              </button>
            </div>

            <div v-if="loading" class="article-grid">
              <div v-for="n in 4" :key="n" class="article-card is-skeleton">
                <span class="skeleton skeleton--chip"></span>
                <span class="skeleton skeleton--title"></span>
                <span class="skeleton skeleton--line"></span>
                <span class="skeleton skeleton--line skeleton--line-short"></span>
                <span class="skeleton skeleton--meta"></span>
              </div>
            </div>

            <div v-else-if="failed" class="state-card">
              <span class="state-card__icon"><AppIcon name="alert" :size="22" /></span>
              <h2 class="state-card__title">{{ t('articles.errorTitle') }}</h2>
              <p class="state-card__desc">{{ t('articles.errorDesc') }}</p>
              <button type="button" class="btn btn--outline btn--sm" @click="load">
                <AppIcon name="refresh" :size="15" />
                {{ t('common.retry') }}
              </button>
            </div>

            <div v-else-if="filteredArticles.length" class="article-grid">
              <ArticleCard
                v-for="article in filteredArticles"
                :key="article.slug"
                :article="article"
                :category-label="categoryLabel(article.category)"
                :route-name="module.articleRoute"
                :locked="isLocked(article)"
              />
            </div>

            <div v-else class="state-card">
              <span class="state-card__icon"><AppIcon name="search" :size="22" /></span>
              <h2 class="state-card__title">{{ t('articles.emptyTitle') }}</h2>
              <p class="state-card__desc">{{ t('articles.emptyDesc') }}</p>
              <button v-if="hasFilters" type="button" class="btn btn--outline btn--sm" @click="resetFilters">
                {{ t('common.reset') }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  `
}
