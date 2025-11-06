<template>
  <div class="brand-edit-page">
    <header class="page-header">
      <h1>Chỉnh sửa thương hiệu</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="cancel">Hủy</button>
        <button class="btn btn-primary" @click="saveChanges">Lưu thay đổi</button>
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
            <input type="text" id="brandName" v-model="brand.name" placeholder="Ví dụ: Nike, Adidas..." />
          </div>
        </div>
      </div>
    </div>
    <AppModal ref="appModal" />
  </div>
</template>

<script setup>
import { reactive, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import brandService from '@/services/BrandService.js';
import AppModal from '@/components/AppModal.vue';
// Dùng defineProps để nhận 'id' từ router
const props = defineProps({
    id: {
        type: [String, Number],
        required: true
    }
});
const appModal = ref(null);
const router = useRouter();
const brand = reactive({ name: '' });

// Lấy dữ liệu của thương hiệu khi trang được tải
onMounted(async () => {
    try {
        const response = await brandService.getBrandById(props.id);
        brand.name = response.data.name;
    } catch (error) {
        console.error('Lỗi khi tải chi tiết thương hiệu:', error);
        await appModal.value.show({
            title: 'Lỗi',
            message: 'Không thể tải dữ liệu của thương hiệu.'
        });
        router.push({ name: 'BrandList' }); // Quay về trang danh sách nếu có lỗi
    }
});

// Lưu lại các thay đổi
const saveChanges = async () => {
    if (!brand.name || !brand.name.trim()) {
        await appModal.value.show({
            title: 'Lỗi',
            message: 'Vui lòng nhập tên thương hiệu!'
        });
        return;
    }
    try {
        await brandService.updateBrand(props.id, brand);
        
        await appModal.value.show({
            title: 'Thành công',
            message: 'Đã cập nhật thương hiệu thành công!'
        });

        router.push({ name: 'BrandList' });

    } catch (error) {
        console.error('Lỗi khi cập nhật thương hiệu:', error);
        
        await appModal.value.show({
            title: 'Thất bại',
            message: 'Có lỗi xảy ra khi cập nhật.'
        });
    }
};

const cancel = () => {
    router.push({ name: 'BrandList' });
};
</script>

<style scoped>
/* CSS được chuẩn hóa để có giao diện đẹp */
.brand-edit-page {
  padding: 24px;
  font-family: 'Roboto', sans-serif;
  background-color: #f3f4f6;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  max-width: 800px;
  margin: 0 auto 24px auto;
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
}
.btn-primary {
  background-color: #4f46e5;
  color: white;
}
.btn-secondary {
  background-color: white;
  border-color: #d1d5db;
  color: #374151;
}
.main-content {
  max-width: 800px;
  margin: 0 auto;
}
.card {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 3px 0 rgb(0 0 0 / 0.1);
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
.form-group label {
  display: block;
  font-weight: 500;
  margin-bottom: 8px;
}
.form-group input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  box-sizing: border-box;
}
</style>