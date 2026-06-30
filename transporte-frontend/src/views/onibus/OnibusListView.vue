<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import onibusService from '../../services/onibusService'
import linhaService from '../../services/linhaService'
import { useToast } from '../../composables/useToast'
import StateBox from '../../components/StateBox.vue'
import ConfirmModal from '../../components/ConfirmModal.vue'

const router = useRouter()
const toast = useToast()

const status = ref('loading')
const lista = ref([])
const linhas = ref([])

const busca = ref('')
const filtroLinha = ref('todas')
const ordenacao = ref({ campo: 'placa', direcao: 'asc' })

const itemParaExcluir = ref(null)
const excluindo = ref(false)

async function carregar() {
  status.value = 'loading'
  try {
    const [onibusRes, linhasRes] = await Promise.all([
      onibusService.listar(),
      linhaService.listar(),
    ])
    lista.value = onibusRes.data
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

  if (busca.value.trim()) {
    const termo = busca.value.trim().toLowerCase()
    dados = dados.filter(
      (o) =>
        o.placa.toLowerCase().includes(termo) ||
        o.modelo.toLowerCase().includes(termo)
    )
  }

  if (filtroLinha.value !== 'todas') {
    dados = dados.filter((o) => String(o.linhaId) === String(filtroLinha.value))
  }

  const { campo, direcao } = ordenacao.value
  dados.sort((a, b) => {
    let va = a[campo]
    let vb = b[campo]
    if (typeof va === 'string') va = va.toLowerCase()
    if (typeof vb === 'string') vb = vb.toLowerCase()
    if (va === undefined || va === null) va = ''
    if (vb === undefined || vb === null) vb = ''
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
    await onibusService.deletar(itemParaExcluir.value.id)
    lista.value = lista.value.filter((o) => o.id !== itemParaExcluir.value.id)
    toast.success(`Onibus ${itemParaExcluir.value.placa} removido com sucesso.`)
  } catch (e) {
    toast.error('Nao foi possivel excluir o onibus.')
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
        <h1 class="page-header__title">Onibus</h1>
        <p class="page-header__subtitle">Frota de veiculos cadastrados</p>
      </div>
      <button class="btn btn-primary" @click="router.push('/onibus/novo')">
        + Novo onibus
      </button>
    </div>

    <StateBox v-if="status === 'loading'" type="loading" title="Carregando onibus..." />

    <StateBox
      v-else-if="status === 'error'"
      type="error"
      title="Erro ao carregar onibus"
      text="Nao foi possivel conectar ao servidor. Verifique se o backend esta em execucao."
      @retry="carregar"
    />

    <template v-else>
      <div class="filters-bar">
        <input v-model="busca" type="text" placeholder="Buscar por placa ou modelo..." />
        <select v-model="filtroLinha">
          <option value="todas">Todas as linhas</option>
          <option v-for="l in linhas" :key="l.id" :value="l.id">
            {{ l.numero }} - {{ l.nome }}
          </option>
        </select>
      </div>

      <StateBox
        v-if="listaFiltrada.length === 0"
        type="empty"
        title="Nenhum onibus encontrado"
        text="Ajuste os filtros ou cadastre um novo onibus para comecar."
      />

      <div v-else class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th class="sortable" @click="ordenarPor('placa')">Placa {{ sortIcon('placa') }}</th>
              <th class="sortable" @click="ordenarPor('modelo')">Modelo {{ sortIcon('modelo') }}</th>
              <th class="sortable" @click="ordenarPor('capacidade')">Capacidade {{ sortIcon('capacidade') }}</th>
              <th class="sortable" @click="ordenarPor('anoFabricacao')">Ano {{ sortIcon('anoFabricacao') }}</th>
              <th>Linha</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in listaFiltrada" :key="item.id">
              <td><strong>{{ item.placa }}</strong></td>
              <td>{{ item.modelo }}</td>
              <td>{{ item.capacidade }} lugares</td>
              <td>{{ item.anoFabricacao }}</td>
              <td>
                <span v-if="item.linhaNome" class="badge badge-sky">{{ item.linhaNome }}</span>
                <span v-else class="badge badge-gray">Sem linha</span>
              </td>
              <td>
                <span :class="['badge', item.ativo ? 'badge-green' : 'badge-gray']">
                  {{ item.ativo ? 'Ativo' : 'Inativo' }}
                </span>
              </td>
              <td>
                <div class="table-actions">
                  <button class="btn btn-secondary btn-sm" @click="router.push(`/onibus/${item.id}`)">
                    Ver
                  </button>
                  <button class="btn btn-secondary btn-sm" @click="router.push(`/onibus/${item.id}/editar`)">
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
      title="Excluir onibus"
      :message="`Tem certeza que deseja excluir o onibus de placa ${itemParaExcluir.placa}? Esta acao nao pode ser desfeita.`"
      :loading="excluindo"
      @cancel="itemParaExcluir = null"
      @confirm="confirmarExclusao"
    />
  </div>
</template>
