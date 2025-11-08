<template>
  <div class="page-container">
    <!-- Sidebar Filter -->
    <aside class="filter-sidebar">
      <h2 class="filter-title">Bộ lọc</h2>

      <!-- Danh mục sản phẩm -->
      <div class="filter-section">
        <h3 class="section-title" @click="toggleSection('category')">
          Danh mục sản phẩm
          <span class="toggle-icon">{{ expandedSections.category ? '−' : '+' }}</span>
        </h3>
        <div v-if="expandedSections.category" class="section-content">
          <label class="filter-option">
            <input type="radio" v-model="filters.categoryId" :value="null" @change="applyFilters" />
            <span>Sản phẩm mới</span>
          </label>
          <label v-for="category in categories" :key="category.id" class="filter-option">
            <input type="radio" v-model="filters.categoryId" :value="category.id" @change="applyFilters" />
            <span>{{ category.name }}</span>
          </label>
        </div>
      </div>

      <!-- Khoảng giá -->
      <div class="filter-section">
        <h3 class="section-title" @click="toggleSection('price')">
          Khoảng giá
          <span class="toggle-icon">{{ expandedSections.price ? '−' : '+' }}</span>
        </h3>
        <div v-if="expandedSections.price" class="section-content">
          <div class="price-range">
            <div class="price-inputs">
              <input 
                type="number" 
                v-model.number="filters.minPrice" 
                :min="priceRange.min"
                :max="priceRange.max"
                @change="applyFilters"
                placeholder="0đ"
              />
              <span>-</span>
              <input 
                type="number" 
                v-model.number="filters.maxPrice"
                :min="priceRange.min"
                :max="priceRange.max"
                @change="applyFilters"
                :placeholder="`${priceRange.max}đ`"
              />
            </div>
            <div class="price-slider">
              <input 
                type="range" 
                v-model.number="filters.minPrice"
                :min="priceRange.min"
                :max="priceRange.max"
                :step="10000"
                @input="applyFilters"
                class="slider"
              />
              <input 
                type="range" 
                v-model.number="filters.maxPrice"
                :min="priceRange.min"
                :max="priceRange.max"
                :step="10000"
                @input="applyFilters"
                class="slider"
              />
            </div>
            <div class="price-labels">
              <span>{{ formatPrice(filters.minPrice) }}đ</span>
              <span>{{ formatPrice(filters.maxPrice) }}đ</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Màu sắc -->
      <div class="filter-section">
        <h3 class="section-title" @click="toggleSection('color')">
          Màu sắc
          <span class="toggle-icon">{{ expandedSections.color ? '−' : '+' }}</span>
        </h3>
        <div v-if="expandedSections.color" class="section-content">
          <label v-for="color in colors" :key="color.id" class="filter-option">
            <input 
              type="checkbox" 
              :value="color.id" 
              v-model="filters.colorIds"
              @change="applyFilters"
            />
            <span>{{ color.name }}</span>
          </label>
        </div>
      </div>

      <!-- Size -->
      <div class="filter-section">
        <h3 class="section-title" @click="toggleSection('size')">
          Size
          <span class="toggle-icon">{{ expandedSections.size ? '−' : '+' }}</span>
        </h3>
        <div v-if="expandedSections.size" class="section-content size-options">
          <label v-for="size in sizes" :key="size.id" class="size-btn">
            <input 
              type="checkbox" 
              :value="size.id" 
              v-model="filters.sizeIds"
              @change="applyFilters"
            />
            <span>{{ size.name }}</span>
          </label>
        </div>
      </div>

      <!-- Clear Filters -->
      <button @click="clearFilters" class="clear-filters-btn">Xóa bộ lọc</button>
    </aside>

    <!-- Main Content -->
    <main class="main-content">
      <!-- Header with title and sort -->
      <div class="content-header">
        <h1 class="page-title">
          {{ getCurrentCategoryName() }}
          <span class="product-count">{{ allProducts.length }} sản phẩm</span>
        </h1>
        <div class="sort-controls">
          <label>Sắp xếp theo</label>
          <select v-model="filters.sortBy" @change="applyFilters" class="sort-select">
            <option value="newest">Sản phẩm nổi bật</option>
            <option value="price-asc">Giá: Thấp đến cao</option>
            <option value="price-desc">Giá: Cao đến thấp</option>
            <option value="name">Tên: A-Z</option>
          </select>
        </div>
      </div>

      <!-- Loading State -->
      <div v-if="loading" class="loading-spinner">Đang tải sản phẩm...</div>

      <!-- Product Grid -->
      <div v-else-if="paginatedProducts.length > 0" class="product-grid">
        <ProductCard
          v-for="product in paginatedProducts"
          :key="product.id"
          :product="product"
        />
      </div>

      <!-- Empty State -->
      <div v-else class="empty-state">Không tìm thấy sản phẩm nào phù hợp với bộ lọc.</div>

      <!-- Pagination -->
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
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import ProductCard from './ProductCard.vue';
import ProductService from '../../services/ProductService.js';

