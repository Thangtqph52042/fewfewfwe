<template>
  <div class="bill-list-page">
    <div class="container">
      <div class="filters">
        <div class="search-wrapper">
          <i class="fas fa-search"></i>
          <input
            type="text"
            class="search-input"
            placeholder="Tìm theo Mã HĐ, KH, SĐT, Nhân viên, Loại đơn..."
            v-model="searchQuery"
          >
        </div>
        <select v-model="statusFilter" class="filter-select">
          <option value="all">Tất cả trạng thái</option>
          <option value="1">Chờ xác nhận</option>
          <option value="2">Đã hoàn thành</option>
          <option value="0">Đã hủy</option>
        </select>

        <div class="sort-buttons">
          <button @click="toggleSortOrder" class="btn-sort" title="Đổi chiều sắp xếp">
            <i class="fa-solid fa-arrow-up" v-if="sortOrder === 'asc'"></i>
            <i class="fa-solid fa-arrow-down" v-else></i>
            {{ sortOrder === 'desc' ? 'Mới nhất' : 'Cũ nhất' }}
          </button>
        </div>
      </div>

      <div class="content">
        <table class="data-table">
          <thead>
          <tr>
            <th class="text-center">STT</th>
            <th>Mã HĐ</th>
            <th>Khách hàng</th>
            <th>Số điện thoại</th>
            <th>Nhân viên</th>
            <th>Loại đơn</th>
            <th>Ngày tạo</th>
            <th class="text-right">Tổng tiền</th>
            <th class="text-center">Trạng thái</th>
            <th class="text-center">Hành động</th>
          </tr>
          </thead>
          <tbody>
          <tr v-if="isLoading">
            <td :colspan="10" class="text-center loading-cell">
              <i class="fas fa-spinner fa-spin"></i> Đang tải dữ liệu...
            </td>
          </tr>
          <tr v-else-if="errorMessage">
            <td :colspan="10" class="text-center error-cell">
              {{ errorMessage }}
            </td>
          </tr>
          <tr v-else-if="paginatedBills.length === 0">
            <td :colspan="10" class="text-center empty-cell">
              Không tìm thấy hóa đơn nào phù hợp.
            </td>
          </tr>
          <tr v-else v-for="(bill, index) in paginatedBills" :key="bill.id">
            <td class="text-center">{{ (pagination.currentPage - 1) * pagination.itemsPerPage + index + 1 }}</td>
            <td><span class="code-tag">{{ bill.code }}</span></td>
            <td class="customer-name">
              {{ bill.customerName }}
            </td>
            <td>{{ bill.customerPhone }}</td>
            <td>{{ bill.staffName }}</td>
            <td>{{ getBillType(bill.orderType) }}</td>
            <td>{{ formatDate(bill.createDate) }}</td>
            <td class="text-right">{{ formatCurrency(bill.grandTotal) }}</td>
            <td class="text-center">
                <span class="status-badge" :class="getStatusClass(bill.status)">
                  {{ getStatusText(bill.status) }}
                </span>
            </td>
            <td class="text-center">
              <div class="actions">
                <router-link
                  :to="{ name: 'BillDetail', params: { id: bill.id } }"
                  class="action-btn"
                  title="Xem chi tiết"
                >
                  <i class="fas fa-eye"></i>
                </router-link>
                <button
                  v-if="bill.status !== 0 && bill.status !== 2"
                  class="action-btn delete"
                  title="Hủy đơn"
                  @click="cancelBill(bill)"
                >
                  <i class="fas fa-ban"></i>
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

    <AppModal ref="appModal" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { useDebounceFn } from '@vueuse/core';
import AppModal from '@/components/AppModal.vue';
import BillService from '@/services/BillService.js';

const router = useRouter();
const appModal = ref(null);

const bills = ref([]);
const searchQuery = ref('');
const statusFilter = ref('all');
const sortOrder = ref('desc');
const isLoading = ref(false);
const errorMessage = ref('');

const pagination = reactive({
  currentPage: 1,
  itemsPerPage: 10,
});
const totalPages = ref(1);
const totalElements = ref(0);

const fetchBills = async () => {
  isLoading.value = true;
  errorMessage.value = '';
  try {
    const page = pagination.currentPage - 1;
    const size = pagination.itemsPerPage;

    const response = await BillService.getAllBills(
      page,
      size,
      'createDate',
      sortOrder.value,
      statusFilter.value,
      searchQuery.value
    );

    if (response && response.content) {
      bills.value = response.content;
      totalPages.value = response.totalPages;
      totalElements.value = response.totalElements;
    } else {
      throw new Error("Dữ liệu trả về không hợp lệ.");
    }

  } catch (err) {
    console.error("Lỗi khi tải hóa đơn:", err);
    errorMessage.value = 'Không thể tải danh sách hóa đơn. Vui lòng thử lại.';
    bills.value = [];
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
  fetchBills();
});

watch(() => pagination.currentPage, fetchBills);

const debouncedFetch = useDebounceFn(() => {
  pagination.currentPage = 1;
  fetchBills();
}, 300);

watch(searchQuery, debouncedFetch);
watch(statusFilter, debouncedFetch);
watch(sortOrder, debouncedFetch);

