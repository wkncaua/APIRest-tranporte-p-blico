<script setup>
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-header__title">Sistema de Transporte Publico</h1>
        <p class="page-header__subtitle">
          Gerencie linhas, onibus e horarios da frota em um so lugar.
        </p>
      </div>
    </div>

    <div class="dashboard-grid">
      <RouterLink to="/linhas" class="dashboard-card">
        <div class="dashboard-card__icon dashboard-card__icon--navy">🛣️</div>
        <div class="dashboard-card__title">Linhas</div>
        <div class="dashboard-card__desc">
          Cadastre linhas com numero, nome, origem e destino. Ative ou desative
          conforme a operacao.
        </div>
      </RouterLink>

      <RouterLink to="/onibus" class="dashboard-card">
        <div class="dashboard-card__icon dashboard-card__icon--sky">🚍</div>
        <div class="dashboard-card__title">Onibus</div>
        <div class="dashboard-card__desc">
          Controle a frota: placa, modelo, capacidade e a linha em que cada
          veiculo opera.
        </div>
      </RouterLink>

      <RouterLink to="/horarios" class="dashboard-card">
        <div class="dashboard-card__icon dashboard-card__icon--green">🕒</div>
        <div class="dashboard-card__title">Horarios</div>
        <div class="dashboard-card__desc">
          Defina horarios de saida e chegada de cada linha por dia da semana.
        </div>
      </RouterLink>
    </div>
  </div>
</template>
