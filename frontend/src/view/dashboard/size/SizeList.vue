<template>
  <div class="size-management-page">
    <div class="container">
      <div class="header">
        <h1>Quản lý kích cỡ</h1>
        <div class="toolbar">
          <div class="search-wrapper">
            <i class="fas fa-search"></i>
            <input 
              type="text" 
              class="search-input" 
              placeholder="Tìm kiếm theo tên kích cỡ..."
              v-model="searchQuery"
            >
          </div>
           <!-- === SỬA LẠI NÚT THÊM === -->
          <router-link :to="{ name: 'SizeAdd' }" class="btn btn-primary">
            <i class="fas fa-plus"></i>
            Thêm kích cỡ
          </router-link>
        </div>
      </div>
      
      <div class="content">
        <table class="data-table">
          <thead>
            <tr>
              <th class="text-center">Số thứ tự</th>
              <th>Tên kích cỡ</th>
              <th class="text-center">Hành động</th>
            </tr>
          </thead>
          <tbody>
            <!-- Dùng v-for để lặp qua danh sách kích cỡ đã được phân trang -->
            <tr v-for="(size, index) in paginatedSizes" :key="size.id">
              <!-- Tính toán số thứ tự dựa trên trang hiện tại -->
              <td class="text-center">{{ (pagination.currentPage - 1) * pagination.itemsPerPage + index + 1 }}</td>
              <td class="size-name">{{ size.name }}</td>
              <td class="text-center">
                <div class="actions">
                  <button class="action-btn" title="Sửa" @click="editSize(size.id)">
                    <i class="fas fa-pencil-alt"></i>
                  </button>
                  <button class="action-btn delete" title="Xóa" @click="deleteSize(size.id)">
                    <i class="fas fa-trash-alt"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Khu vực phân trang, chỉ hiển thị khi có nhiều hơn 1 trang -->
      <div class="pagination-container" v-if="totalPages > 1">
        <span class="pagination-info">{{ paginationInfo }}</span>
        <div class="pagination-controls">
          <button class="page-btn" @click="prevPage" :disabled="pagination.currentPage === 1">
              <!-- Icon SVG cho nút Previous -->
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="currentColor"><path d="m321-440 224-224-57-56-320 320 320 320 57-56-224-224h487v-80H321Z"/></svg>
          </button>
          
          <button 
            v-for="page in totalPages" 
            :key="page" 
            class="page-btn"
            :class="{ active: page === pagination.currentPage }"
            @click="goToPage(page)"
          >
            {{ page }}
          </button>

          <button class="page-btn" @click="nextPage" :disabled="pagination.currentPage === totalPages">
            <!-- Icon SVG cho nút Next -->
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="currentColor"><path d="M647-440H160v-80h487L423-744l57-56 320 320-320 320-57-56 224-224Z"/></svg>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import sizeService from '@/services/SizeService.js';

const sizes = ref([]);
const searchQuery = ref('');
const router = useRouter();

const pagination = reactive({
  currentPage: 1,
  itemsPerPage: 5,
});

onMounted(() => {
  fetchSizes();
});

const fetchSizes = async () => {
  try {
    const response = await sizeService.getAllSizes();
    sizes.value = response.data;
  } catch (error) {
    console.error('Lỗi khi tải danh sách kích cỡ:', error);
  }
};

const editSize = (id) => {
  router.push({ name: 'SizeEdit', params: { id } });
};

const deleteSize = async (id) => {
  if (!confirm('Bạn có chắc chắn muốn xóa kích cỡ này không?')) {
    return;
  }

  try {
    await sizeService.deleteSize(id);
    alert('Đã xóa kích cỡ thành công!');
    fetchSizes(); // gọi lại danh sách sau khi xóa
  } catch (error) {
    console.error('Lỗi khi xóa kích cỡ:', error);
    alert('Không thể xóa kích cỡ. Vui lòng thử lại!');
  }
};

