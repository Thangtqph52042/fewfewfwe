<template>
  <div class="page-container">
    <div class="card">
      <div class="header">
        <h1>Quản lý sản phẩm</h1>
        <div class="toolbar">
          <div class="search-wrapper">
            <i class="fas fa-search"></i>
            <input 
              type="text" 
              class="search-input" 
              placeholder="Tìm kiếm theo tên sản phẩm..."
              v-model="searchQuery"
            >
          </div>
          <router-link :to="{ name: 'ProductAdd' }" class="btn btn-primary">
            <i class="fas fa-plus"></i>
            <span>Thêm sản phẩm</span>
          </router-link>
        </div>
      </div>

      <div class="filters">
        <span>Trạng thái:</span>
        <label><input type="radio" name="status" value="all" v-model="statusFilter" /> Tất cả</label>
        <label><input type="radio" name="status" value="active" v-model="statusFilter" /> Đang bán</label>
        <label><input type="radio" name="status" value="inactive" v-model="statusFilter" /> Ngừng bán</label>
      </div>
      
      <div class="content">
        <div class="table-container">
          <table>
            <thead>
              <tr>
                <th class="text-center col-stt">STT</th>
                <th class="col-image">Ảnh</th>
                <th>Mã SP</th>
                <th>Tên sản phẩm</th>
                <th>Thương hiệu</th>
                <th>Danh mục</th>
                <th>Chất liệu</th>
                <th class="text-center">Tổng SL</th>
                <th class="text-center">Trạng thái</th>
                <th class="text-center">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="paginatedProducts.length === 0">
                <td colspan="10" class="text-center empty-data">Không tìm thấy sản phẩm nào.</td>
              </tr>
              <tr v-for="(product, index) in paginatedProducts" :key="product.id">
                <td class="text-center">{{ (pagination.currentPage - 1) * pagination.itemsPerPage + index + 1 }}</td>
                <td>
                  <img 
                    v-if="product.imageUrl" 
                    :src="product.imageUrl" 
                    :alt="product.name" 
                    class="product-thumbnail"
                    @click="openPreview(product.imageUrl)"
                  />
                  <div v-else class="no-image">N/A</div>
                </td>
                <td>{{ product.code }}</td>
                <td class="product-name">{{ product.name }}</td>
                <td>{{ product.brandName }}</td>
                <td>{{ product.categoryName }}</td>
                <td>{{ product.materialName }}</td>
                <td class="text-center">{{ product.quantity }}</td>
                <td class="text-center">
                  <span class="status-badge" :class="product.status === 'active' ? 'status-active' : 'status-inactive'">
                    {{ product.status === 'active' ? 'ĐANG BÁN' : 'NGỪNG BÁN' }}
                  </span>
                </td>
                <td class="text-center">
                  <div class="actions">
                    <router-link :to="{ name: 'ProductDetailList', params: { id: product.id } }" class="action-btn" title="Xem chi tiết">
                      <i class="fas fa-eye"></i>
                    </router-link>
                    <router-link :to="{ name: 'ProductEdit', params: { id: product.id } }" class="action-btn" title="Sửa">
                      <i class="fas fa-pencil-alt"></i>
                    </router-link>
                  </div>
                </td>
              </tr>
            </tbody>  
          </table>
        </div>
      </div>

      <div class="pagination-footer" v-if="totalPages > 1">
        <span>{{ paginationInfo }}</span>
        <div class="page-nav">
          <button @click="prevPage" :disabled="pagination.currentPage === 1">&lt;</button>
          <button 
            v-for="page in totalPages" 
            :key="page" 
            :class="{ active: page === pagination.currentPage }"
            @click="goToPage(page)">
            {{ page }}
          </button>
          <button @click="nextPage" :disabled="pagination.currentPage === totalPages">&gt;</button>
        </div>
      </div>

      <!-- Modal xem ảnh -->
      <div v-if="previewImage" class="image-preview-overlay" @click="closePreview">
        <div class="image-preview-content" @click.stop>
          <img :src="previewImage" alt="Xem ảnh" class="image-preview-img" />
          <button class="close-btn" @click="closePreview">×</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import productService from '@/services/ProductService.js';

// --- STATE ---
const previewImage = ref(null);
const products = ref([]);
const searchQuery = ref('');
const statusFilter = ref('all');
const pagination = reactive({
  currentPage: 1,
  itemsPerPage: 10, // Tăng số lượng sản phẩm mỗi trang
});

const openPreview = (url) => { previewImage.value = url; };
const closePreview = () => { previewImage.value = null; };

// --- LIFECYCLE HOOKS ---
onMounted(() => {
  fetchProducts();
});

// --- METHODS ---
const fetchProducts = async () => {
  try {
    const response = await productService.getAllProducts();
    products.value = response.data.map(product => ({
      id: product.id,
      code: product.code,
      name: product.name,
      description: product.description,
      brandName: product.brand?.name || '—',
      categoryName: product.category?.name || '—',
      materialName: product.material?.name || '—',
      quantity: product.quantity || 0,
      status: product.status === 1 ? 'active' : 'inactive',
      imageUrl: product.imageUrl,
    }));
  } catch (error) {
    console.error("Lỗi khi tải danh sách sản phẩm:", error);
  }
};

