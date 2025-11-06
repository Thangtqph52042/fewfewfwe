
<script setup>
import { ref, onMounted } from 'vue'

const message = ref('Đang tải...')

// onMounted(async () => {
//   const res = await fetch('http://localhost:8080/api/test')
//   message.value = await res.text()
// })
</script>

<template>
  <router-view />
</template>


