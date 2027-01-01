import { useI18n } from 'vue-i18n'
import AppIcon from './AppIcon.js'

export default {
  name: 'ModuleSidebar',
  components: { AppIcon },
  props: {
    items: { type: Array, default: () => [] },
    total: { type: Number, default: 0 },
    modelValue: { type: String, default: '' },
    title: { type: String, default: '' },
    allLabel: { type: String, default: '' },
    eyebrow: { type: String, default: '' },
    tip: { type: String, default: '' }
  },
  emits: ['update:modelValue'],
  setup(props, { emit }) {
    const { t } = useI18n()

    const select = (id) => emit('update:modelValue', id)

    return { t, select }
  },
  template: `
    <aside class="module-sidebar">
      <div class="sidebar-card">
        <p class="sidebar-card__title">{{ title || t('articles.sidebarTitle') }}</p>
        <ul class="sidebar-list">
          <li>
            <button
              type="button"
              class="sidebar-link"
              :class="{ 'is-active': modelValue === '' }"
              @click="select('')"
            >
              <span>{{ allLabel || t('articles.sidebarAll') }}</span>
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
          {{ eyebrow || t('modules.interview.eyebrow') }}
        </p>
        <p class="sidebar-card__text">{{ tip || t('articles.sidebarTip') }}</p>
      </div>
    </aside>
  `
}
