<template>
 <div class="promotion-management-page">
  <div class="container">
   <div class="header">
    <h1>Quản lý khuyến mãi</h1>
    <div class="toolbar">
     <div class="search-wrapper">
      <i class="fas fa-search"></i>
      <input
    type="text"
       class="search-input"
       placeholder="Tìm kiếm theo tên chương trình..."
       v-model="searchQuery"
      >
     </div>
     <router-link :to="{ name: 'PromotionAdd' }" class="btn btn-primary">
      <i class="fas fa-plus"></i>
      Thêm khuyến mãi
     </router-link>
    </div>
   </div>

   <div class="content">
    <table class="data-table">
     <thead>
      <tr>
       <th class="text-center">STT</th>
       <th>Tên chương trình</th>
       <th>Mã KM</th>
              <th>Mô tả</th>
              <th class="text-center">Loại KM</th>
              <th class="text-right">Giá trị</th>
              <th class="text-right">Đơn tối thiểu</th>
                     <th>Ngày bắt đầu</th>
       <th>Ngày kết thúc</th>
       <th class="text-center">Trạng thái</th>
       <th class="text-center">Hành động</th>
      </tr>
     </thead>
     <tbody>
            <tr v-if="isLoading">
                <td :colspan="11" class="text-center loading-cell">Đang tải dữ liệu...</td>
            </tr>
            <tr v-else-if="errorMessage">
                <td :colspan="11" class="text-center error-cell">{{ errorMessage }}</td>
            </tr>
            <tr v-else-if="paginatedPromotions.length === 0">
                <td :colspan="11" class="text-center empty-cell">Không tìm thấy khuyến mãi nào.</td>
            </tr>
                  <tr v-else v-for="(promotion, index) in paginatedPromotions" :key="promotion.id">
       <td class="text-center">{{ (pagination.currentPage - 1) * pagination.itemsPerPage + index + 1 }}</td>
       <td class="promotion-name">{{ promotion.name }}</td>
       <td><span class="code-tag">{{ promotion.code }}</span></td>
              <td class="description-cell" :title="promotion.description">{{ promotion.description }}</td>
              <td class="text-center">{{ formatDiscountType(promotion.discountType) }}</td>
              <td class="text-right">{{ formatDiscountValue(promotion.discountValue, promotion.discountType) }}</td>
              <td class="text-right">{{ formatCurrency(promotion.minOrderAmount) }}</td>
                     <td>{{ promotion.startDate }}</td>
       <td>{{ promotion.endDate }}</td>
       <td class="text-center">
        <span :class="getStatusClass(promotion.status)">
         {{ getStatusText(promotion.status) }}
        </span>
       </td>
       <td class="text-center">
        <div class="actions">
         <button class="action-btn" title="Sửa" @click="editPromotion(promotion.id)">
          <i class="fas fa-pencil-alt"></i>
         </button>
         <button class="action-btn delete" title="Xóa" @click="deletePromotion(promotion.id)">
          <i class="fas fa-trash-alt"></i>
         </button>
        </div>
       </td>
      </tr>
     </tbody>
    </table>
   </div>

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
          @click="goToPage(page)">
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
import { ref, reactive, computed, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const API_URL = 'http://localhost:8080/api/promotions';

const promotions = ref([]);
const searchQuery = ref('');
const pagination = reactive({
  currentPage: 1,
  itemsPerPage: 5,
});
const isLoading = ref(false);
const errorMessage = ref('');

// --- HELPER FUNCTIONS ---

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const parts = dateStr.split('-');
  if (parts.length === 3) {
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  }
  return dateStr;
};

// Hàm format tiền tệ (MỚI)
const formatCurrency = (value) => {
    if (value == null || isNaN(value)) return '0 ₫';
    // Sử dụng toLocaleString để format số và thêm đơn vị tiền tệ
    return Number(value).toLocaleString('vi-VN', { style: 'currency', currency: 'VND' });
};

// Hàm format loại giảm giá (MỚI)
const formatDiscountType = (type) => {
    // Giả sử backend trả về "percent" hoặc "amount" (hoặc tên khác)
    if (type && type.toLowerCase() === 'percent') return '%';
    if (type && type.toLowerCase() === 'amount') return '₫'; // Hoặc 'Tiền mặt'
    return type || ''; // Trả về nguyên gốc nếu không khớp
};

// Hàm format giá trị giảm giá (MỚI)
const formatDiscountValue = (value, type) => {
    if (value == null || isNaN(value)) return '0';
    if (type && type.toLowerCase() === 'percent') {
        // Format số phần trăm (có thể bỏ .00 nếu là số nguyên)
        return Number(value).toFixed(Number.isInteger(Number(value)) ? 0 : 2) + '%';
    }
    // Format số tiền
    return formatCurrency(value);
};


const getStatusInfo = (promoFromApi) => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const startDate = new Date(promoFromApi.startDate); // Đổi tên cho khớp API
  const endDate = new Date(promoFromApi.endDate);     // Đổi tên cho khớp API

  if (!promoFromApi.status) { // Đổi tên cho khớp API
     return { text: 'Đã kết thúc', class: 'status-expired', key: 'expired' };
  }
  if (today > endDate) {
    return { text: 'Đã kết thúc', class: 'status-expired', key: 'expired' };
  }
  if (today < startDate) {
    return { text: 'Sắp diễn ra', class: 'status-upcoming', key: 'upcoming' };
  }
  return { text: 'Đang diễn ra', class: 'status-active', key: 'active' };
};

// --- API CALL ---

