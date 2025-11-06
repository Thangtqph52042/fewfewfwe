<template>
  <div class="bill-detail-page">
    <div class="container">

      <div class="header">
        <button @click="goBack" class="btn btn-back">
          <i class="fas fa-arrow-left"></i>
          Quay lại danh sách
        </button>
        <div class="header-status" v-if="bill">
          <span>Trạng thái:</span>
          <span class="status-badge" :class="getStatusClass(bill.status)">
            {{ getStatusText(bill.status) }}
          </span>
        </div>
      </div>

      <div v-if="isLoading" class="loading-full-page">
        <i class="fas fa-spinner fa-spin"></i> Đang tải chi tiết hóa đơn...
      </div>
      <div velse-if="errorMessage" class="error-full-page">
        {{ errorMessage }}
      </div>

      <div v-if="bill" class="main-content">

        <div class="left-column">

          <div class="card">
            <div class="card-header">
              <h2>Thông tin Khách hàng & Giao hàng</h2>
              <span class="bill-code">{{ bill.code }}</span>
            </div>
            <div class="card-body">
              <div class="info-grid">
                <div class="info-item">
                  <span class="label">Khách hàng:</span>
                  <span class="value">{{ bill.consigneeName }}</span>
                </div>
                <div class="info-item">
                  <span class="label">Nhân viên tạo:</span>
                  <span class="value">{{ bill.staff ? bill.staff.name : 'N/A' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">Số điện thoại:</span>
                  <span class="value">{{ bill.phoneNumber }}</span>
                </div>
                <div class="info-item">
                  <span class="label">Ngày tạo:</span>
                  <span class="value">{{ formatDate(bill.createDate) }}</span>
                </div>
                <div class="info-item full-width">
                  <span class="label">Email:</span>
                  <span class="value">{{ bill.email }}</span>
                </div>
                <div class="info-item full-width">
                  <span class="label">Địa chỉ giao hàng:</span>
                  <span class="value">{{ bill.shippingAddress }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="card">
            <div class="card-header">
              <h2>Chi tiết sản phẩm</h2>
            </div>
            <div class="card-body no-padding">
              <table class="detail-table">
                <thead>
                <tr>
                  <th>Sản phẩm</th>
                  <th class="text-center">Số lượng</th>
                  <th class="text-right">Đơn giá (lúc mua)</th>
                  <th class="text-right">Thành tiền</th>
                </tr>
                </thead>
                <tbody>
                <tr v-for="item in bill.billDetails" :key="item.id">
                  <td>
                    <div class="product-info">
                      <div class="product-name">
                        {{ item.productDetail ? item.productDetail.productName : 'Sản phẩm lỗi' }}
                        <span class="product-variant">
                          {{ item.productDetail ? (item.productDetail.colorName + ' - ' + item.productDetail.sizeName) : 'N/A' }}
                        </span>
                      </div>
                    </div>
                  </td>
                  <td class="text-center">{{ item.quantity }}</td>
                  <td class="text-right">{{ formatCurrency(item.priceAtPurchase) }}</td>
                  <td class="text-right">{{ formatCurrency(item.quantity * item.priceAtPurchase) }}</td>
                </tr>
                </tbody>
              </table>
            </div>
            <div class="card-footer summary-footer">
              <div class="summary-row">
                <span>Tổng tiền hàng:</span>
                <span class="value">{{ formatCurrency(bill.subTotal) }}</span>
              </div>
              <div class="summary-row">
                <span>Phí vận chuyển:</span>
                <span class="value">{{ formatCurrency(bill.shippingFee) }}</span>
              </div>
              <div class="summary-row discount">
                <span>Giảm giá (Voucher/KM):</span>
                <span class="value">- {{ formatCurrency(bill.discountValue) }}</span>
              </div>
              <div class="summary-row payment-method">
                <span>Thanh toán:</span>
                <span class="value">{{ bill.paymentMethod ? bill.paymentMethod.name : 'N/A' }}</span>
              </div>
              <div class="summary-row total">
                <span>Khách phải trả:</span>
                <span class="value total-value">{{ formatCurrency(bill.grandTotal) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="right-column">
          <div class="card status-update-card">
            <div class="card-header">
              <h2>Cập nhật trạng thái</h2>
            </div>
            <div class="card-body">
              <div class="form-group">
                <label for="statusSelect">Chuyển trạng thái:</label>
                <select id="statusSelect" v-model="selectedStatus" :disabled="bill.status === 2 || bill.status === 0">
                  <option :value="1">Chờ xác nhận</option>
                  <option :value="2">Đã hoàn thành</option>
                  <option :value="0">Hủy đơn hàng</option>
                </select>
              </div>
              <div class="form-group">
                <label for="statusNote">Ghi chú (bắt buộc khi hủy):</label>
                <textarea
                  id="statusNote"
                  v-model="statusNote"
                  placeholder="Nhập lý do hoặc ghi chú..."
                  :disabled="bill.status === 2 || bill.status === 0"
                ></textarea>
              </div>
              <button
                class="btn btn-primary"
                @click="handleUpdateStatus"
                :disabled="isUpdating || bill.status === 2 || bill.status === 0"
              >
                <i :class="isUpdating ? 'fas fa-spinner fa-spin' : 'fas fa-save'"></i>
                {{ isUpdating ? 'Đang lưu...' : 'Lưu thay đổi' }}
              </button>
            </div>
          </div>

          <div class="card">
            <div class="card-header">
              <h2>Lịch sử đơn hàng</h2>
            </div>
            <div class="card-body">
              <ul class="timeline" v-if="bill.billHistory && bill.billHistory.length > 0">
                <li v-for="history in bill.billHistory" :key="history.id" class="timeline-item">
                  <div class="timeline-dot"></div>
                  <div class="timeline-content">
                    <span class="timeline-status">{{ getStatusText(history.status) }}</span>
                    <span class="timeline-date">{{ formatDate(history.updateDate) }}</span>
                    <p v-if="history.note" class="timeline-note">Ghi chú: {{ history.note }}</p>
                  </div>
                </li>
              </ul>
              <p v-else>Chưa có lịch sử cập nhật.</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <AppModal ref="appModal" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import AppModal from '@/components/AppModal.vue';
// === SỬA 7: IMPORT SERVICE THẬT ===
import BillService from '@/services/BillService.js';

const route = useRoute();
const router = useRouter();

const appModal = ref(null);

const bill = ref(null);
// const billDetails = ref([]); // Bỏ, vì nó nằm trong bill.billDetails
// const billHistory = ref([]); // Bỏ, vì nó nằm trong bill.billHistory

const isLoading = ref(true);
const isUpdating = ref(false);
const errorMessage = ref('');

const selectedStatus = ref(null);
const statusNote = ref('');

// === SỬA 8: XÓA BỎ DỮ LIỆU GIẢ LẬP ===
// const mockBillDatabase = { ... };

// === SỬA 9: CẬP NHẬT API CALL ===
const fetchBillDetails = async (id) => {
  isLoading.value = true;
  errorMessage.value = '';
  try {
    // Gọi API thật bằng service (file bạn đã gửi)
    const apiData = await BillService.getBillWithDetails(id);

    if (!apiData) {
      throw new Error("Không tìm thấy HĐ");
    }

    bill.value = apiData;
    // Dữ liệu chi tiết và lịch sử giờ đã nằm trong bill.value
    // billDetails.value = apiData.billDetails; // Không cần nữa
    // billHistory.value = apiData.billHistory; // Không cần nữa

    selectedStatus.value = apiData.status;

  } catch (err) {
    console.error("Lỗi khi tải chi tiết hóa đơn:", err);
    errorMessage.value = 'Không thể tải chi tiết hóa đơn. Hóa đơn không tồn tại hoặc có lỗi xảy ra.';
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
  const billId = route.params.id;
  if (billId) {
    fetchBillDetails(billId);
  } else {
    errorMessage.value = "Không có ID hóa đơn.";
    isLoading.value = false;
  }
});

// === SỬA 10: CẬP NHẬT HÀM UPDATE STATUS ===
const handleUpdateStatus = async () => {
  if (!appModal.value || !bill.value) return;

  if (selectedStatus.value === bill.value.status) {
    appModal.value.show({
      title: 'Thông báo',
      message: 'Bạn chưa thay đổi trạng thái.'
    });
    return;
  }

  if (selectedStatus.value === 0 && !statusNote.value) {
    appModal.value.show({
      title: 'Yêu cầu',
      message: 'Vui lòng nhập lý do/ghi chú khi hủy đơn.'
    });
    return;
  }

  const confirmed = await appModal.value.show({
    title: 'Xác nhận cập nhật',
    message: `Bạn có chắc muốn cập nhật trạng thái đơn hàng thành "${getStatusText(selectedStatus.value)}"?`,
    isConfirm: true
  });

  if (confirmed) {
    isUpdating.value = true;
    try {
      // Gói dữ liệu để gửi đi
      const updateData = {
        status: selectedStatus.value,
        note: statusNote.value || `Cập nhật trạng thái thành ${getStatusText(selectedStatus.value)}`
      };

      // Gọi API thật (hàm này đã có trong BillService.js)
      // Lưu ý: Backend của bạn (BillController) cần endpoint cho 'updateBillStatus'
      // Dựa trên BillService.js, nó đang gọi: PATCH /api/bills/{id}/status
      await BillService.updateBillStatus(bill.value.id, selectedStatus.value);

      appModal.value.show({
        title: 'Thành công',
        message: 'Đã cập nhật trạng thái hóa đơn thành công.'
      });

      statusNote.value = ''; // Xóa ghi chú
      fetchBillDetails(bill.value.id); // Tải lại dữ liệu

    } catch (err) {
      console.error("Lỗi khi cập nhật trạng thái:", err);
      appModal.value.show({
        title: 'Thất bại',
        message: 'Có lỗi xảy ra khi cập nhật. Vui lòng thử lại.'
      });
    } finally {
      isUpdating.value = false;
    }
  }
};

const goBack = () => {
  router.push({ name: 'BillList' });
};

// --- (Các hàm helper giữ nguyên) ---
const formatDate = (dateStr) => {
  if (!dateStr) return 'N/A';
  return new Date(dateStr).toLocaleString('vi-VN', {
    day: '2-digit', month: '2-digit', year: 'numeric',
    hour: '2-digit', minute: '2-digit'
  });
};

const formatCurrency = (value) => {
  if (value == null || isNaN(value)) return '0 ₫';
  return Number(value).toLocaleString('vi-VN', { style: 'currency', currency: 'VND' });
};

const getStatusClass = (status) => {
  // Cập nhật lại logic class (bỏ 2, 3)
  if (status === 2) return 'status-completed'; // Đã hoàn thành
  if (status === 1) return 'status-pending';   // Chờ xác nhận
  if (status === 0) return 'status-cancelled'; // Đã hủy
  return 'status-unknown';
};

const getStatusText = (status) => {
  const statusMap = {
    0: 'Đã hủy',
    1: 'Chờ xác nhận',
    2: 'Đã hoàn thành',
    // 3: 'Đang giao',
    // 4: 'Đã hoàn thành',
    // 5: 'Trả hàng'
  };
  return statusMap[status] || 'Không rõ';
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

:root {
  --primary-color: #4f46e5;
  --danger-color: #ef4444;
  --success-color: #22c55e;
  --warning-color: #f59e0b;
  --info-color: #3b82f6;
  --background-color: #f3f4f6;
  --text-color: #1f2937;
  --subtle-text-color: #6b7280;
  --border-color: #e5e7eb;
  --card-background: #ffffff;
}

.bill-detail-page {
  background-color: var(--background-color);
  min-height: 100vh;
  padding: 2rem;
  font-family: 'Roboto', sans-serif;
}

.container {
  max-width: 1400px;
  margin: auto;
}

/* Header */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
  gap: 1rem;
}
.btn {
  padding: 0.6rem 1.25rem;
  border: none;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}
.btn-back {
  background-color: var(--card-background);
  color: var(--text-color);
  border: 1px solid var(--border-color);
}
.btn-back:hover {
  background-color: #f9fafb;
}
.header-status {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 1.1rem;
  font-weight: 500;
}

/* Loading / Error */
.loading-full-page, .error-full-page {
  text-align: center;
  padding: 4rem;
  font-size: 1.25rem;
  color: var(--subtle-text-color);
  background: var(--card-background);
  border-radius: 12px;
}
.loading-full-page .fa-spinner {
  color: var(--primary-color);
  margin-right: 0.5rem;
}
.error-full-page {
  color: var(--danger-color);
}

/* Layout chính */
.main-content {
  display: grid;
  grid-template-columns: 1fr;
  gap: 1.5rem;
}
@media (min-width: 1024px) {
  .main-content {
    grid-template-columns: 3fr 2fr;
  }
}
.left-column, .right-column {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* Card */
.card {
  background: var(--card-background);
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.05), 0 2px 4px -2px rgb(0 0 0 / 0.05);
  border: 1px solid var(--border-color);
  overflow: hidden;
}
.card-header {
  padding: 1rem 1.5rem;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-header h2 {
  font-size: 1.25rem;
  font-weight: 600;
  margin: 0;
}
.bill-code {
  font-family: monospace;
  font-size: 1rem;
  color: var(--primary-color);
  font-weight: 700;
  background-color: #eef2ff;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
}
.card-body {
  padding: 1.5rem;
}
.card-body.no-padding {
  padding: 0;
  overflow-x: auto;
}

/* Thông tin khách hàng */
.info-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 1rem 1.5rem;
}
@media (min-width: 640px) {
  .info-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
.info-item {
  display: flex;
  flex-direction: column;
}
.info-item.full-width {
  grid-column: 1 / -1;
}
.info-item .label {
  font-size: 0.875rem;
  color: var(--subtle-text-color);
  margin-bottom: 0.25rem;
}
.info-item .value {
  font-size: 1rem;
  font-weight: 500;
  word-break: break-word;
}

/* Bảng chi tiết sản phẩm */
.detail-table {
  width: 100%;
  border-collapse: collapse;
}
.detail-table th, .detail-table td {
  padding: 1rem 1.5rem;
  border-bottom: 1px solid var(--border-color);
  text-align: left;
  white-space: nowrap;
}
.detail-table tr:last-child td {
  border-bottom: none;
}
.detail-table th {
  background: #f9fafb;
  font-size: 0.875rem;
  color: var(--subtle-text-color);
  text-transform: uppercase;
}
.detail-table .text-center { text-align: center; }
.detail-table .text-right { text-align: right; }

.product-info { display: flex; align-items: center; gap: 1rem; }
.product-name { font-weight: 500; }
.product-variant {
  display: block;
  font-size: 0.85rem;
  color: var(--subtle-text-color);
}
/* .product-thumb { width: 40px; height: 40px; border-radius: 4px; object-fit: cover; } */

/* Tổng kết */
.summary-footer {
  padding: 1.5rem;
  background-color: #f9fafb;
  border-top: 1px solid var(--border-color);
}
.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.75rem;
  font-size: 1rem;
}
.summary-row:last-child { margin-bottom: 0; }
.summary-row span:first-child {
  color: var(--subtle-text-color);
}
.summary-row .value {
  font-weight: 600;
}
.summary-row.discount .value {
  color: var(--danger-color);
}
.summary-row.payment-method .value {
  font-style: italic;
  color: var(--text-color);
}
.summary-row.total {
  padding-top: 1rem;
  margin-top: 0.5rem;
  border-top: 1px dashed var(--border-color);
  font-size: 1.25rem;
  font-weight: 700;
}
.summary-row .total-value {
  color: var(--danger-color);
}

/* Cập nhật trạng thái */
.form-group {
  margin-bottom: 1rem;
}
.form-group label {
  display: block;
  font-weight: 500;
  margin-bottom: 0.5rem;
}
.form-group select, .form-group textarea {
  width: 100%;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  font-size: 1rem;
  font-family: 'Roboto', sans-serif;
  box-sizing: border-box;
}
.form-group textarea {
  min-height: 80px;
  resize: vertical;
}
.btn-primary {
  width: 100%;
  background-color: var(--primary-color);
  color: white;
  justify-content: center;
}
.btn-primary:hover:not(:disabled) {
  background-color: #4338ca;
}
.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* Lịch sử */
.timeline {
  list-style: none;
  padding: 0;
  margin: 0;
}
.timeline-item {
  position: relative;
  padding-left: 1.75rem;
  padding-bottom: 1.5rem;
}
.timeline-item:last-child {
  padding-bottom: 0;
}
.timeline-dot {
  position: absolute;
  left: 0;
  top: 4px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background-color: var(--primary-color);
  border: 2px solid #fff;
}
.timeline-item::before {
  content: '';
  position: absolute;
  left: 6px;
  top: 10px;
  width: 2px;
  height: 100%;
  background-color: var(--border-color);
}
.timeline-item:last-child::before {
  display: none;
}
.timeline-content {
  margin-top: -2px;
}
.timeline-status {
  font-weight: 600;
  display: block;
  font-size: 1rem;
  color: var(--text-color);
}
.timeline-date {
  font-size: 0.85rem;
  color: var(--subtle-text-color);
}
.timeline-note {
  font-size: 0.9rem;
  margin-top: 0.5rem;
  margin-bottom: 0;
  background: #f9fafb;
  padding: 0.5rem 0.75rem;
  border-radius: 4px;
  color: var(--subtle-text-color);
}

/* Badge Trạng thái */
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
.status-shipping {
  background-color: #dbeafe;
  color: #1e40af;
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
</style>
