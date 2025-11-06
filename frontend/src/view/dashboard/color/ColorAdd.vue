<template>
  <div class="color-add-page">
    <header class="page-header">
      <h1>Thêm màu sắc mới</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="cancel">Hủy</button>
        <button class="btn btn-primary" @click="saveColor">Lưu màu</button>
      </div>
    </header>

    <div class="main-content">
      <!-- Cột trái cho form nhập liệu -->
      <div class="form-column">
        <div class="card">
          <div class="card-header">
            <h3>Thông tin màu sắc</h3>
          </div>
          <div class="card-body">
            <div class="form-group">
              <label for="colorName">Tên màu</label>
              <input type="text" id="colorName" v-model="newColor.name" placeholder="Ví dụ: Đen,... " />
              <!-- <small class="form-hint">Đây là tên sẽ hiển thị cho khách hàng.</small> -->
            </div>
            <div class="form-group">
              <label for="colorCode">Mã màu</label>
              <div class="color-picker-wrapper">
                <input type="color" id="colorCode" v-model="newColor.code" class="color-picker-input"/>
                <input type="text" v-model="newColor.code" class="color-code-text" @input="newColor.code = $event.target.value.toUpperCase()" />
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- Cột phải để xem trước -->
      <div class="preview-column">
        <div class="card">
          <div class="card-header">
            <h3>Xem trước hiển thị</h3>
          </div>
          <div class="card-body">
            <!-- <p class="preview-description">Đây là cách màu sắc sẽ hiển thị trên trang chọn thuộc tính sản phẩm.</p> -->
            <div class="preview-area">
              <div class="color-tag-preview" :class="{ 'light-text': isColorDark(newColor.code) }" :style="{ backgroundColor: newColor.code, borderColor: newColor.code }">
                <span class="color-dot-preview" :style="{ backgroundColor: newColor.code }"></span>
                <span>{{ newColor.name || 'Tên màu' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue';
import { useRouter } from 'vue-router';
// 1. Import colorService để gọi API
import colorService from '@/services/ColorService.js'; 

const router = useRouter();

// --- STATE ---
const newColor = reactive({
    name: '',
    code: '#4F46E5', // Giữ màu mặc định
});

// --- METHODS ---
// 2. Chuyển hàm saveColor thành async/await để xử lý API
const saveColor = async () => {
    // Giữ nguyên phần kiểm tra dữ liệu đầu vào
    if (!newColor.name || !newColor.name.trim()) {
        alert('Vui lòng nhập tên màu!');
        return;
    }

    try {
        // 3. Gọi API để tạo màu mới
        // Dữ liệu gửi đi là một object chứa name và code
        const colorData = {
            name: newColor.name,
            code: newColor.code,
        };
        await colorService.createColor(colorData);

        // 4. Thông báo thành công và chuyển hướng
        alert(`Đã thêm màu "${newColor.name}" thành công!`);
        router.push({ name: 'ColorList' });

    } catch (error) {
        // 5. Xử lý nếu có lỗi xảy ra từ server
        console.error('Lỗi khi thêm màu mới:', error);
        alert('Đã xảy ra lỗi khi cố gắng lưu màu. Vui lòng thử lại.');
    }
};

const cancel = () => {
    router.push({ name: 'ColorList' });
};

// --- HELPERS ---
// Hàm isColorDark không cần thay đổi
const isColorDark = (hexColor) => {
    const hex = hexColor.replace('#', '');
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

/* New 2-column layout */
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

.form-hint {
    font-size: 12px;
    color: #6b7280;
    margin-top: 6px;
    display: block;
}

.color-picker-wrapper {
    display: flex;
    align-items: center;
    /* border: 1px solid #d1d5db; */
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
    /* border-radius: 50%; */
    border: 1px solid #e5e7eb;
}
.color-picker-input::-moz-color-swatch {
    /* border-radius: 50%; */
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

/* Preview Column Styles */
.preview-description {
    font-size: 14px;
    color: #6b7280;
    margin-bottom: 16px;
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
    color: #374151; /* Default text color */
}

.color-tag-preview.light-text {
    color: #ffffff; /* Text color for dark backgrounds */
}

.color-dot-preview {
    width: 16px;
    height: 16px;
    border-radius: 50%;
    border: 1px solid rgba(0,0,0,0.1);
}

.notes {
    font-size: 13px;
    color: #6b7280;
}
.notes strong {
    color: #374151;
}
.notes ul {
    list-style-position: inside;
    padding-left: 0;
    margin-top: 8px;
}
.notes li {
    margin-bottom: 4px;
}

</style>