const nextPage = () => {
  if (pagination.currentPage < totalPages.value) {
    pagination.currentPage++;
  }
};

const prevPage = () => {
  if (pagination.currentPage > 1) {
    pagination.currentPage--;
  }
};

const goToPage = (page) => {
  pagination.currentPage = page;
};

const filteredSizes = computed(() => {
  if (!searchQuery.value) {
    return sizes.value;
  }
  return sizes.value.filter(size =>
    size.name.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

const totalPages = computed(() => {
  return Math.ceil(filteredSizes.value.length / pagination.itemsPerPage);
});

const paginatedSizes = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.itemsPerPage;
  const end = start + pagination.itemsPerPage;
  return filteredSizes.value.slice(start, end);
});

const paginationInfo = computed(() => {
  const total = filteredSizes.value.length;
  const start = total === 0 ? 0 : (pagination.currentPage - 1) * pagination.itemsPerPage + 1;
  const end = Math.min(start + pagination.itemsPerPage - 1, total);
  return `Hiển thị ${start} - ${end} trên tổng số ${total} kích cỡ`;
});
</script>

<style scoped>
.size-management-page {
  --primary-color: #4f46e5;
  --danger-color: #ef4444;
  --background-color: #f3f4f6;
  --text-color: #1f2937;
  --subtle-text-color: #6b7280;
  --border-color: #e5e7eb;
  --card-background: #ffffff;
  
  background-color: var(--background-color);
  padding: 2rem;
  font-family: 'Roboto', sans-serif;
}

.container {
  max-width: 1200px;
  margin: auto;
  background: var(--card-background);
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1);
  overflow: hidden;
}

.header {
  padding: 1.5rem 2rem;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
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

.search-wrapper {
  position: relative;
}

.search-wrapper .fa-search {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--subtle-text-color);
}

.search-input {
  padding: 0.6rem 0.75rem 0.6rem 2.25rem;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  min-width: 250px;
  font-size: 1rem;
}

.search-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
}

.btn-primary {
  background-color: var(--primary-color);
  color: white;
}
.btn-primary:hover {
  background-color: #4338ca;
}
.btn {
  padding: 0.6rem 1.25rem;
  border: none;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  text-decoration: none; /* For router-link */
}

.content {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  text-align: left;
  padding: 1rem 2rem;
  border-bottom: 1px solid var(--border-color);
  white-space: nowrap;
  vertical-align: middle;
}

.data-table th {
  font-size: 0.875rem;
  text-transform: uppercase;
  color: var(--subtle-text-color);
  background-color: #f9fafb;
}

.data-table tbody tr:last-child td {
  border-bottom: none;
}
.data-table tbody tr:hover {
  background-color: #f9fafb;
}

.data-table .text-center {
    text-align: center;
}

.size-name {
  font-weight: 500;
}

.actions {
  display: flex;
  gap: 0.75rem;
  justify-content: center;
}

.action-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: var(--subtle-text-color);
  font-size: 1.1rem;
  padding: 0.25rem;
}

.action-btn:hover {
  color: var(--primary-color);
}

.action-btn.delete:hover {
  color: var(--danger-color);
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 2rem;
  border-top: 1px solid var(--border-color);
}

.pagination-info {
  font-size: 0.875rem;
  color: var(--subtle-text-color);
}

.pagination-controls {
  display: flex;
  gap: 0.5rem;
}

.page-btn {
  background-color: #fff;
  border: 1px solid var(--border-color);
  border-radius: 6px;
  color: var(--text-color);
  cursor: pointer;
  width: 2.25rem;
  height: 2.25rem;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s, color 0.2s;
}

.page-btn:hover:not(:disabled) {
  background-color: #f3f4f6;
}

.page-btn.active {
  background-color: var(--primary-color);
  color: white;
  border-color: var(--primary-color);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-btn svg {
  width: 20px;
  height: 20px;
}
</style>

