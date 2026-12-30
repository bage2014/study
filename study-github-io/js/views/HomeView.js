import { useI18n } from 'vue-i18n'
import { RouterLink } from 'vue-router'
import AppIcon from '../components/AppIcon.js'
import { modules } from '../config/navigation.js'

export default {
  name: 'HomeView',
  components: { AppIcon },
  setup() {
    const { t } = useI18n()

    /** 已上线的模块渲染为链接卡片，未上线的渲染为普通卡片 */
    const cardComponent = (item) => (item.status === 'active' ? RouterLink : 'div')
    const cardProps = (item) => (item.status === 'active' ? { to: item.path } : {})

    return { t, modules, cardComponent, cardProps }
  },
  template: `
    <div class="home">
      <div class="container home__menu">
        <div class="module-grid">
          <component
            :is="cardComponent(item)"
            v-for="item in modules"
            :key="item.id"
            v-bind="cardProps(item)"
            class="module-card"
            :class="{ 'module-card--soon': item.status !== 'active' }"
          >
            <span class="module-card__icon">
              <AppIcon :name="item.icon" :size="20" />
            </span>

            <div class="module-card__body">
              <p class="module-card__title">
                {{ t(item.labelKey) }}
                <span v-if="item.status !== 'active'" class="module-card__status">{{ t('common.soon') }}</span>
              </p>
              <p class="module-card__desc">{{ t(item.descKey) }}</p>
            </div>

            <span class="module-card__go" aria-hidden="true">
              <AppIcon name="arrow-right" :size="16" />
            </span>
          </component>
        </div>
      </div>
    </div>
  `
}
