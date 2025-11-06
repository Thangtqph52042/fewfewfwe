<template>
  <div class="modal-overlay" @click.self="$emit('close')">
    <div class="modal-content">
      <div class="modal-header">
        <h3>Thư viện ảnh</h3>
        <button class="close-btn" @click="$emit('close')">&times;</button>
      </div>
      <div class="modal-body">
        <div v-if="images.length > 0" class="image-grid">
          <div v-for="image in images" :key="image.id" class="image-item">
            <img :src="image.name" :alt="`Ảnh ${image.id}`">
          </div>
        </div>
        <p v-else>Không có ảnh nào cho biến thể này.</p>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  images: {
    type: Array,
    required: true
  }
});
defineEmits(['close']);
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.7); /* ✨ Làm nền tối hơn một chút */
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
  padding: 1rem; /* Thêm padding để modal không bị dính vào cạnh màn hình */
}

.modal-content {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  width: 100%;
  /* ✨ THAY ĐỔI 1: Tăng chiều rộng tối đa của modal */
  max-width: 1000px; /* Trước đây là 800px */
  max-height: 90vh; /* Tăng chiều cao tối đa */
  overflow-y: auto;
  box-shadow: 0 10px 25px rgba(0,0,0,0.1); /* Thêm bóng đổ đẹp hơn */
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e5e7eb;
  padding-bottom: 1rem;
  margin-bottom: 1.5rem; /* Tăng khoảng cách */
}

.modal-header h3 {
  margin: 0;
  font-size: 1.5rem; /* Tăng cỡ chữ tiêu đề */
  color: #1f2937;
}

.close-btn {
  background: none;
  border: none;
  font-size: 2.5rem; /* Làm nút đóng to hơn */
  cursor: pointer;
  line-height: 1;
  color: #9ca3af;
  transition: color 0.2s;
}
.close-btn:hover {
    color: #1f2937;
}

.image-grid {
  display: grid;
  /* ✨ THAY ĐỔI 2: Thay đổi layout lưới để ảnh to hơn */
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); /* Trước đây là 150px */
  gap: 1.5rem; /* Tăng khoảng cách giữa các ảnh */
}

.image-item img {
  width: 100%;
  /* ✨ THAY ĐỔI 3: Tăng chiều cao của ảnh */
  height: 200px; /* Trước đây là 150px */
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
  transition: transform 0.2s ease-in-out, box-shadow 0.2s ease-in-out;
}

.image-item img:hover {
    transform: scale(1.05); /* Thêm hiệu ứng phóng to khi hover */
    box-shadow: 0 4px 15px rgba(0,0,0,0.1);
}
</style>