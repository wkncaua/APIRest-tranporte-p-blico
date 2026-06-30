<script setup>
defineProps({
  type: { type: String, default: 'loading' }, // loading | error | empty
  title: { type: String, default: '' },
  text: { type: String, default: '' },
})

defineEmits(['retry'])

const icons = {
  loading: '',
  error: '⚠',
  empty: '🗂',
}
</script>

<template>
  <div :class="['state-box', type === 'error' ? 'state-box--error' : '']">
    <div v-if="type === 'loading'" class="spinner" aria-hidden="true"></div>
    <div v-else class="state-box__icon">{{ icons[type] }}</div>

    <div class="state-box__title">{{ title }}</div>
    <div v-if="text" class="state-box__text">{{ text }}</div>

    <button v-if="type === 'error'" class="btn btn-secondary btn-sm" @click="$emit('retry')">
      Tentar novamente
    </button>
  </div>
</template>
