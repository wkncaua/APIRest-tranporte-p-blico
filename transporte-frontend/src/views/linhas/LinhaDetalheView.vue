<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import linhaService from '../../services/linhaService'
import onibusService from '../../services/onibusService'
import horarioService from '../../services/horarioService'
import StateBox from '../../components/StateBox.vue'

const router = useRouter()
const route = useRoute()

const status = ref('loading')
const linha = ref(null)
const onibus = ref([])
const horarios = ref([])

async function carregar() {
  status.value = 'loading'
  try {
    const [linhaRes, onibusRes, horariosRes] = await Promise.all([
      linhaService.buscarPorId(route.params.id),
      onibusService.listarPorLinha(route.params.id),
      horarioService.listarPorLinha(route.params.id),
    ])
    linha.value = linhaRes.data
    onibus.value = onibusRes.data
    horarios.value = horariosRes.data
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
        <h1 class="page-header__title">Detalhes da linha</h1>
        <p class="page-header__subtitle">Informacoes completas, onibus e horarios vinculados</p>
      </div>
      <button class="btn btn-secondary" @click="router.push('/linhas')">
        Voltar para a lista
      </button>
    </div>

    <StateBox v-if="status === 'loading'" type="loading" title="Carregando detalhes..." />

    <StateBox
      v-else-if="status === 'error'"
      type="error"
      title="Erro ao carregar a linha"
      text="Nao foi possivel buscar os dados desta linha."
      @retry="carregar"
    />

    <template v-else>
      <div class="card card-padded" style="margin-bottom: 24px; display: flex; gap: 24px; align-items: center; flex-wrap: wrap;">
        <span class="line-plate" style="font-size: 1.3rem; min-width: 80px; padding: 12px 16px;">
          {{ linha.numero }}
        </span>
        <div style="flex: 1;">
          <h2 style="font-size: 1.3rem;">{{ linha.nome }}</h2>
          <p style="color: var(--color-text-muted); margin-top: 4px;">
            {{ linha.origem }} → {{ linha.destino }}
          </p>
        </div>
        <span :class="['badge', linha.ativa ? 'badge-green' : 'badge-gray']">
          {{ linha.ativa ? 'Ativa' : 'Inativa' }}
        </span>
        <button class="btn btn-primary" @click="router.push(`/linhas/${linha.id}/editar`)">
          Editar linha
        </button>
      </div>

      <h2 style="font-size: 1.1rem; margin-bottom: 14px;">Onibus desta linha</h2>
      <StateBox
        v-if="onibus.length === 0"
        type="empty"
        title="Nenhum onibus vinculado"
        text="Cadastre um onibus e associe a esta linha."
      />
      <div v-else class="table-wrapper" style="margin-bottom: 32px;">
        <table class="data-table">
          <thead>
            <tr>
              <th>Placa</th>
              <th>Modelo</th>
              <th>Capacidade</th>
              <th>Ano</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="o in onibus" :key="o.id">
              <td>{{ o.placa }}</td>
              <td>{{ o.modelo }}</td>
              <td>{{ o.capacidade }} lugares</td>
              <td>{{ o.anoFabricacao }}</td>
              <td>
                <span :class="['badge', o.ativo ? 'badge-green' : 'badge-gray']">
                  {{ o.ativo ? 'Ativo' : 'Inativo' }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <h2 style="font-size: 1.1rem; margin-bottom: 14px;">Horarios desta linha</h2>
      <StateBox
        v-if="horarios.length === 0"
        type="empty"
        title="Nenhum horario cadastrado"
        text="Cadastre horarios de saida e chegada para esta linha."
      />
      <div v-else class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>Saida</th>
              <th>Chegada</th>
              <th>Dia da semana</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="h in horarios" :key="h.id">
              <td>{{ h.horarioSaida }}</td>
              <td>{{ h.horarioChegada }}</td>
              <td><span class="badge badge-sky">{{ h.diaSemana }}</span></td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>
  </div>
</template>
