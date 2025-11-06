<template>
  <div class="customer-container">
    <div class="header-section">
      <h1 class="title">Quản lý Khách hàng</h1>
      <button @click="toggleCreateForm" class="btn" :class="isCreating ? 'btn-close' : 'btn-primary'">
        <template v-if="isCreating">
          <i class="fas fa-times"></i>
        </template>
        <template v-else>
          Thêm Khách hàng Mới
        </template>
      </button>
    </div>

    <div v-show="editingId || isCreating" class="form-card">
      <h2 class="form-title">
        {{ editingId ? 'Cập nhật Khách hàng: ' + form.name : 'Thêm Khách hàng' }}
      </h2>
      <form @submit.prevent="saveCustomer">
        <div class="form-grid">
          <!-- Hàng 1: Chỉ hiển thị khi Sửa -->
          <div v-if="editingId" class="form-group">
            <label>ID</label>
            <input :value="form.id" type="text" disabled />
          </div>

          <div v-if="editingId" class="form-group">
            <label>Code</label>
            <input :value="form.code || 'Chưa có Code'" type="text" disabled />
          </div>

          <!-- Sửa lỗi lệch:
               - Khi Sửa (editingId=true): 'full-width' không được áp dụng, ô này chiếm cột 3.
               - Khi Thêm (editingId=false): 'full-width' được áp dụng, ô này chiếm cả 3 cột (1 / -1).
          -->
          <div class="form-group" :class="{ 'full-width': !editingId }">
            <label for="name">Họ tên (*)</label>
            <input
              v-model="form.name"
              id="name"
              type="text"
              placeholder="Nhập họ tên"
              required
              :class="{'is-invalid': validationErrors.name}"
            />
            <div v-if="validationErrors.name" class="error-message">{{ validationErrors.name }}</div>
          </div>

          <!-- Hàng 2: Luôn bắt đầu từ cột 1 -->
          <div class="form-group">
            <label for="phone">Số điện thoại (*)</label>
            <input
              v-model="form.phone"
              id="phone"
              type="text"
              placeholder="Nhập số điện thoại"
              required
              :class="{'is-invalid': validationErrors.phone}"
            />
            <div v-if="validationErrors.phone" class="error-message">{{ validationErrors.phone }}</div>
          </div>

          <div class="form-group">
            <label for="email">Email</label>
            <input v-model="form.email" id="email" type="email" placeholder="Nhập email" />
          </div>

          <div class="form-group">
            <label for="gender">Giới tính</label>
            <select v-model="form.gender" id="gender">
              <option :value="true">Nam</option>
              <option :value="false">Nữ</option>
            </select>
          </div>

          <!-- Hàng 3 -->
          <div class="form-group">
            <label for="birthDate">Ngày sinh</label>
            <input v-model="form.birthDate" id="birthDate" type="date" />
          </div>

          <div class="form-group">
            <label for="status">Trạng thái</label>
            <select v-model.number="form.status" id="status">
              <option :value="1">Hoạt động</option>
              <option :value="0">Ngừng hoạt động</option>
            </select>
          </div>

          <!-- Hàng 4: Nút bấm -->
          <div class="btn-group full-width">
            <button type="submit" class="btn btn-primary btn-form">
              {{ editingId ? 'Lưu Cập nhật' : 'Thêm Mới' }}
            </button>
            <button type="button" @click="resetForm" class="btn btn-secondary btn-form">
              Hủy
            </button>
          </div>
        </div>
      </form>
    </div>

    <!-- Thanh tìm kiếm -->
    <div class="toolbar-section">
      <div class="search-bar">
        <input
          type="text"
          v-model="searchQuery"
          placeholder="Tìm theo mã, tên, SĐT, email..."
        />
      </div>
    </div>

    <!-- Bảng dữ liệu -->
    <div class="table-card">
      <table class="customer-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Code</th>
            <th>Tên Khách hàng</th>
            <th>SĐT</th>
            <th>Email</th>
            <th>Giới tính</th>
            <th>Ngày sinh</th>
            <th>Trạng thái</th>
            <th>Hành động</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="customer in filteredCustomers" :key="customer.id">
            <td>{{ customer.id }}</td>
            <td>{{ customer.code || 'N/A' }}</td>
            <td>{{ customer.name }}</td>
            <td>{{ customer.phone }}</td>
            <td>{{ customer.email }}</td>
            <td>
              <span :class="customer.gender ? 'gender-male' : 'gender-female'">
                {{ customer.gender ? 'Nam' : 'Nữ' }}
              </span>
            </td>
            <td>{{ customer.birthDate }}</td>
            <td>
              <span :class="customer.status === 1 ? 'status-active' : 'status-inactive'">
                {{ customer.status === 1 ? 'Hoạt động' : 'Ngừng hoạt động' }}
              </span>
            </td>
            <td class="action-buttons">
              <button @click="editCustomer(customer)" class="btn-icon edit" title="Chỉnh sửa khách hàng">
                <i class="fas fa-pen"></i>
              </button>
              <button @click="confirmDelete(customer.id)" class="btn-icon delete" title="Xóa khách hàng">
                <i class="fas fa-trash"></i>
              </button>
            </td>
          </tr>
          <tr v-if="filteredCustomers.length === 0">
            <td colspan="9" class="no-data">
              {{ customers.length === 0 ? 'Không có khách hàng nào.' : 'Không tìm thấy khách hàng phù hợp.' }}
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <app-modal ref="appModal" />
  </div>
