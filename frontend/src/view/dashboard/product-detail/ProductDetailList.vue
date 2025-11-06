<template>
  <div class="page-container">
    <div class="card">
      <div class="header">
        <div class="header-title">
          <h1>Chi Tiết Sản Phẩm Biến Thể</h1>
          <p v-if="productInfo.name">
            Sản phẩm: <span class="product-name">{{ productInfo.name }}</span>
            (Mã: <span class="product-code">{{ productInfo.code }}</span>)
          </p>
          <p v-else>Đang tải thông tin sản phẩm...</p>
        </div>
        <div class="header-actions">
          <router-link :to="{ name: 'ProductDetailAdd', params: { id: productId } }" class="btn btn-primary">
            <svg xmlns="http://www.w3.org/2000/svg" class="icon" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4" />
            </svg>
            <span>Thêm biến thể</span>
          </router-link>
          <button @click="goBack" class="btn btn-secondary">
            <svg xmlns="http://www.w3.org/2000/svg" class="icon" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
            </svg>
            <span>Quay lại</span>
          </button>
        </div>
      </div>

      <div class="table-wrapper">
        <table class="product-table">
          <thead>
            <tr>
              <th>STT</th>
              <th>Ảnh</th>
              <th>Mã</th>
              <th>Màu sắc</th>
              <th>Kích cỡ</th>
              <th>Giá bán</th>
              <th>Số lượng tồn</th>
              <th>Trạng thái</th>
              <th>Ngày tạo</th>
              <th>Ngày cập nhật</th>
              <th class="text-center">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="variants.length === 0">
              <td colspan="11" class="text-center" style="padding: 2rem;">
                Không có biến thể nào cho sản phẩm này.
              </td>
            </tr>
            <tr v-else v-for="(variant, index) in variants" :key="variant.id">
              <td>{{ index + 1 }}</td>
              <td>
                <img :src="variant.imageUrl || 'https://placehold.co/100x100/e2e8f0/4a5568?text=N/A'" alt="Ảnh biến thể" class="product-image">
              </td>
              <td class="sku">{{ variant.code }}</td>
              <td>{{ variant.color ? variant.color.name : 'N/A' }}</td>
              <td>{{ variant.size ? variant.size.name : 'N/A' }}</td>
              <td>{{ formatCurrency(variant.price) }}</td>
              <td class="text-center">{{ variant.quantity }}</td>
              <td>
                <span class="status-badge" :class="getStatusClass(variant.status)">
                  {{ getStatusText(variant.status) }}
                </span>
              </td>
              <td>{{ formatDateTime(variant.createDate) }}</td>
              <td>{{ formatDateTime(variant.updateDate) }}</td>
              <td>
                <div class="action-buttons">
                  <button @click="openImageModal(variant)" class="action-btn" title="Xem thư viện ảnh">
                     <svg xmlns="http://www.w3.org/2000/svg" class="icon-action" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" /></svg>
                  </button>
                  <router-link :to="{ name: 'ProductDetailEdit', params: { id: variant.id } }" class="action-btn" title="Sửa">
                    <svg xmlns="http://www.w3.org/2000/svg" class="icon-action" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.5L16.732 3.732z" /></svg>
                  </router-link>
                  <button @click="openDeleteConfirm(variant)" class="action-btn action-btn-delete" title="Xóa">
                    <svg xmlns="http://www.w3.org/2000/svg" class="icon-action" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <ImageGalleryModal 
        v-if="showImageModal" 
        :images="currentVariantImages" 
        @close="closeImageModal"
      />
      
      <AppModal ref="appModal"/>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import ProductDetailService from '@/services/ProductDetailService.js';
import ImageService from '@/services/ImageService.js';
import ImageGalleryModal from '@/components/ImageGalleryModal.vue';
import AppModal from '@/components/AppModal.vue';

// --- STATE ---
const variants = ref([]);
const productInfo = ref({ name: '', code: '' });
const route = useRoute();
const router = useRouter();
const productId = ref(route.params.id);
const showImageModal = ref(false);
const currentVariantImages = ref([]);
const appModal = ref(null);

// --- LOGIC TẢI DỮ LIỆU ---
onMounted(() => {
  if (productId.value) {
    fetchProductDetails();
  }
});

const fetchProductDetails = async () => {
  try {
    const response = await ProductDetailService.getProductDetailsByProductId(productId.value);
    const fetchedVariants = response.data;
    
    if (fetchedVariants && fetchedVariants.length > 0) {
      const firstVariant = fetchedVariants[0];
      if (firstVariant && firstVariant.product) {
        productInfo.value.name = firstVariant.product.name;
        productInfo.value.code = firstVariant.product.code;
      }

      const imageFetchPromises = fetchedVariants.map(variant => 
        ImageService.getFirstImageByDetailId(variant.id)
          .then(imageResponse => {
            variant.imageUrl = imageResponse.data.name; 
          })
          .catch(() => {
            variant.imageUrl = null; 
          })
      );

      await Promise.all(imageFetchPromises);
      variants.value = fetchedVariants;

    } else {
      variants.value = [];
    }
  } catch (error) {
    console.error("Lỗi khi tải chi tiết sản phẩm:", error);
    variants.value = [];
  }
};

