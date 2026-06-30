<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import horarioService from '../../services/horarioService'
import linhaService from '../../services/linhaService'
import { useToast } from '../../composables/useToast'
import StateBox from '../../components/StateBox.vue'

const router = useRouter()
const route = useRoute()
const toast = useToast()

const id = computed(() => route.params.id)
const isEdicao = computed(() => !!id.value)

const status = ref('loading')
const salvando = ref(false)
const linhas = ref([])

const diasSemana = ['SEG-SEX', 'SAB', 'DOM']

const form = reactive({
  horarioSaida: '',
  horarioChegada: '',
  diaSemana: 'SEG-SEX',
  linhaId: '',
})

const erros = reactive({
  horarioSaida: '',
  horarioChegada: '',
  diaSemana: '',
  linhaId: '',
})

async function carregar() {
  status.value = 'loading'
  try {
    const linhasRes = await linhaService.listar()
    linhas.value = linhasRes.data

    if (isEdicao.value) {
      const { data } = await horarioService.buscarPorId(id.value)
      form.horarioSaida = data.horarioSaida?.slice(0, 5) || ''
      form.horarioChegada = data.horarioChegada?.slice(0, 5) || ''
      form.diaSemana = data.diaSemana
      form.linhaId = data.linhaId || ''
    }

    status.value = 'success'
  } catch (e) {
    status.value = 'error'
  }
}

onMounted(carregar)

function validar() {
  let valido = true
  erros.horarioSaida = ''
  erros.horarioChegada = ''
  erros.diaSemana = ''
  erros.linhaId = ''

  if (!form.horarioSaida) {
    erros.horarioSaida = 'Informe o horario de saida.'
    valido = false
  }
  if (!form.horarioChegada) {
    erros.horarioChegada = 'Informe o horario de chegada.'
    valido = false
  }
  if (form.horarioSaida && form.horarioChegada && form.horarioChegada <= form.horarioSaida) {
    erros.horarioChegada = 'O horario de chegada deve ser apos o horario de saida.'
    valido = false
  }
  if (!form.diaSemana) {
    erros.diaSemana = 'Selecione o dia da semana.'
    valido = false
  }
  if (!form.linhaId) {
    erros.linhaId = 'Selecione a linha.'
    valido = false
  }
  return valido
}

async function salvar() {
  if (!validar()) return

  const payload = {
    horarioSaida: `${form.horarioSaida}:00`,
    horarioChegada: `${form.horarioChegada}:00`,
    diaSemana: form.diaSemana,
    linhaId: Number(form.linhaId),
  }

  salvando.value = true
  try {
    if (isEdicao.value) {
      await horarioService.atualizar(id.value, payload)
      toast.success('Horario atualizado com sucesso.')
    } else {
      await horarioService.criar(payload)
      toast.success('Horario criado com sucesso.')
    }
    router.push('/horarios')
  } catch (e) {
    const msg = e?.response?.data?.mensagem || 'Erro ao salvar o horario.'
    toast.error(msg)
  } finally {
    salvando.value = false
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-header__title">{{ isEdicao ? 'Editar horario' : 'Novo horario' }}</h1>
        <p class="page-header__subtitle">
          {{ isEdicao ? 'Atualize o horario desta linha' : 'Cadastre um novo horario de operacao' }}
        </p>
      </div>
    </div>

    <StateBox v-if="status === 'loading'" type="loading" title="Carregando dados..." />

    <StateBox
      v-else-if="status === 'error'"
      type="error"
      title="Erro ao carregar dados"
      text="Nao foi possivel buscar as informacoes necessarias."
      @retry="carregar"
    />

    <form v-else class="card card-padded" @submit.prevent="salvar">
      <div class="form-grid">
        <div class="form-field">
          <label for="saida">Horario de saida *</label>
          <input
            id="saida"
            v-model="form.horarioSaida"
            type="time"
            :class="{ 'input-error': erros.horarioSaida }"
          />
          <span v-if="erros.horarioSaida" class="form-error">{{ erros.horarioSaida }}</span>
        </div>

        <div class="form-field">
          <label for="chegada">Horario de chegada *</label>
          <input
            id="chegada"
            v-model="form.horarioChegada"
            type="time"
            :class="{ 'input-error': erros.horarioChegada }"
          />
          <span v-if="erros.horarioChegada" class="form-error">{{ erros.horarioChegada }}</span>
        </div>

        <div class="form-field">
          <label for="dia">Dia da semana *</label>
          <select id="dia" v-model="form.diaSemana" :class="{ 'input-error': erros.diaSemana }">
            <option v-for="d in diasSemana" :key="d" :value="d">{{ d }}</option>
          </select>
          <span v-if="erros.diaSemana" class="form-error">{{ erros.diaSemana }}</span>
        </div>

        <div class="form-field">
          <label for="linha">Linha *</label>
          <select id="linha" v-model="form.linhaId" :class="{ 'input-error': erros.linhaId }">
            <option value="" disabled>Selecione uma linha</option>
            <option v-for="l in linhas" :key="l.id" :value="l.id">
              {{ l.numero }} - {{ l.nome }}
            </option>
          </select>
          <span v-if="erros.linhaId" class="form-error">{{ erros.linhaId }}</span>
        </div>
      </div>

      <div class="form-actions">
        <button type="button" class="btn btn-secondary" @click="router.push('/horarios')">
          Cancelar
        </button>
        <button type="submit" class="btn btn-primary" :disabled="salvando">
          {{ salvando ? 'Salvando...' : 'Salvar horario' }}
        </button>
      </div>
    </form>
  </div>
</template>
