<script setup>
import ToastContainer from './components/ToastContainer.vue'
</script>

<template>
  <div class="app-layout">
    <aside class="sidebar">
      <div class="sidebar__brand">
        <span class="sidebar__brand-icon">🚌</span>
        <span>Transporte Pub.</span>
      </div>
      <nav class="sidebar__nav">
        <RouterLink to="/" class="sidebar__link">
          <span class="sidebar__icon">🏠</span> Inicio
        </RouterLink>
        <RouterLink to="/linhas" class="sidebar__link">
          <span class="sidebar__icon">🛣️</span> Linhas
        </RouterLink>
        <RouterLink to="/onibus" class="sidebar__link">
          <span class="sidebar__icon">🚍</span> Onibus
        </RouterLink>
        <RouterLink to="/horarios" class="sidebar__link">
          <span class="sidebar__icon">🕒</span> Horarios
        </RouterLink>
      </nav>
    </aside>

    <main class="main-content">
      <RouterView />
    </main>

    <ToastContainer />
  </div>
</template>
