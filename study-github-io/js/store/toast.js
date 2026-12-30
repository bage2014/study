import { reactive } from 'vue'

let seed = 0

export const toastState = reactive({ items: [] })

export function dismissToast(id) {
  const index = toastState.items.findIndex((item) => item.id === id)
  if (index > -1) {
    toastState.items.splice(index, 1)
  }
}

export function notify(message, type = 'success', duration = 2400) {
  const id = (seed += 1)
  toastState.items.push({ id, message, type })
  window.setTimeout(() => dismissToast(id), duration)
  return id
}