</template>

<script>
import axios from "axios";
import AppModal from "@/components/AppModal.vue";

const API_URL = "http://localhost:8080/api/customers";

export default {
  components: {
    AppModal,
  },
  data() {
    return {
      customers: [],
      editingId: null,
      isCreating: false,
      searchQuery: "",
      form: {
        id: null,
        code: "",
        name: "",
        phone: "",
        email: "",
        gender: true,
        birthDate: "",
        status: 1,
      },
      validationErrors: {},
    };
  },
  created() {
    this.fetchCustomers();
  },
  computed: {
    filteredCustomers() {
      if (!this.searchQuery) {
        return this.customers;
      }
      const query = this.searchQuery.toLowerCase().trim();
      return this.customers.filter((customer) => {
        const code = (customer.code || "").toLowerCase();
        const name = (customer.name || "").toLowerCase();
        const phone = (customer.phone || "").toLowerCase();
        const email = (customer.email || "").toLowerCase();
        
        return (
          code.includes(query) ||
          name.includes(query) ||
          phone.includes(query) ||
          email.includes(query)
        );
      });
    },
  },
  methods: {
    async fetchCustomers() {
      try {
        const res = await axios.get(API_URL);
        this.customers = res.data;
      } catch (err) {
        this.$refs.appModal.show({
          title: "Lỗi",
          message: "Không thể tải danh sách khách hàng!",
        });
      }
    },
    async saveCustomer() {
      try {
        const payload = { ...this.form };
        if (!this.editingId) {
          delete payload.id;
          delete payload.code;
        }
        
        if (this.editingId) {
          await axios.put(`${API_URL}/${this.editingId}`, payload);
          this.$refs.appModal.show({
            title: "Thành công",
            message: "Cập nhật khách hàng thành công!",
          });
        } else {
          await axios.post(API_URL, payload);
          this.$refs.appModal.show({
            title: "Thành công",
            message: "Thêm khách hàng mới thành công!",
          });
        }
        this.fetchCustomers();
        this.resetForm();
      } catch (err) {
        if (err.response && err.response.data && err.response.data.errors) {
            this.validationErrors = err.response.data.errors;
             this.$refs.appModal.show({
              title: "Lỗi Dữ liệu",
              message: "Vui lòng kiểm tra lại các trường đã nhập.",
            });
        } else {
             this.$refs.appModal.show({
              title: "Lỗi",
              message: "Lỗi khi lưu khách hàng. Vui lòng thử lại.",
            });
        }
      }
    },
    editCustomer(customer) {
      this.editingId = customer.id;
      this.isCreating = true;
      const formattedCustomer = { ...customer };
      if (formattedCustomer.birthDate) {
         formattedCustomer.birthDate = new Date(formattedCustomer.birthDate).toISOString().split('T')[0];
      }
      this.form = formattedCustomer;
      this.validationErrors = {};
      window.scrollTo({ top: 0, behavior: "smooth" });
    },
    async confirmDelete(id) {
      const confirmed = await this.$refs.appModal.show({
        title: "Xác nhận xóa",
        message: `Bạn có chắc muốn xóa khách hàng ID ${id}? Hành động này không thể hoàn tác.`,
        isConfirm: true,
      });

      if (confirmed) {
        this.deleteCustomer(id);
      }
    },
    async deleteCustomer(id) {
      try {
        await axios.delete(`${API_URL}/${id}`);
        this.fetchCustomers();
        this.$refs.appModal.show({
          title: "Thành công",
          message: "Đã xóa khách hàng!",
        });
        if (this.editingId === id) {
           this.resetForm();
        }
      } catch {
        this.$refs.appModal.show({
          title: "Lỗi",
          message: "Không thể xóa khách hàng!",
        });
      }
    },
    toggleCreateForm() {
      this.isCreating = !this.isCreating;
      if (!this.isCreating || this.editingId) {
        this.resetForm();
      }
    },
    resetForm() {
      this.form = {
        id: null,
        code: "",
        name: "",
        phone: "",
        email: "",
        gender: true,
        birthDate: "",
        status: 1,
      };
      this.editingId = null;
      this.isCreating = false;
      this.validationErrors = {};
    },
  },
};
</script>

