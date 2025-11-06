import axios from 'axios';

const API_URL = 'http://localhost:8080/api/bill-details';

class BillDetailService {

  // 🟢 GET ALL BILL DETAILS
  async getAllBillDetails() {
    try {
      const response = await axios.get(API_URL);
      return response.data;
    } catch (error) {
      console.error('Error fetching bill details:', error);
      throw error;
    }
  }

  // 🟢 GET BILL DETAIL BY ID
  async getBillDetailById(id) {
    try {
      const response = await axios.get(`${API_URL}/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill detail ${id}:`, error);
      throw error;
    }
  }

  // 🟢 GET BILL DETAILS BY BILL ID
  async getBillDetailsByBillId(billId) {
    try {
      const response = await axios.get(`${API_URL}/bill/${billId}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill details for bill ${billId}:`, error);
      throw error;
    }
  }

  // 🟢 GET BILL DETAILS BY PRODUCT DETAIL ID
  async getBillDetailsByProductDetailId(productDetailId) {
    try {
      const response = await axios.get(`${API_URL}/product-detail/${productDetailId}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill details for product detail ${productDetailId}:`, error);
      throw error;
    }
  }

  // 🟢 CREATE NEW BILL DETAIL
  async createBillDetail(billDetailData) {
    try {
      const response = await axios.post(API_URL, billDetailData);
      return response.data;
    } catch (error) {
      console.error('Error creating bill detail:', error);
      throw error;
    }
  }

  // 🟢 CREATE MULTIPLE BILL DETAILS
  async createMultipleBillDetails(billDetailsData) {
    try {
      const response = await axios.post(`${API_URL}/batch`, billDetailsData);
      return response.data;
    } catch (error) {
      console.error('Error creating multiple bill details:', error);
      throw error;
    }
  }

  // 🟢 UPDATE BILL DETAIL
  async updateBillDetail(id, billDetailData) {
    try {
      const response = await axios.put(`${API_URL}/${id}`, billDetailData);
      return response.data;
    } catch (error) {
      console.error(`Error updating bill detail ${id}:`, error);
      throw error;
    }
  }

  // 🟢 UPDATE BILL DETAIL STATUS
  async updateBillDetailStatus(id, status) {
    try {
      // @RequestBody Integer status, gửi trực tiếp
      const response = await axios.patch(`${API_URL}/${id}/status`, status, {
        headers: { 'Content-Type': 'application/json' }
      });
      return response.data;
    } catch (error) {
      console.error(`Error updating bill detail status ${id}:`, error);
      throw error;
    }
  }

  // 🟢 UPDATE BILL DETAIL QUANTITY
  async updateBillDetailQuantity(id, quantity) {
    try {
      // @RequestBody Integer quantity, gửi trực tiếp
      const response = await axios.patch(`${API_URL}/${id}/quantity`, quantity, {
        headers: { 'Content-Type': 'application/json' }
      });
      return response.data;
    } catch (error) {
      console.error(`Error updating bill detail quantity ${id}:`, error);
      throw error;
    }
  }

  // 🟢 DELETE BILL DETAIL
  async deleteBillDetail(id) {
    try {
      await axios.delete(`${API_URL}/${id}`);
    } catch (error) {
      console.error(`Error deleting bill detail ${id}:`, error);
      throw error;
    }
  }

  // 🟢 DELETE MULTIPLE BILL DETAILS
  async deleteMultipleBillDetails(ids) {
    try {
      // @RequestBody List<Integer> ids
      await axios.delete(`${API_URL}/batch`, { data: ids });
    } catch (error) {
      console.error('Error deleting multiple bill details:', error);
      throw error;
    }
  }

  // 📊 GET BILL DETAILS SUMMARY BY BILL
  async getBillDetailsSummary(billId) {
    try {
      const response = await axios.get(`${API_URL}/bill/${billId}/summary`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill details summary for bill ${billId}:`, error);
      throw error;
    }
  }

  // 🔍 CHECK PRODUCT DETAIL IN BILLS
  async isProductDetailInBills(productDetailId) {
    try {
      const response = await axios.get(`${API_URL}/product-detail/${productDetailId}/exists`);
      return response.data;
    } catch (error) {
      console.error(`Error checking product detail ${productDetailId} in bills:`, error);
      throw error;
    }
  }

  // 📈 GET TOP SELLING PRODUCTS
  async getTopSellingProducts(limit = 10) {
    try {
      const response = await axios.get(`${API_URL}/top-selling`, {
        params: { limit }
      });
      return response.data;
    } catch (error) {
      console.error('Error fetching top selling products:', error);
      throw error;
    }
  }
}

export default new BillDetailService();
