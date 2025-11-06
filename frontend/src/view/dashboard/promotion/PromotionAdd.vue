<template>
  <div class="promotion-add-page">
    <header class="page-header">
      <h1>Thêm khuyến mãi mới</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="cancel">Hủy</button>
        <button class="btn btn-primary" @click="savePromotion">Lưu khuyến mãi</button>
      </div>
    </header>

    <div class="main-content">
      <!-- Cột trái cho form nhập liệu -->
      <div class="form-column">
        <!-- Card thông tin chung -->
        <div class="card">
          <div class="card-header">
            <h3>Thông tin chung</h3>
          </div>
          <div class="card-body">
            <div class="form-group">
              <label for="promoName">Tên chương trình</label>
              <input type="text" id="promoName" v-model="promotion.name" placeholder="Ví dụ: Black Friday Sale" />
            </div>
            <div class="form-group">
              <label for="promoCode">Mã khuyến mãi</label>
              <input type="text" id="promoCode" v-model="promotion.code" placeholder="Ví dụ: BLACKFRIDAY25" />
            </div>
             <div class="form-group">
              <label for="promoDescription">Mô tả</label>
              <textarea id="promoDescription" v-model="promotion.description" rows="3" placeholder="Mô tả ngắn về chương trình..."></textarea>
            </div>
            <div class="date-range">
                <div class="form-group">
                    <label for="startDate">Ngày bắt đầu</label>
                    <input type="date" id="startDate" v-model="promotion.startDate" />
                </div>
                <div class="form-group">
                    <label for="endDate">Ngày kết thúc</label>
                    <input type="date" id="endDate" v-model="promotion.endDate" />
                </div>
            </div>
          </div>
        </div>

        <!-- Card loại khuyến mãi và điều kiện -->
        <div class="card">
            <div class="card-header">
                <h3>Loại khuyến mãi và Điều kiện</h3>
            </div>
            <div class="card-body">
                <div class="form-group">
                    <label>Loại khuyến mãi</label>
                    <div class="radio-group">
                        <label><input type="radio" v-model="promotion.type" value="bill"> Theo Hóa đơn</label>
                        <label><input type="radio" v-model="promotion.type" value="product"> Theo Sản phẩm</label>
                        <label><input type="radio" v-model="promotion.type" value="customer"> Theo Khách hàng</label>
                    </div>
                </div>

                <!-- Điều kiện cho "Theo Hóa đơn" -->
                <div v-if="promotion.type === 'bill'" class="condition-group">
                    <div class="form-group">
                        <label>Điều kiện áp dụng</label>
                        <div class="input-with-label">
                            <span>Đơn hàng tối thiểu</span>
                            <input type="number" v-model.number="promotion.conditions.minSpend" placeholder="0">
                            <span>VNĐ</span>
                        </div>
                    </div>
                     <div class="form-group">
                        <label>Mức giảm</label>
                        <div class="input-group">
                            <input type="number" v-model.number="promotion.conditions.discountValue" placeholder="0">
                            <select v-model="promotion.conditions.discountType">
                                <option value="percentage">%</option>
                                <option value="fixed">VNĐ</option>
                            </select>
                        </div>
                    </div>
                </div>

                <!-- Điều kiện cho "Theo Sản phẩm" -->
                <div v-if="promotion.type === 'product'" class="condition-group">
                    <div class="form-group">
                        <label>Sản phẩm áp dụng</label>
                        <button class="btn btn-secondary btn-full"><i class="fas fa-plus"></i> Chọn sản phẩm</button>
                    </div>
                     <div class="form-group">
                        <label>Mức giảm</label>
                        <div class="input-group">
                            <input type="number" v-model.number="promotion.conditions.discountValue" placeholder="0">
                            <select v-model="promotion.conditions.discountType">
                                <option value="percentage">%</option>
                                <option value="fixed">VNĐ</option>
                            </select>
                        </div>
                    </div>
                </div>

                <!-- Điều kiện cho "Theo Khách hàng" -->
                 <div v-if="promotion.type === 'customer'" class="condition-group">
                    <div class="form-group">
                        <label>Khách hàng áp dụng</label>
                         <button class="btn btn-secondary btn-full"><i class="fas fa-plus"></i> Chọn khách hàng</button>
                    </div>
                     <div class="form-group">
                        <label>Mức giảm (áp dụng cho toàn bộ đơn hàng của họ)</label>
                        <div class="input-group">
                            <input type="number" v-model.number="promotion.conditions.discountValue" placeholder="0">
                            <select v-model="promotion.conditions.discountType">
                                <option value="percentage">%</option>
                                <option value="fixed">VNĐ</option>
                            </select>
                        </div>
                    </div>
                </div>
            </div>
        </div>
      </div>
      
      <!-- Cột phải để tóm tắt -->
      <div class="summary-column">
        <div class="card">
          <div class="card-header">
            <h3>Tóm tắt</h3>
          </div>
          <div class="card-body">
            <div class="summary-content">
                <p v-if="!promotion.name">Vui lòng điền thông tin để xem tóm tắt chương trình.</p>
                <ul v-else>
                    <li><strong>Tên:</strong> {{ promotion.name }}</li>
                    <li><strong>Mã:</strong> {{ promotion.code }}</li>
                    <li><strong>Thời gian:</strong> {{ promotion.startDate || '...' }} - {{ promotion.endDate || '...' }}</li>
                    <li v-if="promotion.type === 'bill'">
                        <strong>Nội dung:</strong> Giảm {{ promotion.conditions.discountValue || '...' }} {{ promotion.conditions.discountType === 'percentage' ? '%' : 'VNĐ' }} cho đơn hàng từ {{ promotion.conditions.minSpend || 0 }} VNĐ.
                    </li>
                    <li v-if="promotion.type === 'product'">
                        <strong>Nội dung:</strong> Giảm {{ promotion.conditions.discountValue || '...' }} {{ promotion.conditions.discountType === 'percentage' ? '%' : 'VNĐ' }} cho các sản phẩm đã chọn.
                    </li>
                     <li v-if="promotion.type === 'customer'">
                        <strong>Nội dung:</strong> Giảm {{ promotion.conditions.discountValue || '...' }} {{ promotion.conditions.discountType === 'percentage' ? '%' : 'VNĐ' }} cho các khách hàng đã chọn.
                    </li>
                </ul>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();

