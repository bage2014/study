import { createApp } from 'vue'
import App from './App.js'
import { router } from './router.js'
import { i18n } from './i18n/index.js'

createApp(App).use(router).use(i18n).mount('#app')
