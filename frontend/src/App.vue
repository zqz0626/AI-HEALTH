<template>
  <div id="app">
    <router-view v-slot="{ Component }">
      <keep-alive include="Analysis">
        <component :is="Component" />
      </keep-alive>
    </router-view>
  </div>
</template>

<script setup>
import { ref } from 'vue'
</script>
