<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import horarioService from '../../services/horarioService'
import linhaService from '../../services/linhaService'
import { useToast } from '../../composables/useToast'
import StateBox from '../../components/StateBox.vue'
import ConfirmModal from '../../components/ConfirmModal.vue'

const router = useRouter()
const toast = useToast()

const status = ref('loading')
const lista = ref([])
const linhas = ref([])

const filtroLinha = ref('todas')
const filtroDia = ref('todos')
const ordenacao = ref({ campo: 'horarioSaida', direcao: 'asc' })

const itemParaExcluir = ref(null)
const excluindo = ref(false)

const diasSemana = ['SEG-SEX', 'SAB', 'DOM']

const badgeDia = {
  'SEG-SEX': 'badge-sky',
  SAB: 'badge-orange',
  DOM: 'badge-green',
}

async function carregar() {
  status.value = 'loading'
  try {
    const [horariosRes, linhasRes] = await Promise.all([
      horarioService.listar(),
      linhaService.listar(),
    ])
    lista.value = horariosRes.data
    linhas.value = linhasRes.data
    status.value = 'success'
  } catch (e) {
    status.value = 'error'
  }
}

onMounted(carregar)

function ordenarPor(campo) {
  if (ordenacao.value.campo === campo) {
    ordenacao.value.direcao = ordenacao.value.direcao === 'asc' ? 'desc' : 'asc'
  } else {
    ordenacao.value = { campo, direcao: 'asc' }
  }
}

const listaFiltrada = computed(() => {
  let dados = [...lista.value]

  if (filtroLinha.value !== 'todas') {
    dados = dados.filter((h) => String(h.linhaId) === String(filtroLinha.value))
  }
  if (filtroDia.value !== 'todos') {
    dados = dados.filter((h) => h.diaSemana === filtroDia.value)
  }

  const { campo, direcao } = ordenacao.value
  dados.sort((a, b) => {
    let va = a[campo]
    let vb = b[campo]
    if (typeof va === 'string') va = va.toLowerCase()
    if (typeof vb === 'string') vb = vb.toLowerCase()
    if (va < vb) return direcao === 'asc' ? -1 : 1
    if (va > vb) return direcao === 'asc' ? 1 : -1
    return 0
  })

  return dados
})

function sortIcon(campo) {
  if (ordenacao.value.campo !== campo) return ''
  return ordenacao.value.direcao === 'asc' ? '▲' : '▼'
}

function pedirExclusao(item) {
  itemParaExcluir.value = item
}

async function confirmarExclusao() {
  if (!itemParaExcluir.value) return
  excluindo.value = true
  try {
    await horarioService.deletar(itemParaExcluir.value.id)
    lista.value = lista.value.filter((h) => h.id !== itemParaExcluir.value.id)
    toast.success('Horario removido com sucesso.')
  } catch (e) {
    toast.error('Nao foi possivel excluir o horario.')
  } finally {
    excluindo.value = false
    itemParaExcluir.value = null
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-header__title">Horarios</h1>
        <p class="page-header__subtitle">Horarios de saida e chegada das linhas</p>
      </div>
      <button class="btn btn-primary" @click="router.push('/horarios/novo')">
        + Novo horario
      </button>
    </div>

    <StateBox v-if="status === 'loading'" type="loading" title="Carregando horarios..." />

    <StateBox
      v-else-if="status === 'error'"
      type="error"
      title="Erro ao carregar horarios"
      text="Nao foi possivel conectar ao servidor. Verifique se o backend esta em execucao."
      @retry="carregar"
    />

    <template v-else>
      <div class="filters-bar">
        <select v-model="filtroLinha">
          <option value="todas">Todas as linhas</option>
          <option v-for="l in linhas" :key="l.id" :value="l.id">
            {{ l.numero }} - {{ l.nome }}
          </option>
        </select>
        <select v-model="filtroDia">
          <option value="todos">Todos os dias</option>
          <option v-for="d in diasSemana" :key="d" :value="d">{{ d }}</option>
        </select>
      </div>

      <StateBox
        v-if="listaFiltrada.length === 0"
        type="empty"
        title="Nenhum horario encontrado"
        text="Ajuste os filtros ou cadastre um novo horario para comecar."
      />

      <div v-else class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th class="sortable" @click="ordenarPor('horarioSaida')">Saida {{ sortIcon('horarioSaida') }}</th>
              <th class="sortable" @click="ordenarPor('horarioChegada')">Chegada {{ sortIcon('horarioChegada') }}</th>
              <th class="sortable" @click="ordenarPor('diaSemana')">Dia {{ sortIcon('diaSemana') }}</th>
              <th>Linha</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in listaFiltrada" :key="item.id">
              <td>{{ item.horarioSaida }}</td>
              <td>{{ item.horarioChegada }}</td>
              <td><span :class="['badge', badgeDia[item.diaSemana] || 'badge-gray']">{{ item.diaSemana }}</span></td>
              <td><span class="badge badge-sky">{{ item.linhaNome || '—' }}</span></td>
              <td>
                <div class="table-actions">
                  <button class="btn btn-secondary btn-sm" @click="router.push(`/horarios/${item.id}/editar`)">
                    Editar
                  </button>
                  <button class="btn btn-danger btn-sm" @click="pedirExclusao(item)">
                    Excluir
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>

    <ConfirmModal
      v-if="itemParaExcluir"
      title="Excluir horario"
      message="Tem certeza que deseja excluir este horario? Esta acao nao pode ser desfeita."
      :loading="excluindo"
      @cancel="itemParaExcluir = null"
      @confirm="confirmarExclusao"
    />
  </div>
</template>
