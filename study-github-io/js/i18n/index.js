import { createI18n } from 'vue-i18n'
import zhCN from './locales/zh-CN.js'
import enUS from './locales/en-US.js'

export const LOCALES = [
  { value: 'zh-CN', label: '中文' },
  { value: 'en-US', label: 'EN' }
]

const STORAGE_KEY = 'techprep:locale'

function detectLocale() {
  const saved = localStorage.getItem(STORAGE_KEY)
  if (saved && LOCALES.some((item) => item.value === saved)) {
    return saved
  }
  const browser = (navigator.language || '').toLowerCase()
  return browser.startsWith('zh') ? 'zh-CN' : 'en-US'
}

export const i18n = createI18n({
  legacy: false,
  globalInjection: true,
  locale: detectLocale(),
  fallbackLocale: 'zh-CN',
  messages: {
    'zh-CN': zhCN,
    'en-US': enUS
  }
})

export function setLocale(locale) {
  i18n.global.locale.value = locale
  localStorage.setItem(STORAGE_KEY, locale)
  document.documentElement.setAttribute('lang', locale)
}

export function toggleLocale() {
  setLocale(i18n.global.locale.value === 'zh-CN' ? 'en-US' : 'zh-CN')
}

document.documentElement.setAttribute('lang', i18n.global.locale.value)
