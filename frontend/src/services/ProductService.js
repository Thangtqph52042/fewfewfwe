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

    // API public để load sản phẩm cho category home page
    getPublicProducts() {
        return axios.get(`${API_URL}/public`);
    }
}

export default new ProductService();
