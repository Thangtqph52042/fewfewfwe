<template>
  <div class="brand-management-page">
    <div class="container">
      <div class="header">
        <h1>Quản lý thương hiệu</h1>
        <div class="toolbar">
          <div class="search-wrapper">
            <i class="fas fa-search"></i>
            <input 
              type="text" 
              class="search-input" 
              placeholder="Tìm kiếm..."
              v-model="searchQuery"
            >
          </div>
          <router-link :to="{ name: 'BrandAdd' }" class="btn btn-primary">
            <i class="fas fa-plus"></i>
            Thêm thương hiệu
          </router-link>
        </div>
      </div>
      
      <div class="content">
        <table class="data-table">
          <thead>
            <tr>
              <th class="text-center">STT</th>
              <th>Tên thương hiệu</th>
              <th class="text-center">Hành động</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(brand, index) in paginatedBrands" :key="brand.id">
              <td class="text-center">{{ (pagination.currentPage - 1) * pagination.itemsPerPage + index + 1 }}</td>
              <td class="brand-name">{{ brand.name }}</td>
              <td class="text-center">
                <div class="actions">
                  <button class="action-btn" title="Sửa" @click="editBrand(brand.id)">
                    <i class="fas fa-pencil-alt"></i>
                  </button>
                  <button class="action-btn delete" title="Xóa" @click="deleteBrand(brand.id, brand.name)">
                    <i class="fas fa-trash-alt"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <AppModal ref="appModal" />
  </div>
</template>

<script setup>
    import { ref, reactive, computed, onMounted } from 'vue';
    import { useRouter } from 'vue-router'; 
    import brandService from '@/services/BrandService.js';
    import AppModal from '@/components/AppModal.vue';

    const brands = ref([]);
    const searchQuery = ref('');
    const router = useRouter(); 
    const appModal = ref(null);
    const pagination = reactive({ currentPage: 1, itemsPerPage: 10 });

    onMounted(() => { fetchBrands(); });

    const fetchBrands = async () => {
      try {
        const response = await brandService.getAllBrands();
        brands.value = response.data;
      } catch (error) { console.error('Lỗi:', error); }
    };

    const editBrand = (id) => {
      router.push({ name: 'BrandEdit', params: { id: id } });
    };

    // Hàm deleteBrand bây giờ sẽ nhận đúng brandName
    const deleteBrand = async (id, brandName) => {
      const userConfirmed = await appModal.value.show({
        title: 'Xác nhận xóa',
        message: `Bạn có chắc chắn muốn xóa thương hiệu "${brandName}" không?`,
        isConfirm: true
      });

      if (userConfirmed) {
        try {
          await brandService.deleteBrand(id);
          brands.value = brands.value.filter(brand => brand.id !== id);
          await appModal.value.show({
            title: 'Thành công',
            message: 'Đã xóa thương hiệu thành công!'
          });
        } catch (error) {
          console.error(`Lỗi xóa ID ${id}:`, error);
          await appModal.value.show({
            title: 'Thất bại',
            message: 'Đã xảy ra lỗi khi xóa thương hiệu.'
          });
        }
      }
    };

    const filteredBrands = computed(() => {
      if (!searchQuery.value) return brands.value;
      return brands.value.filter(b => b.name.toLowerCase().includes(searchQuery.value.toLowerCase()));
    });

    const paginatedBrands = computed(() => {
        const start = (pagination.currentPage - 1) * pagination.itemsPerPage;
        const end = start + pagination.itemsPerPage;
        return filteredBrands.value.slice(start, end);
    });
</script>

<style scoped>
/* Bạn có thể copy CSS từ ColorList.vue để giao diện được đồng bộ */
.brand-management-page {
  padding: 2rem;
  font-family: 'Roboto', sans-serif;
  background-color: #f3f4f6;
}
.container {
  max-width: 1200px;
  margin: auto;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1);
  overflow: hidden;
}
.header {
  padding: 1.5rem 2rem;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header h1 {
  font-size: 1.5rem;
  font-weight: 700;
  margin: 0;
}
.toolbar {
  display: flex;
  gap: 1rem;
  align-items: center;
}
.search-wrapper { position: relative; }
.search-wrapper .fa-search {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #6b7280;
}
.search-input {
  padding: 0.6rem 0.75rem 0.6rem 2.25rem;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  min-width: 250px;
}
.btn {
  padding: 0.6rem 1.25rem;
  border: none;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  text-decoration: none;
}
.btn-primary {
  background-color: #4f46e5;
  color: white;
}
.content { overflow-x: auto; }
.data-table {
  width: 100%;
  border-collapse: collapse;
}
.data-table th, .data-table td {
  text-align: left;
  padding: 1rem 2rem;
  border-bottom: 1px solid #e5e7eb;
  white-space: nowrap;
}
.data-table th {
  text-transform: uppercase;
  color: #6b7280;
  background-color: #f9fafb;
}
.text-center { text-align: center; }
.actions {
  display: flex;
  gap: 0.75rem;
  justify-content: center;
}
.action-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: #6b7280;
}
.action-btn.delete:hover { color: #ef4444; }
.empty-data {
    padding: 2rem;
    color: #6b7280;
}
</style>