// --- STATE ---
const promotion = reactive({
    name: '',
    code: '',
    description: '',
    startDate: '',
    endDate: '',
    type: 'bill', // 'bill', 'product', 'customer'
    conditions: {
        minSpend: 0,
        discountValue: 0,
        discountType: 'percentage', // 'percentage', 'fixed'
        products: [],
        customers: [],
    }
});

// --- METHODS ---
const savePromotion = () => {
    console.log('Đang lưu khuyến mãi mới:', promotion);
    alert(`Đã tạo khuyến mãi "${promotion.name}" thành công!`);
    router.push({ name: 'PromotionList' });
};

const cancel = () => {
    router.push({ name: 'PromotionList' });
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

.promotion-add-page {
  font-family: 'Roboto', sans-serif;
  background-color: #f3f4f6;
  padding: 24px;
  color: #1f2937;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 700;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.btn {
  padding: 10px 16px;
  border-radius: 6px;
  border: 1px solid transparent;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary {
  background-color: #4f46e5;
  color: white;
}
.btn-primary:hover {
  background-color: #4338ca;
}

.btn-secondary {
  background-color: white;
  border-color: #d1d5db;
  color: #374151;
}
.btn-secondary.btn-full {
    width: 100%;
    justify-content: center;
    gap: 8px;
}

.main-content {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  align-items: start;
}

.form-column {
    display: flex;
    flex-direction: column;
    gap: 24px;
}

.card {
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 1px 3px 0 rgb(0 0 0 / 0.1), 0 1px 2px -1px rgb(0 0 0 / 0.1);
}

.card-header {
  padding: 16px;
  border-bottom: 1px solid #e5e7eb;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 500;
}

.card-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-weight: 500;
  margin-bottom: 8px;
  font-size: 14px;
}

.form-group input[type="text"],
.form-group input[type="date"],
.form-group textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
}

.date-range {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
}

.radio-group {
    display: flex;
    gap: 24px;
    background-color: #f9fafb;
    padding: 12px;
    border-radius: 8px;
}
.radio-group label {
    display: flex;
    align-items: center;
    gap: 8px;
    font-weight: 400;
    cursor: pointer;
}

.condition-group {
    border-top: 1px solid #e5e7eb;
    margin-top: 20px;
    padding-top: 20px;
}

.input-with-label {
    display: flex;
    align-items: center;
    gap: 12px;
    border: 1px solid #d1d5db;
    border-radius: 6px;
    padding: 0 12px;
}
.input-with-label input {
    border: none;
    outline: none;
    padding: 10px 0;
    flex-grow: 1;
    width: 100%;
}

.input-group {
    display: flex;
}
.input-group input {
    border-radius: 6px 0 0 6px;
    border-right: none;
}
.input-group select {
    border-radius: 0 6px 6px 0;
    border: 1px solid #d1d5db;
    background-color: #f9fafb;
    padding: 0 12px;
}

.summary-content {
    font-size: 14px;
    color: #374151;
}
.summary-content ul {
    list-style: none;
    padding: 0;
}
.summary-content li {
    padding: 8px 0;
    border-bottom: 1px dashed #e5e7eb;
}
.summary-content li:last-child {
    border-bottom: none;
}
.summary-content strong {
    color: #111827;
    margin-right: 8px;
}

</style>
