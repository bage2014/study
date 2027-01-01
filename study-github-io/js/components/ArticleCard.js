import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import AppIcon from './AppIcon.js'
import { formatDate } from '../utils/format.js'

export default {
  name: 'ArticleCard',
  components: { AppIcon },
  props: {
    article: { type: Object, required: true },
    categoryLabel: { type: String, default: '' },
    routeName: { type: String, default: 'article' },
    locked: { type: Boolean, default: false }
  },
  setup(props) {
    const { t, locale } = useI18n()

    const title = computed(() =>
      locale.value === 'en-US' && props.article.titleEn ? props.article.titleEn : props.article.title
    )
    const summary = computed(() =>
      locale.value === 'en-US' && props.article.summaryEn ? props.article.summaryEn : props.article.summary
    )
    const date = computed(() => formatDate(props.article.date, locale.value))
    const levelKey = computed(() => `levels.${props.article.level}`)

    return { t, title, summary, date, levelKey }
  },
  template: `
    <RouterLink :to="{ name: routeName, params: { slug: article.slug } }" class="article-card">
      <div class="article-card__top">
        <span class="chip chip--soft">{{ categoryLabel }}</span>
        <span class="badge" :class="article.level === 'advanced' ? 'badge--advanced' : 'badge--basic'">
          {{ t(levelKey) }}
        </span>
        <span v-if="locked" class="badge badge--locked">
          <AppIcon name="lock" :size="12" />
          {{ t('common.memberOnly') }}
        </span>
      </div>

      <h3 class="article-card__title">{{ title }}</h3>
      <p class="article-card__summary">{{ summary }}</p>

      <div class="article-card__tags">
        <span v-for="tag in article.tags" :key="tag" class="tag">{{ tag }}</span>
      </div>

      <div class="article-card__meta">
        <span class="article-card__meta-item">
          <AppIcon name="calendar" :size="14" />
          {{ date }}
        </span>
        <span class="article-card__meta-item">
          <AppIcon name="clock" :size="14" />
          {{ t('articles.readTime', { n: article.readTime }) }}
        </span>
        <span class="article-card__more">
          {{ t('common.read') }}
          <AppIcon name="arrow-right" :size="14" />
        </span>
      </div>
    </RouterLink>
  `
}
