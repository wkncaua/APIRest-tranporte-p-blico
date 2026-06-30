<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import onibusService from '../../services/onibusService'
import StateBox from '../../components/StateBox.vue'

const router = useRouter()
const route = useRoute()

const status = ref('loading')
const item = ref(null)

async function carregar() {
  status.value = 'loading'
  try {
    const { data } = await onibusService.buscarPorId(route.params.id)
    item.value = data
    status.value = 'success'
  } catch (e) {
    status.value = 'error'
  }
}

onMounted(carregar)
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-header__title">Detalhes do onibus</h1>
        <p class="page-header__subtitle">Informacoes completas do veiculo</p>
      </div>
      <button class="btn btn-secondary" @click="router.push('/onibus')">
        Voltar para a lista
      </button>
    </div>

    <StateBox v-if="status === 'loading'" type="loading" title="Carregando detalhes..." />

    <StateBox
      v-else-if="status === 'error'"
      type="error"
      title="Erro ao carregar onibus"
      text="Nao foi possivel buscar os dados deste veiculo."
      @retry="carregar"
    />

    <div v-else class="card card-padded">
      <div style="display: flex; justify-content: space-between; align-items: flex-start; flex-wrap: wrap; gap: 16px;">
        <div>
          <h2 style="font-size: 1.4rem;">{{ item.placa }}</h2>
          <p style="color: var(--color-text-muted); margin-top: 4px;">{{ item.modelo }} - {{ item.anoFabricacao }}</p>
        </div>
        <span :class="['badge', item.ativo ? 'badge-green' : 'badge-gray']">
          {{ item.ativo ? 'Ativo' : 'Inativo' }}
        </span>
      </div>

      <div class="form-grid" style="margin-top: 28px;">
        <div class="form-field">
          <label>Capacidade</label>
          <p>{{ item.capacidade }} lugares</p>
        </div>
        <div class="form-field">
          <label>Linha</label>
          <p>
            <span v-if="item.linhaNome" class="badge badge-sky">{{ item.linhaNome }}</span>
            <span v-else class="badge badge-gray">Sem linha</span>
          </p>
        </div>
      </div>

      <div class="form-actions">
        <button class="btn btn-primary" @click="router.push(`/onibus/${item.id}/editar`)">
          Editar onibus
        </button>
      </div>
    </div>
  </div>
</template>
