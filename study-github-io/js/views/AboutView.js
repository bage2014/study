import { computed, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import AppIcon from '../components/AppIcon.js'

const GITHUB_URL = 'https://github.com/bage2014/'
const EMAIL = '893542907@qq.com'
const QR_SRC = new URL('assets/images/alipay-qr.png', document.baseURI).href
const AVATAR_SRC = new URL('assets/images/avatar.jpg', document.baseURI).href

export default {
  name: 'AboutView',
  components: { AppIcon },
  setup() {
    const { t } = useI18n()
    const qrAvailable = ref(true)
    const avatarFailed = ref(false)

    const tags = computed(() => [
      t('about.tags.java'),
      t('about.tags.spring'),
      t('about.tags.mysql'),
      t('about.tags.redis'),
      t('about.tags.concurrency'),
      t('about.tags.distributed'),
      t('about.tags.microservice'),
      t('about.tags.performance')
    ])

    return {
      t,
      tags,
      qrAvailable,
      avatarFailed,
      avatarSrc: AVATAR_SRC,
      qrSrc: QR_SRC,
      githubUrl: GITHUB_URL,
      email: EMAIL,
      onQrError: () => {
        qrAvailable.value = false
      }
    }
  },
  template: `
    <div class="page">
      <div class="container">
        <header class="page-head">
          <div class="page-head__main">
            <h1 class="page-head__title">{{ t('about.title') }}</h1>
            <p class="page-head__desc">{{ t('about.desc') }}</p>
          </div>
        </header>

        <div class="about-layout">
          <section class="card about-profile">
            <div class="about-profile__head">
              <img
                v-if="!avatarFailed"
                class="about-profile__avatar"
                :src="avatarSrc"
                alt="bage2014"
                @error="avatarFailed = true"
              />
              <span v-else class="about-profile__avatar">B</span>
              <div>
                <h2 class="about-profile__name">bage2014</h2>
                <p class="about-profile__role">{{ t('about.role') }}</p>
              </div>
            </div>

            <p class="about-profile__bio">{{ t('about.bio') }}</p>

            <p class="about-label">{{ t('about.tagsTitle') }}</p>
            <ul class="about-tags">
              <li v-for="tag in tags" :key="tag" class="tag">{{ tag }}</li>
            </ul>

            <p class="about-label">{{ t('about.contactTitle') }}</p>
            <div class="about-actions">
              <a
                class="btn btn--outline btn--sm"
                :href="githubUrl"
                target="_blank"
                rel="noopener noreferrer"
              >
                <AppIcon name="github" :size="15" />
                {{ t('about.githubLabel') }}
              </a>
              <a class="btn btn--outline btn--sm" :href="'mailto:' + email">
                <AppIcon name="mail" :size="15" />
                {{ email }}
              </a>
            </div>
          </section>

          <aside class="about-side">
            <section class="card about-donate">
              <p class="about-label about-label--first">{{ t('about.donateTitle') }}</p>
              <p class="about-text">{{ t('about.donateDesc') }}</p>
              <div class="donate-qr">
                <img
                  v-if="qrAvailable"
                  :src="qrSrc"
                  :alt="t('about.donateHint')"
                  @error="onQrError"
                />
                <div v-else class="donate-qr__placeholder">
                  <AppIcon name="grid" :size="22" />
                  <span>{{ t('about.donatePending') }}</span>
                </div>
              </div>
              <p class="donate-hint">{{ t('about.donateHint') }}</p>
            </section>
          </aside>
        </div>
      </div>
    </div>
  `
}
