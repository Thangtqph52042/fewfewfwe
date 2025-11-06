import axios from 'axios';

const API_URL = 'http://localhost:8080/api/image-list';

class ImageService {
    // READ all
    getAllImages() {
        return axios.get(API_URL);
    }
    // READ one by ID
    getImageById(id) {
        return axios.get(`${API_URL}/${id}`);
    }
    // CREATE
    createImage(image) {
        return axios.post(API_URL, image);
    }
    // UPDATE
    updateImage(id, imageDetails) {
        return axios.put(`${API_URL}/${id}`, imageDetails);
    }
    // DELETE
    deleteImage(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
    getFirstImageByDetailId(detailId) {
        return axios.get(`${API_URL}/first-image/by-product-detail/${detailId}`);
    }

    getImagesByDetailId(detailId) {
        return axios.get(`${API_URL}/by-product-detail/${detailId}`);
    }
}

export default new ImageService();