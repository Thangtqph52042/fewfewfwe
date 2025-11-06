import axios from 'axios';

const API_URL = 'http://localhost:8080/admin/statis-list';

class StatisticAPI {

  /**
   * Lấy tất cả dữ liệu thống kê dashboard
   * @param {string} timeType - "day", "month", "year"
   * @param {number} month - Tháng (1-12)
   * @param {number} year - Năm
   * @returns {Promise}
   */
  getDashboardStatistics(timeType, month = null, year = null) {
    const params = { timeType };
    if (month) params.month = month;
    if (year) params.year = year;
    return axios.get(`${API_URL}/dashboard`, { params });
  }

  /**
   * Lấy thống kê tổng quan (tổng đơn hàng, khách hàng, sản phẩm, doanh thu)
   * @returns {Promise}
   */
  getDashboardStats() {
    return axios.get(`${API_URL}/stats`);
  }

  /**
   * Lấy dữ liệu biểu đồ doanh thu
   * @param {string} timeType - "day", "month", "year"
   * @param {number} month - Tháng (1-12)
   * @param {number} year - Năm
   * @returns {Promise}
   */
  getRevenueChart(timeType, month = null, year = null) {
    const params = { timeType };
    if (month) params.month = month;
    if (year) params.year = year;
    return axios.get(`${API_URL}/revenue-chart`, { params });
  }
}

export default new StatisticAPI();
