<template>
  <div class="dashboard-page">
    <header class="page-header">
      <div class="header-content">
        <h1>Bảng điều khiển</h1>
        <p>Tổng quan tình hình kinh doanh.</p>
      </div>
      <div class="filter-controls">
        <button 
          v-for="period in filterPeriods" 
          :key="period.value" 
          @click="setActiveFilter(period.value)"
          :class="['filter-btn', { active: activeFilter === period.value }]">
          {{ period.text }}
        </button>
      </div>
    </header>

    <!-- KPI Cards Section -->
    <div class="kpi-grid">
      <div class="kpi-card interactive" @click="openModal('dailyRevenue')">
        <div class="icon-wrapper bg-blue"><i class="fas fa-dollar-sign"></i></div>
        <div class="card-content">
          <p class="card-title">Doanh thu hôm nay</p>
          <p class="card-value">{{ formatCurrency(kpiData.dailyRevenue) }}</p>
        </div>
      </div>
      <div class="kpi-card interactive" @click="openModal('newOrders')">
        <div class="icon-wrapper bg-green"><i class="fas fa-box-open"></i></div>
        <div class="card-content">
          <p class="card-title">Đơn hàng mới</p>
          <p class="card-value">{{ kpiData.newOrders }}</p>
        </div>
      </div>
      <div class="kpi-card interactive" @click="openModal('newCustomers')">
        <div class="icon-wrapper bg-orange"><i class="fas fa-users"></i></div>
        <div class="card-content">
          <p class="card-title">Khách hàng mới</p>
          <p class="card-value">{{ kpiData.newCustomers }}</p>
        </div>
      </div>
      <div class="kpi-card interactive" @click="openModal('lowStock')">
        <div class="icon-wrapper bg-red"><i class="fas fa-exclamation-triangle"></i></div>
        <div class="card-content">
          <p class="card-title">Sản phẩm sắp hết</p>
          <p class="card-value">{{ kpiData.lowStockItems }}</p>
        </div>
      </div>
    </div>

    <!-- Main Grid Section -->
    <div class="main-grid">
      <div class="card large-card">
        <div class="card-header"><h3>Doanh thu 7 ngày qua</h3></div>
        <div class="card-body chart-container"><canvas ref="revenueChartCanvas"></canvas></div>
      </div>
      <div class="card">
        <div class="card-header"><h3>Sản phẩm bán chạy</h3></div>
        <div class="card-body chart-container"><canvas ref="bestSellersChartCanvas"></canvas></div>
      </div>
      <div class="card">
        <div class="card-header"><h3>Đơn hàng cần xác nhận</h3></div>
        <div class="card-body">
          <ul class="activity-list">
            <li v-if="ordersToConfirm.length === 0"><p>Không có đơn hàng nào cần xác nhận.</p></li>
            <li v-else v-for="order in ordersToConfirm" :key="order.id" class="activity-item">
              <div class="item-info">
                <p class="item-title">Đơn hàng #{{ order.id }}</p>
                <p class="item-subtitle">{{ order.customerName }}</p>
              </div>
              <div class="item-details">
                <p class="item-value">{{ formatCurrency(order.total) }}</p>
                <button class="btn-confirm">Xác nhận</button>
              </div>
            </li>
          </ul>
        </div>
      </div>
    </div>

    <!-- Details Modal -->
    <div v-if="isModalVisible" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ modalTitle }}</h3>
          <button @click="closeModal" class="close-btn">&times;</button>
        </div>
        <div class="modal-body">
          <!-- Content for New Orders -->
          <ul v-if="modalType === 'newOrders'" class="modal-list">
            <li v-for="item in modalItems" :key="item.id" class="modal-list-item">
              <span>ĐH #{{ item.id }} - {{ item.customerName }}</span>
              <span class="value">{{ formatCurrency(item.total) }}</span>
            </li>
          </ul>
          <!-- Content for New Customers -->
          <ul v-if="modalType === 'newCustomers'" class="modal-list">
            <li v-for="item in modalItems" :key="item.id" class="modal-list-item">
              <span>{{ item.name }}</span>
              <span class="subtitle">{{ item.joinDate }}</span>
            </li>
          </ul>
          <!-- Content for Low Stock Products -->
          <ul v-if="modalType === 'lowStock'" class="modal-list">
             <li v-for="item in modalItems" :key="item.id" class="modal-list-item low-stock">
              <span>{{ item.name }}</span>
              <span class="value">Chỉ còn {{ item.quantity }}</span>
            </li>
          </ul>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue';
import Chart from 'chart.js/auto';

// --- STATE & MOCK DATA ---
const revenueChartCanvas = ref(null);
const bestSellersChartCanvas = ref(null);

