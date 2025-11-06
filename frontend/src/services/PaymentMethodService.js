// src/services/PaymentMethodService.js
import axios from 'axios';

const API_URL = 'http://localhost:8080/api/payment-methods'; 

class PaymentMethodService {
    getActivePaymentMethods() {
        // Gọi API với tham số status=1
        return axios.get(API_URL, { params: { status: 1 } });
    }
    getAllPaymentMethods() {
        return axios.get(API_URL);
    }
     getPaymentMethodById(id) {
         return axios.get(`${API_URL}/${id}`);
     }

    // Thêm các hàm gọi API CRUD khác nếu cần (create, update, delete)
    /*
    createPaymentMethod(methodData) {
        return axios.post(API_URL, methodData);
    }

    updatePaymentMethod(id, methodData) {
        return axios.put(`${API_URL}/${id}`, methodData);
    }

    deletePaymentMethod(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
    */
}

export default new PaymentMethodService();

