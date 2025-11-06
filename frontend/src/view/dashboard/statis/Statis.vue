<template>
  <div className="statistics-page p-4 md:p-6 bg-gray-100">
    <header className="mb-6">
      <h1 className="text-2xl font-bold text-gray-800 main-title-custom">
        Quản lý thống kê
      </h1>
    </header>

    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-6">
      <div className="stat-card border-blue-500">
        <div className="icon-section">
          <svg xmlns="http://www.w3.org/2000/svg" height="48px" viewBox="0 -960 960 960" width="48px" fill="#FFFFFF"><path d="M286.79-81Q257-81 236-102.21t-21-51Q215-183 236.21-204t51-21Q317-225 338-203.79t21 51Q359-123 337.79-102t-51 21Zm400 0Q657-81 636-102.21t-21-51Q615-183 636.21-204t51-21Q717-225 738-203.79t21 51Q759-123 737.79-102t-51 21ZM235-741l110 228h288l125-228H235Zm-30-60h589.07q22.97 0 34.95 21 11.98 21-.02 42L694-495q-11 19-28.56 30.5T627-453H324l-56 104h491v60H277q-42 0-60.5-28t.5-63l64-118-152-322H51v-60h117l37 79Zm140 288h288-288Z"/></svg>
        </div>
        <div className="content-section">
          <div className="title">TỔNG SỐ ĐƠN HÀNG</div>
          <div className="value-group">
            <span className="value">{{ dashboardStats.totalOrders }}</span>
            <a href="#" className="detail-link text-blue-600"> (Chi tiết)</a>
          </div>
        </div>
      </div>
      <div className="stat-card border-red-500">
        <div className="icon-section">
          <i className="fas fa-users"></i>
        </div>
        <div className="content-section">
          <div className="title">TỔNG KHÁCH HÀNG</div>
          <div className="value-group">
            <span className="value">{{ dashboardStats.totalCustomers }}</span>
            <a href="#" className="detail-link text-red-600"> (Chi tiết)</a>
          </div>
        </div>
      </div>
      <div className="stat-card border-green-500">
        <div className="icon-section">
          <svg xmlns="http://www.w3.org/2000/svg" height="45px" viewBox="0 -960 960 960" width="40px" fill="#FFFFFF"><path d="m246.67-553.33-55.34 30.66q-14 8-29.66 4.34-15.67-3.67-22.34-17l-72.66-126q-8-14-4.34-26 3.67-12 17-20L308-840h66q10.33 0 16.5 6.17 6.17 6.16 6.17 16.5v16.66q0 36.34 23.83 60.17t60.17 23.83q36.33 0 59.83-23.83t23.5-60.17v-16.66q0-10.34 6.17-16.5 6.16-6.17 16.5-6.17h66l228.66 132.67q13.34 8 16.67 20 3.33 12-4 26l-73.33 126Q814-522 796.17-518.17q-17.84 3.84-30.17-3.5l-54.67-32.66v395q0 16.33-11.83 27.83T671.33-120H286q-16.33 0-27.83-11.5t-11.5-27.83v-394ZM313.33-666v479.33h331.34V-666L778-592l44-75.33L640-772h-12q-10.33 53-50.5 87.5T480.67-650q-56.67 0-97.17-34.5T332.67-772h-12l-182 104.67 44 75.33 130.66-74Zm167.34 186.33Z"/></svg>
        </div>
        <div className="content-section">
          <div className="title">TỔNG SẢN PHẨM</div>
          <div className="value-group">
            <span className="value">{{ dashboardStats.totalProducts }}</span>
            <a href="#" className="detail-link text-green-600"> (Chi tiết)</a>
          </div>
        </div>
      </div>
      <div className="stat-card border-yellow-500">
        <div className="icon-section">
          <svg xmlns="http://www.w3.org/2000/svg" height="48px" viewBox="0 -960 960 960" width="48px" fill="#FFFFFF"><path d="M332-120q-88 0-150-62t-62-150q0-38 13-72.5t36-63.5l152-182-95-190h509l-95 190 151 182q24 29 36.5 63.5T841-332q0 88-62 150t-150 62H332Zm148-218q-25 0-42-17.5T421-398q0-25 17-42.5t42-17.5q26 0 43.5 17.5T541-398q0 25-17.5 42.5T480-338ZM375-675h210l53-105H323l52 105Zm-43 495h296q63 0 107.5-44.5T780-332q0-27-9-52t-26-45L590-615H370L216-429q-17 20-26.5 45t-9.5 52q0 63 44.5 107.5T332-180Z"/></svg>
        </div>
        <div className="content-section">
          <div className="title">TỔNG DOANH THU</div>
          <div className="value-group">
            <span className="value" style="font-size: 14px;">{{ formatCurrency(dashboardStats.totalRevenue) }}</span>
          </div>
        </div>
      </div>
    </div>

    <div className="grid grid-cols-1 lg:grid-cols-5 gap-6 mb-6 charts-container">
      <div className="lg:col-span-3 bg-white p-6 rounded-lg shadow-sm chart-panel line-chart-panel">
        <h3 className="text-lg font-semibold text-gray-700 mb-4 panel-title-custom">Biểu đồ doanh thu</h3>

        <div class="flex space-x-3 mb-4 filter-group">
          <select v-model="selectedFilter" @change="updateRevenueChart" class="border border-gray-300 p-1.5 rounded-md text-sm">
            <option value="day">Theo ngày</option>
            <option value="month">Theo tháng</option>
            <option value="year">Theo năm</option>
          </select>

          <select v-if="selectedFilter === 'day' || selectedFilter === 'month'"
                  v-model="selectedMonth"
                  @change="updateRevenueChart"
                  class="border border-gray-300 p-1.5 rounded-md text-sm">
            <option v-for="m in months" :key="m" :value="m">Tháng {{ m }}</option>
          </select>

          <select v-model="selectedYear"
                  @change="updateRevenueChart"
                  class="border border-gray-300 p-1.5 rounded-md text-sm">
            <option v-for="y in years" :key="y" :value="y">Năm {{ y }}</option>
          </select>
        </div>

        <div className="h-80 chart-canvas-wrapper">
          <canvas ref="revenueChartCanvas"></canvas>
        </div>
      </div>


    </div>


  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { Chart, registerables } from 'chart.js';
