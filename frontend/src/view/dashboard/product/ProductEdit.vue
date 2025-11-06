<template>
  <div class="page-container">
    <div v-if="isLoading" class="loading-indicator">Đang tải dữ liệu sản phẩm...</div>
    
    <div v-if="product && !isLoading" class="card">
      <form @submit.prevent="updateProduct">
        <div class="card-body">
          <div class="form-grid">
            <div class="form-column image-column">
              <h3 class="column-title">Ảnh Sản Phẩm</h3>
              <div class="image-uploader">
                <img :src="imagePreviewUrl || product.imageUrl || 'https://placehold.co/300x300/e2e8f0/4a5568?text=N/A'" :alt="product.name" class="product-image-preview">
                <input type="file" @change="handleFileChange" accept="image/*" class="file-input" ref="fileInput">
                <button type="button" @click="triggerFileInput" class="btn btn-outline">
                  <i class="fas fa-upload"></i>
                  <span>Chọn ảnh mới</span>
                </button>
              </div>
            </div>

            <div class="form-column">
              <h3 class="column-title">Thông Tin Chi Tiết</h3>
              <div class="form-group">
                <label for="productName">Tên sản phẩm</label>
                <input id="productName" type="text" v-model="product.name" required>
              </div>
              
              <div class="form-group-row">
                <div class="form-group">
                  <label for="productBrand">Thương hiệu</label>
                  <select id="productBrand" v-model="product.brandId">
                    <option v-for="brand in brands" :key="brand.id" :value="brand.id">{{ brand.name }}</option>
                  </select>
                </div>
                <div class="form-group">
                  <label for="productCategory">Danh mục</label>
                  <select id="productCategory" v-model="product.categoryId">
                    <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
                  </select>
                </div>
              </div>

              <div class="form-group-row">
                <div class="form-group">
                    <label for="productMaterial">Chất liệu</label>
                    <select id="productMaterial" v-model="product.materialId">
                        <option v-for="material in materials" :key="material.id" :value="material.id">{{ material.name }}</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Trạng thái</label>
                    <div class="status-options">
                        <label><input type="radio" :value="1" v-model="product.status" /> Đang bán</label>
                        <label><input type="radio" :value="0" v-model="product.status" /> Ngừng bán</label>
                    </div>
                </div>
              </div>

              <div class="form-group">
                <label for="productDescription">Mô tả</label>
                <textarea id="productDescription" v-model="product.description" rows="4"></textarea>
              </div>
            </div>
          </div>
        </div>
        <div class="card-footer">
          <button type="button" @click="handleCancel" class="btn btn-secondary">Hủy</button>
          <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
        </div>
      </form>
    </div>
    
    <AppModal ref="appModal"/>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import productService from '@/services/ProductService.js';
import brandService from '@/services/BrandService.js';
import categoryService from '@/services/CategoryService.js';
import materialService from '@/services/MaterialService.js';
import AppModal from '@/components/AppModal.vue';

const route = useRoute();
const router = useRouter();

// --- STATE ---
const product = ref(null);
const brands = ref([]);
const categories = ref([]);
const materials = ref([]);
const isLoading = ref(true);

const selectedFile = ref(null);
const imagePreviewUrl = ref(null);
const fileInput = ref(null);
const appModal = ref(null);

// --- METHODS ---
const fetchData = async () => {
  const productId = route.params.id;
  try {
    const [ productResponse, brandsResponse, categoriesResponse, materialsResponse ] = await Promise.all([
      productService.getProductById(productId),
      brandService.getAllBrands(),
      categoryService.getAllCategories(),
      materialService.getAllMaterials()
    ]);

    product.value = {
        ...productResponse.data,
        brandId: productResponse.data.brand?.id || null,
        categoryId: productResponse.data.category?.id || null,
        materialId: productResponse.data.material?.id || null,
    };
    brands.value = brandsResponse.data;
    categories.value = categoriesResponse.data;
    materials.value = materialsResponse.data;

  } catch (error) {
    console.error("Lỗi khi tải dữ liệu:", error);
    await appModal.value.show({ title: 'Lỗi', message: 'Không thể tải dữ liệu sản phẩm.' });
    router.push({ name: 'ProductList' });
  } finally {
    isLoading.value = false;
  }
};

