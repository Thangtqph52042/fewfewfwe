<template>
  <div class="page-container">
    <div class="card">
      <div class="header">
        <div class="header-title">
          <h1>Thêm biến thể sản phẩm</h1>
          <p>Tạo các phiên bản khác nhau cho sản phẩm của bạn.</p>
        </div>
        <div class="header-actions">
          <button @click="saveAllVariants" class="btn btn-primary" :disabled="isSaving">
            <svg v-if="!isSaving" xmlns="http://www.w3.org/2000/svg" class="icon" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" />
            </svg>
            <svg v-else class="icon animate-spin" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            <span>{{ isSaving ? 'Đang lưu...' : 'Lưu tất cả' }}</span>
          </button>
          
          <button @click="goBack" class="btn btn-secondary">
              <svg xmlns="http://www.w3.org/2000/svg" class="icon" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
              </svg>
            <span>Quay lại</span>
          </button>
        </div>
      </div>

      <div class="variant-generator">
        <div class="option-group">
          <label class="option-label">Màu sắc</label>
          <div class="option-tags">
            <span v-for="color in availableColors" :key="color.id"
                  @click="toggleSelection('color', color)"
                  :class="{ selected: isSelected('color', color) }"
                  class="tag">
              <span class="color-swatch" :style="{ backgroundColor: color.code }"></span>
              {{ color.name }}
            </span>
            <router-link :to="{ name: 'ColorList' }" class="add-tag-btn" title="Quản lý màu sắc">+</router-link>
          </div>
        </div>

        <div class="option-group">
          <label class="option-label">Kích cỡ</label>
          <div class="option-tags">
            <span v-for="size in availableSizes" :key="size.id"
                  @click="toggleSelection('size', size)"
                  :class="{ selected: isSelected('size', size) }"
                  class="tag">
              {{ size.name }}
            </span>
            <router-link :to="{ name: 'SizeList' }" class="add-tag-btn" title="Quản lý kích cỡ">+</router-link>
          </div>
        </div>

        <button @click="generateVariants" class="btn btn-primary generate-btn">Tạo biến thể</button>
      </div>

      <div class="variant-list">
        <div v-if="generatedVariants.length === 0" class="empty-state">
          <p>Chọn màu sắc, kích cỡ và nhấn "Tạo biến thể" để bắt đầu.</p>
        </div>
        
        <div v-for="(variant, index) in generatedVariants" :key="`${variant.color.id}-${variant.size.id}`" class="variant-card">
          <div class="variant-card-header">
            <h4>{{ variant.color.name }} / {{ variant.size.name }}</h4>
            <button @click="removeVariant(index)" class="delete-variant-btn">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                </svg>
            </button>
          </div>
          <div class="variant-card-body">
            <div class="image-uploader">
              <div v-for="(image, imgIndex) in variant.images" :key="imgIndex" class="image-preview">
                <img :src="image.preview" alt="preview" />
                <button @click="removeImage(variant, imgIndex)" class="remove-image-btn">×</button>
              </div>
              <label v-if="variant.images.length < 10" class="add-image-box">
                +
                <input type="file" @change="handleImageUpload($event, variant)" multiple hidden>
              </label>
            </div>
            <div class="variant-inputs">
              <div class="form-group">
                <label>Giá</label>
                <input type="number" v-model.number="variant.price" placeholder="250.000">
              </div>
              <div class="form-group">
                <label>Số lượng</label>
                <input type="number" v-model.number="variant.quantity" placeholder="50">
              </div>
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
import ColorService from '@/services/ColorService.js';
import SizeService from '@/services/SizeService.js';
import ImageService from '@/services/ImageService.js';
import AppModal from '@/components/AppModal.vue';

const route = useRoute();
const router = useRouter();
const infoModal = ref(null);
const modalTitle = ref('Thông báo');
const modalMessage = ref('');
const productId = ref(route.params.id);
const appModal = ref(null);
// --- DỮ LIỆU TỪ API ---
const availableColors = ref([]);
const availableSizes = ref([]);
const isLoading = ref(true);

// --- STATE CỦA COMPONENT ---
const selectedColors = ref([]);
const selectedSizes = ref([]);
const generatedVariants = ref([]);
const isSaving = ref(false);

// --- METHODS ---

// Hàm helper để hiển thị modal thông báo
const showInfoModal = async (message, title = 'Thông báo') => {
    modalTitle.value = title;
    modalMessage.value = message;
    if (infoModal.value) {
        await infoModal.value.show();
    }
};

onMounted(async () => {
    try {
        const [colorsRes, sizesRes] = await Promise.all([
            ColorService.getAllColors(),
            SizeService.getAllSizes()
        ]);
        availableColors.value = colorsRes.data;
        availableSizes.value = sizesRes.data;
    } catch (error) {
        console.error("Không thể tải dữ liệu màu sắc/kích cỡ:", error);
        await appModal.value.show({title: "Lỗi hệ thống", message: "Lỗi: Không thể tải danh sách màu sắc và kích cỡ."});
    } finally {
        isLoading.value = false;
    }
});