// Dữ liệu mẫu (mock data)
const newOrders = ref([
  { id: '1025', customerName: 'Nguyễn Văn An', total: 1250000, status: 'pending', statusText: 'Chờ xử lý' },
  { id: '1024', customerName: 'Trần Thị Bích', total: 850000, status: 'shipped', statusText: 'Đã giao' },
  { id: '1023', customerName: 'Lê Hoàng Cường', total: 2100000, status: 'delivered', statusText: 'Hoàn thành' },
]);
const newCustomers = ref([
    { id: 1, name: 'Phạm Thị Mai', joinDate: '21/10/2025' },
    { id: 2, name: 'Bùi Văn Hùng', joinDate: '21/10/2025' },
]);
const lowStockProducts = ref([
    { id: 'SPCT004', name: 'Áo Polo YSL - Trắng / M', quantity: 5 },
    { id: 'SPCT008', name: 'Quần Jean - Xanh / L', quantity: 3 },
]);
const bestSellingProducts = ref([
    { name: 'Áo Polo Nam', sold: 152 },
    { name: 'Quần Kaki', sold: 98 },
    { name: 'Áo Sơ Mi', sold: 76 },
    { name: 'Quần Jean', sold: 64 },
]);
const ordersToConfirm = ref([
    { id: '1026', customerName: 'Vũ Ngọc Lan', total: 780000},
    { id: '1027', customerName: 'Đặng Minh Triết', total: 1940000},
]);
const kpiData = reactive({
  dailyRevenue: 12550000,
  newOrders: newOrders.value.length,
  newCustomers: newCustomers.value.length,
  lowStockItems: lowStockProducts.value.length,
});

// Modal state
const isModalVisible = ref(false);
const modalTitle = ref('');
const modalItems = ref([]);
const modalType = ref('');

// Filter state
const activeFilter = ref('today');
const filterPeriods = [
    { text: 'Hôm nay', value: 'today'},
    { text: '7 ngày qua', value: '7d'},
    { text: '30 ngày qua', value: '30d'},
];

// --- LIFECYCLE HOOKS ---
onMounted(() => {
  createRevenueChart();
  createBestSellersChart();
  // Thông báo sản phẩm sắp hết hàng khi vào trang
  if (lowStockProducts.value.length > 0) {
    setTimeout(() => {
      openModal('lowStock');
    }, 500);
  }
});

// --- METHODS ---

const setActiveFilter = (period) => {
    activeFilter.value = period;
    // TODO: Gọi API để tải lại dữ liệu theo `period`
    console.log(`Filter changed to: ${period}`);
};

const openModal = (type) => {
  modalType.value = type;
  switch(type) {
    case 'newOrders':
      modalTitle.value = 'Đơn hàng mới trong ngày';
      modalItems.value = newOrders.value;
      break;
    case 'newCustomers':
      modalTitle.value = 'Khách hàng mới';
      modalItems.value = newCustomers.value;
      break;
    case 'lowStock':
      modalTitle.value = 'Cảnh báo: Sản phẩm sắp hết hàng';
      modalItems.value = lowStockProducts.value;
      break;
    case 'dailyRevenue': // Example if you want to show details
        modalTitle.value = 'Chi tiết doanh thu';
        modalItems.value = newOrders.value; // For demo, show orders
        modalType.value = 'newOrders';
        break;
    default:
      return;
  }
  isModalVisible.value = true;
};

const closeModal = () => {
  isModalVisible.value = false;
};

