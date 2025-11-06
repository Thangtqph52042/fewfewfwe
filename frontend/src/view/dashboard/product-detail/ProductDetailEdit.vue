<template>
  <div class="page-container">
    <div class="card">
      <div class="header">
        <div class="header-title">
          <h1>Chỉnh sửa biến thể sản phẩm</h1>
          <p v-if="variant">
            Chỉnh sửa cho biến thể: 
            <span class="variant-name">{{ variant.color ? variant.color.name : 'N/A' }} / {{ variant.size ? variant.size.name : 'N/A' }}</span>
            (Mã: <span class="variant-code">{{ variant.code }}</span>)
          </p>
        </div>
        <div class="header-actions">
          <button @click="saveChanges" class="btn btn-primary" :disabled="isSaving">
            <svg v-if="!isSaving" xmlns="http://www.w3.org/2000/svg" class="icon" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" />
            </svg>
            <svg v-else class="icon animate-spin" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            <span>{{ isSaving ? 'Đang lưu...' : 'Lưu thay đổi' }}</span>
          </button>
          
          <button @click="goBack" class="btn btn-secondary">
            <svg xmlns="http://www.w3.org/2000/svg" class="icon" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
            </svg>
            <span>Quay lại</span>
          </button>
        </div>
      </div>

      <div v-if="isLoading" class="loading-state">Đang tải dữ liệu...</div>

      <div v-if="variant && !isLoading" class="variant-form">
        <div class="form-section">
          <h3 class="section-title">Quản lý ảnh</h3>
          <div class="image-uploader">
            <div v-for="(image, imgIndex) in variant.images" :key="image.id || imgIndex" class="image-preview">
              <img :src="image.preview || image.name" alt="preview" />
              <button @click="removeImage(image, imgIndex)" class="remove-image-btn" title="Xóa ảnh này">×</button>
            </div>
            <label v-if="variant.images.length < 10" class="add-image-box">
              +
              <input type="file" @change="handleImageUpload($event)" multiple hidden accept="image/*">
            </label>
          </div>
        </div>

        <div class="form-section">
          <h3 class="section-title">Thông tin cơ bản</h3>
           <div class="variant-inputs">
            <div class="form-group">
              <label>Giá</label>
              <input type="number" v-model.number="variant.price" placeholder="250.000">
            </div>
            <div class="form-group">
              <label>Số lượng tồn</label>
              <input type="number" v-model.number="variant.quantity" placeholder="50">
            </div>
            <div class="form-group">
              <label>Trạng thái</label>
              <select v-model="variant.status">
                <option :value="1">Đang bán</option>
                <option :value="0">Ngừng bán</option>
              </select>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <AppModal ref="appModal" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import ProductDetailService from '@/services/ProductDetailService.js';
import ImageService from '@/services/ImageService.js';
import AppModal from '@/components/AppModal.vue';

const route = useRoute();
const router = useRouter();

// --- STATE ---
const productDetailId = ref(route.params.id);
const variant = ref(null);
const isLoading = ref(true);
const isSaving = ref(false);
const appModal = ref(null);

// Mảng để lưu ID của các ảnh cần xóa khi nhấn "Lưu"
const imagesToDelete = ref([]);

// --- LIFECYCLE HOOKS ---
onMounted(() => {
  fetchVariantDetails();
});

// --- METHODS ---
const fetchVariantDetails = async () => {
  try {
    // Tải thông tin chi tiết của biến thể và danh sách ảnh của nó song song
    const [variantRes, imagesRes] = await Promise.all([
      ProductDetailService.getProductDetailId(productDetailId.value),
      ImageService.getImagesByDetailId(productDetailId.value)
    ]);
    
    variant.value = variantRes.data;
    // Gán mảng ảnh vào đối tượng variant
    variant.value.images = imagesRes.data;

  } catch (error) {
    console.error("Lỗi khi tải dữ liệu biến thể:", error);
    await appModal.value.show({ title: 'Lỗi', message: 'Không thể tải dữ liệu. Vui lòng thử lại.' });
    router.back();
  } finally {
    isLoading.value = false;
  }
};

const handleImageUpload = (event) => {
  const files = event.target.files;
  if (!files) return;

  if (variant.value.images.length + files.length > 10) {
    appModal.value.show({ title: 'Lưu ý', message: "Bạn chỉ có thể có tối đa 10 ảnh cho mỗi biến thể." });
    return;
  }

  for (let i = 0; i < files.length; i++) {
    const file = files[i];
    const reader = new FileReader();
    reader.onload = (e) => {
      // Đánh dấu ảnh mới bằng thuộc tính `file`
      variant.value.images.push({ file: file, preview: e.target.result });
    };
    reader.readAsDataURL(file);
  }
  event.target.value = ''; // Reset input để có thể chọn lại file giống nhau
};

const removeImage = (image, index) => {
  // Nếu ảnh có `id`, nó là ảnh đã tồn tại trên server
  if (image.id) {
    imagesToDelete.value.push(image.id);
  }
  // Xóa ảnh khỏi mảng hiển thị trên giao diện ngay lập tức
  variant.value.images.splice(index, 1);
};