const toggleSelection = (type, item) => {
    const selectionArray = type === 'color' ? selectedColors.value : selectedSizes.value;
    const index = selectionArray.findIndex(selected => selected.id === item.id);
    if (index > -1) {
        selectionArray.splice(index, 1);
    } else {
        selectionArray.push(item);
    }
};

const isSelected = (type, item) => {
    const selectionArray = type === 'color' ? selectedColors.value : selectedSizes.value;
    return selectionArray.some(selected => selected.id === item.id);
};

const generateVariants = async () => {
    if (selectedColors.value.length === 0 || selectedSizes.value.length === 0) {
        await appModal.value.show({title: "Lưu ý", message: "Vui lòng chọn ít nhất một màu sắc và một kích cỡ."});
        return;
    }

    const existingVariants = new Set(
        generatedVariants.value.map(v => `${v.color.id}-${v.size.id}`)
    );

    let addedCount = 0;
    selectedColors.value.forEach(color => {
        selectedSizes.value.forEach(size => {
            const key = `${color.id}-${size.id}`;
            if (!existingVariants.has(key)) {
                generatedVariants.value.push({
                    color: color,
                    size: size,
                    price: 0,
                    quantity: 0,
                    images: [],
                    status: 1, // Mặc định là Còn hàng
                });
                addedCount++;
            }
        });
    });

    if (addedCount === 0) {
        await appModal.value.show({title: "Thông báo", message: "Các tổ hợp đã chọn đều đã tồn tại trong danh sách."});
    }
};

const removeVariant = (index) => {
    generatedVariants.value.splice(index, 1);
};

const handleImageUpload = async (event, variant) => {
    const files = event.target.files;
    if (!files) return;

    if (variant.images.length + files.length > 10) {
        await appModal.value.show({title: "Lưu ý", message: "Bạn chỉ có thể thêm tối đa 10 ảnh cho mỗi biến thể."});
        return;
    }

    for (let i = 0; i < files.length; i++) {
        const file = files[i];
        const reader = new FileReader();
        reader.onload = (e) => {
            variant.images.push({ file: file, preview: e.target.result });
        };
        reader.readAsDataURL(file);
    }
    event.target.value = '';
};

const removeImage = (variant, imgIndex) => {
    variant.images.splice(imgIndex, 1);
};

const saveAllVariants = async () => {
    if (generatedVariants.value.length === 0) {
      await appModal.value.show({title: "Thông báo", message: "Không có biến thể nào để lưu."});
      return;
    }
    for (const variant of generatedVariants.value) {
        if (variant.images.length === 0) {
            await appModal.value.show({title: "Lỗi", message: `Biến thể "${variant.color.name} / ${variant.size.name}" phải có ít nhất 1 ảnh.`});
            return;
        }
        if (!variant.price || variant.price <= 0 || !variant.quantity || variant.quantity < 0) {
             await appModal.value.show({title: "Lỗi", message: `Vui lòng điền đầy đủ và hợp lệ thông tin cho biến thể "${variant.color.name} / ${variant.size.name}".`});
            return;
        }
    }

    isSaving.value = true;

    try {
        const variantsPayload = generatedVariants.value.map(variant => ({
            product: { id: productId.value },
            color: { id: variant.color.id },
            size: { id: variant.size.id },
            price: variant.price,
            quantity: variant.quantity,
            status: variant.status,
        }));

        const response = await ProductDetailService.createMultipleProductDetails(variantsPayload);
        const savedVariants = response.data;
        const imagePromises = [];
        
        savedVariants.forEach((savedVariant, index) => {
            const originalVariant = generatedVariants.value[index];
            originalVariant.images.forEach(image => {
                const formData = new FormData();
                formData.append('file', image.file);
                
                const uploadPromise = ProductDetailService.uploadImage(formData)
                    .then(uploadResponse => {
                        const imageUrl = uploadResponse.data.url;
                        const imagePayload = {
                            name: imageUrl,
                            productDetail: { id: savedVariant.id }
                        };
                        return ImageService.createImage(imagePayload);
                    });
                
                imagePromises.push(uploadPromise);
            });
        });

        await Promise.all(imagePromises);

        await appModal.value.show({title: "Thành công", message: "Tất cả các biến thể đã được tạo thành công!"});
        router.push({ name: 'ProductDetailList', params: { id: productId.value } });

    } catch(error) {
        console.error("Lỗi khi tạo các biến thể:", error);
        await appModal.value.show({title: "Lỗi", message: "Đã xảy ra lỗi khi tạo biến thể. Vui lòng thử lại."});
    } finally {
        isSaving.value = false;
    }
};

const goBack = () => {
    router.back();
};
</script>
<style>
:root {
  --primary-color: #2563eb;
  --primary-hover-color: #1d4ed8;
  --secondary-color: #e5e7eb;
  --secondary-hover-color: #d1d5db;
  --text-primary: #1f2937;
  --border-color: #e5e7eb;
}

