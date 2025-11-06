<template>
  <div class="product-card">
    <div class="card-image-container">
      <img
        :src="product.imageUrl || 'default-placeholder.jpg'"
        :alt="`Hình ảnh ${product.name}`"
        class="product-image"
        loading="lazy"
      />

      <div class="card-actions-overlay">
        <button class="action-btn btn-buy">
          <i class="bi bi-bag"></i>
          <span>Mua nhanh</span>
        </button>
        <button class="action-btn btn-view">
          <i class="bi bi-eye"></i>
          <span>Xem chi tiết</span>
        </button>
      </div>
    </div>

    <div class="card-details">
      <div class="color-swatches">
        <span
          v-for="color in product.colors"
          :key="color.id"
          class="swatch"
          :style="{ backgroundImage: `url(${color.imageUrl})` }"
          :title="color.name"
        >
        </span>
      </div>

      <a href="#" class="product-name-link">
        <h3 class="product-name">{{ product.name }}</h3>
      </a>

      <div class="product-price">
        <span class="current-price">{{ formatPrice(product.price) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
// Dùng destructuring để lấy 'product' ra
const { product } = defineProps({
  product: {
    type: Object,
    required: true,
  },
});

// Hàm format tiền tệ (VND)
const formatPrice = (value) => {
  if (typeof value !== 'number') return '';
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
  }).format(value);
};
</script>

<style scoped>
/* Biến CSS: Thêm đường cong easing "chất" hơn */
:host {
  --color-text: #333;
  --color-text-muted: #888;

  --font-family: 'Jost', sans-serif;
  --color-border: #888;
  /* Tốc độ chuyển động chuẩn */
  --transition-speed: 0.35s;

  /* Đường cong easing "sang" (bắt đầu nhanh, kết thúc mượt) */
  --ease-out-quint: cubic-bezier(0.23, 1, 0.32, 1);
}

.product-card {
  font-family: var(--font-family);
  background: #fff;
  border: 1px solid var(--color-border);
  cursor: pointer;

  /* Thêm khử răng cưa cho font chữ */
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;

  /* Dùng --ease-out-quint cho hiệu ứng "nâng" card
    và tăng thời gian lên một chút (0.4s)
  */
  transition: box-shadow 0.4s var(--ease-out-quint),
              transform 0.4s var(--ease-out-quint);
}

.product-card:hover {
  /* Nâng card lên một chút */
  transform: translateY(-6px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.card-image-container {
  position: relative;
  overflow: hidden;
  aspect-ratio: 4 / 5;
  background-color: #f9f9f9;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;

  /* Thêm transition cho ảnh để zoom mượt */
  /* Dùng 0.5s (chậm hơn card) để có cảm giác sâu (depth) */
  transition: transform 0.5s var(--ease-out-quint);
}

/* THÊM: Zoom ảnh khi hover vào card */
.product-card:hover .product-image {
  transform: scale(1.05);
}

/* --- Hiệu ứng Hover --- */
.card-actions-overlay {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%) translateY(100%);
  padding: 10px; /* Giữ padding này */
  background: rgba(0, 0, 0, 0.75);
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  z-index: 2;
  opacity: 0;
  transition: opacity var(--transition-speed) ease,
              transform var(--transition-speed) var(--ease-out-quint);
}

.product-card:hover .card-actions-overlay {
  opacity: 1;
  transform: translateX(-50%) translateY(0);
}

.action-btn {
  padding: 10px 5px;
  background: transparent;
  border: 1px solid #fff;
  color: #fff;
  font-family: var(--font-family);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;

  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;

  transition: background 0.2s ease, transform 0.1s ease;
  white-space: nowrap; /* Giữ lại dòng này */
}

.action-btn i {
  font-size: 16px;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* THÊM: Hiệu ứng "nhấn" khi click chuột */
.action-btn:active {
  transform: scale(0.96); /* Thu nhỏ nút lại */
  background: rgba(255, 255, 255, 0.3);
}

/* --- Thông tin sản phẩm --- */
.card-details {
  padding: 16px;
  text-align: center;
}

/* --- Chấm Màu --- */
.color-swatches {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-bottom: 12px;
  min-height: 22px;
}

.swatch {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 1px solid var(--color-border);
  cursor: pointer;
  background-size: cover;
  background-position: center;

  /* Cập nhật transition cho swatch */
  transition: transform 0.2s ease,
              box-shadow 0.2s ease,
              border-color 0.2s ease;
}

/* Cập nhật hiệu ứng hover cho swatch "chất" hơn */
.swatch:hover {
  transform: translateY(-2px); /* Nâng lên */
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  border-color: var(--color-text); /* Thêm border đen */
}

/* --- Tên và Giá (Giữ nguyên) --- */
.product-name-link {
  text-decoration: none;
  color: inherit;
}

.product-name {
  font-size: 16px;
  font-weight: 400;
  color: var(--color-text);
  margin: 0 0 8px 0;
  display: -webkit-box;

  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  min-height: calc(1.5em * 2);
  transition: color 0.2s ease;
}

.product-name-link:hover .product-name {
  color: var(--color-text-muted);
}

.product-price {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
}

.current-price {
  font-size: 17px;
  font-weight: 700;
  color: var(--color-text);
}
</style>
