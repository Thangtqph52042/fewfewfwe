<template>
  <div class="category-add-page">
    <header class="page-header">
      <h1>Thêm danh mục mới</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="cancel">Hủy</button>
        <button class="btn btn-primary" @click="saveCategory">Lưu danh mục</button>
      </div>
    </header>

    <div class="main-content">
      <div class="card">
        <div class="card-header">
          <h3>Thông tin danh mục</h3>
        </div>
        <div class="card-body">
          <div class="form-group">
            <label for="categoryName">Tên danh mục</label>
            <input type="text" id="categoryName" v-model="newCategory.name" placeholder="Ví dụ: Áo polo nam" />
            <small class="form-hint">Tên danh mục sẽ được sử dụng để phân loại sản phẩm.</small>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue';
import { useRouter } from 'vue-router';
import categoryService from '@/services/CategoryService.js'; // 1. Import service

const router = useRouter();
const newCategory = reactive({ name: '' });

// 2. Cập nhật hàm lưu để gọi API
const saveCategory = async () => {
    if (!newCategory.name || !newCategory.name.trim()) {
        alert('Vui lòng nhập tên danh mục!');
        return;
    }

    try {
        await categoryService.createCategory({ name: newCategory.name });
        alert(`Đã thêm danh mục "${newCategory.name}" thành công!`);
        router.push({ name: 'CategoryList' });
    } catch (error) {
        console.error('Lỗi khi thêm danh mục:', error);
        alert('Đã xảy ra lỗi. Vui lòng thử lại.');
    }
};

const cancel = () => {
    router.push({ name: 'CategoryList' });
};
</script>

<style scoped>
/* Scoped styles for the add category page */
.category-add-page {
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
  max-width: 700px;
  margin: 0 auto;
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
</style>
