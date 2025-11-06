<template>
  <div class="modal-overlay" @click.self="$emit('close')">
    <div class="modal-content">
      <div class="form-card">

        <button class="modal-close" @click="$emit('close')">
          <i class="fa-solid fa-xmark"></i>
        </button>
        <h2>
          <i :class="isEditMode ? 'fa-solid fa-pencil' : 'fa-solid fa-plus-circle'"></i>
          {{ isEditMode ? "Cập nhật Voucher" : "Tạo Voucher mới" }}
        </h2>

        <form @submit.prevent="saveVoucher" class="voucher-form">

          <div class="form-section-title">Thông tin cơ bản</div>
          <div class="form-group">
            <label>Mã Voucher:</label>
            <div class="input-group">
              <span class="input-icon"><i class="fa-solid fa-barcode"></i></span>
              <input v-model.trim="voucher.code" placeholder="VD: SALE50K" />
            </div>
            <span v-if="errors.code" class="error">{{ errors.code }}</span>
          </div>

          <div class="form-group">
            <label>Tên Voucher:</label>
            <div class="input-group">
              <span class="input-icon"><i class="fa-solid fa-tag"></i></span>
              <input v-model.trim="voucher.name" placeholder="VD: Giảm giá 50k" />
            </div>
            <span v-if="errors.name" class="error">{{ errors.name }}</span>
          </div>

          <div class="form-group full-width">
            <label>Mô tả:</label>
            <textarea v-model.trim="voucher.description" placeholder="Mô tả chi tiết chương trình..."></textarea>
            <span v-if="errors.description" class="error">{{ errors.description }}</span>
          </div>

          <div class="form-section-title">Giá trị</div>
          <div class="form-group">
            <label>Loại giảm giá:</label>
            <div class="input-wrapper">
              <i class="fa-solid fa-chevron-down"></i>
              <select v-model="voucher.discountType">
                <option value="percent">Phần trăm (%)</option>
                <option value="fixed">Số tiền cố định (₫)</option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label>Giá trị giảm:</label>
            <div class="input-wrapper">
              <i class="fa-solid fa-coins"></i>
              <input
                type="text"
                v-model="voucher.discountValue"
                @input="removeNonDigits('discountValue')"
                placeholder="Nhập số (VD: 50000 hoặc 10)"
              />
            </div>
            <span v-if="errors.discountValue" class="error">{{ errors.discountValue }}</span>
          </div>

          <div class="form-section-title">Điều kiện áp dụng</div>
          <div class="form-group">
            <label>Số tiền tối thiểu (₫):</label>
            <div class="input-wrapper">
              <i class="fa-solid fa-circle-down"></i>
              <input
                type="text"
                v-model="voucher.minOrderAmount"
                @input="removeNonDigits('minOrderAmount')"
                placeholder="VD: 100000"
              />
            </div>
            <span v-if="errors.minOrderAmount" class="error">{{ errors.minOrderAmount }}</span>
          </div>

          <div class="form-group">
            <label>Giảm giá tối đa (₫):</label>
            <div class="input-wrapper">
              <i class="fa-solid fa-circle-up"></i>
              <input
                type="text"
                v-model="voucher.maxDiscountAmount"
                @input="removeNonDigits('maxDiscountAmount')"
                placeholder="VD: 500000"
              />
            </div>
            <span v-if="errors.maxDiscountAmount" class="error">{{ errors.maxDiscountAmount }}</span>
          </div>

          <div class="form-group">
            <label>Ngày bắt đầu:</label>
            <div class="input-wrapper">
              <i class="fa-solid fa-calendar-days"></i>
              <input type="date" v-model="voucher.startDate" />
            </div>
            <span v-if="errors.startDate" class="error">{{ errors.startDate }}</span>
          </div>

          <div class="form-group">
            <label>Ngày kết thúc:</label>
            <div class="input-wrapper">
              <i class="fa-solid fa-calendar-xmark"></i>
              <input type="date" v-model="voucher.endDate" />
            </div>
            <span v-if="errors.endDate" class="error">{{ errors.endDate }}</span>
          </div>

          <div class="form-section-title">Giới hạn sử dụng</div>
          <div class="form-group">
            <label>Tổng số lượt:</label>
            <div class="input-wrapper">
              <i class="fa-solid fa-ticket"></i>
              <input
                type="text"
                v-model="voucher.quantity"
                @input="removeNonDigits('quantity')"
                placeholder="Để trống = không giới hạn"
              />
            </div>
            <span v-if="errors.quantity" class="error">{{ errors.quantity }}</span>
          </div>

          <div class="form-group">
            <label>Giới hạn/Khách hàng:</label>
            <div class="input-wrapper">
              <i class="fa-solid fa-user-check"></i>
              <input
                type="text"
                v-model="voucher.limitPerCustomer"
                @input="removeNonDigits('limitPerCustomer')"
                placeholder="VD: 1"
              />
            </div>
            <span v-if="errors.limitPerCustomer" class="error">{{ errors.limitPerCustomer }}</span>
          </div>

          <div class="form-section-title">Kích hoạt</div>
          <div class="form-group full-width status-group">
            <label>Trạng thái:</label>
            <label class="toggle-switch">
              <input type="checkbox" v-model="voucher.status">
              <span class="switch-slider"></span>
            </label>
            <span class="status-text">{{ voucher.status ? 'Hoạt động' : 'Ngừng' }}</span>
          </div>


          <div class="form-buttons full-width">
            <button type="button" class="btn btn-cancel" @click="$emit('close')">
              <i class="fa-solid fa-xmark"></i> Hủy
            </button>
            <button type="submit" class="btn btn-save" :disabled="isSaving">
              <i class="fa-solid fa-floppy-disk"></i> {{ isSaving ? 'Đang lưu...' : (isEditMode ? 'Cập nhật' : 'Thêm mới') }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import axios from "axios";
const API_URL = "http://localhost:8080/api/voucher";

const getToday = () => new Date().toISOString().split('T')[0];

export default {
  name: "VoucherModal",
  props: {
    voucherData: {
      type: Object,
      default: null,
    },
  },
  emits: ['close', 'save-success', 'save-error'],
  data() {
    return {
      voucher: {
        id: null,
        code: "",
        name: "",
        description: "",
        discountType: "percent",
        discountValue: "",
        startDate: getToday(),
        endDate: "",
        minOrderAmount: "",
        maxDiscountAmount: "",
        quantity: "",
        limitPerCustomer: "1",
        status: true,
      },
      errors: {},
      isSaving: false,
    };
  },
  computed: {
    isEditMode() {
      return !!this.voucher.id;
    },
  },
  methods: {
    removeNonDigits(field) {
      if (this.voucher[field]) {
        this.voucher[field] = this.voucher[field].toString().replace(/[^\d]/g, "");
      }
    },
    validateForm() {
      this.errors = {};
      if (!this.voucher.code) this.errors.code = "⚠️ Mã voucher không được để trống.";
      if (!this.voucher.name) this.errors.name = "⚠️ Tên voucher không được để trống.";
      if (!this.voucher.description) this.errors.description = "⚠️ Mô tả không được để trống.";
      if (!this.voucher.discountValue) this.errors.discountValue = "⚠️ Giá trị giảm không được để trống.";
      if (!this.voucher.minOrderAmount) this.errors.minOrderAmount = "⚠️ Số tiền tối thiểu không được để trống.";
      if (!this.voucher.maxDiscountAmount) this.errors.maxDiscountAmount = "⚠️ Giảm giá tối đa không được để trống.";
      if (!this.voucher.startDate) this.errors.startDate = "⚠️ Vui lòng chọn ngày bắt đầu.";
      if (!this.voucher.endDate) this.errors.endDate = "⚠️ Vui lòng chọn ngày kết thúc.";
      if (!this.voucher.limitPerCustomer) {
        this.errors.limitPerCustomer = "⚠️ Giới hạn/khách không được trống.";
      } else if (Number(this.voucher.limitPerCustomer) <= 0) {
        this.errors.limitPerCustomer = "⚠️ Giới hạn/khách phải là số dương.";
      }

      if(this.voucher.startDate && this.voucher.endDate && this.voucher.startDate > this.voucher.endDate) {
        this.errors.startDate = "⚠️ Ngày bắt đầu phải trước ngày kết thúc.";
      }
      return Object.keys(this.errors).length === 0;
    },

    async saveVoucher() {
      if (!this.validateForm() || this.isSaving) return;

      this.isSaving = true;
      this.errors = {};

      const payload = {
        ...this.voucher,
        status: this.voucher.status ? 1 : 0
      };

      if (payload.quantity === "") {
        payload.quantity = null;
      }

      try {
        if (this.isEditMode) {
          await axios.put(`${API_URL}/${this.voucher.id}`, payload);
        } else {
          await axios.post(API_URL, payload);
        }
        this.$emit('save-success');
      } catch (err) {
        console.error("Lỗi khi lưu voucher:", err);
        const errorMessage = err.response?.data?.message || 'Đã có lỗi xảy ra. Vui lòng thử lại.';
        this.$emit('save-error', errorMessage);
      } finally {
        this.isSaving = false;
      }
    },

    formatDateForInput(date) {
      if (!date) return '';
      return new Date(date).toISOString().split('T')[0];
    }
  },
  created() {
    if (this.voucherData) {
      this.voucher = {
        ...this.voucher,
        ...this.voucherData,
        status: this.voucherData.status === 1,
        startDate: this.formatDateForInput(this.voucherData.startDate),
        endDate: this.formatDateForInput(this.voucherData.endDate)
      };
    }
  },
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.6);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease-out;
}