const fetchPromotions = async () => {
  isLoading.value = true;
  errorMessage.value = '';
  try {
    const response = await axios.get(API_URL, {
      params: {
        keyword: searchQuery.value || null
      }
    });
    const apiData = response.data;

    if (!Array.isArray(apiData)) {
        console.error("Dữ liệu API trả về không phải là một mảng:", apiData);
        errorMessage.value = 'Lỗi: Dữ liệu nhận được không hợp lệ.';
        promotions.value = [];
        return;
    }

    // BỔ SUNG LẤY THÊM TRƯỜNG DỮ LIỆU
    promotions.value = apiData.map(dbPromo => {
      const statusInfo = getStatusInfo(dbPromo); // Sử dụng tên thuộc tính từ API
      return {
        id: dbPromo.id,
        name: dbPromo.name,
        code: dbPromo.code,
        description: dbPromo.description, // Lấy thêm mô tả
        discountType: dbPromo.discountType, // Lấy thêm loại
        discountValue: dbPromo.discountValue, // Lấy thêm giá trị
        minOrderAmount: dbPromo.minOrderAmount, // Lấy thêm đơn tối thiểu
        startDate: formatDate(dbPromo.startDate),
        endDate: formatDate(dbPromo.endDate),
        status: statusInfo.key
      };
    });

  } catch (err) {
    console.error("Lỗi khi tải khuyến mãi:", err);
    errorMessage.value = 'Không thể tải danh sách khuyến mãi. Vui lòng thử lại.';
    promotions.value = [];
  } finally {
    isLoading.value = false;
  }
};

// --- LIFECYCLE HOOK ---
onMounted(() => {
  fetchPromotions();
});

// --- WATCHER for Search ---
let searchTimeout = null;
watch(searchQuery, (newValue, oldValue) => {
  if (newValue !== oldValue) {
    clearTimeout(searchTimeout);
    searchTimeout = setTimeout(() => {
        pagination.currentPage = 1;
        fetchPromotions();
    }, 500);
  }
});

// --- COMPUTED ---
const filteredPromotions = computed(() => {
    return promotions.value;
});

const totalPages = computed(() => {
  if (!filteredPromotions.value || filteredPromotions.value.length === 0) return 0;
  return Math.ceil(filteredPromotions.value.length / pagination.itemsPerPage);
});

const paginatedPromotions = computed(() => {
  if (!filteredPromotions.value) return [];
  const start = (pagination.currentPage - 1) * pagination.itemsPerPage;
  const end = start + pagination.itemsPerPage;
  return filteredPromotions.value.slice(start, end);
});

const paginationInfo = computed(() => {
  const total = filteredPromotions.value?.length || 0;
  const start = total === 0 ? 0 : (pagination.currentPage - 1) * pagination.itemsPerPage + 1;
  const end = Math.min(start + pagination.itemsPerPage - 1, total);
  return `Hiển thị ${start} - ${end} trên tổng số ${total} khuyến mãi`;
});

// --- METHODS ---
const getStatusClass = (statusKey) => {
   if (statusKey === 'active') return 'status-active';
   if (statusKey === 'upcoming') return 'status-upcoming';
    return 'status-expired';
};

const getStatusText = (statusKey) => {
  if (statusKey === 'active') return 'Đang diễn ra';
  if (statusKey === 'upcoming') return 'Sắp diễn ra';
  return 'Đã kết thúc';
};

const editPromotion = (id) => {
  console.log(`Chức năng sửa khuyến mãi ID: ${id} được gọi!`);
  // router.push({ name: 'PromotionEdit', params: { id } });
};

const deletePromotion = async (id) => {
  if (confirm('Bạn có chắc muốn xóa khuyến mãi này không?')) {
    try {
      isLoading.value = true;
      await axios.delete(`${API_URL}/${id}`);
      await fetchPromotions();
      alert('Đã xóa khuyến mãi thành công!');
    } catch (err) {
      console.error("Lỗi khi xóa khuyến mãi:", err);
      errorMessage.value = 'Xóa khuyến mãi thất bại. Vui lòng thử lại.';
      alert('Xóa khuyến mãi thất bại!');
    } finally {
        isLoading.value = false;
    }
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
}
</script>

<style scoped>
.promotion-management-page {
  --primary-color: #4f46e5;
  --danger-color: #ef4444;
  --success-color: #22c55e;
  --warning-color: #f97316;
  --info-color: #3b82f6;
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
  max-width: 1600px;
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
  text-decoration: none;
}
.btn-primary {
  background-color: var(--primary-color);
  color: white;
}
.btn-primary:hover {
  background-color: #4338ca;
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
  padding: 1rem 1.5rem;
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

.data-table .text-center {
  text-align: center;
}
.data-table .text-right {
    text-align: right;
}

.promotion-name {
  font-weight: 500;
}

.description-cell {
    max-width: 250px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.loading-cell, .error-cell, .empty-cell {
    padding: 2rem;
    color: var(--subtle-text-color);
    font-style: italic;
}
.error-cell {
    color: var(--danger-color);
}


.code-tag {
    font-family: monospace;
    background-color: #eef2ff;
    color: #4338ca;
    padding: 0.2rem 0.5rem;
    border-radius: 4px;
    font-size: 0.8rem;
}

.status-active, .status-upcoming, .status-expired {
  padding: 4px 10px;
  border-radius: 9999px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
}
.status-active {
  background-color: #d1fae5;
  color: #065f46;
}
.status-upcoming {
  background-color: #dbeafe;
  color: #1e40af;
}
.status-expired {
  background-color: #f3f4f6;
  color: #4b5563;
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

.page-btn.active {
    background-color: var(--primary-color);
    color: white;
    border-color: var(--primary-color);
}
.page-btn:disabled {
    opacity: 0.5;
    cursor: not-allowed;
    background-color: #f9fafb;
}

.page-btn svg {
  width: 20px;
  height: 20px;
}
</style>