const createRevenueChart = () => {
  if (revenueChartCanvas.value) {
    new Chart(revenueChartCanvas.value, {
      type: 'line', data: { labels: ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'], datasets: [{ label: 'Doanh thu', data: [1.2, 1.9, 3, 5, 2.3, 3.8, 4.5].map(v => v * 1000000), borderColor: '#4f46e5', backgroundColor: 'rgba(79, 70, 229, 0.1)', fill: true, tension: 0.4 }] }, options: { responsive: true, maintainAspectRatio: false, scales: { y: { ticks: { callback: (value) => new Intl.NumberFormat('vi-VN').format(value) + ' ₫' } } } }
    });
  }
};

const createBestSellersChart = () => {
  if (bestSellersChartCanvas.value) {
    new Chart(bestSellersChartCanvas.value, {
      type: 'bar',
      data: {
        labels: bestSellingProducts.value.map(p => p.name),
        datasets: [{
          label: 'Đã bán',
          data: bestSellingProducts.value.map(p => p.sold),
          backgroundColor: ['#3b82f6', '#10b981', '#f59e0b', '#ef4444'],
          borderRadius: 4,
        }]
      },
      options: { responsive: true, maintainAspectRatio: false, indexAxis: 'y', plugins: { legend: { display: false } } }
    });
  }
};

const formatCurrency = (value) => {
  if (typeof value !== 'number') return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

.dashboard-page { padding: 24px; background-color: #f3f4f6; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; flex-wrap: wrap; gap: 16px; }
.page-header h1 { font-size: 24px; font-weight: 700; color: #1f2937; }
.page-header p { color: #6b7280; font-size: 14px; margin: 0; }
.filter-controls { display: flex; gap: 8px; }
.filter-btn { background: #fff; border: 1px solid #d1d5db; padding: 8px 16px; border-radius: 6px; cursor: pointer; transition: all 0.2s; }
.filter-btn.active, .filter-btn:hover { background-color: #4f46e5; color: white; border-color: #4f46e5; }

.kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 24px; margin-bottom: 24px; }
.kpi-card { background-color: #ffffff; border-radius: 8px; padding: 24px; display: flex; align-items: center; gap: 16px; box-shadow: 0 1px 3px 0 rgb(0 0 0 / 0.1); }
.kpi-card.interactive { cursor: pointer; transition: transform 0.2s, box-shadow 0.2s; }
.kpi-card.interactive:hover { transform: translateY(-4px); box-shadow: 0 4px 10px 0 rgb(0 0 0 / 0.1); }
.icon-wrapper { width: 48px; height: 48px; border-radius: 50%; display: flex; align-items: center; justify-content: center; color: white; flex-shrink: 0; }
.icon-wrapper i { font-size: 20px; }
.bg-blue { background-color: #3b82f6; } .bg-green { background-color: #10b981; } .bg-orange { background-color: #f59e0b; } .bg-red { background-color: #ef4444; }

.card-content .card-title { color: #6b7280; font-size: 14px; margin: 0 0 4px 0; }
.card-content .card-value { font-size: 24px; font-weight: 700; color: #1f2937; margin: 0; }

.main-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 24px; }
.large-card { grid-column: 1 / -1; } /* Make revenue chart span full width initially */
@media (min-width: 1024px) { .large-card { grid-column: auto; } .main-grid { grid-template-columns: 2fr 1fr; } } /* 2-column layout on larger screens */
@media (max-width: 768px) { .main-grid { grid-template-columns: 1fr; } }

.card { background-color: #ffffff; border-radius: 8px; box-shadow: 0 1px 3px 0 rgb(0 0 0 / 0.1); display: flex; flex-direction: column; }
.card-header { padding: 16px; border-bottom: 1px solid #e5e7eb; }
.card-header h3 { font-size: 16px; font-weight: 500; margin: 0; }
.card-body { padding: 16px; flex-grow: 1; }
.chart-container { height: 350px; position: relative; }

.activity-list { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 16px; }
.activity-item { display: flex; justify-content: space-between; align-items: center; }
.item-info .item-title { font-weight: 500; margin: 0 0 4px 0; }
.item-info .item-subtitle { color: #6b7280; font-size: 14px; margin: 0; }
.item-details { text-align: right; }
.item-details .item-value { font-weight: 500; margin: 0 0 4px 0; }
.btn-confirm { background: #DBEAFE; color: #1E40AF; border: none; padding: 4px 12px; border-radius: 99px; cursor: pointer; font-size: 12px; }

.status-badge { padding: 2px 8px; border-radius: 9999px; font-size: 12px; font-weight: 500; }
.status-pending { background-color: #FEF3C7; color: #92400E; } .status-shipped { background-color: #DBEAFE; color: #1E40AF; } .status-delivered { background-color: #D1FAE5; color: #065F46; } .status-cancelled { background-color: #FEE2E2; color: #991B1B; }

/* Modal Styles */
.modal-overlay { position: fixed; inset: 0; background-color: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-content { background: white; border-radius: 8px; padding: 1.5rem; width: 90%; max-width: 500px; max-height: 80vh; display: flex; flex-direction: column; }
.modal-header { display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #e5e7eb; padding-bottom: 1rem; margin-bottom: 1rem; }
.modal-header h3 { margin: 0; font-size: 1.25rem; }
.close-btn { background: none; border: none; font-size: 2rem; cursor: pointer; line-height: 1; }
.modal-body { overflow-y: auto; }
.modal-list { list-style: none; padding: 0; margin: 0; }
.modal-list-item { display: flex; justify-content: space-between; align-items: center; padding: 12px 0; border-bottom: 1px solid #f3f4f6; }
.modal-list-item:last-child { border-bottom: none; }
.modal-list-item .value { font-weight: 500; }
.modal-list-item .subtitle { font-size: 12px; color: #6b7280; }
.modal-list-item.low-stock .value { color: #ef4444; font-weight: 700; }
</style>

