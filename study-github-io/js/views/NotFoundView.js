import { useI18n } from 'vue-i18n'
import AppIcon from '../components/AppIcon.js'

export default {
  name: 'NotFoundView',
  components: { AppIcon },
  setup() {
    const { t } = useI18n()
    return { t }
  },
  template: `
    <div class="page not-found">
      <div class="container not-found__inner">
        <p class="not-found__code">{{ t('notFound.code') }}</p>
        <h1 class="not-found__title">{{ t('notFound.title') }}</h1>
        <p class="not-found__desc">{{ t('notFound.desc') }}</p>
        <RouterLink to="/" class="btn btn--primary">
          <AppIcon name="arrow-left" :size="15" />
          {{ t('notFound.back') }}
        </RouterLink>
      </div>
    </div>
  `
}
