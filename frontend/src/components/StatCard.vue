<template>
  <div class="stat-card">
    <div class="stat-card__label">{{ label }}</div>
    <div class="stat-card__value">{{ value }}</div>
  </div>
</template>

<script setup>
defineProps({
  label: {
    type: String,
    required: true
  },
  value: {
    type: [Number, String],
    required: true
  }
})
</script>

<style scoped>
.stat-card {
  padding: 20px 28px;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.22) 0%, rgba(255, 255, 255, 0.12) 100%);
  border-radius: 20px;
  border: 2px solid rgba(255, 255, 255, 0.35);
  box-shadow: 
    0 8px 25px rgba(0, 0, 0, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  min-width: 240px;
  flex: 1;
}

.stat-card__label {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.95);
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 1px;
  line-height: 1.3;
}

.stat-card__value {
  font-size: 52px;
  font-weight: 900;
  color: #ffffff;
  text-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.35),
    0 2px 4px rgba(0, 0, 0, 0.25);
  line-height: 1;
  letter-spacing: -2px;
  margin-left: auto;
}
</style>