import StatisticAPI from '@/services/Statis.js';

Chart.register(...registerables);

// Canvas refs
const revenueChartCanvas = ref(null);
const orderStatusChartCanvas = ref(null);
let revenueChartInstance = null;

// Date setup
const today = new Date();
const currentMonth = today.getMonth() + 1; // 1-12
const currentYear = today.getFullYear();

// Filter states
const selectedFilter = ref('day');
const selectedMonth = ref(currentMonth);
const selectedYear = ref(currentYear);

const months = Array.from({ length: 12 }, (_, i) => i + 1);
const years = [2023, 2024, 2025, 2026];

// Data from API
const dashboardStats = ref({
  totalOrders: 0,
  totalCustomers: 0,
  totalProducts: 0,
  totalRevenue: 0
});

const loading = ref(false);

// Hàm lấy thống kê tổng quan từ API
const fetchDashboardStats = async () => {
  try {
    const response = await StatisticAPI.getDashboardStats();
    dashboardStats.value = response.data;
  } catch (error) {
    console.error('Lỗi khi lấy thống kê tổng quan:', error);
  }
};

// Hàm format tiền VND
const formatCurrency = (value) => {
  if (!value) return '0 VNĐ';
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND'
  }).format(value);
};


// --- HÀM VẼ/CẬP NHẬT BIỂU ĐỒ DOANH THU ---
const updateRevenueChart = async () => {
  try {
    loading.value = true;

    // Fetch dữ liệu từ API
    const params = {
      timeType: selectedFilter.value,
      year: selectedYear.value
    };

    // Chỉ thêm month khi filter là 'day' hoặc 'month'
    if (selectedFilter.value === 'day' || selectedFilter.value === 'month') {
      params.month = selectedMonth.value;
    }

    const response = await StatisticAPI.getRevenueChart(
      params.timeType,
      params.month,
      params.year
    );

    const chartData = response.data;
    const labels = chartData.labels;
    const data = chartData.data;

    // Xác định nhãn và đơn vị theo timeType
    let yAxisText = 'Doanh thu (VNĐ)';
    let tooltipUnit = ' VNĐ';
    let labelPrefix = '';
    let tickFormat = (value) => formatCurrency(value);

    if (selectedFilter.value === 'day') {
      labelPrefix = `Doanh thu theo ngày - Tháng ${selectedMonth.value}/${selectedYear.value}`;
      yAxisText = 'Doanh thu (VNĐ)';
    } else if (selectedFilter.value === 'month') {
      labelPrefix = `Doanh thu theo tháng - Năm ${selectedYear.value}`;
      yAxisText = 'Doanh thu (VNĐ)';
    } else if (selectedFilter.value === 'year') {
      labelPrefix = 'Doanh thu theo năm';
      yAxisText = 'Doanh thu (VNĐ)';
    }

    if (revenueChartInstance) {
      // Cập nhật biểu đồ nếu đã tồn tại
      revenueChartInstance.data.labels = labels;
      revenueChartInstance.data.datasets[0].data = data;
      revenueChartInstance.data.datasets[0].label = labelPrefix;
      revenueChartInstance.options.scales.y.title.text = yAxisText;

      // Cập nhật định dạng trục Y và tooltip
      revenueChartInstance.options.scales.y.ticks.callback = (value) => {
        return new Intl.NumberFormat('vi-VN').format(value) + ' đ';
      };
      revenueChartInstance.options.plugins.tooltip.callbacks.label = (context) => {
        return 'Doanh thu: ' + formatCurrency(context.parsed.y);
      };

      revenueChartInstance.update();
    } else if (revenueChartCanvas.value) {
      // Khởi tạo biểu đồ lần đầu
      revenueChartInstance = new Chart(revenueChartCanvas.value.getContext('2d'), {
        type: 'line',
        data: {
          labels: labels,
          datasets: [
            {
              label: labelPrefix,
              data: data,
              backgroundColor: 'rgba(59, 130, 246, 0.2)',
              borderColor: '#3b82f6',
              borderWidth: 2,
              pointBackgroundColor: '#3b82f6',
              pointRadius: 3,
              fill: true,
              tension: 0.3
            }
          ]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          scales: {
            y: {
              beginAtZero: true,
              title: { display: true, text: yAxisText, color: '#6b7280' },
              ticks: {
                callback: (value) => {
                  return new Intl.NumberFormat('vi-VN').format(value) + ' đ';
                }
              },
              grid: { color: '#e5e7eb' }
            },
            x: { grid: { display: false } }
          },
          plugins: {
            legend: { display: false },
            tooltip: {
              callbacks: {
                label: (context) => {
                  return 'Doanh thu: ' + formatCurrency(context.parsed.y);
                }
              }
            }
          }
        }
      });
    }
  } catch (error) {
    console.error('Lỗi khi lấy dữ liệu biểu đồ:', error);
  } finally {
    loading.value = false;
  }
};