// --- TRẠNG THÁI PHÂN TRANG ---
const currentPage = ref(1);
const itemsPerPage = ref(8);

// --- TRẠNG THÁI DỮ LIỆU ---
const allProducts = ref([]);
const loading = ref(true);

// --- FILTER OPTIONS ---
const categories = ref([]);
const colors = ref([]);
const sizes = ref([]);
const priceRange = ref({ min: 0, max: 3000000 });

// --- FILTER STATE ---
const filters = ref({
  categoryId: null,
  minPrice: 0,
  maxPrice: 3000000,
  colorIds: [],
  sizeIds: [],
  sortBy: 'newest'
});

// --- EXPANDED SECTIONS ---
const expandedSections = ref({
  category: true,
  price: false,
  color: false,
  size: false
});

// --- LOAD FILTER OPTIONS ---
const loadFilterOptions = async () => {
  try {
    const [categoriesRes, colorsRes, sizesRes, priceRangeRes] = await Promise.all([
      ProductService.getCategories(),
      ProductService.getColors(),
      ProductService.getSizes(),
      ProductService.getPriceRange()
    ]);

    categories.value = categoriesRes.data;
    colors.value = colorsRes.data;
    sizes.value = sizesRes.data;
    priceRange.value = priceRangeRes.data;
    filters.value.minPrice = priceRange.value.min;
    filters.value.maxPrice = priceRange.value.max;
  } catch (error) {
    console.error('Lỗi khi tải filter options:', error);
  }
};

// --- LOAD PRODUCTS WITH FILTERS ---
const fetchProducts = async () => {
  loading.value = true;
  try {
    const response = await ProductService.getPublicProducts(filters.value);
    allProducts.value = response.data;
    currentPage.value = 1; // Reset về trang 1 khi filter thay đổi
  } catch (error) {
    console.error('Lỗi khi tải sản phẩm:', error);
    allProducts.value = [];
  } finally {
    loading.value = false;
  }
};

// --- FILTER ACTIONS ---
const applyFilters = () => {
  fetchProducts();
};

const clearFilters = () => {
  filters.value = {
    categoryId: null,
    minPrice: priceRange.value.min,
    maxPrice: priceRange.value.max,
    colorIds: [],
    sizeIds: [],
    sortBy: 'newest'
  };
  fetchProducts();
};

const toggleSection = (section) => {
  expandedSections.value[section] = !expandedSections.value[section];
};

// --- HELPERS ---
const formatPrice = (price) => {
  return new Intl.NumberFormat('vi-VN').format(price);
};

const getCurrentCategoryName = () => {
  if (!filters.value.categoryId) {
    return 'Sản phẩm mới';
  }
  const category = categories.value.find(c => c.id === filters.value.categoryId);
  return category ? category.name : 'Sản phẩm mới';
};