</style>
<style scoped>

.page-container { background-color: #f3f4f6; min-height: 100vh; padding: 2rem; }
.card { max-width: 1280px; margin: 0 auto; background-color: white; border-radius: 8px; box-shadow: 0 1px 3px 0 rgba(0,0,0,0.1); padding: 1.5rem; }
.header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 2rem; flex-wrap: wrap; }
.header-title h1 { font-size: 1.5rem; font-weight: 700; color: var(--text-primary); margin: 0; }
.header-title p { font-size: 0.875rem; color: #6b7280; margin-top: 0.25rem; }
.header-actions { display: flex; gap: 0.5rem; margin-top: 1rem; }
@media (min-width: 640px) { .header { flex-wrap: nowrap; align-items: center; } .header-actions { margin-top: 0; } }

.btn { display: flex; align-items: center; justify-content: center; padding: 0.5rem 1rem; border-radius: 6px; border: 1px solid transparent; font-weight: 500; cursor: pointer; transition: background-color 0.2s; font-size: 0.875rem; }
.btn-primary { background-color: var(--primary-color); color: white; }
.btn-primary:hover { background-color: var(--primary-hover-color); }
.btn-primary:disabled { background-color: #93c5fd; cursor: not-allowed; }
.btn-secondary { background-color: var(--secondary-color); color: var(--text-primary); }
.btn-secondary:hover { background-color: var(--secondary-hover-color); }
.btn .icon { width: 1.25rem; height: 1.25rem; margin-right: 0.5rem; }
.animate-spin { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

.variant-generator {
  background-color: #f9fafb;
  padding: 1.5rem;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  margin-bottom: 2rem;
}
.option-group { margin-bottom: 1.5rem; }
.option-label {
  display: block;
  font-weight: 500;
  margin-bottom: 0.75rem;
  color: var(--text-primary);
}
.option-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
  align-items: center;
}
.tag {
  padding: 0.5rem 1rem;
  border: 1px solid var(--border-color);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}
.color-swatch {
  display: inline-block;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  border: 1px solid rgba(0, 0, 0, 0.1);
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}
.tag:hover { border-color: var(--primary-color); }
.tag.selected {
  background-color: var(--primary-color);
  color: white;
  border-color: var(--primary-color);
}
.tag.selected .color-swatch {
    border: 2px solid white;
}
.add-tag-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px dashed var(--border-color);
  background-color: transparent;
  cursor: pointer;
  font-size: 1.2rem;
  color: #9ca3af;
}
.add-tag-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  text-decoration: none;
  transition: background-color 0.2s, border-color 0.2s;
}

.add-tag-btn:hover {
    background-color: #f3f4f6;
    border-color: #d1d5db;
}

.generate-btn {
  width: 100%;
  padding-top: 0.75rem;
  padding-bottom: 0.75rem;
  margin-top: 1rem;
}

.variant-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}
.empty-state {
  text-align: center;
  padding: 2rem;
  color: #6b7280;
}

.variant-card {
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background-color: white;
}
.variant-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.75rem 1.25rem;
  background-color: #f9fafb;
  border-bottom: 1px solid var(--border-color);
}
.variant-card-header h4 { margin: 0; font-weight: 500; }
.delete-variant-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: #9ca3af;
}
.delete-variant-btn:hover { color: var(--danger-color, #dc2626); }

.variant-card-body {
  padding: 1.25rem;
  display: grid;
  grid-template-columns: 1fr;
  gap: 1.5rem;
}
@media (min-width: 768px) {
  .variant-card-body { grid-template-columns: 1fr 1fr; } /* Thay đổi tỉ lệ để vùng ảnh rộng hơn */
}

/* ✨ CHANGE: Sử dụng CSS Grid cho 4 cột */
.image-uploader {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
  align-content: start;
}

/* ✨ CHANGE: Làm cho ảnh và nút thêm ảnh responsive */
.image-preview {
  position: relative;
  width: 100%;
  aspect-ratio: 1 / 1; /* Giữ tỉ lệ vuông */
}
.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid var(--border-color);
}
.remove-image-btn {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: #374151;
  color: white;
  border: none;
  cursor: pointer;
  font-size: 14px;
  line-height: 24px;
  text-align: center;
  box-shadow: 0 1px 3px rgba(0,0,0,0.2);
}

.add-image-box {
  width: 100%;
  aspect-ratio: 1 / 1; /* Giữ tỉ lệ vuông */
  border: 2px dashed var(--border-color);
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2rem;
  color: #d1d5db;
  cursor: pointer;
}
/* ---- Kết thúc thay đổi ---- */

.variant-inputs {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1rem;
  align-content: start;
}
.form-group {
  display: flex;
  flex-direction: column;
}
.form-group label {
  font-size: 0.875rem;
  margin-bottom: 0.25rem;
  color: #374151;
}
.form-group input {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border: 1px solid var(--border-color);
  border-radius: 6px;
  box-sizing: border-box;
}
</style>