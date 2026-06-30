import { createRouter, createWebHistory } from 'vue-router'

import HomeView from '../views/HomeView.vue'

import LinhasListView from '../views/linhas/LinhasListView.vue'
import LinhaFormView from '../views/linhas/LinhaFormView.vue'
import LinhaDetalheView from '../views/linhas/LinhaDetalheView.vue'

import OnibusListView from '../views/onibus/OnibusListView.vue'
import OnibusFormView from '../views/onibus/OnibusFormView.vue'
import OnibusDetalheView from '../views/onibus/OnibusDetalheView.vue'

import HorariosListView from '../views/horarios/HorariosListView.vue'
import HorarioFormView from '../views/horarios/HorarioFormView.vue'

const routes = [
  { path: '/', name: 'home', component: HomeView },

  // Linhas
  { path: '/linhas', name: 'linhas-lista', component: LinhasListView },
  { path: '/linhas/novo', name: 'linhas-novo', component: LinhaFormView },
  { path: '/linhas/:id/editar', name: 'linhas-editar', component: LinhaFormView, props: true },
  { path: '/linhas/:id', name: 'linhas-detalhe', component: LinhaDetalheView, props: true },

  // Onibus
  { path: '/onibus', name: 'onibus-lista', component: OnibusListView },
  { path: '/onibus/novo', name: 'onibus-novo', component: OnibusFormView },
  { path: '/onibus/:id/editar', name: 'onibus-editar', component: OnibusFormView, props: true },
  { path: '/onibus/:id', name: 'onibus-detalhe', component: OnibusDetalheView, props: true },

  // Horarios
  { path: '/horarios', name: 'horarios-lista', component: HorariosListView },
  { path: '/horarios/novo', name: 'horarios-novo', component: HorarioFormView },
  { path: '/horarios/:id/editar', name: 'horarios-editar', component: HorarioFormView, props: true },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