const toggleSortOrder = () => {
  sortOrder.value = sortOrder.value === 'desc' ? 'asc' : 'desc';
};

const paginatedBills = computed(() => bills.value);

const paginationInfo = computed(() => {
  const total = totalElements.value;
  const start = total === 0 ? 0 : (pagination.currentPage - 1) * pagination.itemsPerPage + 1;
  const end = Math.min(start + pagination.itemsPerPage - 1, total);
  return `Hiển thị ${start} - ${end} trên tổng số ${total} hóa đơn`;
});

const cancelBill = async (bill) => {
  if (!appModal.value) return;

  const confirmed = await appModal.value.show({
    title: 'Xác nhận hủy',
    message: `Bạn có chắc muốn hủy hóa đơn ${bill.code} không?`,
    isConfirm: true
  });

  if (confirmed) {
    isLoading.value = true;
    try {
      await BillService.updateBillStatus(bill.id, 0);
      appModal.value.show({
        title: 'Thành công',
        message: `Đã hủy thành công hóa đơn ${bill.code}.`
      });
      fetchBills();
    } catch (err) {
      console.error("Lỗi khi hủy hóa đơn:", err);
      appModal.value.show({
        title: 'Thất bại',
        message: 'Có lỗi xảy ra khi hủy hóa đơn. Vui lòng thử lại.'
      });
    } finally {
      isLoading.value = false;
    }
  }
};

const formatDate = (dateStr) => {
  if (!dateStr) return 'N/A';
  return new Date(dateStr).toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });
};

const formatCurrency = (value) => {
  if (value == null || isNaN(value)) return '0 ₫';
  return Number(value).toLocaleString('vi-VN', { style: 'currency', currency: 'VND' });
};

const getStatusClass = (status) => {
  if (status === 2) return 'status-completed';
  if (status === 1) return 'status-pending';
  if (status === 0) return 'status-cancelled';
  return 'status-unknown';
};

const getStatusText = (status) => {
  if (status === 2) return 'Đã hoàn thành';
  if (status === 1) return 'Chờ xác nhận';
  if (status === 0) return 'Đã hủy';
  return 'Không rõ';
};

const getBillType = (type) => {
  if (type === 0) {
    return 'Tại quầy';
  }
  if (type === 1) {
    return 'Online';
  }
  return 'N/A';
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
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

:root {
  --primary-color: #4f46e5;
  --danger-color: #ef4444;
  --success-color: #22c55e;
  --warning-color: #f59e0b;
  --background-color: #f3f4f6;
  --text-color: #1f2937;
  --subtle-text-color: #6b7280;
  --border-color: #e5e7eb;
  --card-background: #ffffff;
}

.bill-list-page {
  background-color: var(--background-color);
  padding: 2rem;
  font-family: 'Roboto', sans-serif;
}

.container {
  max-width: 1400px;
  margin: auto;
  background: var(--card-background);
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1);
  overflow: hidden;
}

.filters {
  padding: 1rem 2rem;
  display: flex;
  flex-wrap: wrap; /* Cho phép xuống dòng trên màn hình nhỏ */
  gap: 1rem;
  border-bottom: 1px solid var(--border-color);
  background-color: #f9fafb;
}
.search-wrapper {
  position: relative;
  flex-grow: 1;
}
.search-wrapper .fa-search {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--subtle-text-color);
}
.search-input, .filter-select {
  padding: 0.6rem 0.75rem;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  font-size: 1rem;
  width: 100%;
  box-sizing: border-box; /* Thêm để padding không làm vỡ layout */
}
.search-input {
  padding-left: 2.25rem;
  min-width: 300px;
}
.filter-select {
  min-width: 200px;
  width: auto;
}

.sort-buttons {
  display: flex;
  align-items: center;
}
.btn-sort {
  background-color: #fff;
  border: 1px solid var(--border-color);
  padding: 0.6rem 1rem;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.95rem;
  color: var(--text-color);
  display: flex;
  align-items: center;
  gap: 0.5rem;
}
.btn-sort:hover {
  background-color: #f9fafb;
}
.btn-sort i {
  color: var(--subtle-text-color);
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
.data-table .text-center { text-align: center; }
.data-table .text-right { text-align: right; }

.customer-name {
  font-weight: 500;
}

.customer-phone {
  display: block;
  font-size: 0.85rem;
  color: var(--subtle-text-color);
}
.code-tag {
  font-family: monospace;
  background-color: #eef2ff;
  color: #4338ca;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  font-size: 0.9rem;
  font-weight: 500;
}

.loading-cell, .error-cell, .empty-cell {
  padding: 2.5rem;
  color: var(--subtle-text-color);
  font-style: italic;
  font-size: 1.1rem;
}
.error-cell {
  color: var(--danger-color);
}
.loading-cell .fa-spinner {
  margin-right: 0.5rem;
  color: var(--primary-color);
}

.status-badge {
  padding: 4px 10px;
  border-radius: 9999px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
  white-space: nowrap;
}
.status-completed {
  background-color: #d1fae5;
  color: #065f46;
}
.status-pending {
  background-color: #fef3c7;
  color: #92400e;
}
.status-cancelled {
  background-color: #fee2e2;
  color: #991b1b;
}
.status-unknown {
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