<style scoped>
.customer-container {
  padding: 24px;
  font-family: 'Inter', 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  background-color: #f9fafb;
  min-height: 100vh;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.title {
  color: #111827;
  font-size: 2rem;
  font-weight: 700;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.2s ease;
  font-size: 0.95rem;
  letter-spacing: 0.5px;
}

.btn-primary {
  background-color: #2563eb;
  color: white;
  box-shadow: 0 4px 6px -1px rgba(37, 99, 235, 0.3), 0 2px 4px -2px rgba(37, 99, 235, 0.2);
}
.btn-primary:hover {
  background-color: #1d4ed8;
  box-shadow: 0 6px 10px -1px rgba(37, 99, 235, 0.4), 0 4px 6px -2px rgba(37, 99, 235, 0.3);
}

.btn-close {
  background-color: #f3f4f6;
  color: #374151;
  font-size: 1rem;
  padding: 8px 12px;
  line-height: 1;
}
.btn-close:hover {
  background-color: #e5e7eb;
}

.btn-secondary {
  background-color: #d1d5db;
  color: #1f2937;
  border-radius: 8px;
}
.btn-secondary:hover {
  background-color: #b0b5bd;
}

.btn-group {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  justify-content: flex-start;
  /* Căn các nút xuống dưới cùng của ô grid để thẳng hàng với input */
  align-items: flex-end;
}

.btn.btn-form {
  /* Sửa padding để đồng bộ chiều cao (input: 10px padding + 1px border) */
  padding: 11px 18px; 
  font-size: 0.9rem;
  font-weight: 500;
  width: auto;
  flex-grow: 0;
  line-height: 1.25; /* Đồng bộ line-height */
}


.form-card {
  background: #ffffff;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 30px;
  border: 1px solid #e5e7eb;
}

.form-title {
  color: #111827;
  margin-bottom: 20px;
  font-size: 1.5rem;
  font-weight: 600;
  border-bottom: 1px solid #e5e7eb;
  padding-bottom: 12px;
}

.form-grid {
  display: grid;
  /* Sửa lỗi lệch: Luôn dùng 3 cột */
  grid-template-columns: repeat(3, 1fr);
  gap: 16px 24px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group.full-width {
  /* Sửa lỗi lệch: Class này sẽ làm 1 trường chiếm cả 3 cột */
  grid-column: 1 / -1;
}

label {
  margin-bottom: 6px;
  font-weight: 500;
  color: #374151;
  font-size: 0.9rem;
}

input,
select {
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  transition: border-color 0.3s, box-shadow 0.3s;
  background-color: #f9fafb;
  /* Thêm font-size và line-height để đồng bộ */
  font-size: 0.9rem;
  line-height: 1.25;
}

input:focus,
select:focus {
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
  outline: none;
  background-color: #ffffff;
}

input:disabled {
  background-color: #e5e7eb;
  color: #6b7280;
  cursor: not-allowed;
}

.toolbar-section {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-start;
}
.search-bar input {
  width: 100%;
  max-width: 840px;
  padding: 10px 15px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 1rem;
}

.table-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  overflow-x: auto;
  border: 1px solid #e5e7eb;
}

.customer-table {
  width: 100%;
  border-collapse: collapse;
}

.customer-table th,
.customer-table td {
  padding: 14px 16px;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
  font-size: 0.95rem;
  color: #374151;
  white-space: nowrap;
}

.customer-table th {
  background-color: #111827;
  color: #f9fafb;
  font-weight: 600;
  text-transform: uppercase;
  font-size: 0.85rem;
  letter-spacing: 0.5px;
}

.customer-table tbody tr:hover {
  background-color: #f3f4f6;
}

.no-data {
  text-align: center;
  padding: 40px;
  color: #6b7280;
  font-size: 1.1rem;
}

.status-active, .gender-male {
  background-color: #dcfce7;
  color: #166534;
  padding: 4px 10px;
  border-radius: 20px;
  font-weight: 500;
  font-size: 0.85rem;
}

.status-inactive, .gender-female {
  background-color: #fee2e2;
  color: #991b1b;
  padding: 4px 10px;
  border-radius: 20px;
  font-weight: 500;
  font-size: 0.85rem;
}
.gender-female {
  background-color: #ffe4e6;
  color: #a21caf;
}

.action-buttons {
  white-space: nowrap;
}

.btn-icon {
  background: none;
  border: none;
  cursor: pointer;
  margin: 0 4px;
  padding: 6px;
  font-size: 16px;
  border-radius: 50%;
  width: 32px;
  height: 32px;
  line-height: 1;
  transition: color 0.2s, background-color 0.2s;
}
.btn-icon:hover {
  background-color: #e5e7eb;
}

.btn-icon.edit { color: #d97706; }
.btn-icon.delete { color: #dc2626; }

input.is-invalid,
select.is-invalid {
  border-color: #dc2626 !important;
  background-color: #fee2e2;
}
.error-message {
  color: #dc2626;
  font-size: 0.85rem;
  margin-top: 5px;
}
</style>

