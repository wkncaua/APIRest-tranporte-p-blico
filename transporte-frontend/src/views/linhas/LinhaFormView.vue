<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import linhaService from '../../services/linhaService'
import { useToast } from '../../composables/useToast'
import StateBox from '../../components/StateBox.vue'

const router = useRouter()
const route = useRoute()
const toast = useToast()

const id = computed(() => route.params.id)
const isEdicao = computed(() => !!id.value)

const status = ref(isEdicao.value ? 'loading' : 'success')
const salvando = ref(false)

const form = reactive({
  numero: '',
  nome: '',
  origem: '',
  destino: '',
  ativa: true,
})

const erros = reactive({
  numero: '',
  nome: '',
  origem: '',
  destino: '',
})

async function carregar() {
  if (!isEdicao.value) return
  status.value = 'loading'
  try {
    const { data } = await linhaService.buscarPorId(id.value)
    form.numero = data.numero
    form.nome = data.nome
    form.origem = data.origem
    form.destino = data.destino
    form.ativa = data.ativa
    status.value = 'success'
  } catch (e) {
    status.value = 'error'
  }
}

onMounted(carregar)

function validar() {
  let valido = true
  erros.numero = ''
  erros.nome = ''
  erros.origem = ''
  erros.destino = ''

  if (!form.numero.trim()) {
    erros.numero = 'Informe o numero da linha.'
    valido = false
  }
  if (!form.nome.trim()) {
    erros.nome = 'Informe o nome da linha.'
    valido = false
  }
  if (!form.origem.trim()) {
    erros.origem = 'Informe a origem.'
    valido = false
  }
  if (!form.destino.trim()) {
    erros.destino = 'Informe o destino.'
    valido = false
  }
  return valido
}

async function salvar() {
  if (!validar()) return

  salvando.value = true
  try {
    if (isEdicao.value) {
      await linhaService.atualizar(id.value, form)
      toast.success('Linha atualizada com sucesso.')
    } else {
      await linhaService.criar(form)
      toast.success('Linha criada com sucesso.')
    }
    router.push('/linhas')
  } catch (e) {
    const msg = e?.response?.data?.mensagem || 'Erro ao salvar a linha.'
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
        <h1 class="page-header__title">{{ isEdicao ? 'Editar linha' : 'Nova linha' }}</h1>
        <p class="page-header__subtitle">
          {{ isEdicao ? 'Atualize os dados da linha selecionada' : 'Cadastre uma nova linha de onibus' }}
        </p>
      </div>
    </div>

    <StateBox v-if="status === 'loading'" type="loading" title="Carregando dados da linha..." />

    <StateBox
      v-else-if="status === 'error'"
      type="error"
      title="Erro ao carregar linha"
      text="Nao foi possivel buscar os dados desta linha."
      @retry="carregar"
    />

    <form v-else class="card card-padded" @submit.prevent="salvar">
      <div class="form-grid">
        <div class="form-field">
          <label for="numero">Numero da linha *</label>
          <input
            id="numero"
            v-model="form.numero"
            type="text"
            placeholder="Ex: 101"
            :class="{ 'input-error': erros.numero }"
          />
          <span v-if="erros.numero" class="form-error">{{ erros.numero }}</span>
        </div>

        <div class="form-field">
          <label for="nome">Nome da linha *</label>
          <input
            id="nome"
            v-model="form.nome"
            type="text"
            placeholder="Ex: Centro / Aeroporto"
            :class="{ 'input-error': erros.nome }"
          />
          <span v-if="erros.nome" class="form-error">{{ erros.nome }}</span>
        </div>

        <div class="form-field">
          <label for="origem">Origem *</label>
          <input
            id="origem"
            v-model="form.origem"
            type="text"
            placeholder="Ex: Terminal Central"
            :class="{ 'input-error': erros.origem }"
          />
          <span v-if="erros.origem" class="form-error">{{ erros.origem }}</span>
        </div>

        <div class="form-field">
          <label for="destino">Destino *</label>
          <input
            id="destino"
            v-model="form.destino"
            type="text"
            placeholder="Ex: Aeroporto Internacional"
            :class="{ 'input-error': erros.destino }"
          />
          <span v-if="erros.destino" class="form-error">{{ erros.destino }}</span>
        </div>

        <div class="form-field form-field--full checkbox-field">
          <input id="ativa" v-model="form.ativa" type="checkbox" />
          <label for="ativa" style="margin: 0;">Linha ativa</label>
        </div>
      </div>

      <div class="form-actions">
        <button type="button" class="btn btn-secondary" @click="router.push('/linhas')">
          Cancelar
        </button>
        <button type="submit" class="btn btn-primary" :disabled="salvando">
          {{ salvando ? 'Salvando...' : 'Salvar linha' }}
        </button>
      </div>
    </form>
  </div>
</template>
