<template>
  <div class="voucher-container">
    <h1> Quản lý Voucher</h1>

    <div class="top-bar">
      <div class.="search-wrapper">
        <input
          v-model="searchTerm"
          placeholder="Tìm kiếm voucher..."
          class="search-input"
        />
      </div>
      <button @click="openModal(null)" class="btn btn-add">
        <i class="fa-solid fa-plus"></i> Thêm mới
      </button>
    </div>

    <div class="table-wrapper">
      <table class="voucher-table">
        <thead>
        <tr>
          <th>ID</th>
          <th>Mã</th>
          <th>Tên</th>
          <th>Loại</th>
          <th>Giá trị</th>
          <th>Bắt đầu</th>
          <th>Kết thúc</th>
          <th>Mô tả</th>
          <th>Tối thiểu</th>
          <th>Giảm tối đa</th> <th>Số lượng</th> <th>Giới hạn/KH</th> <th>Trạng thái</th>
          <th>Hành động</th>
        </tr>
        </thead>
        <tbody>
        <tr v-if="filteredVouchers.length === 0">
          <td colspan="14" style="text-align: center; padding: 2rem;">Không tìm thấy voucher nào.</td>
        </tr>
        <tr v-for="v in filteredVouchers" :key="v.id">
          <td>{{ v.id }}</td>
          <td>{{ v.code }}</td>
          <td>{{ v.name }}</td>
          <td>{{ v.discountType === 'percent' ? 'Phần trăm (%)' : 'Cố định (₫)' }}</td>
          <td>{{ v.discountType === 'percent' ? v.discountValue + '%' : v.discountValue.toLocaleString() + '₫' }}</td>
          <td>{{ formatDate(v.startDate) }}</td>
          <td>{{ formatDate(v.endDate) }}</td>
          <td :title="v.description">{{ v.description }}</td>
          <td>{{ v.minOrderAmount && v.minOrderAmount.toLocaleString() + '₫' }}</td>
          <td>{{ v.maxDiscountAmount && v.maxDiscountAmount.toLocaleString() + '₫' }}</td>

          <td>{{ v.quantity === null ? 'Không giới hạn' : (v.usageCount + ' / ' + v.quantity) }}</td>
          <td>{{ v.limitPerCustomer }}</td>

          <td>
              <span :class="['status-badge', getStatusClass(v)]">
                {{ getStatusText(v) }}
              </span>
          </td>
          <td>
            <button @click="openModal(v)" class="btn-icon btn-edit" title="Sửa">
              <i class="fa-solid fa-pencil"></i>
            </button>
            <button @click="deleteVoucher(v.id)" class="btn-icon btn-delete" title="Xóa">
              <i class="fa-solid fa-trash-can"></i>
            </button>
          </td>
        </tr>
        </tbody>
      </table>
    </div>

    <VoucherModal
      v-if="showModal"
      :voucherData="selectedVoucher"
      @close="closeModal"
      @save-success="onSaveSuccess"
      @save-error="onSaveError"
    />

    <AppModal ref="appModal" />
  </div>
</template>

<script>
import axios from "axios";
import VoucherModal from "@/components/VoucherModal.vue";
import AppModal from "@/components/AppModal.vue";

const API_URL = "http://localhost:8080/api/voucher";

export default {
  name: "VoucherList",
  components: {
    VoucherModal,
    AppModal,
  },
  data() {
    return {
      vouchers: [],
      searchTerm: "",
      showModal: false,
      selectedVoucher: null,
    };
  },
  computed: {
    filteredVouchers() {
      if (!this.searchTerm) {
        return this.vouchers;
      }
      return this.vouchers.filter((v) =>
        v.name?.toLowerCase().includes(this.searchTerm.toLowerCase())
      );
    },
  },
  methods: {
    async loadVouchers() {
      try {
        const res = await axios.get(API_URL);
        // API giờ sẽ trả về 'maxDiscountAmount', 'quantity', 'usageCount', 'limitPerCustomer'
        this.vouchers = res.data;
      } catch (err) {
        console.error("Lỗi khi tải voucher:", err);
        this.$refs.appModal.show({
          title: 'Lỗi',
          message: 'Không thể tải danh sách voucher. Vui lòng thử lại sau.'
        });
      }
    },

    async deleteVoucher(id) {
      const confirmed = await this.$refs.appModal.show({
        title: 'Xác nhận xóa',
        message: 'Bạn có chắc muốn xóa voucher này không? Hành động này không thể hoàn tác.',
        isConfirm: true
      });

      if (!confirmed) return;

      try {
        await axios.delete(`${API_URL}/${id}`);
        this.$refs.appModal.show({
          title: 'Thành công',
          message: 'Đã xóa voucher thành công.'
        });
        this.loadVouchers();
      } catch (err) {
        console.error("Lỗi khi xóa voucher:", err);
        this.$refs.appModal.show({
          title: 'Lỗi',
          message: 'Đã có lỗi xảy ra khi xóa voucher.'
        });
      }
    },

    // --- Các hàm quản lý Modal ---
    openModal(voucher) {
      if (voucher) {
        this.selectedVoucher = { ...voucher };
      } else {
        this.selectedVoucher = null;
      }
      this.showModal = true;
    },
    closeModal() {
      this.showModal = false;
      this.selectedVoucher = null;
    },

    onSaveSuccess() {
      this.closeModal();
      this.loadVouchers();
      this.$refs.appModal.show({
        title: 'Thành công',
        message: 'Đã lưu voucher thành công!'
      });
    },

    onSaveError(errorMessage) {
      this.$refs.appModal.show({
        title: 'Lỗi',
        message: errorMessage
      });
    },

    // --- Các hàm tiện ích ---
    getStatusClass(v) {
      const now = new Date();
      const end = new Date(v.endDate);
      if (!v.status) return "status-stopped";
      // THÊM MỚI 4: Kiểm tra số lượng
      if (v.quantity !== null && v.usageCount >= v.quantity) return "status-stopped";
      return now <= end ? "status-active" : "status-expired";
    },
    getStatusText(v) {
      const now = new Date();
      const end = new Date(v.endDate);
      if (!v.status) return "Ngừng";
      // THÊM MỚI 5: Kiểm tra số lượng
      if (v.quantity !== null && v.usageCount >= v.quantity) return "Hết lượt";
      return now <= end ? "Hoạt động" : "Hết hạn";
    },
    formatDate(date) {
      return date ? new Date(date).toLocaleDateString("vi-VN") : "";
    },
  },
  mounted() {
    this.loadVouchers();
  },
};
</script>

