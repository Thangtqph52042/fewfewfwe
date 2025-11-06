<template>
  <div class="color-add-page">
    <header class="page-header">
      <h1>Chỉnh sửa màu sắc</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="cancel">Hủy</button>
        <button class="btn btn-primary" @click="saveColor">Lưu thay đổi</button>
      </div>
    </header>

    <div class="main-content">
      <div class="form-column">
        <div class="card">
          <div class="card-header">
            <h3>Thông tin màu sắc</h3>
          </div>
          <div class="card-body">
            <div class="form-group">
              <label for="colorName">Tên màu</label>
              <input type="text" id="colorName" v-model="colorData.name" placeholder="Ví dụ: Đen,... " />
            </div>
            <div class="form-group">
              <label for="colorCode">Mã màu</label>
              <div class="color-picker-wrapper">
                <input type="color" id="colorCode" v-model="colorData.code" class="color-picker-input"/>
                <input type="text" v-model="colorData.code" class="color-code-text" @input="colorData.code = $event.target.value.toUpperCase()" />
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="preview-column">
        <div class="card">
          <div class="card-header">
            <h3>Xem trước hiển thị</h3>
          </div>
          <div class="card-body">
            <div class="preview-area">
              <div class="color-tag-preview" :class="{ 'light-text': isColorDark(colorData.code) }" :style="{ backgroundColor: colorData.code, borderColor: colorData.code }">
                <span class="color-dot-preview" :style="{ backgroundColor: colorData.code }"></span>
                <span>{{ colorData.name || 'Tên màu' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue';
// 1. Import lại useRoute
import { useRouter, useRoute } from 'vue-router';
import colorService from '@/services/ColorService.js';

// 2. Lấy router và route instance
const router = useRouter();
const route = useRoute();

// 3. Lấy ID trực tiếp từ tham số của URL
const colorId = route.params.id;

// --- STATE ---
const colorData = reactive({
    name: '',
    code: '#FFFFFF',
});

// --- METHODS ---
onMounted(async () => {
    // Kiểm tra xem colorId có tồn tại không trước khi gọi API
    if (colorId) {
        try {
            // 4. Dùng biến colorId đã lấy được
            const response = await colorService.getColorById(colorId);
            colorData.name = response.data.name;
            colorData.code = response.data.code;
        } catch (error) {
            console.error('Lỗi khi lấy thông tin màu:', error);
            alert('Không thể tải dữ liệu màu để chỉnh sửa.');
        }
    } else {
        alert('Không tìm thấy ID của màu để chỉnh sửa.');
        router.push({ name: 'ColorList' }); // Chuyển về trang danh sách nếu không có ID
    }
});

const saveColor = async () => {
    if (!colorData.name || !colorData.name.trim()) {
        alert('Vui lòng nhập tên màu!');
        return;
    }

    try {
        // 5. Dùng biến colorId ở đây nữa
        await colorService.updateColor(colorId, colorData);
        alert(`Đã cập nhật màu "${colorData.name}" thành công!`);
        router.push({ name: 'ColorList' });

    } catch (error) {
        console.error('Lỗi khi cập nhật màu:', error);
        alert('Đã xảy ra lỗi khi cố gắng cập nhật. Vui lòng thử lại.');
    }
};

const cancel = () => {
    router.push({ name: 'ColorList' });
};

// --- HELPERS --- (Giữ nguyên)
const isColorDark = (hexColor) => {
    if (!hexColor) return false;
    const hex = hexColor.replace('#', '');
    if (hex.length < 6) return false;
    const r = parseInt(hex.substring(0, 2), 16);
    const g = parseInt(hex.substring(2, 4), 16);
    const b = parseInt(hex.substring(4, 6), 16);
    const luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
    return luminance < 0.5;
}
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

/* ... (Copy toàn bộ CSS từ ColorAdd.vue vào đây) ... */
.color-add-page {
  font-family: 'Roboto', sans-serif;
  background-color: #f3f4f6;
  padding: 24px;
  color: #1f2937;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 700;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.btn {
  padding: 10px 16px;
  border-radius: 6px;
  border: 1px solid transparent;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary {
  background-color: #4f46e5;
  color: white;
}
.btn-primary:hover {
  background-color: #4338ca;
}

.btn-secondary {
  background-color: white;
  border-color: #d1d5db;
  color: #374151;
}
.btn-secondary:hover {
  background-color: #f9fafb;
}

.main-content {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  align-items: start;
}

.card {
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 1px 3px 0 rgb(0 0 0 / 0.1), 0 1px 2px -1px rgb(0 0 0 / 0.1);
  overflow: hidden;
}

.card-header {
  padding: 16px;
  border-bottom: 1px solid #e5e7eb;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 500;
}

.card-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 24px;
}

.form-group label {
  display: block;
  font-weight: 500;
  margin-bottom: 8px;
  font-size: 14px;
}

.form-group input[type="text"] {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
}
.form-group input[type="text"]:focus {
    outline: none;
    border-color: #4f46e5;
    box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
}

.color-picker-wrapper {
    display: flex;
    align-items: center;
    border-radius: 6px;
    padding: 4px 10px; 
    gap: 8px; 
    transition: all 0.2s;
}
.color-picker-wrapper:focus-within {
    border-color: #4f46e5;
    box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
}

.color-picker-input {
    -webkit-appearance: none;
    -moz-appearance: none;
    appearance: none;
    width: 40px;
    height: 40px;
    background-color: transparent;
    border: none;
    cursor: pointer;
}
.color-picker-input::-webkit-color-swatch {
    border: 1px solid #e5e7eb;
}
.color-picker-input::-moz-color-swatch {
    border: 1px solid #e5e7eb;
}

.color-code-text {
    border: none;
    outline: none;
    font-size: 14px;
    padding: 0; 
    flex-grow: 1;
    font-family: monospace;
    background: none;
}

.preview-area {
    background-color: #f9fafb;
    border-radius: 6px;
    padding: 24px;
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100px;
    margin-bottom: 24px;
}

.color-tag-preview {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 6px 12px;
    border-radius: 9999px;
    font-size: 14px;
    font-weight: 500;
    transition: all 0.2s;
    border: 1px solid;
    color: #374151;
}

.color-tag-preview.light-text {
    color: #ffffff;
}

.color-dot-preview {
    width: 16px;
    height: 16px;
    border-radius: 50%;
    border: 1px solid rgba(0,0,0,0.1);
}
</style>