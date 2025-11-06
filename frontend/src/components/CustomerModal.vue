<template>
  <div class="modal-overlay" v-if="isOpen" @click.self="closeModal">
    <div class="modal-content">
      <div class="modal-header">
        <h2>Quản lý Khách hàng</h2>
      </div>

      <div class="tabs">
        <button 
          :class="{ active: currentTab === 'search' }" 
          @click="currentTab = 'search'"
        >
          Tìm Khách
        </button>
        <button 
          :class="{ active: currentTab === 'add' }" 
          @click="currentTab = 'add'"
        >
          Thêm Khách Mới
        </button>
      </div>

      <div class="modal-body">
        <div v-if="currentTab === 'search'" class="tab-content">
          <div class="search-box">
            <input 
              type="text" 
              v-model="searchQuery" 
              placeholder="Nhập SĐT hoặc Tên khách hàng"
              class="search-input"
              @input="debouncedSearch" >
            <button @click="handleSearch" class="search-btn"> <svg class="icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
              </svg>
              Tìm
            </button>
          </div>

          <div class="results-list">
            <div 
              v-for="customer in searchResults" 
              :key="customer.id" 
              class="result-item"
            >
              <div class="customer-info">
                <div class="customer-name">{{ customer.name }}</div>
                <div class="customer-phone">{{ customer.phone }}</div>
                <div class="customer-phone" v-if="customer.address">{{ customer.address }}</div>
              </div>
              <button @click="selectCustomer(customer)" class="select-btn">
                Chọn
              </button>
            </div>
            
            <div v-if="isLoading" class="no-results">
              Đang tìm kiếm...
            </div>
            <div v-else-if="searchResults.length === 0 && searchQuery" class="no-results">
              Không tìm thấy kết quả.
            </div>
            <div v-else-if="searchResults.length === 0 && !searchQuery" class="no-results">
              Nhập để bắt đầu tìm kiếm...
            </div>
          </div>
        </div>

        <div v-if="currentTab === 'add'" class="tab-content">
          <div class="add-form">
            <div class="form-group">
              <label>Tên khách hàng:</label>
              <input 
                v-model="newCustomer.name" 
                type="text" 
                placeholder="Nhập tên khách hàng..."
                class="form-input"
                required
              >
            </div>
            <div class="form-group">
              <label>Số điện thoại:</label>
              <input 
                v-model="newCustomer.phone" 
                type="tel" 
                placeholder="Nhập số điện thoại..."
                class="form-input"
                required
              >
            </div>
            <div class="form-group">
              <label>Địa chỉ:</label>
              <input 
                v-model="newCustomer.address" 
                type="text"
                placeholder="Nhập địa chỉ (Không bắt buộc)..."
                class="form-input"
              >
            </div>
            <button @click="addNewCustomer" class="save-btn" :disabled="isSaving">
              <svg v-if="!isSaving" class="icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7H5a2 2 0 00-2 2v9a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-3m-1 4l-3 3m0 0l-3-3m3 3V4" />
              </svg>
              <span v-if="!isSaving">Lưu & Chọn</span>
              <span v-else>Đang lưu...</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <AppModal ref="appModalRef" />
  </div>
</template>

<script setup>
// SỬA LỖI IMPORT: Bỏ 'computed' và 'watch' (không cần nữa)
import { ref, reactive } from 'vue'; 
import AppModal from './AppModal.vue';
import customerService from '@/services/CustomerService';
import _ from 'lodash';

const props = defineProps({
  isOpen: Boolean
});

const emit = defineEmits(['close', 'customer-selected']);

const currentTab = ref('search');
const searchQuery = ref('');
const appModalRef = ref(null);
const isLoading = ref(false);
const isSaving = ref(false);

// SỬA LỖI LOGIC: Bỏ 'allCustomers'
const searchResults = ref([]); // Chỉ cần biến này

const newCustomer = reactive({
  name: '',
  phone: '',
  address: '' // Sẽ khớp với thay đổi ở Mục 2
});

// SỬA LỖI LOGIC: Bỏ 'filteredCustomers' và 'loadCustomers' + 'watch'

function closeModal() {
  emit('close');
}

// Giữ nguyên hàm tìm kiếm (đã đúng)
const handleSearch = async () => {
  if (!searchQuery.value) {
    searchResults.value = [];
    return;
  }
  isLoading.value = true;
  try {
    const response = await customerService.searchCustomers(searchQuery.value);
    searchResults.value = response.data;
  } catch (error) {
    console.error("Lỗi khi tìm khách hàng:", error);
    appModalRef.value?.show({
      title: 'Lỗi',
      message: 'Không thể tìm kiếm khách hàng.',
      isConfirm: false
    });
  } finally {
    isLoading.value = false;
  }
};

