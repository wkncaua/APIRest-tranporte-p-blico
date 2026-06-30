import apiClient from './apiClient'

const RESOURCE = '/onibus'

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
  criar(onibus) {
    return apiClient.post(RESOURCE, onibus)
  },
  atualizar(id, onibus) {
    return apiClient.put(`${RESOURCE}/${id}`, onibus)
  },
  deletar(id) {
    return apiClient.delete(`${RESOURCE}/${id}`)
  },
}