// --- PAGINATION ---
const totalPages = computed(() => {
  return Math.ceil(allProducts.value.length / itemsPerPage.value);
});

const paginatedProducts = computed(() => {
  const start = (currentPage.value - 1) * itemsPerPage.value;
  const end = start + itemsPerPage.value;
  return allProducts.value.slice(start, end);
});

const goToPage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
    // Scroll to top when page changes
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
};

// --- LIFECYCLE ---
onMounted(async () => {
  await loadFilterOptions();
  await fetchProducts();
});

</script>

<style scoped>
/* Main Container */
.page-container {
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 15px;
  gap: 30px;
  font-family: 'Jost', sans-serif;
}

/* Sidebar Filter */
.filter-sidebar {
  flex: 0 0 280px;
  background: #fff;
  border: 1px solid #e5e5e5;
  border-radius: 8px;
  padding: 20px;
  height: fit-content;
  position: sticky;
  top: 20px;
}

.filter-title {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 20px 0;
  color: #333;
}

.filter-section {
  border-bottom: 1px solid #e5e5e5;
  padding: 15px 0;
}

.filter-section:last-of-type {
  border-bottom: none;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #333;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  user-select: none;
}

.toggle-icon {
  font-size: 20px;
  font-weight: 400;
  color: #666;
}

.section-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.filter-option {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
  color: #555;
}

.filter-option input[type="radio"],
.filter-option input[type="checkbox"] {
  cursor: pointer;
  width: 16px;
  height: 16px;
}

.filter-option:hover {
  color: #000;
}

/* Price Range */
.price-range {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.price-inputs {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price-inputs input {
  flex: 1;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 13px;
  font-family: 'Jost', sans-serif;
}

.price-slider {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.slider {
  width: 100%;
  height: 4px;
  cursor: pointer;
}

.price-labels {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #666;
}

/* Size Options */
.size-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.size-btn {
  position: relative;
  cursor: pointer;
}

.size-btn input {
  display: none;
}

.size-btn span {
  display: block;
  padding: 8px;
  text-align: center;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 13px;
  transition: all 0.2s;
}

.size-btn input:checked + span {
  background: #333;
  color: #fff;
  border-color: #333;
}

.size-btn:hover span {
  border-color: #333;
}

/* Clear Filters Button */
.clear-filters-btn {
  width: 100%;
  padding: 12px;
  margin-top: 20px;
  background: #fff;
  border: 1px solid #333;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  font-family: 'Jost', sans-serif;
}

.clear-filters-btn:hover {
  background: #333;
  color: #fff;
}

/* Main Content */
.main-content {
  flex: 1;
  min-width: 0;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 15px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-count {
  font-size: 16px;
  font-weight: 400;
  color: #666;
}

.sort-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.sort-controls label {
  font-size: 14px;
  color: #666;
}

.sort-select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  font-family: 'Jost', sans-serif;
  cursor: pointer;
  background: #fff;
}

/* Product Grid */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 24px;
}

/* Loading & Empty States */
.loading-spinner,
.empty-state {
  text-align: center;
  padding: 50px;
  font-size: 18px;
  color: #888;
}

/* Pagination */
.pagination-controls {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  margin-top: 40px;
}

.page-btn {
  padding: 10px 16px;
  border: 1px solid #ddd;
  background: #fff;
  cursor: pointer;
  font-family: 'Jost', sans-serif;
  font-size: 14px;
  font-weight: 500;
  border-radius: 4px;
  transition: background 0.2s, color 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: #f0f0f0;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-btn.active {
  background: #333;
  color: #fff;
  border-color: #333;
}

/* Responsive */
@media (max-width: 1024px) {
  .page-container {
    flex-direction: column;
  }

  .filter-sidebar {
    flex: none;
    position: static;
    width: 100%;
  }

  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  }
}

@media (max-width: 768px) {
  .content-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }

  .size-options {
    grid-template-columns: repeat(5, 1fr);
  }
}
</style>
