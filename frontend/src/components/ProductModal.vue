  <template>
    <div class="product-panel">
      <div class="panel-header">
        <h2>Sản Phẩm</h2>
        <div class="panel-actions">
            <button class="btn-icon" @click="$emit('open-end-shift')" title="Kết ca">
              <span class="material-symbols-outlined">logout</span>
            </button>
        </div>
      </div>
      <div class="product-filters">
        <input
          type="text"
          v-model="searchQuery"
          placeholder="Tìm theo tên, mã, hoặc thương hiệu..."
          class="search-bar"
        >
        <div class="sort-buttons">
          <span>Sắp xếp:</span>
          <button
            @click="setProductSort('date', 'desc')"
            :class="{ active: productSort.key === 'date' && productSort.order === 'desc' }">
            Mới nhất ↓
          </button>
          <button
            @click="setProductSort('date', 'asc')"
            :class="{ active: productSort.key === 'date' && productSort.order === 'asc' }">
            Cũ nhất ↑
          </button>
        </div>
      </div>
      <div class="product-grid">
        <div
          v-for="variant in filteredProducts"
          :key="variant.id"
          class="product-card"
          @click="$emit('product-clicked', variant)"
        >
          <img
            :src="variant.image"
            :alt="variant.productName"
            class="product-image-thumb"
          />
          <div class="product-info">
            <div class="product-brand">{{ variant.brandName }}</div>
            <div class="product-name">{{ variant.productName }}</div>
            <div class="product-code">Mã: {{ variant.code }}</div>
            <div class="product-variants">
              <span class="variant-label">Size:</span> {{ variant.sizeName }} <br />
              <span class="variant-label">Màu:</span> {{ variant.colorName }}
            </div>
             <!-- Thêm hiển thị số lượng -->
             <div class="product-quantity">
               <span class="variant-label">SL tồn:</span> {{ variant.stock }}
             </div>
            <div class="product-price">
              {{ formatCurrency(variant.price) }}
            </div>
          </div>
        </div>
        <div
          v-if="filteredProducts.length === 0"
          class="no-product-match"
        >
          Không tìm thấy sản phẩm phù hợp.
        </div>
      </div>
    </div>
  </template>

  <script>
  export default {
    name: 'ProductList',
    props: {
      products: {
        type: Array,
        default: () => []
      },
      formatCurrency: {
        type: Function,
        required: true
      }
    },
    emits: ['product-clicked', 'open-end-shift'],
    data() {
      return {
        searchQuery: '',
        productSort: { key: 'date', order: 'desc' },
      };
    },
    computed: {
      filteredProducts() {
        let result = [...this.products].filter(p => p.stock > 0);
        if (this.searchQuery) {
          const query = this.searchQuery.toLowerCase().trim();
          result = result.filter(v =>
            (v.productName && v.productName.toLowerCase().includes(query)) ||
            (v.code && v.code.toLowerCase().includes(query)) ||
            (v.brandName && v.brandName.toLowerCase().includes(query)) ||
            (v.sizeName && v.sizeName.toLowerCase().includes(query)) ||
            (v.colorName && v.colorName.toLowerCase().includes(query))
          );
        }
        const key = this.productSort.key;
        const order = this.productSort.order;
        if (key === 'date') {
          result.sort((a, b) => {
            const valA = a.createdAt || 0; // Thêm fallback 0 nếu createdAt không tồn tại
            const valB = b.createdAt || 0;
            return (order === 'desc') ? (valB - valA) : (valA - valB);
          });
        }
        return result;
      }
    },
    methods: {
      setProductSort(key, order) {
        this.productSort.key = key;
        this.productSort.order = order;
      }
    }
  }
  </script>

  <style scoped>
  /* CSS Cụ thể cho Product Panel */
  .product-panel {
    flex: 3;
    display: flex;
    flex-direction: column;
    border-right: 1px solid var(--border-color);
    overflow: hidden;
    background-color: #fff;
  }

  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 24px;
    border-bottom: 1px solid var(--border-color);
    background-color: #fff;
    flex-shrink: 0;
  }

  .panel-header h2 {
    margin: 0;
    font-size: 1.5em;
    font-weight: 600;
  }

  .panel-actions .btn-icon {
      background: none;
      border: none;
      cursor: pointer;
      color: var(--text-secondary);
      padding: 4px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
  }
  .panel-actions .btn-icon:hover {
      background-color: #f1f1f1;
      color: var(--text-color);
  }

  .product-filters {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    padding: 16px 24px;
    border-bottom: 1px solid var(--border-color);
    background-color: #fff;
    flex-shrink: 0;
    align-items: center;
  }

  .search-bar {
    flex-grow: 1;
    padding: 12px 16px;
    font-size: 0.95em;
    border-radius: 8px;
    border: 1px solid #ccc;
    min-width: 200px;
  }
  .search-bar:focus {
      outline: none;
      border-color: var(--primary-color);
      box-shadow: 0 0 0 3px rgba(0, 123, 255, 0.2);
  }

  .sort-buttons {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 0.9em;
    color: var(--text-secondary);
  }

  .sort-buttons button {
    padding: 6px 12px;
    border: 1px solid #ccc;
    background-color: #f9f9f9;
    border-radius: 6px;
    cursor: pointer;
    font-size: 0.95em;
  }

  .sort-buttons button.active,
  .sort-buttons button:hover {
    background-color: var(--primary-color);
    color: white;
    border-color: var(--primary-color);
  }

  .product-grid {
    display: grid;
    /* Luôn hiển thị 3 cột */
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    padding: 24px;
    overflow-y: auto;
    flex-grow: 1;
    align-content: start; /* Căn các hàng lên trên cùng */
  }

  .product-card {
    border: 1px solid var(--border-color);
    border-radius: 12px;
    background-color: #fff;
    cursor: pointer;
    transition: all 0.2s ease;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    /* Kích thước cố định (ví dụ) - Bạn có thể điều chỉnh */
    /* width: 180px; */ /* Bỏ width cố định để grid tự chia đều */
    min-height: 320px; /* Đặt chiều cao tối thiểu để thẻ không bị quá ngắn */
    box-sizing: border-box; /* Đảm bảo padding không làm tăng kích thước */
  }
  .product-card:hover {
    box-shadow: 0 6px 12px rgba(0,0,0,0.08);
    transform: translateY(-2px);
  }

  .product-image-thumb {
    width: 100%;
    height: 150px; /* Chiều cao cố định cho ảnh */
    object-fit: cover; /* Đổi thành cover để lấp đầy */
    border-bottom: 1px solid #f0f0f0;
  }

  .product-info {
    padding: 12px;
    flex-grow: 1;
    display: flex;
    flex-direction: column;
  }

  .product-brand {
    font-size: 0.8em;
    color: var(--text-muted);
    font-weight: 500;
    margin-bottom: 4px;
    text-transform: uppercase;
  }
  .product-name {
    font-size: 0.95em;
    font-weight: 600;
    color: var(--text-color);
    margin-bottom: 6px;
    line-height: 1.3;
     /* Giới hạn tên sản phẩm hiển thị trên 2 dòng */
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2; /* number of lines to show */
    -webkit-box-orient: vertical;
  }
  .product-code {
    font-size: 0.8em;
    color: var(--text-muted);
    margin-bottom: 6px;
  }
  .product-variants {
    font-size: 0.85em;
    color: var(--text-secondary);
    line-height: 1.4;
    margin-bottom: 6px; /* Giảm margin bottom */
  }
  .variant-label {
    font-weight: 500;
  }

  /* Kiểu cho hiển thị số lượng */
  .product-quantity {
    font-size: 0.85em;
    color: var(--text-secondary);
    margin-bottom: 8px;
  }

  .product-price {
    font-size: 1.1em;
    font-weight: 700;
    color: var(--primary-color);
    margin-top: auto; /* Đẩy giá xuống dưới cùng */
  }

  .no-product-match {
      grid-column: 1 / -1; /* Đảm bảo chiếm toàn bộ chiều rộng grid */
      text-align: center;
      padding: 40px;
      color: var(--text-muted);
      font-size: 1.1em;
  }
  </style>