// --- LOGIC MODAL ẢNH ---
const openImageModal = async (variant) => {
  try {
    const response = await ImageService.getImagesByDetailId(variant.id);
    currentVariantImages.value = response.data;
    showImageModal.value = true;
  } catch (error) {
    console.error("Lỗi khi tải thư viện ảnh:", error);
  }
};

const closeImageModal = () => {
  showImageModal.value = false;
  currentVariantImages.value = [];
};

// --- LOGIC XÓA MỀM ---
const openDeleteConfirm = async (variant) => {
    const userConfirmed = await appModal.value.show({
        title: 'Xác nhận',
        message: `Bạn có chắc muốn ẩn biến thể "${variant.code}" không?`,
        isConfirm: true
    });

    if (!userConfirmed) return;

    try {
        await ProductDetailService.softDeleteProductDetail(variant.id);
        variants.value = variants.value.filter(v => v.id !== variant.id);

        await appModal.value.show({
            title: 'Thành công',
            message: 'Đã ẩn biến thể thành công.'
        });

    } catch (error) {
        console.error("Lỗi khi ẩn biến thể:", error);
        await appModal.value.show({
            title: 'Lỗi',
            message: 'Không thể ẩn biến thể. Vui lòng thử lại.'
        });
    }
};

// --- CÁC HÀM TIỆN ÍCH ---
const goBack = () => { router.back(); };
const formatCurrency = (value) => {
  if (!value && value !== 0) return 'N/A';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};
const formatDateTime = (dateTimeString) => {
    if (!dateTimeString) return 'N/A';
    return new Date(dateTimeString).toLocaleString('vi-VN');
}
const getStatusText = (status) => {
  switch (status) {
    case 1: return 'Còn hàng';
    case 2: return 'Hết hàng';
    case 3: return 'Đã ẩn';
    default: return 'Ngừng bán';
  }
};
const getStatusClass = (status) => {
  switch (status) {
    case 1: return 'status-selling';
    case 2: return 'status-outofstock';
    case 3: return 'status-hidden';
    default: return 'status-discontinued';
  }
};
</script>

<style scoped>
/* (Dán style cũ của bạn vào đây) */
.page-container {
  background-color: #f3f4f6;
  min-height: 100vh;
  padding: 2rem;
}
.card {
  max-width: 1280px;
  margin: 0 auto;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1), 0 1px 2px 0 rgba(0, 0, 0, 0.06);
  padding: 1.5rem;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
}
.header-title h1 {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}
.header-title p {
  font-size: 0.875rem;
  color: #6b7280;
  margin-top: 0.25rem;
}
.product-name, .product-code {
  font-weight: 600;
  color: #374151;
}
.header-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 1rem;
}
.btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  border: 1px solid transparent;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
  font-size: 0.875rem;
}
.btn-primary {
  background-color: #2563eb;
  color: white;
}
.btn-primary:hover {
  background-color: #1d4ed8;
}
.btn-secondary {
  background-color: #e5e7eb;
  color: #1f2937;
}
.btn-secondary:hover {
  background-color: #d1d5db;
}
.btn .icon {
  width: 1.25rem;
  height: 1.25rem;
  margin-right: 0.5rem;
}
.table-wrapper {
  overflow-x: auto;
}
.product-table {
  width: 100%;
  border-collapse: collapse;
}
.product-table th, .product-table td {
  padding: 0.75rem 1rem;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
  font-size: 0.875rem;
  color: #6b7280;
  white-space: nowrap;
}
.product-table th {
  background-color: #f9fafb;
  text-transform: uppercase;
  font-size: 0.75rem;
  font-weight: 500;
  color: #4b5563;
}
.product-image {
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 4px;
  object-fit: cover;
  border: 1px solid #e5e7eb;
}
.sku {
    font-weight: 500;
    color: #1f2937;
}
.text-center { text-align: center; }
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 0.75rem;
}
.action-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: #4b5563;
}
.action-btn:hover {
    color: #2563eb;
}
.action-btn-delete:hover {
    color: #dc2626;
}
.icon-action {
  width: 1.25rem;
  height: 1.25rem;
}
.status-badge {
  padding: 0.25rem 0.625rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 500;
}
.status-selling { background-color: #d1fae5; color: #065f46; } 
.status-outofstock { background-color: #FEF3C7; color: #92400E; } 
.status-hidden { background-color: #E5E7EB; color: #4B5563; } 
.status-discontinued { background-color: #fee2e2; color: #991b1b; }
</style>