<style scoped>
/* Import Font Awesome Icons (nếu chưa có) */
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

/* --- Reset & Base Styles --- */
.voucher-container {
  max-width: 100%;
  margin: auto;
  padding: 2rem;
  font-family: 'Roboto', sans-serif;
  background-color: #f3f4f6;
  color: #1f2937;
}

/* --- Page Header --- */
h1 {
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}
h1 i {
  color: #4f46e5;
}

/* --- Top Bar (Search & Add Button) --- */
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding: 1rem 1.5rem;
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.search-input {
  padding: 0.6rem 0.75rem 0.6rem 2.5rem;
  border-radius: 8px;
  border: 1px solid #d1d5db;
  min-width: 350px;
  font-size: 0.9rem;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%239ca3af' width='20px' height='20px'%3E%3Cpath d='M15.5 14h-.79l-.28-.27A6.5 6.5 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: 12px center;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.search-input::placeholder {
  color: #9ca3af;
}
.search-input:focus {
  outline: none;
  border-color: #4f46e5;
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
}

/* Nút bấm chung */
.btn {
  padding: 0.6rem 1.25rem;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  border: 1px solid transparent;
  font-size: 0.875rem; /* 14px */
}
.btn i {
  font-size: 1em;
}

.btn-add {
  background-color: #4f46e5;
  color: white;
}
.btn-add:hover {
  background-color: #4338ca;
}

/* --- Bảng dữ liệu --- */
.table-wrapper {
  overflow-x: auto;
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.voucher-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.875rem; /* 14px */
}
.voucher-table th, .voucher-table td {
  padding: 0.9rem 1rem;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
  vertical-align: middle;
}
.voucher-table th {
  background: #f9fafb;
  color: #6b7280;
  font-weight: 600;
  font-size: 0.75rem; /* 12px */
  text-transform: uppercase;
  white-space: nowrap;
}
.voucher-table tbody tr:last-child td {
  border-bottom: none;
}
.voucher-table tbody tr:hover {
  background-color: #f9fafb;
}
.voucher-table td {
  color: #374151;
}

/* THAY ĐỔI 4: Cập nhật CSS selector cho các cột mới */
.voucher-table th:nth-child(1), .voucher-table td:nth-child(1), /* ID */
.voucher-table th:nth-child(4), .voucher-table td:nth-child(4), /* Loại */
.voucher-table th:nth-child(5), .voucher-table td:nth-child(5), /* Giá trị */
.voucher-table th:nth-child(9), .voucher-table td:nth-child(9), /* Tối thiểu */
.voucher-table th:nth-child(10),.voucher-table td:nth-child(10),/* Giảm tối đa */
.voucher-table th:nth-child(11),.voucher-table td:nth-child(11),/* Số lượng */
.voucher-table th:nth-child(12),.voucher-table td:nth-child(12),/* Giới hạn/KH */
.voucher-table th:nth-child(13),.voucher-table td:nth-child(13),/* Trạng thái */
.voucher-table th:nth-child(14),.voucher-table td:nth-child(14) /* Hành động */
{
  text-align: center;
}

/* Giới hạn chiều rộng cột Mô tả */
.voucher-table th:nth-child(8), .voucher-table td:nth-child(8) {
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Nút trong bảng */
.btn-icon {
  border: none;
  background: none;
  cursor: pointer;
  font-size: 1rem; /* 16px */
  padding: 6px;
  color: #6b7280;
  transition: color 0.2s;
  line-height: 1;
  width: 32px;
  height: 32px;
  border-radius: 50%;
}
.btn-icon:hover {
  background-color: #f3f4f6;
}
.btn-edit:hover { color: #4f46e5; }
.btn-delete:hover { color: #ef4444; }

/* Trạng thái trong bảng */
.status-badge {
  padding: 4px 10px;
  border-radius: 9999px;
  font-size: 12px;
  font-weight: 500;
  display: inline-block;
  white-space: nowrap;
}
.status-active { background-color: #d1fae5; color: #065f46; } /* Xanh lá */
.status-expired { background-color: #FEF3C7; color: #92400E; } /* Vàng cam */
/* THÊM MỚI 6: Thêm màu cho trạng thái Hết lượt (giống Ngừng) */
.status-stopped { background-color: #fee2e2; color: #991b1b; } /* Đỏ */

</style>
