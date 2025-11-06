<template>
  <div class="brand-add-page">
    <header class="page-header">
      <h1>Thêm thương hiệu mới</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="cancel">Hủy</button>
        <button class="btn btn-primary" @click="saveBrand">Lưu</button>
      </div>
    </header>

    <div class="main-content">
      <div class="card">
        <div class="card-header">
          <h3>Thông tin thương hiệu</h3>
        </div>
        <div class="card-body">
          <div class="form-group">
            <label for="brandName">Tên thương hiệu</label>
            <input type="text" id="brandName" v-model="newBrand.name" placeholder="Ví dụ: Nike, Adidas..." />
          </div>
        </div>
      </div>
    </div>
    <AppModal ref="appModal" />
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import brandService from '@/services/BrandService.js';
import AppModal from '@/components/AppModal.vue';
const router = useRouter();
const newBrand = reactive({ name: '' });
const appModal = ref(null);
const saveBrand = async () => {
    // Validation
    if (!newBrand.name || !newBrand.name.trim()) {
        await appModal.value.show({
            title: 'Lỗi',
            message: 'Vui lòng nhập tên thương hiệu!'
        });
        return;
    }

    try {
        await brandService.createBrand({ name: newBrand.name });
        
        // Thông báo thành công
        await appModal.value.show({
            title: 'Thành công',
            message: `Đã thêm thương hiệu "${newBrand.name}" thành công!`
        });
        
        // Chuyển trang sau khi người dùng nhấn OK
        router.push({ name: 'BrandList' });

    } catch (error) {
        console.error('Lỗi khi thêm thương hiệu mới:', error);
        
        // Thông báo lỗi
        await appModal.value.show({
            title: 'Thất bại',
            message: 'Đã xảy ra lỗi khi thêm thương hiệu. Vui lòng thử lại.'
        });
    }
};

const cancel = () => {
    router.push({ name: 'BrandList' });
};
</script>



<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.brand-add-page {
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
  max-width: 800px; /* Giới hạn chiều rộng để form không quá trải dài */
  margin: 0 auto;
}

.card {
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 1px 3px 0 rgb(0 0 0 / 0.1), 0 1px 2px -1px rgb(0 0 0 / 0.1);
  overflow: hidden;
}

.card-header {
  padding: 16px 24px;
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
  box-sizing: border-box;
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
</style>