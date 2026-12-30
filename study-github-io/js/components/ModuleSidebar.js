import { useI18n } from 'vue-i18n'
import AppIcon from './AppIcon.js'
import { useAuth } from '../store/auth.js'

export default {
  name: 'ModuleSidebar',
  components: { AppIcon },
  props: {
    items: { type: Array, default: () => [] },
    total: { type: Number, default: 0 },
    modelValue: { type: String, default: '' },
    title: { type: String, default: '' }
  },
  emits: ['update:modelValue'],
  setup(props, { emit }) {
    const { t } = useI18n()
    const auth = useAuth()

    const select = (id) => emit('update:modelValue', id)

    return { t, auth, select }
  },
  template: `
    <aside class="module-sidebar">
      <div class="sidebar-card">
        <p class="sidebar-card__title">{{ title || t('interview.sidebarTitle') }}</p>
        <ul class="sidebar-list">
          <li>
            <button
              type="button"
              class="sidebar-link"
              :class="{ 'is-active': modelValue === '' }"
              @click="select('')"
            >
              <span>{{ t('interview.sidebarAll') }}</span>
              <span class="sidebar-link__count">{{ total }}</span>
            </button>
          </li>
          <li v-for="item in items" :key="item.id">
            <button
              type="button"
              class="sidebar-link"
              :class="{ 'is-active': modelValue === item.id }"
              @click="select(item.id)"
            >
              <span>{{ item.label }}</span>
              <span class="sidebar-link__count">{{ item.count }}</span>
            </button>
          </li>
        </ul>
      </div>

      <div class="sidebar-card sidebar-card--tip">
        <p class="sidebar-card__eyebrow">
          <AppIcon name="spark" :size="14" />
          {{ t('modules.interview.eyebrow') }}
        </p>
        <p class="sidebar-card__text">{{ t('interview.sidebarTip') }}</p>
        <p v-if="auth.isGuest.value" class="sidebar-card__notice">{{ t('interview.guestTip') }}</p>
        <RouterLink v-if="!auth.isMember.value" to="/login" class="btn btn--outline btn--sm sidebar-card__cta">
          {{ t('interview.loginCta') }}
          <AppIcon name="arrow-right" :size="14" />
        </RouterLink>
      </div>
    </aside>
  `
}