.modal-content {
  position: relative;
  max-width: 800px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  border-radius: 12px;
  transform: scale(0.95);
  animation: zoomIn 0.3s ease-out forwards;
}

.modal-content::-webkit-scrollbar {
  width: 6px;
}
.modal-content::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 6px;
}
.modal-content::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.modal-close {
  position: absolute;
  top: 0.8rem;
  right: 1rem;
  font-size: 1.25rem;
  color: #6b7280;
  background: none;
  border: none;
  cursor: pointer;
  line-height: 1;
  padding: 0.5rem;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  transition: all 0.2s;
  z-index: 10;
}
.modal-close:hover {
  color: #1f2937;
  background-color: #f3f4f6;
  transform: rotate(90deg);
}

.form-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.1);
  padding: 2rem 2.5rem;
}
.form-card h2 {
  font-size: 1.5rem;
  font-weight: 700;
  margin-bottom: 2rem;
  color: #111827;
  border-bottom: 1px solid #e5e7eb;
  padding-bottom: 1rem;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}
.form-card h2 i {
  color: #4f46e5;
}

.voucher-form {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.25rem 1.5rem;
}

.form-section-title {
  grid-column: 1 / -1;
  margin-top: 0.5rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid #e5e7eb;
  font-size: 0.875rem;
  font-weight: 600;
  color: #4f46e5;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}
.voucher-form .form-section-title:first-of-type {
  margin-top: 0;
}

.form-group {
  display: flex;
  flex-direction: column;
}
.form-group.full-width {
  grid-column: 1 / -1;
}
.form-group.status-group {
  flex-direction: row;
  align-items: center;
  gap: 1rem;
}
.form-group.status-group label {
  margin-bottom: 0;
}
.status-text {
  font-weight: 600;
  color: #374151;
}

.form-group label {
  font-weight: 600;
  margin-bottom: 0.5rem;
  font-size: 0.875rem;
  color: #374151;
}

input[type="text"],
input[type="date"],
select,
textarea {
  width: 100%;
  padding: 0.75rem 1rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 0.875rem;
  box-sizing: border-box;
  transition: border-color 0.2s, box-shadow 0.2s;
  font-family: 'Roboto', sans-serif;
  background-color: #ffffff;
}
input:focus, select:focus, textarea:focus {
  border-color: #4f46e5;
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
  outline: none;
  background-color: #ffffff;
}
textarea {
  min-height: 100px;
  resize: vertical;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}
.input-wrapper > i {
  position: absolute;
  left: 0.875rem;
  font-size: 0.875rem;
  color: #9ca3af;
  pointer-events: none;
}
.input-wrapper input,
.input-wrapper select {
  padding-left: 2.75rem;
}
.input-wrapper input[type="date"] {
  padding-right: 1rem;
}

.input-group {
  display: flex;
  align-items: center;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  transition: border-color 0.2s, box-shadow 0.2s;
  background-color: #ffffff;
}
.input-group:focus-within {
  border-color: #4f46e5;
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
}
.input-group .input-icon {
  padding: 0 0.875rem;
  color: #6b7280;
  background-color: #f9fafb;
  border-right: 1px solid #d1d5db;
  align-self: stretch;
  display: flex;
  align-items: center;
  border-top-left-radius: 7px;
  border-bottom-left-radius: 7px;
}
.input-group input {
  flex: 1;
  min-width: 0;
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
  padding: 0.75rem 1rem !important;
  background-color: #ffffff !important;
  border-radius: 0 8px 8px 0 !important;
}

.toggle-switch {
  position: relative;
  display: inline-block;
  width: 50px;
  height: 28px;
}
.toggle-switch input {
  opacity: 0;
  width: 0;
  height: 0;
}
.switch-slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #ccc;
  transition: 0.4s;
  border-radius: 28px;
}
.switch-slider:before {
  position: absolute;
  content: "";
  height: 20px;
  width: 20px;
  left: 4px;
  bottom: 4px;
  background-color: white;
  transition: 0.4s;
  border-radius: 50%;
  box-shadow: 0 1px 3px rgba(0,0,0,0.2);
}
input:checked + .switch-slider {
  background-color: #4f46e5;
}
input:checked + .switch-slider:before {
  transform: translateX(22px);
}

.form-buttons {
  display: flex;
  justify-content: center;
  gap: 0.75rem;
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid #e5e7eb;
}

.btn {
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  border: 1px solid transparent;
  font-size: 0.875rem;
}
.btn i {
  font-size: 1.1em;
}
.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-save {
  background-color: #4f46e5;
  color: white;
  box-shadow: 0 4px 10px rgba(79, 70, 229, 0.2);
}
.btn-save:hover:not(:disabled) {
  background-color: #4338ca;
  box-shadow: 0 6px 12px rgba(79, 70, 229, 0.3);
}
.btn-cancel {
  background: #f3f4f6;
  color: #374151;
  border: 1px solid #d1d5db;
}
.btn-cancel:hover {
  background: #e5e7eb;
}

.error {
  color: #ef4444;
  font-weight: 500;
  margin-top: 0.5rem;
  font-size: 0.8rem;
  display: block;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
@keyframes zoomIn {
  from { transform: scale(0.95); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

</style>
