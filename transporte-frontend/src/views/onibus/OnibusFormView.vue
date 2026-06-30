<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import onibusService from '../../services/onibusService'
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

const form = reactive({
  placa: '',
  capacidade: 40,
  modelo: '',
  anoFabricacao: new Date().getFullYear(),
  ativo: true,
  linhaId: '',
})

const erros = reactive({
  placa: '',
  capacidade: '',
  modelo: '',
  anoFabricacao: '',
  linhaId: '',
})

async function carregar() {
  status.value = 'loading'
  try {
    const linhasRes = await linhaService.listar()
    linhas.value = linhasRes.data

    if (isEdicao.value) {
      const { data } = await onibusService.buscarPorId(id.value)
      form.placa = data.placa
      form.capacidade = data.capacidade
      form.modelo = data.modelo
      form.anoFabricacao = data.anoFabricacao
      form.ativo = data.ativo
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
  erros.placa = ''
  erros.capacidade = ''
  erros.modelo = ''
  erros.anoFabricacao = ''
  erros.linhaId = ''

  if (!form.placa.trim()) {
    erros.placa = 'Informe a placa do onibus.'
    valido = false
  }
  if (!form.modelo.trim()) {
    erros.modelo = 'Informe o modelo do onibus.'
    valido = false
  }
  if (!form.capacidade || form.capacidade <= 0) {
    erros.capacidade = 'Informe uma capacidade valida.'
    valido = false
  }
  if (!form.anoFabricacao || form.anoFabricacao < 1900) {
    erros.anoFabricacao = 'Informe um ano valido.'
    valido = false
  }
  if (!form.linhaId) {
    erros.linhaId = 'Selecione a linha deste onibus.'
    valido = false
  }
  return valido
}

async function salvar() {
  if (!validar()) return

  const payload = {
    placa: form.placa,
    capacidade: Number(form.capacidade),
    modelo: form.modelo,
    anoFabricacao: Number(form.anoFabricacao),
    ativo: form.ativo,
    linhaId: Number(form.linhaId),
  }

  salvando.value = true
  try {
    if (isEdicao.value) {
      await onibusService.atualizar(id.value, payload)
      toast.success('Onibus atualizado com sucesso.')
    } else {
      await onibusService.criar(payload)
      toast.success('Onibus cadastrado com sucesso.')
    }
    router.push('/onibus')
  } catch (e) {
    const msg = e?.response?.data?.mensagem || 'Erro ao salvar o onibus.'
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
        <h1 class="page-header__title">{{ isEdicao ? 'Editar onibus' : 'Novo onibus' }}</h1>
        <p class="page-header__subtitle">
          {{ isEdicao ? 'Atualize os dados do veiculo' : 'Cadastre um novo veiculo na frota' }}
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
          <label for="placa">Placa *</label>
          <input
            id="placa"
            v-model="form.placa"
            type="text"
            placeholder="Ex: ABC-1234"
            :class="{ 'input-error': erros.placa }"
          />
          <span v-if="erros.placa" class="form-error">{{ erros.placa }}</span>
        </div>

        <div class="form-field">
          <label for="modelo">Modelo *</label>
          <input
            id="modelo"
            v-model="form.modelo"
            type="text"
            placeholder="Ex: Volvo B270F"
            :class="{ 'input-error': erros.modelo }"
          />
          <span v-if="erros.modelo" class="form-error">{{ erros.modelo }}</span>
        </div>

        <div class="form-field">
          <label for="capacidade">Capacidade (lugares) *</label>
          <input
            id="capacidade"
            v-model.number="form.capacidade"
            type="number"
            min="1"
            :class="{ 'input-error': erros.capacidade }"
          />
          <span v-if="erros.capacidade" class="form-error">{{ erros.capacidade }}</span>
        </div>

        <div class="form-field">
          <label for="ano">Ano de fabricacao *</label>
          <input
            id="ano"
            v-model.number="form.anoFabricacao"
            type="number"
            min="1900"
            :class="{ 'input-error': erros.anoFabricacao }"
          />
          <span v-if="erros.anoFabricacao" class="form-error">{{ erros.anoFabricacao }}</span>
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

        <div class="form-field form-field--full checkbox-field">
          <input id="ativo" v-model="form.ativo" type="checkbox" />
          <label for="ativo" style="margin: 0;">Onibus ativo</label>
        </div>
      </div>

      <div class="form-actions">
        <button type="button" class="btn btn-secondary" @click="router.push('/onibus')">
          Cancelar
        </button>
        <button type="submit" class="btn btn-primary" :disabled="salvando">
          {{ salvando ? 'Salvando...' : 'Salvar onibus' }}
        </button>
      </div>
    </form>
  </div>
</template>