// Giữ nguyên debounce (đã đúng)
const debouncedSearch = _.debounce(handleSearch, 300);

// Giữ nguyên selectCustomer (đã đúng)
async function selectCustomer(customer) {
  const confirmed = await appModalRef.value.show({
    title: 'Xác nhận',
    message: `Bạn có chắc chắn chọn khách hàng: ${customer.name}?`,
    isConfirm: true
  });

  if (confirmed) {
    emit('customer-selected', customer);
    await appModalRef.value.show({
      title: 'Thành công',
      message: `Đã chọn khách hàng: ${customer.name}`,
      isConfirm: false
    });
    closeModal();
  }
}

// Giữ nguyên addNewCustomer (đã đúng - Sẽ khớp với thay đổi ở Mục 2)
async function addNewCustomer() {
  if (!newCustomer.name || !newCustomer.phone) {
    await appModalRef.value.show({
      title: 'Lỗi',
      message: 'Vui lòng nhập tên và số điện thoại!',
      isConfirm: false
    });
    return;
  }

  isSaving.value = true;
  
  const customerData = {
    name: newCustomer.name,
    phone: newCustomer.phone,
    address: newCustomer.address // Sẽ được lưu sau khi sửa Mục 2
  };

  try {
    const response = await customerService.addCustomer(customerData);
    const customerToAdd = response.data; 

    // Thêm vào kết quả tìm kiếm để người dùng thấy ngay
    searchResults.value.unshift(customerToAdd);
    
    emit('customer-selected', customerToAdd);

    await appModalRef.value.show({
      title: 'Thành công',
      message: `Đã thêm khách hàng: ${customerToAdd.name}`,
      isConfirm: false
    });

    // Reset form
    newCustomer.name = '';
    newCustomer.phone = '';
    newCustomer.address = '';
    currentTab.value = 'search';
    
    closeModal();

  } catch (error) {
    console.error("Lỗi khi thêm khách hàng:", error);
    await appModalRef.value.show({
      title: 'Lỗi',
      message: 'Có lỗi xảy ra khi thêm khách hàng. Vui lòng thử lại.',
      isConfirm: false
    });
  } finally {
    isSaving.value = false;
  }
}
</script>

<style scoped>
/* (Toàn bộ CSS của bạn giữ nguyên) */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 999;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 700px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}

.modal-header {
  padding: 20px 24px;
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h2 {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
}
 
.tabs {
  display: flex;
  border-bottom: 1px solid #e5e7eb;
  background-color: #f9fafb;
}

.tabs button {
  flex: 1;
  padding: 14px 24px;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  color: #6b7280;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}

.tabs button.active {
  color: #2563eb;
  background: white;
  border-bottom: 2px solid #2563eb;
}

.tabs button:hover:not(.active) {
  background-color: #f3f4f6;
  color: #374151;
}

.modal-body {
  padding: 24px;
  max-height: 500px;
  overflow-y: auto;
}

.tab-content {
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.search-box {
  position: relative;
  margin-bottom: 20px;
}

.search-input {
  width: 100%;
  padding: 12px 120px 12px 16px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 0.95rem;
  box-sizing: border-box;
  transition: border-color 0.2s;
}

.search-input:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.search-btn {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  padding: 8px 20px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: background-color 0.2s;
}

.search-btn:hover {
  background: #1d4ed8;
}

.icon {
  width: 16px;
  height: 16px;
}

.results-list {
  max-height: 350px;
  overflow-y: auto;
}

.result-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f3f4f6;
  transition: background-color 0.2s;
}

.result-item:hover {
  background-color: #f9fafb;
}

.result-item:last-child {
  border-bottom: none;
}

.customer-info {
  flex: 1;
}

.customer-name {
  font-weight: 500;
  color: #1f2937;
  margin-bottom: 4px;
}

.customer-phone {
  font-size: 0.875rem;
  color: #6b7280;
}

.select-btn {
  padding: 8px 20px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  font-size: 0.875rem;
  transition: background-color 0.2s;
}

.select-btn:hover {
  background: #1d4ed8;
}

.no-results {
  text-align: center;
  padding: 40px 20px;
  color: #9ca3af;
  font-size: 0.95rem;
}

.add-form {
  max-width: 100%;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #374151;
  font-size: 0.9rem;
}

.form-input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 0.95rem;
  box-sizing: border-box;
  transition: border-color 0.2s;
}

.form-input:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.save-btn {
  width: 100%;
  padding: 12px 24px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  font-size: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: background-color 0.2s;
  margin-top: 8px;
}

.save-btn:hover {
  background: #1d4ed8;
}

.save-btn:disabled {
  background: #9ca3af;
  cursor: not-allowed;
}

.save-btn .icon {
  width: 20px;
  height: 20px;
}
</style>