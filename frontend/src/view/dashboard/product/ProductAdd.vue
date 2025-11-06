<template>
  <div class="product-add-page">
    <header class="page-header">
      <h1>Thêm sản phẩm mới</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="cancel">Hủy</button>
        <button class="btn btn-primary" @click="saveAndContinue">Thêm</button>
      </div>
    </header>

    <div class="main-content">
      <div class="card">
        <div class="card-header">
          <h3>Thông tin chung</h3>
        </div>
        <div class="card-body">
          <div class="form-group">
            <label for="productName">Tên sản phẩm</label>
            <input type="text" id="productName" v-model="product.name" placeholder="Ví dụ: Áo polo nam" />
          </div>
          <div class="form-group">
            <label for="productDescription">Mô tả</label>
            <textarea id="productDescription" v-model="product.description" rows="5" placeholder="Nhập mô tả chi tiết cho sản phẩm..."></textarea>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-header">
          <h3>Ảnh đại diện</h3>
        </div>
        <div class="card-body">
            <div class="image-uploader" @click="triggerImageUpload">
                <div v-if="imagePreviewUrl" class="image-preview">
                    <img :src="imagePreviewUrl" alt="Product image preview" />
                    <button class="delete-image-btn" @click.stop="removeImage">&times;</button>
                </div>
                <div v-else class="uploader-instructions">
                    <i class="fas fa-cloud-upload-alt"></i>
                    <p><span>Nhấp để tải lên</span> hoặc kéo và thả</p>
                    <span>PNG, JPG, GIF lên tới 10MB</span>
                </div>
            </div>
        </div>
      </div>
       <input
          type="file"
          ref="imageInput"
          @change="handleImageSelected"
          style="display: none;"
          accept="image/*"
        />

      <div class="card">
          <div class="card-header">
            <h3>Phân loại</h3>
          </div>
          <div class="card-body">
            <div class="form-group">
              <label for="productCategory">Loại</label>
              <select id="productCategory" v-model="product.category">
                  <option disabled :value="null">-- Chọn loại --</option>
                  <option v-for="category in availableCategories" :key="category.id" :value="category.id">
                      {{ category.name }}
                  </option>
              </select>
            </div>
            <div class="form-group">
              <label for="productBrand">Thương hiệu</label>
              <select id="productBrand" v-model="product.brand">
                  <option disabled :value="null">-- Chọn thương hiệu --</option>
                  <option v-for="brand in availableBrands" :key="brand.id" :value="brand.id">
                      {{ brand.name }}
                  </option>
              </select>
            </div>
            <!-- === BỔ SUNG PHẦN LOẠI SẢN PHẨM === -->
            <div class="form-group">
               <label for="productMaterial">Chất liệu</label>
                <select id="productMaterial" v-model="product.material">
                    <option :value="null" disabled>-- Chọn chất liệu --</option>
                    <option v-for="material in availableMaterials" :key="material.id" :value="material.id">
                        {{ material.name }}
                    </option>
                </select>
            </div>
          </div>
        </div>

    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
// Import các service cần thiết
import productService from '@/services/ProductService.js';
import categoryService from '@/services/CategoryService.js';
import brandService from '@/services/BrandService.js';
import materialService from '@/services/MaterialService.js';

const router = useRouter();

// --- STATE ---
const product = reactive({
    name: '',
    description: '',
    imageUrl: null, // Sẽ lưu URL ảnh *sau khi* upload thành công
    brand: null,
    category: null,
    material: null,
});

// THÊM MỚI: State để giữ file người dùng chọn
const selectedImageFile = ref(null);
const imagePreviewUrl = ref(null); // Dùng riêng cho việc hiển thị preview

const availableCategories = ref([]);
const availableBrands = ref([]);
const availableMaterials = ref([]);

const imageInput = ref(null);

// --- LIFECYCLE HOOKS ---
onMounted(() => {
    fetchDropdownData();
});

// --- XỬ LÝ UPLOAD ẢNH ---

const triggerImageUpload = () => {
  imageInput.value.click();
};

