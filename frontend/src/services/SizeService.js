import axios from 'axios';

const API_URL = 'http://localhost:8080/api/size-list';

class SizeService {
    // READ all
    getAllSizes() {
        return axios.get(API_URL);
    }
    // READ one by ID
    getSizeById(id) {
        return axios.get(`${API_URL}/${id}`);
    }
    // CREATE
    createSize(size) {
        return axios.post(API_URL, size);
    }
    // UPDATE
    updateSize(id, sizeDetails) {
        return axios.put(`${API_URL}/${id}`, sizeDetails);
    }
    // DELETE
    deleteSize(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
}

export default new SizeService();