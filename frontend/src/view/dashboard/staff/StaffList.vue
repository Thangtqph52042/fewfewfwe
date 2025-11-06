<template>
  <div class="staff-container">
    <h1>Quản lý Nhân viên</h1>

    <!-- Thông báo -->
    <transition name="fade">
      <div v-if="toast.message" :class="['toast', toast.type]">
        {{ toast.message }}
      </div>
    </transition>

    <!-- Thanh công cụ trên cùng -->
    <div class="top-bar">
      <input
        v-model="searchKeyword"
        type="text"
        placeholder="Tìm nhân viên theo tên hoặc mã..."
        class="search-input"
      />
      <button class="btn-add" @click="toggleForm">
        {{ showForm ? "Đóng" : "Thêm nhân viên" }}
      </button>
    </div>

    <!-- Form thêm/sửa -->
    <transition name="slide">
      <div v-if="showForm" class="form-card">
        <h2>{{ editingStaff ? "Cập nhật Nhân viên" : "Thêm Nhân viên" }}</h2>

        <form @submit.prevent="saveStaff" class="staff-form">
          <div class="form-group">
            <label><strong>Mã Nhân Viên (Code):</strong></label>
            <input v-model="form.code" type="text" placeholder="Nhập mã nhân viên" />
            <p v-if="errors.code" class="error-text">{{ errors.code }}</p>
          </div>

          <div class="form-group">
            <label><strong>Tài khoản (AccountId):</strong></label>
            <select v-model.number="form.accountId">
              <option disabled value="">-- Chọn tài khoản --</option>
              <option v-for="acc in accounts" :key="acc.id" :value="acc.id">
                {{ acc.fullName }} ({{ acc.code }})
              </option>
            </select>
            <p v-if="errors.accountId" class="error-text">{{ errors.accountId }}</p>
          </div>

          <div class="form-group">
            <label><strong>Họ tên (Name):</strong></label>
            <input v-model="form.name" type="text" placeholder="Nhập tên nhân viên" />
            <p v-if="errors.name" class="error-text">{{ errors.name }}</p>
          </div>

          <div class="form-group">
            <label><strong>Số điện thoại:</strong></label>
            <input
              v-model="form.phoneNumber"
              type="text"
              placeholder="Chỉ nhập số (10 số)"
              @input="filterNumberInput"
            />
            <p v-if="errors.phoneNumber" class="error-text">{{ errors.phoneNumber }}</p>
          </div>

          <div class="form-group">
            <label><strong>Email:</strong></label>
            <input v-model="form.email" type="email" placeholder="VD: email@example.com" />
            <p v-if="errors.email" class="error-text">{{ errors.email }}</p>
          </div>

          <div class="form-group">
            <label><strong>Giới tính:</strong></label>
            <div class="gender-options">
              <label class="gender-option">
                <input type="radio" v-model="form.gender" :value="true" />
                <span>Nam</span>
              </label>
              <label class="gender-option">
                <input type="radio" v-model="form.gender" :value="false" />
                <span>Nữ</span>
              </label>
            </div>
          </div>

          <div class="form-group">
            <label><strong>Ngày sinh:</strong></label>
            <input v-model="form.birthDate" type="date" />
            <p v-if="errors.birthDate" class="error-text">{{ errors.birthDate }}</p>
          </div>

          <div class="form-buttons">
            <button type="submit" class="btn-save">
              {{ editingStaff ? "Lưu thay đổi" : "Thêm mới" }}
            </button>
            <button type="button" @click="cancelEdit" class="btn-cancel">Hủy</button>
          </div>
        </form>
      </div>
    </transition>

    <!-- Bảng danh sách -->
    <div class="table-card">
      <h2>Danh sách Nhân viên</h2>
      <table>
        <thead>
        <tr>
          <th>Mã NV</th>
          <th>Tài khoản</th>
          <th>Họ tên</th>
          <th>SĐT</th>
          <th>Email</th>
          <th>Giới tính</th>
          <th>Ngày sinh</th>
          <th>Thao tác</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="s in filteredStaffs" :key="s.id">
          <td>{{ s.code }}</td>
          <td>{{ getRoleNameByStaffAccountId(s.accountId) }}</td>
          <td>{{ s.name }}</td>
          <td>{{ s.phoneNumber }}</td>
          <td>{{ s.email }}</td>
          <td>{{ s.gender ? "Nam" : "Nữ" }}</td>
          <td>{{ formatDate(s.birthDate) }}</td>
          <td>
            <button @click="editStaff(s)" class="btn-edit">✏️</button>
            <button @click="deleteStaff(s.id)" class="btn-delete">🗑️</button>
          </td>
        </tr>
        <tr v-if="filteredStaffs.length === 0">
          <td colspan="8">Không có nhân viên nào được tìm thấy.</td>
        </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import axios from "axios";

