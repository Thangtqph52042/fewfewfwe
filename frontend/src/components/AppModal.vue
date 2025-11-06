<template>
  <div v-if="isVisible" class="app-modal-overlay" @click.self="cancel">
    <div class="app-modal-content">
      <h3 class="app-modal-title">{{ modalTitle }}</h3>
      <p class="app-modal-message">{{ modalMessage }}</p>
      <div class="app-modal-actions">
        <button v-if="isConfirmDialog" @click="cancel" class="btn btn-secondary">Hủy</button>
        <button @click="confirm" class="btn btn-primary">{{ isConfirmDialog ? 'Đồng ý' : 'OK' }}</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';

const isVisible = ref(false);
const modalTitle = ref('Thông báo');
const modalMessage = ref('');
const isConfirmDialog = ref(false)
let resolvePromise;

const props = defineProps({
  title: {
    type: String,
    default: 'Thông báo'
  },
  message: {
    type: String,
    default: 'Một thông báo từ ứng dụng của bạn.'
  },
  isConfirm: {
    type: Boolean,
    default: false
  }
});

const show = (options = {}) => {
  // Cập nhật các biến nội bộ từ options
  modalTitle.value = options.title || 'Thông báo';
  modalMessage.value = options.message || '';
  isConfirmDialog.value = options.isConfirm || false;
  
  isVisible.value = true;
  return new Promise(resolve => {
    resolvePromise = resolve;
  });
};
const confirm = () => {
  isVisible.value = false;
  resolvePromise(true);
};

const cancel = () => {
  isVisible.value = false;
  resolvePromise(false);
};

defineExpose({ show });
</script>

<style scoped>
/* (Style của bạn đã đúng, không cần thay đổi) */
.app-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}
.app-modal-content {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  padding: 30px;
  width: 90%;
  max-width: 400px;
  text-align: center;
  animation: fadeIn 0.3s ease-out;
}
.app-modal-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: #333;
  margin-bottom: 15px;
}
.app-modal-message {
  font-size: 1rem;
  color: #555;
  line-height: 1.5;
  margin-bottom: 25px;
}
.app-modal-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
}
.btn {
  padding: 10px 25px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s ease;
  font-size: 1rem;
  border: none;
}
.btn-primary {
  background-color: #2563eb;
  color: white;
}
.btn-primary:hover {
  background-color: #1d4ed8;
}
.btn-secondary {
  background-color: #ff5555;
  color: #ffffff;
}
.btn-secondary:hover {
  background-color: #ff0000;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>