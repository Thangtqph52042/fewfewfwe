import axios from 'axios';

const API_URL = 'http://localhost:8080/api/category-list';

class CategoryService {
    // READ all
    getAllCategories() {
        return axios.get(API_URL);
    }
    // READ one by ID
    getCategoryById(id) {
        return axios.get(`${API_URL}/${id}`);
    }
    // CREATE
    createCategory(category) {
        return axios.post(API_URL, category);
    }
    // UPDATE
    updateCategory(id, categoryDetails) {
        return axios.put(`${API_URL}/${id}`, categoryDetails);
    }
    // DELETE
    deleteCategory(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
}

export default new CategoryService();