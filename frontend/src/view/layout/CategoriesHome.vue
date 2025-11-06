<template>
  <div class="product-grid-container">
    <div v-if="loading" class="loading-spinner">Đang tải sản phẩm...</div>

    <div v-else-if="paginatedProducts.length > 0" class="product-grid">
      <ProductCard
        v-for="product in paginatedProducts"
        :key="product.id"
        :product="product"
      />
    </div>

    <div v-else class="loading-spinner">Không tìm thấy sản phẩm nào.</div>

    <div v-if="totalPages > 1" class="pagination-controls">
      <button
        @click="goToPage(currentPage - 1)"
        :disabled="currentPage === 1"
        class="page-btn"
      >
        &lt; Trước
      </button>

      <button
        v-for="page in totalPages"
        :key="page"
        @click="goToPage(page)"
        :class="['page-btn', { active: currentPage === page }]"
      >
        {{ page }}
      </button>

      <button
        @click="goToPage(currentPage + 1)"
        :disabled="currentPage === totalPages"
        class="page-btn"
      >
        Sau &gt;
      </button>
    </div>

  </div>
</template>

<script setup>
// THAY ĐỔI: Import thêm 'computed'
import { ref, onMounted, computed } from 'vue';
import ProductCard from './ProductCard.vue';
import ProductService from '../../services/ProductService.js';

// --- TRẠNG THÁI PHÂN TRANG ---
const currentPage = ref(1); // Trang hiện tại, bắt đầu từ 1
const itemsPerPage = ref(8); // Số sản phẩm trên mỗi trang (2 hàng x 4 cột)

// --- TRẠNG THÁI DỮ LIỆU ---
const allProducts = ref([]); // Đổi tên: Sẽ chứa TẤT CẢ sản phẩm
const loading = ref(true);

// Hàm gọi API để lấy sản phẩm
const fetchProducts = async () => {
  loading.value = true;
  try {
    const response = await ProductService.getPublicProducts();
    // Lưu TẤT CẢ sản phẩm vào allProducts
    allProducts.value = response.data;
  } catch (error) {
    console.error('Lỗi khi tải sản phẩm:', error);
    allProducts.value = []; // Đặt mảng rỗng nếu có lỗi
  } finally {
    loading.value = false;
  }
};

// Gọi hàm khi component được tải
onMounted(() => {
  fetchProducts();
});

// --- LOGIC PHÂN TRANG (computed) ---

// 1. Tính tổng số trang
const totalPages = computed(() => {
  return Math.ceil(allProducts.value.length / itemsPerPage.value);
});

// 2. "Cắt" danh sách sản phẩm theo trang hiện tại
const paginatedProducts = computed(() => {
  const start = (currentPage.value - 1) * itemsPerPage.value;
  const end = start + itemsPerPage.value;

  // Dùng .slice() để lấy đúng sản phẩm cho trang hiện tại
  return allProducts.value.slice(start, end);
});

// 3. Hàm để chuyển trang
const goToPage = (page) => {
  // Đảm bảo không đi ra ngoài giới hạn
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
  }
};

</script>

<style scoped>
/* Giữ nguyên CSS cũ của bạn */
.product-grid-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 15px;
}
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
}
.loading-spinner {
  text-align: center;
  padding: 50px;
  font-size: 18px;
  font-family: 'Jost', sans-serif;
  color: #888;
}

/* PHẦN MỚI:
  CSS cho các nút phân trang
*/
.pagination-controls {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px; /* Khoảng cách giữa các nút */
  margin-top: 40px; /* Khoảng cách với lưới sản phẩm */
}

.page-btn {
  padding: 10px 16px;
  border: 1px solid #ddd; /* Dùng màu viền đã sửa */
  background: #fff;
  cursor: pointer;
  font-family: 'Jost', sans-serif;
  font-size: 14px;
  font-weight: 500;
  border-radius: 4px;
  transition: background 0.2s, color 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: #f0f0f0; /* Hiệu ứng hover */
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Nút được chọn (active) */
.page-btn.active {
  background: #333; /* Màu nền đen */
  color: #fff; /* Chữ trắng */
  border-color: #333;
}
</style>