const handleImageSelected = (event) => {
    const file = event.target.files[0];
    if (!file) return;

    if (file.size > 10 * 1024 * 1024) {
        alert("Ảnh vượt quá dung lượng 10MB!");
        return;
    }

    // THAY ĐỔI: Lưu file gốc để chuẩn bị upload
    selectedImageFile.value = file;

    // THAY ĐỔI: Tạo URL preview riêng, không gán vào product.imageUrl nữa
    const reader = new FileReader();
    reader.onload = (e) => {
        imagePreviewUrl.value = e.target.result;
    };
    reader.readAsDataURL(file);
};

const removeImage = () => {
    imagePreviewUrl.value = null;
    selectedImageFile.value = null; // THAY ĐỔI: Reset cả file đã chọn
    imageInput.value.value = "";
};


// --- METHODS ---
const fetchDropdownData = async () => {
    try {
        const [categoryRes, brandRes, materialRes] = await Promise.all([
            categoryService.getAllCategories(),
            brandService.getAllBrands(),
            materialService.getAllMaterials(),
        ]);

        availableCategories.value = categoryRes.data;
        availableBrands.value = brandRes.data;
        availableMaterials.value = materialRes.data;

    } catch (error) {
        console.error("Lỗi khi tải dữ liệu cho dropdown:", error);
        alert("Không thể tải được danh sách phân loại.");
    }
};

const saveAndContinue = async () => {
    if (!product.name || !product.brand || !product.category) {
        alert('Vui lòng điền đầy đủ tên sản phẩm, thương hiệu và danh mục!');
        return;
    }

    try {
        let uploadedImageUrl = null;

        // THAY ĐỔI: Bước 1 - Upload ảnh nếu có
        if (selectedImageFile.value) {
            const formData = new FormData();
            formData.append('file', selectedImageFile.value);
            const uploadResponse = await productService.uploadImage(formData);
            uploadedImageUrl = uploadResponse.data.url; // Lấy URL từ server
        }

        // THAY ĐỔI: Bước 2 - Tạo payload để lưu sản phẩm
        const payload = {
            name: product.name,
            description: product.description,
            imageUrl: uploadedImageUrl,
            brand: { id: product.brand },
            category: { id: product.category },
            material: { id: product.material },
            status: 1
        };

        const response = await productService.createProduct(payload);
        const newProductId = response.data.id;

        alert(`Đã tạo sản phẩm thành công!`);
        router.push({ name: 'ProductList' });

    } catch (error) {
        console.error("Lỗi khi lưu sản phẩm:", error);
        alert("Đã xảy ra lỗi khi lưu sản phẩm.");
    }
};

const cancel = () => {
    router.push({ name: 'ProductList' });
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.product-add-page {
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
.btn-secondary:hover {
  background-color: #f9fafb;
}

.main-content {
  max-width: 800px;
  margin: auto;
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
  padding: 16px;
}

.form-group {
  margin-bottom: 16px;
}
.form-group:last-child {
  margin-bottom: 0;
}

.form-group label {
  display: block;
  font-weight: 500;
  margin-bottom: 6px;
  font-size: 14px;
}

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
  font-family: 'Roboto', sans-serif;
}

/* Image Uploader Styles */
.image-uploader {
    border: 2px dashed #d1d5db;
    border-radius: 8px;
    padding: 24px;
    text-align: center;
    cursor: pointer;
    position: relative;
    transition: border-color 0.2s;
}
.image-uploader:hover {
    border-color: #4f46e5;
}
.uploader-instructions .fa-cloud-upload-alt {
    font-size: 32px;
    color: #4f46e5;
    margin-bottom: 12px;
}
.uploader-instructions p {
    margin: 0;
    font-weight: 500;
}
.uploader-instructions p span {
    color: #4f46e5;
    font-weight: 700;
}
.uploader-instructions span {
    font-size: 12px;
    color: #6b7280;
}

.image-preview {
    position: relative;
    max-width: 200px;
    margin: auto;
}
.image-preview img {
    width: 100%;
    height: auto;
    border-radius: 6px;
}
.delete-image-btn {
    position: absolute;
    top: -10px;
    right: -10px;
    width: 24px;
    height: 24px;
    background-color: #374151;
    color: white;
    border: 2px solid white;
    border-radius: 50%;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    line-height: 1;
}

</style>

