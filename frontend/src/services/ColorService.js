import axios from 'axios';

const API_URL = 'http://localhost:8080/api/color-list';

class ColorService {
    getAllColors() {
        return axios.get(API_URL);
    }

    createColor(color) {
        return axios.post(API_URL, color);
    }
    
    // MỚI: Lấy thông tin một màu theo ID
    getColorById(id) {
        return axios.get(`${API_URL}/${id}`);
    }

    // MỚI: Cập nhật màu
    updateColor(id, colorDetails) {
        return axios.put(`${API_URL}/${id}`, colorDetails);
    }

    deleteColor(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
}

export default new ColorService();