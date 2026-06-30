<script setup>
defineProps({
  title: { type: String, default: 'Confirmar acao' },
  message: { type: String, default: 'Tem certeza que deseja continuar?' },
  confirmLabel: { type: String, default: 'Confirmar' },
  loading: { type: Boolean, default: false },
})

defineEmits(['confirm', 'cancel'])
</script>

<template>
  <div class="modal-overlay" @click.self="$emit('cancel')">
    <div class="modal-box" role="dialog" aria-modal="true">
      <h3>{{ title }}</h3>
      <p>{{ message }}</p>
      <div class="modal-actions">
        <button class="btn btn-secondary" @click="$emit('cancel')">Cancelar</button>
        <button class="btn btn-danger" :disabled="loading" @click="$emit('confirm')">
          {{ loading ? 'Excluindo...' : confirmLabel }}
        </button>
      </div>
    </div>
  </div>
</template>
