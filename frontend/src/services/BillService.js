import axios from 'axios';

const API_URL = 'http://localhost:8080/api/bills';

class BillService {

  // SỬA ĐỔI HÀM NÀY
  async getAllBills(
    page = 0,
    size = 10,
    sortBy = 'createDate',
    sortDirection = 'desc',
    status = 'all',
    search = ''
  ) {
    try {
      // Thêm status và search vào params
      const response = await axios.get(API_URL, {
        params: { page, size, sortBy, sortDirection, status, search }
      });
      return response.data;
    } catch (error) {
      console.error('Error fetching bills:', error);
      throw error;
    }
  }

  // (Các hàm khác giữ nguyên)

  async getBillById(id) {
    try {
      const response = await axios.get(`${API_URL}/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill ${id}:`, error);
      throw error;
    }
  }

  async getBillByCode(code) {
    try {
      const response = await axios.get(`${API_URL}/code/${code}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill with code ${code}:`, error);
      throw error;
    }
  }

  async createBill(billData) {
    try {
      const response = await axios.post(API_URL, billData);
      return response.data;
    } catch (error) {
      console.error('Error creating bill:', error);
      throw error;
    }
  }

  async updateBill(id, billData) {
    try {
      const response = await axios.put(`${API_URL}/${id}`, billData);
      return response.data;
    } catch (error) {
      console.error(`Error updating bill ${id}:`, error);
      throw error;
    }
  }

  async updateBillStatus(id, status) {
    try {
      const response = await axios.patch(`${API_URL}/${id}/status`, { status });
      return response.data;
    } catch (error) {
      console.error(`Error updating bill status ${id}:`, error);
      throw error;
    }
  }

  async deleteBill(id) {
    try {
      await axios.delete(`${API_URL}/${id}`);
    } catch (error) {
      console.error(`Error deleting bill ${id}:`, error);
      throw error;
    }
  }

  async getBillsByCustomer(customerId) {
    try {
      const response = await axios.get(`${API_URL}/customer/${customerId}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bills for customer ${customerId}:`, error);
      throw error;
    }
  }

  async getBillsByStatus(status) {
    try {
      const response = await axios.get(`${API_URL}/status/${status}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bills with status ${status}:`, error);
      throw error;
    }
  }

  async getBillsByDateRange(startDate, endDate) {
    try {
      const response = await axios.get(`${API_URL}/date-range`, {
        params: { startDate, endDate }
      });
      return response.data;
    } catch (error) {
      console.error('Error fetching bills by date range:', error);
      throw error;
    }
  }

  async getRevenueStatistics(startDate, endDate) {
    try {
      const response = await axios.get(`${API_URL}/revenue/stats`, {
        params: { startDate, endDate }
      });
      return response.data;
    } catch (error) {
      console.error('Error fetching revenue statistics:', error);
      throw error;
    }
  }

  async getBillsByStaff(staffId) {
    try {
      const response = await axios.get(`${API_URL}/staff/${staffId}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bills for staff ${staffId}:`, error);
      throw error;
    }
  }

  async getBillWithDetails(id) {
    try {
      const response = await axios.get(`${API_URL}/${id}/with-details`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill with details ${id}:`, error);
      throw error;
    }
  }
}

export default new BillService();
