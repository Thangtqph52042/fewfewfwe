import axios from 'axios';

const API_URL = 'http://localhost:8080/api/product';

class ProductService {
    getAllProducts() {
        return axios.get(API_URL);
    }

    createProduct(product) {
        return axios.post(API_URL, product);
    }

    getProductById(id) {
        return axios.get(`${API_URL}/${id}`);
    }

    updateProduct(id, productDetails) {
        return axios.put(`${API_URL}/${id}`, productDetails);
    }

    deleteProduct(id) {
        return axios.delete(`${API_URL}/${id}`);
    }

    // Lấy sản phẩm với các filter
    getPublicProducts(filters = {}) {
        const params = new URLSearchParams();
        
        if (filters.categoryId) {
            params.append('categoryId', filters.categoryId);
        }
        if (filters.minPrice !== undefined && filters.minPrice !== null) {
            params.append('minPrice', filters.minPrice);
        }
        if (filters.maxPrice !== undefined && filters.maxPrice !== null) {
            params.append('maxPrice', filters.maxPrice);
        }
        if (filters.colorIds && filters.colorIds.length > 0) {
            filters.colorIds.forEach(id => params.append('colorIds', id));
        }
        if (filters.sizeIds && filters.sizeIds.length > 0) {
            filters.sizeIds.forEach(id => params.append('sizeIds', id));
        }
        if (filters.sortBy) {
            params.append('sortBy', filters.sortBy);
        }
        
        return axios.get(`${API_URL}/public?${params.toString()}`);
    }

    // Lấy danh sách categories
    getCategories() {
        return axios.get(`${API_URL}/filters/categories`);
    }

    // Lấy danh sách colors
    getColors() {
        return axios.get(`${API_URL}/filters/colors`);
    }

    // Lấy danh sách sizes
    getSizes() {
        return axios.get(`${API_URL}/filters/sizes`);
    }

    // Lấy khoảng giá min/max
    getPriceRange() {
        return axios.get(`${API_URL}/filters/price-range`);
    }

    uploadImage(formData) {
        return axios.post(`${API_URL}/upload`, formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
    }
}

export default new ProductService();
