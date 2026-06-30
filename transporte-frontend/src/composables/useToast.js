import { reactive } from 'vue'

const state = reactive({
  toasts: [],
})

let nextId = 1

function push(message, type = 'info') {
  const id = nextId++
  state.toasts.push({ id, message, type })
  setTimeout(() => remove(id), 3500)
}

function remove(id) {
  const index = state.toasts.findIndex((t) => t.id === id)
  if (index !== -1) state.toasts.splice(index, 1)
}

export function useToast() {
  return {
    toasts: state.toasts,
    success: (msg) => push(msg, 'success'),
    error: (msg) => push(msg, 'error'),
    info: (msg) => push(msg, 'info'),
    remove,
  }
}
