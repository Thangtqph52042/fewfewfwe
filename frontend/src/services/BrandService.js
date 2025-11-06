import axios from 'axios';

const API_URL = 'http://localhost:8080/api/brand-list';

class BrandService {
    // READ all
    getAllBrands() {
        return axios.get(API_URL);
    }
    // READ one by ID
    getBrandById(id) {
        return axios.get(`${API_URL}/${id}`);
    }
    // CREATE
    createBrand(brand) {
        return axios.post(API_URL, brand);
    }
    // UPDATE
    updateBrand(id, brandDetails) {
        return axios.put(`${API_URL}/${id}`, brandDetails);
    }
    // DELETE
    deleteBrand(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
}

export default new BrandService();