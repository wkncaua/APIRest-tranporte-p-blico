<script setup>
import { useToast } from '../composables/useToast'

const { toasts, remove } = useToast()

const icons = {
  success: '✓',
  error: '⚠',
  info: 'ℹ',
}
</script>

<template>
  <div class="toast-container">
    <div
      v-for="toast in toasts"
      :key="toast.id"
      :class="['toast', `toast--${toast.type}`]"
      @click="remove(toast.id)"
    >
      <span>{{ icons[toast.type] || icons.info }}</span>
      <span>{{ toast.message }}</span>
    </div>
  </div>
</template>
