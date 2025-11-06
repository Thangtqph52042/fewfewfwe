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

    getPublicProducts() {
        return axios.get(`${API_URL}/public`);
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
