import { useI18n } from 'vue-i18n'

export default {
  name: 'AppFooter',
  setup() {
    const { t } = useI18n()
    return { t, year: new Date().getFullYear() }
  },
  template: `
    <footer class="site-footer">
      <div class="container site-footer__bar">
        {{ t('footer.copyright', { year }) }}
      </div>
    </footer>
  `
}
