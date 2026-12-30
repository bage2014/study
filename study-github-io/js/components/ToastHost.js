import AppIcon from './AppIcon.js'
import { dismissToast, toastState } from '../store/toast.js'

export default {
  name: 'ToastHost',
  components: { AppIcon },
  setup() {
    const iconFor = (type) => (type === 'error' ? 'alert' : type === 'info' ? 'info' : 'check')
    return { toasts: toastState, dismiss: dismissToast, iconFor }
  },
  template: `
    <div class="toast-host" role="status" aria-live="polite">
      <transition-group name="toast">
        <div
          v-for="item in toasts.items"
          :key="item.id"
          class="toast"
          :class="'toast--' + item.type"
          @click="dismiss(item.id)"
        >
          <AppIcon :name="iconFor(item.type)" :size="16" />
          <span>{{ item.message }}</span>
        </div>
      </transition-group>
    </div>
  `
}