const handleFileChange = (event) => {
  const file = event.target.files[0];
  if (file) {
    selectedFile.value = file;
    imagePreviewUrl.value = URL.createObjectURL(file);
  }
};

const triggerFileInput = () => {
  fileInput.value.click();
}

const updateProduct = async () => {
  if (!product.value) return;

  try {
    let imageUrl = product.value.imageUrl;

    if (selectedFile.value) {
      const formData = new FormData();
      formData.append('file', selectedFile.value); 
      const response = await productService.uploadImage(formData);
      imageUrl = response.data.url; 
    }

    const productDataToUpdate = {
      name: product.value.name,
      description: product.value.description,
      status: product.value.status,
      imageUrl: imageUrl,  
      brand: { id: product.value.brandId },
      category: { id: product.value.categoryId },
      material: { id: product.value.materialId },
    };

    await productService.updateProduct(product.value.id, productDataToUpdate);

    await appModal.value.show({ title: 'Thành công', message: 'Cập nhật sản phẩm thành công!' });
    router.push({ name: 'ProductList' });

  } catch (error) {
    console.error("Lỗi khi cập nhật sản phẩm:", error);
    await appModal.value.show({ title: 'Lỗi', message: 'Đã xảy ra lỗi khi cập nhật sản phẩm.' });
  }
};

const handleCancel = async () => {
    const userConfirmed = await appModal.value.show({
        title: 'Xác nhận',
        message: 'Bạn có chắc muốn hủy bỏ các thay đổi không?',
        isConfirm: true
    });
    if (userConfirmed) {
        router.push({ name: 'ProductList' });
    }
};

// --- LIFECYCLE HOOKS ---
onMounted(() => {
  fetchData();
});
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

.page-container {
  font-family: 'Roboto', sans-serif;
  background-color: #f3f4f6;
  padding: 24px;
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
  color: #1f2937;
}

.card {
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1);
}
.card-body {
  padding: 24px;
}
.card-footer {
  background-color: #f9fafb;
  padding: 16px 24px;
  border-top: 1px solid #e5e7eb;
  border-radius: 0 0 12px 12px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 32px;
}
.form-column .column-title {
  font-size: 16px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 16px;
  border-bottom: 1px solid #e5e7eb;
  padding-bottom: 8px;
}

.image-column {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.image-uploader {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  width: 100%;
}
.product-image-preview {
  width: 100%;
  max-width: 280px;
  height: auto;
  aspect-ratio: 1 / 1;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  object-fit: cover;
}
.file-input { display: none; }

.form-group { margin-bottom: 16px; }
.form-group-row { display: flex; gap: 16px; }
.form-group-row .form-group { flex: 1; }
.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}
.form-group input[type="text"],
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.form-group input[type="text"]:focus,
.form-group select:focus,
.form-group textarea:focus {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px #c7d2fe;
  outline: none;
}

.status-options {
  display: flex;
  gap: 20px;
  height: 42px;
  align-items: center;
}
.status-options label {
  font-weight: 400;
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.btn {
  padding: 10px 16px;
  border-radius: 6px;
  border: 1px solid transparent;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.btn-primary { background-color: #4f46e5; color: white; }
.btn-primary:hover { background-color: #4338ca; }
.btn-secondary { background-color: #ff4747; color: #ffffff; }
.btn-secondary:hover { background-color: #ff0000; }
.btn-outline { background-color: transparent; border: 1px solid #d1d5db; color: #374151; }
.btn-outline:hover { background-color: #f9fafb; }

@media (max-width: 768px) {
  .form-grid { grid-template-columns: 1fr; }
}
</style>