const staffs = ref([]);
const accounts = ref([]);
const roles = ref([]);
const searchKeyword = ref("");
const showForm = ref(false);
const editingStaff = ref(false);

const form = ref({
  id: null,
  code: "",
  accountId: "",
  name: "",
  phoneNumber: "",
  email: "",
  gender: true,
  birthDate: "",
});

const errors = ref({});
const toast = ref({ message: "", type: "" });

const filteredStaffs = computed(() => {
  if (!searchKeyword.value) return staffs.value;
  const kw = searchKeyword.value.toLowerCase();
  return staffs.value.filter(
    (s) =>
      (s.name && s.name.toLowerCase().includes(kw)) ||
      (s.code && s.code.toLowerCase().includes(kw))
  );
});

const loadData = async () => {
  try {
    // Thêm API call thứ 3 để lấy danh sách Roles
    const [staffRes, accountRes, roleRes] = await Promise.all([
      axios.get("http://localhost:8080/api/staff"),
      axios.get("http://localhost:8080/api/account"),
      axios.get("http://localhost:8080/api/role"), // <-- Giả sử bạn có API này
    ]);
    staffs.value = staffRes.data;
    accounts.value = accountRes.data;
    roles.value = roleRes.data; // <-- Lưu dữ liệu roles
  } catch (error) {
    showToast("Lỗi khi tải dữ liệu", "error");
  }
};

onMounted(loadData);

const filterNumberInput = (e) => {
  const onlyDigits = e.target.value.replace(/\D/g, "");
  e.target.value = onlyDigits;
  form.value.phoneNumber = onlyDigits;
};

const validateForm = () => {
  errors.value = {};
  if (!form.value.code) errors.value.code = "⚠️ Vui lòng nhập mã nhân viên";
  if (!form.value.accountId) errors.value.accountId = "⚠️ Vui lòng chọn tài khoản";
  if (!form.value.name) errors.value.name = "⚠️ Vui lòng nhập tên nhân viên";
  if (!form.value.phoneNumber) errors.value.phoneNumber = "⚠️ Vui lòng nhập số điện thoại";
  else if (!/^\d{10}$/.test(form.value.phoneNumber))
    errors.value.phoneNumber = "⚠️ Số điện thoại phải đủ 10 số";
  if (!form.value.email) errors.value.email = "⚠️ Vui lòng nhập email";
  if (!form.value.birthDate) errors.value.birthDate = "⚠️ Vui lòng chọn ngày sinh";

  return Object.keys(errors.value).length === 0;
};

const saveStaff = async () => {
  if (!validateForm()) return;

  try {
    const payload = { ...form.value };
    if (editingStaff.value && form.value.id) {
      await axios.put(`http://localhost:8080/api/staff/${form.value.id}`, payload);
      showToast("Cập nhật nhân viên thành công!", "success");
    } else {
      await axios.post("http://localhost:8080/api/staff", payload);
      showToast("Thêm nhân viên thành công!", "success");
    }

    resetForm();
    loadData();
    showForm.value = false;
    editingStaff.value = false;
  } catch (error) {
    const msg = error?.response?.data?.message || "Lỗi khi lưu dữ liệu!";
    showToast(msg, "error");
  }
};

const editStaff = (staff) => {
  form.value = { ...staff };
  editingStaff.value = true;
  showForm.value = true;
};

const deleteStaff = async (id) => {
  if (!confirm("Bạn có chắc muốn xóa nhân viên này?")) return;
  try {
    await axios.delete(`http://localhost:8080/api/staff/${id}`);
    showToast("Xóa thành công!", "success");
    loadData();
  } catch {
    showToast("Lỗi khi xóa!", "error");
  }
};

const cancelEdit = () => {
  resetForm();
  showForm.value = false;
  editingStaff.value = false;
  errors.value = {};
};

const resetForm = () => {
  form.value = {
    id: null,
    code: "",
    accountId: "",
    name: "",
    phoneNumber: "",
    email: "",
    gender: true,
    birthDate: "",
  };
};

