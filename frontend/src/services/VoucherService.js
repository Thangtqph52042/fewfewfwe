import axios from 'axios';
const API_URL = 'http://localhost:8080/api/voucher';

class VoucherService {
  getAllVouchers() {
    return axios.get(API_URL);
  }
}

export default new VoucherService();