// --- LIFECYCLE HOOKS ---
onMounted(async () => {
  // Lấy thống kê tổng quan
  await fetchDashboardStats();

  // Khởi tạo biểu đồ doanh thu
  await updateRevenueChart();
});
</script>

<style scoped>
/* --- PHẦN STYLE (Giữ nguyên) --- */
.statistics-page { font-family: Arial, sans-serif; background-color: #f4f7f6; padding: 20px; }
.main-title-custom { font-size: 24px; font-weight: 500; color: #333; margin: 0; }
header { margin-bottom: 20px; padding-bottom: 10px; border-bottom: 1px solid #eee; }

/* Filter Group */
.filter-group select {
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

/* Stat Cards */
.grid.grid-cols-1.sm\:grid-cols-2.lg\:grid-cols-4.gap-6.mb-6 { display: flex; gap: 15px; margin-bottom: 20px; }
.stat-card { flex: 1; display: flex; border-radius: 4px; box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1); background-color: white; height: 90px; overflow: hidden; }
.icon-section { width: 30%; display: flex; align-items: center; justify-content: center; height: 100%; flex-shrink: 0; }
.border-blue-500 .icon-section { background-color: #00bcd4; }
.border-red-500 .icon-section { background-color: #d65042; }
.border-green-500 .icon-section { background-color: #4CAF50; }
.border-yellow-500 .icon-section { background-color: #ff9800; }
.icon-section i { color: white; opacity: 1; font-size: 35px; }
.content-section { flex-grow: 1; padding: 15px 10px 15px 15px; line-height: 1.2; background-color: #fcfcfc; border-left: 1px dotted #e0e0e0; }
.content-section .title { font-size: 12px; font-weight: 600; color: #555; margin-bottom: 4px; text-transform: uppercase; letter-spacing: 0.5px; }
.content-section .value-group { display: flex; align-items: baseline; }
.content-section .value { font-size: 18px; font-weight: bold; color: #333; margin-right: 5px; }
.content-section .detail-link { font-size: 11px; text-decoration: none; font-weight: 500; padding-left: 0; }
.border-blue-500 .detail-link { color: #00bcd4; }
.border-red-500 .detail-link { color: #d65042; }
.border-green-500 .detail-link { color: #4CAF50; }
.border-yellow-500 .detail-link { color: #ff9800; }

/* Charts */
.charts-container { display: flex; gap: 20px; margin-bottom: 20px; }
.line-chart-panel { flex: 3; position: relative; }
.pie-chart-panel { flex: 2; position: relative; }
.chart-panel { background: white; padding: 20px; border-radius: 4px; box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1); }
.panel-title-custom { font-size: 18px; font-weight: 600; color: #444; padding-bottom: 10px; border-bottom: 1px solid #eee; margin-bottom: 15px; }
.chart-canvas-wrapper { height: 350px; }

/* Tables */
.tables-container { display: flex; gap: 20px; }
.table-panel { background: white; border-radius: 4px; box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1); position: relative; }
.table-action { position: absolute; top: 20px; right: 15px; color: #999; font-size: 14px; }
.order-table { font-size: 13px; width: 100%; border-collapse: collapse; }
.order-table th { background-color: #f7f7f7; color: #666; font-weight: 600; padding: 10px; text-align: left; border-top: 1px solid #eee; border-bottom: 1px solid #ddd; }
.order-table td { padding: 10px; border-bottom: 1px solid #f0f0f0; }
.info-item { font-size: 11px; color: #777; margin-bottom: 2px; }
.status-badge { background-color: #ecfdf5; color: #059669; font-weight: 500; padding: 3px 8px; border-radius: 3px; font-size: 10px; }
</style>