const showToast = (msg, type) => {
  toast.value = { message: msg, type };
  setTimeout(() => (toast.value.message = ""), 3000);
};

const toggleForm = () => {
  showForm.value = !showForm.value;
  if (!showForm.value) cancelEdit();
};

const formatDate = (date) => (date ? new Date(date).toLocaleDateString("vi-VN") : "");
// Xóa hàm 'getAccountName' cũ và thay bằng hàm này:
const getRoleNameByStaffAccountId = (staffAccountId) => {
  if (!staffAccountId) return "N/A";

  // 1. Tìm tài khoản từ staffAccountId
  const account = accounts.value.find(a => a.id === staffAccountId);
  
  // 2. Nếu không có tài khoản hoặc tài khoản không có roleId, trả về N/A
  if (!account || !account.roleId) return "N/A";

  // 3. Từ account.roleId, tìm vai trò trong danh sách roles
  const role = roles.value.find(r => r.id === account.roleId);

  // 4. Trả về tên vai trò (ví dụ: "Admin")
  // (Giả sử Entity Role của bạn có thuộc tính 'name')
  return role ? role.name : "N/A";
};
</script>

<style scoped>
.error-text {
  color: #e63946;
  font-weight: bold;
  font-size: 13px;
  margin-top: 4px;
}
.error-text {
  color: #e53935;
  font-weight: bold;
  font-size: 13.5px;
  margin-top: 4px;
}

.gender-options {
  display: flex;
  gap: 20px;
  align-items: center;
}

.gender-option {
  display: flex;
  align-items: center;
  gap: 5px;
  background: #f5f5f5;
  padding: 6px 10px;
  border-radius: 8px;
  transition: background 0.3s;
}

.gender-option:hover {
  background: #e0f7fa;
}

/* Nút thêm mới & hủy */
.btn-save,
.btn-cancel {
  font-weight: bold;
  transition: 0.3s;
}

.btn-save:hover {
  background: #1976d2;
  transform: scale(1.05);
}

.btn-cancel:hover {
  background: #bdbdbd;
  transform: scale(1.05);
}
.gender-group {
  display: flex;
  flex-direction: column;
}

.gender-options {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-top: 6px;
}

.gender-option {
  display: flex;
  align-items: center;
  gap: 5px;
  font-weight: 600;
  padding: 6px 10px;
  border-radius: 8px;
  transition: 0.2s;
}

.gender-option.male:hover {
  background: #e3f2fd;
}
.gender-option.female:hover {
  background: #fce4ec;
}

/* Giữ nguyên các phần style khác */
.staff-container {
  max-width: 1200px;
  margin: auto;
  padding: 20px;
  font-family: "Segoe UI", sans-serif;
}
h1 {
  text-align: center;
  color: #2c3e50;
}
.top-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}
.search-input {
  width: 60%;
  padding: 10px;
  border-radius: 10px;
  border: 1px solid #ccc;
}
.btn-add {
  background: #4caf50;
  color: white;
  border: none;
  padding: 10px 14px;
  border-radius: 10px;
  cursor: pointer;
  font-weight: 600;
}
.btn-add:hover {
  background: #43a047;
}
.form-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin-bottom: 20px;
}
.staff-form {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}
input,
select {
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 8px;
}
.form-buttons {
  grid-column: 1 / -1;
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 10px;
}
.btn-save {
  background: #2196f3;
  color: white;
  border: none;
  padding: 8px 14px;
  border-radius: 8px;
  cursor: pointer;
}
.btn-cancel {
  background: #ccc;
  color: #333;
  border: none;
  padding: 8px 14px;
  border-radius: 8px;
  cursor: pointer;
}
.table-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding: 20px;
}
table {
  width: 100%;
  border-collapse: collapse;
}
th,
td {
  padding: 10px;
  text-align: center;
  border: 1px solid #eee;
}
.btn-edit,
.btn-delete {
  padding: 4px 8px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
.btn-edit {
  background: #2196f3;
  color: white;
}
.btn-delete {
  background: #f44336;
  color: white;
}
.toast {
  text-align: center;
  padding: 10px;
  border-radius: 8px;
  margin-bottom: 15px;
}
.toast.success {
  background-color: #d4edda;
  color: #155724;
}
.toast.error {
  background-color: #f8d7da;
  color: #721c24;
}
</style>