const nextPage = () => { if (pagination.currentPage < totalPages.value) pagination.currentPage++; };
const prevPage = () => { if (pagination.currentPage > 1) pagination.currentPage--; };
const goToPage = (page) => { pagination.currentPage = page; };

// --- COMPUTED ---
const filteredProducts = computed(() => {
  if (!Array.isArray(products.value)) return [];
  return products.value.filter(product => {
    const matchesSearch = product.name.toLowerCase().includes(searchQuery.value.toLowerCase());
    const matchesStatus = statusFilter.value === 'all' || product.status === statusFilter.value;
    return matchesSearch && matchesStatus;
  });
});

const totalPages = computed(() => Math.ceil(filteredProducts.value.length / pagination.itemsPerPage));

const paginatedProducts = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.itemsPerPage;
  const end = start + pagination.itemsPerPage;
  return filteredProducts.value.slice(start, end);
});

const paginationInfo = computed(() => {
  const total = filteredProducts.value.length;
  const start = total === 0 ? 0 : (pagination.currentPage - 1) * pagination.itemsPerPage + 1;
  const end = Math.min(start + pagination.itemsPerPage - 1, total);
  return `Hiển thị ${start} - ${end} trên tổng số ${total} sản phẩm`;
});
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

.page-container {
  padding: 2rem;
  font-family: 'Roboto', sans-serif;
  background-color: #f3f4f6;
}
.card {
  max-width: 100%;
  margin: auto;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1);
  overflow: hidden;
}
.header {
  padding: 1.5rem 2rem;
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
.search-wrapper { position: relative; }
.search-wrapper .fa-search {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #6b7280;
}
.search-input {
  padding: 0.6rem 0.75rem 0.6rem 2.25rem;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  min-width: 250px;
}
.btn {
  padding: 0.6rem 1.25rem;
  border: none;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  text-decoration: none;
}
.btn-primary {
  background-color: #4f46e5;
  color: white;
}
.filters {
  padding: 0 2rem 1rem;
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 14px;
  border-bottom: 1px solid #e5e7eb;
}
.filters span { font-weight: 500; }
.filters label { display: flex; align-items: center; gap: 6px; cursor: pointer; }

.content { overflow-x: auto; }
.table-container {
    width: 100%;
}
table {
  width: 100%;
  border-collapse: collapse;
  /* Bỏ table-layout: fixed để trình duyệt tự động căn chỉnh */
}
th, td {
  text-align: left;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #e5e7eb;
  vertical-align: middle;
}
th {
  text-transform: uppercase;
  color: #6b7280;
  background-color: #f9fafb;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap; /* Giữ cho tiêu đề không bị xuống dòng */
}
tbody tr:last-child td {
    border-bottom: none;
}
.text-center { text-align: center; }

.product-thumbnail {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  object-fit: cover;
  border: 1px solid #e5e7eb;
  cursor: pointer;
  display: block;
  margin: 0 auto;
}
.no-image {
  width: 48px; height: 48px; border-radius: 6px; background-color: #f3f4f6;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; color: #9ca3af;
  margin: 0 auto;
}
.product-name { 
  font-weight: 500; 
  color: #1f2937;
  max-width: 250px; /* Chỉ giới hạn chiều rộng cột Tên sản phẩm */
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.status-badge {
  padding: 4px 10px;
  border-radius: 9999px;
  font-size: 12px;
  font-weight: 500;
  display: inline-block;
}
.status-active { background-color: #d1fae5; color: #065f46; }
.status-inactive { background-color: #fee2e2; color: #991b1b; }

.actions { display: flex; gap: 0.75rem; justify-content: center; }
.action-btn { background: none; border: none; cursor: pointer; color: #6b7280; font-size: 16px; }
.action-btn:hover { color: #4f46e5; }

.pagination-footer {
  padding: 1rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #e5e7eb;
  font-size: 14px;
}
.page-nav button {
  margin: 0 2px;
  padding: 6px 12px;
  border: 1px solid #d1d5db;
  background-color: white;
  cursor: pointer;
  border-radius: 6px;
}
.page-nav button.active {
  background-color: #4f46e5;
  color: white;
  border-color: #4f46e5;
}
.page-nav button:disabled { opacity: 0.5; cursor: not-allowed; }
.empty-data { padding: 2rem; color: #6b7280; }

/* Giữ nguyên style modal ảnh */
.image-preview-overlay { position: fixed; top: 0; left: 0; width: 100vw; height: 100vh; background: rgba(0, 0, 0, 0.8); display: flex; justify-content: center; align-items: center; z-index: 9999; }
.image-preview-content { position: relative; }
.image-preview-img { max-width: 90vw; max-height: 85vh; border-radius: 10px; box-shadow: 0 0 20px rgba(255, 255, 255, 0.2); }
.close-btn { position: absolute; top: -15px; right: -15px; background: #fff; border: none; font-size: 24px; border-radius: 50%; width: 35px; height: 35px; cursor: pointer; box-shadow: 0 0 10px rgba(0,0,0,0.4); }
</style>

