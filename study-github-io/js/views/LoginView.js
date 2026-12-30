import { computed, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import AppIcon from '../components/AppIcon.js'
import { useAuth } from '../store/auth.js'
import { notify } from '../store/toast.js'

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

export default {
  name: 'LoginView',
  components: { AppIcon },
  setup() {
    const { t } = useI18n()
    const route = useRoute()
    const router = useRouter()
    const auth = useAuth()

    const mode = ref('login')
    const showPassword = ref(false)
    const form = reactive({ name: '', email: '', password: '' })
    const errors = reactive({ name: '', email: '', password: '', form: '' })

    const redirectTarget = computed(() => {
      const target = route.query.redirect
      return typeof target === 'string' && target.startsWith('/') ? target : '/interview'
    })

    function clearErrors() {
      errors.name = ''
      errors.email = ''
      errors.password = ''
      errors.form = ''
    }

    function switchMode(next) {
      if (mode.value === next) return
      mode.value = next
      clearErrors()
    }

    function validate() {
      clearErrors()
      let valid = true

      if (mode.value === 'register' && !form.name.trim()) {
        errors.name = 'auth.errors.nameRequired'
        valid = false
      }
      if (!form.email.trim()) {
        errors.email = 'auth.errors.emailRequired'
        valid = false
      } else if (!EMAIL_PATTERN.test(form.email.trim())) {
        errors.email = 'auth.errors.emailInvalid'
        valid = false
      }
      if (!form.password) {
        errors.password = 'auth.errors.passwordRequired'
        valid = false
      } else if (mode.value === 'register' && form.password.length < 6) {
        errors.password = 'auth.errors.passwordShort'
        valid = false
      }
      return valid
    }

    function submit() {
      if (!validate()) return

      const result =
        mode.value === 'login'
          ? auth.login(form.email, form.password)
          : auth.register({ name: form.name, email: form.email, password: form.password })

      if (!result.ok) {
        errors.form = result.error
        return
      }

      notify(t(mode.value === 'login' ? 'auth.success.login' : 'auth.success.register'))
      router.replace(redirectTarget.value)
    }

    function continueAsGuest() {
      auth.loginAsGuest()
      notify(t('auth.success.guest'))
      router.replace(redirectTarget.value)
    }

    function fillDemo() {
      mode.value = 'login'
      clearErrors()
      form.email = 'demo@techprep.dev'
      form.password = 'demo1234'
    }

    return {
      t,
      mode,
      form,
      errors,
      showPassword,
      switchMode,
      submit,
      continueAsGuest,
      fillDemo
    }
  },
  template: `
    <div class="auth-page">
      <div class="container">
        <div class="auth-shell">
          <aside class="auth-aside">
            <span class="auth-aside__eyebrow">
              <AppIcon name="shield" :size="15" />
              {{ t('app.name') }} · {{ t('app.tagline') }}
            </span>
            <h2 class="auth-aside__title">{{ t('auth.benefits.title') }}</h2>
            <ul class="auth-benefits">
              <li>
                <span class="auth-benefits__icon"><AppIcon name="check" :size="13" /></span>
                {{ t('auth.benefits.one') }}
              </li>
              <li>
                <span class="auth-benefits__icon"><AppIcon name="check" :size="13" /></span>
                {{ t('auth.benefits.two') }}
              </li>
              <li>
                <span class="auth-benefits__icon"><AppIcon name="check" :size="13" /></span>
                {{ t('auth.benefits.three') }}
              </li>
            </ul>
            <p class="auth-aside__note">{{ t('app.description') }}</p>
          </aside>

          <section class="auth-card">
            <div class="auth-tabs" role="tablist">
              <button
                type="button"
                role="tab"
                class="auth-tabs__item"
                :class="{ 'is-active': mode === 'login' }"
                :aria-selected="mode === 'login'"
                @click="switchMode('login')"
              >
                {{ t('auth.tabLogin') }}
              </button>
              <button
                type="button"
                role="tab"
                class="auth-tabs__item"
                :class="{ 'is-active': mode === 'register' }"
                :aria-selected="mode === 'register'"
                @click="switchMode('register')"
              >
                {{ t('auth.tabRegister') }}
              </button>
            </div>

            <div class="auth-card__head">
              <h1 class="auth-card__title">
                {{ mode === 'login' ? t('auth.loginTitle') : t('auth.registerTitle') }}
              </h1>
              <p class="auth-card__desc">
                {{ mode === 'login' ? t('auth.loginSubtitle') : t('auth.registerSubtitle') }}
              </p>
            </div>

            <form class="auth-form" novalidate @submit.prevent="submit">
              <p v-if="errors.form" class="form-alert">
                <AppIcon name="alert" :size="16" />
                {{ t(errors.form) }}
              </p>

              <div v-if="mode === 'register'" class="field">
                <label class="field__label" for="auth-name">{{ t('auth.name') }}</label>
                <div class="field__control" :class="{ 'is-invalid': errors.name }">
                  <AppIcon name="user" :size="16" />
                  <input
                    id="auth-name"
                    v-model="form.name"
                    type="text"
                    autocomplete="nickname"
                    :placeholder="t('auth.namePlaceholder')"
                    @input="errors.name = ''"
                  />
                </div>
                <p v-if="errors.name" class="field__error">{{ t(errors.name) }}</p>
              </div>

              <div class="field">
                <label class="field__label" for="auth-email">{{ t('auth.email') }}</label>
                <div class="field__control" :class="{ 'is-invalid': errors.email }">
                  <AppIcon name="mail" :size="16" />
                  <input
                    id="auth-email"
                    v-model="form.email"
                    type="email"
                    autocomplete="email"
                    :placeholder="t('auth.emailPlaceholder')"
                    @input="errors.email = ''"
                  />
                </div>
                <p v-if="errors.email" class="field__error">{{ t(errors.email) }}</p>
              </div>

              <div class="field">
                <label class="field__label" for="auth-password">{{ t('auth.password') }}</label>
                <div class="field__control" :class="{ 'is-invalid': errors.password }">
                  <AppIcon name="lock" :size="16" />
                  <input
                    id="auth-password"
                    v-model="form.password"
                    :type="showPassword ? 'text' : 'password'"
                    :autocomplete="mode === 'login' ? 'current-password' : 'new-password'"
                    :placeholder="t('auth.passwordPlaceholder')"
                    @input="errors.password = ''"
                  />
                  <button
                    type="button"
                    class="field__action"
                    :aria-label="showPassword ? t('auth.hidePassword') : t('auth.showPassword')"
                    @click="showPassword = !showPassword"
                  >
                    <AppIcon :name="showPassword ? 'eye-off' : 'eye'" :size="16" />
                  </button>
                </div>
                <p v-if="errors.password" class="field__error">{{ t(errors.password) }}</p>
              </div>

              <button type="submit" class="btn btn--primary btn--lg btn--block">
                {{ mode === 'login' ? t('auth.submitLogin') : t('auth.submitRegister') }}
              </button>
            </form>

            <div class="auth-guest">
              <button type="button" class="btn btn--outline btn--block" @click="continueAsGuest">
                {{ t('auth.guest') }}
              </button>
              <p class="auth-guest__hint">{{ t('auth.guestHint') }}</p>
            </div>

            <div v-if="mode === 'login'" class="auth-demo">
              <div class="auth-demo__body">
                <p class="auth-demo__title">{{ t('auth.demoTitle') }}</p>
                <p class="auth-demo__desc">{{ t('auth.demoDesc') }}</p>
                <code class="auth-demo__code">demo@techprep.dev / demo1234</code>
              </div>
              <button type="button" class="btn btn--ghost btn--sm" @click="fillDemo">
                {{ t('auth.demoFill') }}
              </button>
            </div>

            <p class="auth-note">{{ t('auth.note') }}</p>
          </section>
        </div>
      </div>
    </div>
  `
}
