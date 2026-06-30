import apiClient from './apiClient'

const RESOURCE = '/horarios'

export default {
  listar() {
    return apiClient.get(RESOURCE)
  },
  buscarPorId(id) {
    return apiClient.get(`${RESOURCE}/${id}`)
  },
  listarPorLinha(linhaId) {
    return apiClient.get(`${RESOURCE}/linha/${linhaId}`)
  },
  listarPorDia(diaSemana) {
    return apiClient.get(`${RESOURCE}/dia/${diaSemana}`)
  },
  criar(horario) {
    return apiClient.post(RESOURCE, horario)
  },
  atualizar(id, horario) {
    return apiClient.put(`${RESOURCE}/${id}`, horario)
  },
  deletar(id) {
    return apiClient.delete(`${RESOURCE}/${id}`)
  },
}
