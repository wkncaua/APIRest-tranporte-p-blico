import apiClient from './apiClient'

const RESOURCE = '/linhas'

export default {
  listar() {
    return apiClient.get(RESOURCE)
  },
  listarAtivas() {
    return apiClient.get(`${RESOURCE}/ativas`)
  },
  buscarPorId(id) {
    return apiClient.get(`${RESOURCE}/${id}`)
  },
  criar(linha) {
    return apiClient.post(RESOURCE, linha)
  },
  atualizar(id, linha) {
    return apiClient.put(`${RESOURCE}/${id}`, linha)
  },
  deletar(id) {
    return apiClient.delete(`${RESOURCE}/${id}`)
  },
}
