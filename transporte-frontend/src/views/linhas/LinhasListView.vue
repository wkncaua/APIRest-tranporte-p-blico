<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import linhaService from '../../services/linhaService'
import { useToast } from '../../composables/useToast'
import StateBox from '../../components/StateBox.vue'
import ConfirmModal from '../../components/ConfirmModal.vue'

const router = useRouter()
const toast = useToast()

const status = ref('loading') // loading | success | error
const linhas = ref([])

const busca = ref('')
const filtroStatus = ref('todas') // todas | ativas | inativas
const ordenacao = ref({ campo: 'numero', direcao: 'asc' })

const linhaParaExcluir = ref(null)
const excluindo = ref(false)

async function carregar() {
  status.value = 'loading'
  try {
    const { data } = await linhaService.listar()
    linhas.value = data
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

const linhasFiltradas = computed(() => {
  let lista = [...linhas.value]

  if (busca.value.trim()) {
    const termo = busca.value.trim().toLowerCase()
    lista = lista.filter(
      (l) =>
        l.numero.toLowerCase().includes(termo) ||
        l.nome.toLowerCase().includes(termo) ||
        l.origem.toLowerCase().includes(termo) ||
        l.destino.toLowerCase().includes(termo)
    )
  }

  if (filtroStatus.value === 'ativas') {
    lista = lista.filter((l) => l.ativa)
  } else if (filtroStatus.value === 'inativas') {
    lista = lista.filter((l) => !l.ativa)
  }

  const { campo, direcao } = ordenacao.value
  lista.sort((a, b) => {
    let va = a[campo]
    let vb = b[campo]
    if (typeof va === 'string') va = va.toLowerCase()
    if (typeof vb === 'string') vb = vb.toLowerCase()
    if (va < vb) return direcao === 'asc' ? -1 : 1
    if (va > vb) return direcao === 'asc' ? 1 : -1
    return 0
  })

  return lista
})

function sortIcon(campo) {
  if (ordenacao.value.campo !== campo) return ''
  return ordenacao.value.direcao === 'asc' ? '▲' : '▼'
}

function pedirExclusao(linha) {
  linhaParaExcluir.value = linha
}

async function confirmarExclusao() {
  if (!linhaParaExcluir.value) return
  excluindo.value = true
  try {
    await linhaService.deletar(linhaParaExcluir.value.id)
    linhas.value = linhas.value.filter((l) => l.id !== linhaParaExcluir.value.id)
    toast.success(`Linha ${linhaParaExcluir.value.numero} removida com sucesso.`)
  } catch (e) {
    toast.error('Nao foi possivel excluir a linha. Verifique se ha onibus ou horarios vinculados.')
  } finally {
    excluindo.value = false
    linhaParaExcluir.value = null
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-header__title">Linhas</h1>
        <p class="page-header__subtitle">Linhas de onibus cadastradas no sistema</p>
      </div>
      <button class="btn btn-primary" @click="router.push('/linhas/novo')">
        + Nova linha
      </button>
    </div>

    <StateBox
      v-if="status === 'loading'"
      type="loading"
      title="Carregando linhas..."
    />

    <StateBox
      v-else-if="status === 'error'"
      type="error"
      title="Erro ao carregar linhas"
      text="Nao foi possivel conectar ao servidor. Verifique se o backend esta em execucao."
      @retry="carregar"
    />

    <template v-else>
      <div class="filters-bar">
        <input
          v-model="busca"
          type="text"
          placeholder="Buscar por numero, nome, origem ou destino..."
        />
        <select v-model="filtroStatus">
          <option value="todas">Todas as linhas</option>
          <option value="ativas">Somente ativas</option>
          <option value="inativas">Somente inativas</option>
        </select>
      </div>

      <StateBox
        v-if="linhasFiltradas.length === 0"
        type="empty"
        title="Nenhuma linha encontrada"
        text="Ajuste os filtros ou cadastre uma nova linha para comecar."
      />

      <div v-else class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th class="sortable" @click="ordenarPor('numero')">Numero {{ sortIcon('numero') }}</th>
              <th class="sortable" @click="ordenarPor('nome')">Nome {{ sortIcon('nome') }}</th>
              <th>Origem</th>
              <th>Destino</th>
              <th class="sortable" @click="ordenarPor('ativa')">Status {{ sortIcon('ativa') }}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="linha in linhasFiltradas" :key="linha.id">
              <td><span class="line-plate">{{ linha.numero }}</span></td>
              <td>{{ linha.nome }}</td>
              <td>{{ linha.origem }}</td>
              <td>{{ linha.destino }}</td>
              <td>
                <span :class="['badge', linha.ativa ? 'badge-green' : 'badge-gray']">
                  {{ linha.ativa ? 'Ativa' : 'Inativa' }}
                </span>
              </td>
              <td>
                <div class="table-actions">
                  <button class="btn btn-secondary btn-sm" @click="router.push(`/linhas/${linha.id}`)">
                    Ver
                  </button>
                  <button class="btn btn-secondary btn-sm" @click="router.push(`/linhas/${linha.id}/editar`)">
                    Editar
                  </button>
                  <button class="btn btn-danger btn-sm" @click="pedirExclusao(linha)">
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
      v-if="linhaParaExcluir"
      title="Excluir linha"
      :message="`Tem certeza que deseja excluir a linha ${linhaParaExcluir.numero} - ${linhaParaExcluir.nome}? Esta acao nao pode ser desfeita.`"
      :loading="excluindo"
      @cancel="linhaParaExcluir = null"
      @confirm="confirmarExclusao"
    />
  </div>
</template>
