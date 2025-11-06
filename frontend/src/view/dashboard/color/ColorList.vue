<template>
  <div class="color-management-page">
    <div class="container">
      <div class="header">
        <h1>Quản lý màu sắc</h1>
        <div class="toolbar">
          <div class="search-wrapper">
            <i class="fas fa-search"></i>
            <input 
              type="text" 
              class="search-input" 
              placeholder="Tìm kiếm theo tên màu..."
              v-model="searchQuery"
            >
          </div>
          
          <router-link :to="{ name: 'ColorAdd' }" class="btn btn-primary">
              <i class="fas fa-plus"></i>
              Thêm màu sắc
          </router-link>
        </div>
      </div>
      
      <div class="content">
        <table class="data-table">
          <thead>
            <tr>
              <th class="text-center">Số thứ tự</th>
              <th>Tên màu</th>
              <th>Mã màu</th>
              <th class="text-center">Xem trước</th>
              <th class="text-center">Hành động</th>
            </tr>
          </thead>
          <tbody>
            <!-- Dùng v-for để lặp qua danh sách màu đã được phân trang -->
            <tr v-for="(color, index) in paginatedColors" :key="color.id">
              <td class="text-center">{{ (pagination.currentPage - 1) * pagination.itemsPerPage + index + 1 }}</td>
              <td class="color-name">{{ color.name }}</td>
              <td>{{ color.code }}</td>
              <td class="text-center">
                <span class="color-preview-dot" :style="{ backgroundColor: color.code }"></span>
              </td>
              <td class="text-center">
                <div class="actions">
                  <button class="action-btn" title="Sửa" @click="editColor(color.id)">
                    <i class="fas fa-pencil-alt"></i>
                  </button>
                  <button class="action-btn delete" title="Xóa" @click="deleteColor(color.id)">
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
import colorService from '@/services/ColorService.js';

const colors = ref([]);
const searchQuery = ref('');

const router = useRouter(); 

const pagination = reactive({
  currentPage: 1,
  itemsPerPage: 5,
});

onMounted(() => {
  fetchColors();
});

const fetchColors = async () => {
  try {
    const response = await colorService.getAllColors();
    colors.value = response.data;
  } catch (error) {
    console.error('Lỗi khi lấy danh sách màu sắc:', error);
  }
};

const editColor = (id) => {

  router.push({ name: 'ColorEdit', params: { id: id } });
};

const deleteColor = async (id) => {
  if (confirm('Bạn có chắc chắn muốn xóa màu này không?')) {
    try {
      await colorService.deleteColor(id);
      colors.value = colors.value.filter(color => color.id !== id);
    } catch (error) {
      console.error(`Lỗi khi xóa màu ID ${id}:`, error);
    }
  }
};

// ... các hàm phân trang khác giữ nguyên ...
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
}

// ... các computed properties giữ nguyên ...
const filteredColors = computed(() => {
  // ...
  if (!searchQuery.value) {
    return colors.value;
  }
  return colors.value.filter(color =>
    color.name.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

const totalPages = computed(() => {
  return Math.ceil(filteredColors.value.length / pagination.itemsPerPage);
});

const paginatedColors = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.itemsPerPage;
  const end = start + pagination.itemsPerPage;
  return filteredColors.value.slice(start, end);
});

const paginationInfo = computed(() => {
  const total = filteredColors.value.length;
  const start = total === 0 ? 0 : (pagination.currentPage - 1) * pagination.itemsPerPage + 1;
  const end = Math.min(start + pagination.itemsPerPage - 1, total);
  return `Hiển thị ${start} - ${end} trên tổng số ${total} màu`;
});
</script>

<style scoped>
/* Các style cơ bản được giữ lại từ component trước */
.color-management-page {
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
  vertical-align: middle; /* Căn giữa theo chiều dọc */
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

.color-name {
  font-weight: 500;
}

.color-preview-dot {
  display: inline-block;
  width: 1.5rem;
  height: 1.5rem;
  border-radius: 50%;
  border: 1px solid var(--border-color);
  vertical-align: middle;
}

.actions {
  display: flex;
  gap: 0.75rem;
  justify-content: center; /* Căn giữa các nút */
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

/* Style cho khu vực phân trang */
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