const saveChanges = async () => {
  isSaving.value = true;
  try {
    // --- BƯỚC 1: Xóa các ảnh đã đánh dấu ---
    const deletePromises = imagesToDelete.value.map(id => ImageService.deleteImage(id));
    await Promise.all(deletePromises);
    console.log(`Đã xóa ${deletePromises.length} ảnh.`);

    // --- BƯỚC 2: Tải lên các ảnh mới ---
    const newImages = variant.value.images.filter(img => img.file);
    const uploadPromises = newImages.map(image => {
      const formData = new FormData();
      formData.append('file', image.file);
      return ProductDetailService.uploadImage(formData);
    });
    const uploadResults = await Promise.all(uploadPromises);
    console.log(`Đã tải lên ${uploadResults.length} ảnh mới.`);

    // --- BƯỚC 3: Lưu thông tin các ảnh mới vào bảng Image ---
    const createImagePromises = uploadResults.map(response => {
      const imageUrl = response.data.url;
      const imagePayload = {
        name: imageUrl,
        productDetail: { id: productDetailId.value }
      };
      return ImageService.createImage(imagePayload);
    });
    await Promise.all(createImagePromises);

    // --- BƯỚC 4: Cập nhật thông tin của biến thể (giá, số lượng) ---
    const variantPayload = {
      price: variant.value.price,
      quantity: variant.value.quantity,
      status: variant.value.status,
      // Gửi kèm các ID để backend không báo lỗi null
      color: { id: variant.value.color.id },
      size: { id: variant.value.size.id }
    };
    await ProductDetailService.updateProductDetail(productDetailId.value, variantPayload);
    console.log("Đã cập nhật thông tin biến thể.");

    // --- BƯỚC 5: Thông báo và chuyển hướng ---
    await appModal.value.show({ title: 'Thành công', message: 'Đã cập nhật biến thể thành công!' });
    router.back();

  } catch (error) {
    console.error("Lỗi khi lưu thay đổi:", error);
    await appModal.value.show({ title: 'Lỗi', message: 'Đã xảy ra lỗi. Vui lòng thử lại.' });
  } finally {
    isSaving.value = false;
  }
};

const goBack = () => {
  router.back();
};
</script>

<style scoped>
/* (Bạn có thể copy toàn bộ style từ file ProductDetailAdd.vue và dán vào đây để giao diện được đồng bộ) */
:root {
  --primary-color: #2563eb;
  --primary-hover-color: #1d4ed8;
  --secondary-color: #e5e7eb;
  --secondary-hover-color: #d1d5db;
  --text-primary: #1f2937;
  --border-color: #e5e7eb;
}
.page-container { background-color: #f3f4f6; min-height: 100vh; padding: 2rem; }
.card { max-width: 1280px; margin: 0 auto; background-color: white; border-radius: 8px; box-shadow: 0 1px 3px 0 rgba(0,0,0,0.1); padding: 1.5rem; }
.header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 2rem; flex-wrap: wrap; }
.header-title h1 { font-size: 1.5rem; font-weight: 700; color: var(--text-primary); margin: 0; }
.header-title p { font-size: 0.875rem; color: #6b7280; margin-top: 0.25rem; }
.variant-name, .variant-code { font-weight: 600; color: #374151; }
.header-actions { display: flex; gap: 0.5rem; margin-top: 1rem; }
.btn { display: flex; align-items: center; justify-content: center; padding: 0.5rem 1rem; border-radius: 6px; border: 1px solid transparent; font-weight: 500; cursor: pointer; transition: background-color 0.2s; font-size: 0.875rem; }
.btn-primary { background-color: var(--primary-color); color: white; }
.btn-primary:hover { background-color: var(--primary-hover-color); }
.btn-primary:disabled { background-color: #93c5fd; cursor: not-allowed; }
.btn-secondary { background-color: var(--secondary-color); color: var(--text-primary); }
.btn-secondary:hover { background-color: var(--secondary-hover-color); }
.btn .icon { width: 1.25rem; height: 1.25rem; margin-right: 0.5rem; }
.animate-spin { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
.loading-state { text-align: center; padding: 3rem; color: #6b7280; }
.variant-form { display: flex; flex-direction: column; gap: 2rem; }
.form-section .section-title { font-size: 1.125rem; font-weight: 500; margin-bottom: 1rem; padding-bottom: 0.5rem; border-bottom: 1px solid var(--border-color); }
.image-uploader { display: grid; grid-template-columns: repeat(auto-fill, minmax(120px, 1fr)); gap: 1rem; }
.image-preview { position: relative; width: 100%; aspect-ratio: 1 / 1; }
.image-preview img { width: 100%; height: 100%; object-fit: cover; border-radius: 6px; border: 1px solid var(--border-color); }
.remove-image-btn { position: absolute; top: -8px; right: -8px; width: 24px; height: 24px; border-radius: 50%; background-color: #374151; color: white; border: none; cursor: pointer; font-size: 14px; line-height: 24px; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,0.2); }
.add-image-box { width: 100%; aspect-ratio: 1 / 1; border: 2px dashed var(--border-color); border-radius: 6px; display: flex; align-items: center; justify-content: center; font-size: 2rem; color: #d1d5db; cursor: pointer; }
.variant-inputs { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1.5rem; }
.form-group { display: flex; flex-direction: column; }
.form-group label { font-size: 0.875rem; margin-bottom: 0.25rem; color: #374151; }
.form-group input, .form-group select { width: 100%; padding: 0.5rem 0.75rem; border: 1px solid var(--border-color); border-radius: 6px; box-sizing: border-box; }
</style>