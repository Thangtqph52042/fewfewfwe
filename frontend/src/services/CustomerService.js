import axios from 'axios';

const API_URL = 'http://localhost:8080/api/customers';

class CustomerService {

  getAllCustomers() {
    return axios.get(API_URL);
  }
  addCustomer(customerData) {
    return axios.post(API_URL, customerData);
  }
  searchCustomers(query) {
    return axios.get(`${API_URL}/search`, { params: { query } });
  }
}

export default new CustomerService();