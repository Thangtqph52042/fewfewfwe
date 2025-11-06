<template>
  <div class="pos-container">
    <ProductModal
      :products="productVariants"
      :format-currency="formatCurrency"
      @product-clicked="addToCart"
      @open-end-shift="openEndShiftModal"
    />

    <div class="order-panel">
      <div class="order-tabs">
        <button
          v-for="(order, index) in pendingOrders"
          :key="order.id"
          class="order-tab"
          :class="{ active: index === currentOrderIndex }"
          @click="switchOrder(index)"
        >
          Đơn {{ order.id }}
          <span v-if="order.cart.length > 0">({{ order.cart.length }})</span>
        </button>
        <button class="btn-new-order" @click="addNewOrder" v-if="pendingOrders.length < 5">
          <span class="material-symbols-outlined">add</span>
        </button>
      </div>
      <div class="order-context" v-if="currentOrder">
        <div class="order-info-group">
          <label>Nhân viên:</label>
          <input
            type="text"
            :value="currentStaff ? currentStaff.name : 'Đang tải...'"
            class="staff-display"
            readonly
            title="Nhân viên được xác định theo tài khoản đăng nhập"
          >
        </div>
        <div class="customer-info-box">
          <div class="customer-details">
            <strong>KH:</strong> {{ currentOrder.customer ? currentOrder.customer.name : '...' }}
            <span v-if="currentOrder.customer">| <strong>SĐT:</strong> {{ currentOrder.customer.phone || 'N/A' }}</span>
          </div>
          <button class="btn-find-customer" @click="openCustomerModal">
            <span class="material-symbols-outlined">search</span> Tìm / Thêm
          </button>
        </div>
        <div class="cart-header">
          <h4>Giỏ hàng</h4>
          <button class="btn-sort" @click="toggleCartSort">
            <span class="material-symbols-outlined">swap_vert</span>
            {{ cartSortOrder === 'new-to-old' ? 'Mới nhất' : 'Cũ nhất' }}
          </button>
        </div>
        <table class="cart-table">
          <thead>
          <tr>
            <th class="col-stt" v-if="settings.showIndex">STT</th>
            <th class="col-name">Tên sản phẩm</th>
            <th class="col-qty">SL</th>
            <th class="col-price">Giá</th>
            <th class="col-total">Thành tiền</th>
            <th class="col-action">Xóa</th>
          </tr>
          </thead>
          <tbody v-if="currentOrder.cart.length > 0">
          <tr v-for="(item, index) in sortedCart" :key="item.cartItemId">
            <td class="col-stt cell-center" v-if="settings.showIndex">{{ index + 1 }}</td>
            <td class="col-name">
              {{ item.name }}
              <span class="cart-item-variant">{{ item.color }} - {{ item.size }}</span>
            </td>
            <td class="col-qty cell-center">
              <div class="item-controls">
                <button @click="decreaseQuantity(item)" class="btn-control icon-btn">
                  <span class="material-symbols-outlined">remove</span>
                </button>
                <span class="item-quantity">{{ item.quantity }}</span>
                <button @click="increaseQuantity(item)" class="btn-control icon-btn">
                  <span class="material-symbols-outlined">add</span>
                </button>
              </div>
            </td>
            <td class="col-price cell-right">{{ formatCurrency(item.price) }}</td>
            <td class="col-total cell-right">{{ formatCurrency(item.price * item.quantity) }}</td>
            <td class="col-action cell-center">
              <button class="btn-delete-item icon-btn" @click="removeItem(item)">
                <span class="material-symbols-outlined">delete</span>
              </button>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="currentOrder.cart.length === 0" class="cart-empty"><p>Chưa có sản phẩm</p></div>
        <div class="summary-section">

          <div class="voucher-section">
            <span class="material-symbols-outlined voucher-icon">sell</span>
            <input
              type="text"
              placeholder="Nhập mã voucher (Enter để áp dụng)"
              v-model="currentOrder.voucherCode"
              @keyup.enter="applyVoucher(currentOrder.voucherCode)"
              class="voucher-input"
            >

            <button @click="openVoucherListModal" class="btn-list-voucher" title="Xem danh sách voucher">
              <span class="material-symbols-outlined">confirmation_number</span>
            </button>

            <button @click="autoApplyVoucher" class="btn-auto-voucher" title="Tự động áp dụng khuyến mãi tốt nhất">
              <span class="material-symbols-outlined">auto_awesome</span> Auto
            </button>
          </div>
          <div class="order-summary">
            <div class="summary-row">
              <span>Tổng tiền hàng:</span>
              <span>{{ formatCurrency(subtotal) }}</span>
            </div>
            <div class="summary-row discount" v-if="currentOrder.discountAmount > 0">
              <span>Giảm giá ({{ currentOrder.voucherCode }}):</span>
              <span>- {{ formatCurrency(currentOrder.discountAmount) }}</span>
            </div>
            <div class="summary-row total">
              <strong>Tổng thanh toán:</strong>
              <strong>{{ formatCurrency(totalAmount) }}</strong>
            </div>
          </div>
        </div>
        <div class="order-actions">
          <button class="btn-checkout" @click="openPaymentModal" :disabled="!isOrderValid">
            <span class="material-symbols-outlined">payments</span> Thanh Toán
          </button>
          <button class="btn-clear" @click="clearOrder(currentOrderIndex)">
            <span class="material-symbols-outlined">delete_sweep</span> Hủy Đơn
          </button>
        </div>
      </div>
      <div v-else class="order-context-empty">
        <p>Tối đa 5 đơn hàng. Bấm "+" để tạo đơn mới.</p>
      </div>
    </div>

    <CustomerModal
      :is-open="modals.showCustomer"
      @close="closeCustomerModal"
      @customer-selected="handleCustomerSelected"
      :customers="customers.filter(c => !(customerKhachLe && c.id === customerKhachLe.id))"
    />

    <div class="modal-overlay" v-if="modals.showVoucherList" @click.self="closeVoucherListModal">
      <div class="modal-content modal-lg"> <h3>Danh sách Voucher Khả dụng</h3>
        <div class="voucher-list-container">
          <ul class="voucher-list">
            <li v-if="availableVouchers.length === 0" class="no-vouchers">
              Không có voucher nào phù hợp với đơn hàng này.
            </li>
            <li
              v-for="voucher in availableVouchers"
              :key="voucher.id"
              class="voucher-item"
              @click="handleVoucherSelected(voucher)"
            >
              <div class="voucher-code">{{ voucher.code }}</div>
              <div class="voucher-desc">
                {{ getVoucherDescription(voucher) }}
              </div>
              <div class="voucher-expiry">
                HSD: {{ voucher.endDate }}
              </div>
            </li>
          </ul>
        </div>
        <div class="modal-actions">
          <button @click="closeVoucherListModal" class="btn-cancel">Đóng</button>
        </div>
      </div>
    </div>
    <div class="modal-overlay" v-if="modals.showPayment" @click.self="modals.showPayment = false">
      <div class="modal-content">
        <h3>Thanh toán Đơn hàng</h3>
        <div class="payment-total">
          <span>Tổng tiền cần thanh toán:</span>
          <strong>{{ formatCurrency(totalAmount) }}</strong>
        </div>
        <div class="payment-methods">
          <button
            v-for="method in paymentMethods"
            :key="method.id"
            @click="selectPaymentMethod(method)"
            :class="{ active: paymentModal.selectedMethodId === method.id }"
          >
            {{ method.name }}
          </button>
          <div v-if="!paymentMethods.length" class="loading-payment-methods">Đang tải...</div>
        </div>
        <div class="payment-details">

          <div v-if="paymentModal.selectedMethodCode === 'PAYM0001'" class="payment-cash">
            <div class="form-group">
              <label>Tiền khách đưa:</label>
              <input type="number" v-model.number="paymentModal.cashReceived" placeholder="0">
            </div>
            <div class="cash-shortcuts">
              <button @click="setCashReceived(totalAmount)">Tiền đủ</button>
              <button @click="setCashReceived(500000)">500.000</button>
              <button @click="setCashReceived(1000000)">1.000.000</button>
            </div>
            <div class="summary-row total" v-if="cashChange >= 0">
              <strong>Tiền trả lại:</strong>
              <strong>{{ formatCurrency(cashChange) }}</strong>
            </div>
          </div>

          <div v-if="paymentModal.selectedMethodCode === 'PAYM0002'" class="payment-qr-display">
            <p>Vui lòng quét mã VietQR hoặc chuyển khoản thủ công:</p>
            <img
              :key="vietQRUrl"
              :src="vietQRUrl"
              alt="Mã QR VietQR"
              class="qr-code-image"
            >
            <p>Nội dung: <strong>{{ vietQRContent }}</strong></p>

            <hr class="payment-divider">

            <p><strong>Ngân hàng:</strong> TPBank</p>
            <p><strong>STK:</strong> 3152 4032 004</p>
            <p><strong>Chủ TK:</strong> THAI VAN CHUNG</p>
          </div>
        </div>
        <div class="modal-actions">
          <button @click="completeOrder" class="btn-confirm btn-complete-order" :disabled="!paymentModal.selectedMethodId">
            Hoàn tất Đơn hàng
          </button>
          <button @click="modals.showPayment = false" class="btn-cancel">Hủy</button>
        </div>
      </div>
    </div>

    <div class="modal-overlay" v-if="modals.showEndShift" @click.self="modals.showEndShift = false">
      <div class="modal-content modal-end-shift">
        <h3>Xác nhận Kết ca</h3>
        <p>Bạn có chắc chắn muốn kết thúc ca làm việc hiện tại?</p>
        <div class="shift-summary">
          <h4>Tóm tắt ca làm việc</h4>
          <div class="summary-item">
            <span class="label">Tổng doanh thu:</span>
            <span class="value amount">{{ formatCurrency(sessionSales.total) }}</span>
          </div>
          <div class="summary-item">
            <span class="label">Số đơn hàng đã bán:</span>
            <span class="value">{{ sessionSales.orderCount }}</span>
          </div>
          <div class="summary-item">
            <span class="label">Tiền mặt:</span>
            <span class="value amount">{{ formatCurrency(sessionSales.cash) }}</span>
          </div>
          <div class="summary-item">
            <span classs="label">Chuyển khoản/QR:</span>
            <span class="value amount">{{ formatCurrency(sessionSales.transfer) }}</span>
          </div>
        </div>
        <div class="modal-actions end-shift-actions">
          <button @click="modals.showEndShift = false" class="btn-cancel">
            <span class="material-symbols-outlined">cancel</span> Hủy
          </button>
          <button @click="confirmEndShift" class="btn-confirm">
            <span class="material-symbols-outlined">check_circle</span> Xác nhận Kết ca
          </button>
        </div>
      </div>
    </div>

    <AppModal ref="appModal" />

  </div>
</template>

<script>
// ... (Tất cả imports không đổi) ...
import productDetailService from '@/services/ProductDetailService';
import VoucherService from '@/services/VoucherService';
import StaffService from '@/services/StaffService';
import BillService from '@/services/BillService';
import CustomerService from '@/services/CustomerService';
import PaymentMethodService from '@/services/PaymentMethodService';
import AppModal from '@/components/AppModal.vue';
import CustomerModal from '@/components/CustomerModal.vue';
import ProductModal from '@/components/ProductModal.vue';

const createEmptyOrderObject = (id, staff, defaultCustomer) => ({
  // ... (Hàm này không đổi) ...
  id: id,
  customer: defaultCustomer || { id: null, name: 'Khách lẻ (Lỗi)', phone: 'N/A' },
  staff: staff,
  cart: [],
  voucherCode: '',
  discountAmount: 0
});

export default {
  name: 'PosSystemFull',
  components: { AppModal, CustomerModal, ProductModal },

  data() {
    return {
      // ... (Phần data storeBankInfo, productVariants, v.v. không đổi) ...
      storeBankInfo: {
        bin: '970423',
        accountNo: '31524032004', // Thay bằng STK của bạn
        accountName: 'THAI VAN CHUNG' // Tên chủ tài khoản
      },
      productVariants: [],
      currentStaff: null,
      customers: [],
      customerKhachLe: null,
      vouchers: [],
      paymentMethods: [],
      pendingOrders: [],
      currentOrderIndex: 0,
      settings: {
        showIndex: true,
        autoPrintInvoice: false,
        autoPrintQR: false,
      },
      cartSortOrder: 'new-to-old',
      sessionSales: { total: 0, orderCount: 0, cash: 0, transfer: 0 },

      // === 2. THAY ĐỔI TRONG SCRIPT (DATA): THÊM STATE CHO MODAL MỚI ===
      modals: {
        showCustomer: false,
        showPayment: false,
        showEndShift: false,
        showVoucherList: false, // <-- THÊM STATE MỚI
      },
      // === KẾT THÚC THAY ĐỔI 2 ===

      paymentModal: {
        selectedMethodId: null,
        selectedMethodCode: null,
        cashReceived: 0
      }
    };
  },

  computed: {
    // ... (Các computed: vietQRContent, vietQRUrl, currentOrder, sortedCart, subtotal, totalAmount, isOrderValid, cashChange không đổi) ...
    vietQRContent() {
      if (!this.currentOrder) return 'POS_ORDER';
      const now = new Date();
      const Y = now.getFullYear();
      const M = (now.getMonth() + 1).toString().padStart(2, '0');
      const D = now.getDate().toString().padStart(2, '0');
      const h = now.getHours().toString().padStart(2, '0');
      const m = now.getMinutes().toString().padStart(2, '0');
      const s = now.getSeconds().toString().padStart(2, '0');
      const dateTimeString = `${Y}${M}${D}${h}${m}${s}`;
      return `BILL_${dateTimeString}`;
    },

    vietQRUrl() {
      if (!this.currentOrder || this.totalAmount <= 0) {
        return 'https://via.placeholder.com/180/f0f0f0/ccc?text=Vui+long+them+san+pham';
      }
      const bin = this.storeBankInfo.bin;
      const stk = this.storeBankInfo.accountNo;
      const amount = this.totalAmount;
      const content = encodeURIComponent(this.vietQRContent);
      return `https://api.vietqr.io/image/${bin}-${stk}-compact.png?amount=${amount}&addInfo=${content}`;
    },

    currentOrder() {
      if (this.pendingOrders && this.currentOrderIndex >= 0 && this.currentOrderIndex < this.pendingOrders.length) {
        const order = this.pendingOrders[this.currentOrderIndex];
        if (!order.staff && this.currentStaff) order.staff = this.currentStaff;
        if (!order.customer && this.customerKhachLe) order.customer = this.customerKhachLe;
        return order;
      }
      return null;
    },

    sortedCart() {
      if (!this.currentOrder) return [];
      const cart = [...this.currentOrder.cart];
      return this.cartSortOrder === 'new-to-old'
        ? cart.sort((a, b) => b.timestamp - a.timestamp)
        : cart.sort((a, b) => a.timestamp - b.timestamp);
    },

    subtotal() {
      if (!this.currentOrder) return 0;
      return this.currentOrder.cart.reduce(
        (total, item) => total + ((Number(item.price) || 0) * (Number(item.quantity) || 0)), 0
      );
    },

    totalAmount() {
      if (!this.currentOrder) return 0;
      const discount = Number(this.currentOrder.discountAmount) || 0;
      return Math.max(0, this.subtotal - discount);
    },

    isOrderValid() {
      if (!this.currentOrder || !this.currentOrder.staff || !this.currentOrder.customer || this.currentOrder.cart.length === 0) {
        return false;
      }
      for (const item of this.currentOrder.cart) {
        if (item.quantity > item.stock) {
          console.warn(`Đơn hàng không hợp lệ: ${item.name} có SL ${item.quantity} > Tồn kho ${item.stock}`);
          return false;
        }
      }
      return true;
    },

    cashChange() {
      const selectedMethod = this.paymentMethods.find(m => m.id === this.paymentModal.selectedMethodId);
      const isCash = selectedMethod && (selectedMethod.code === 'PAYM0001' || selectedMethod.name?.includes('Tiền mặt'));
      if (isCash && this.paymentModal.cashReceived >= 0) {
        return Math.max(0, this.paymentModal.cashReceived - this.totalAmount);
      }
      return 0;
    },

    // === THÊM COMPUTED MỚI ĐỂ LỌC VOUCHER PHÙ HỢP ===
    availableVouchers() {
      if (!this.currentOrder) return [];
      const currentSubtotal = this.subtotal;
      // Lọc các voucher mà tổng tiền hàng >= tiền tối thiểu của voucher
      return this.vouchers.filter(v => {
        const minAmount = Number(v.minOrderAmount) || 0;
        return currentSubtotal >= minAmount;
      });
    }
    // === KẾT THÚC THÊM COMPUTED ===
  },

  methods: {
    // ... (Các hàm: updateStockInAllCarts, increaseQuantity, decreaseQuantity, removeItem, toggleCartSort, formatCurrency, fetchProducts, addToCart, fetchCustomers, fetchPaymentMethods, fetchCurrentStaff, fetchVouchers, initializeFirstOrder, addNewOrder, switchOrder, clearOrder, applyVoucher, autoApplyVoucher không đổi) ...
    async updateStockInAllCarts(showAlert = false) {
      console.log("Đang đồng bộ lại tồn kho trong các giỏ hàng...");
      let itemsAdjusted = []; // Theo dõi các mục đã bị điều chỉnh

      for (const order of this.pendingOrders) {
        for (const item of order.cart) {
          const updatedProduct = this.productVariants.find(p => p.id === item.productDetailId);
          const newStock = updatedProduct ? updatedProduct.stock : 0;
          if (item.stock !== newStock) {
            item.stock = newStock;
          }
          if (item.quantity > item.stock) {
            item.quantity = item.stock;
          }
        }
        order.cart = order.cart.filter(item => item.quantity > 0);
      }
      if (showAlert && itemsAdjusted.length > 0 && this.$refs.appModal) {
        const plainTextMessage = 'Tồn kho đã thay đổi. Giỏ hàng tại các tab chờ đã được tự động cập nhật:\n\n' +
          itemsAdjusted.join('\n');
        await this.$refs.appModal.show({
          title: 'Tồn kho đã thay đổi',
          message: plainTextMessage
        });
      }
    },
    increaseQuantity(item) {
      if (item.quantity < item.stock) {
        item.quantity++;
      } else {
        if(this.$refs.appModal) this.$refs.appModal.show({ title: 'Thông báo', message: 'Đã đạt số lượng tồn kho tối đa.' });
      }
    },

    decreaseQuantity(item) {
      if (item.quantity > 1) {
        item.quantity--;
      } else {
        this.removeItem(item);
      }
    },

    removeItem(item) {
      if (!this.currentOrder) return;
      const index = this.currentOrder.cart.findIndex(
        cartItem => cartItem.cartItemId === item.cartItemId
      );
      if (index !== -1) {
        this.currentOrder.cart.splice(index, 1);
      }
    },

    toggleCartSort() {
      this.cartSortOrder = this.cartSortOrder === 'new-to-old' ? 'old-to-new' : 'new-to-old';
    },

    formatCurrency(value) {
      if (!value && value !== 0) return '0 ₫'
      const number = Number(value)
      return number.toLocaleString('vi-VN', { style: 'currency', currency: 'VND' })
    },

    async fetchProducts() {
      try {
        const response = await productDetailService.getAllProductDetail();
        this.productVariants = response.data.map(p => {
          return {
            id: p.id,
            price: p.price,
            stock: p.quantity,
            productName: p.product.name,
            colorName: p.color.name,
            sizeName: p.size.name,
            code: p.code,
            image: p.primaryImageUrl
          };
        });
        console.log("Đã tải và map sản phẩm:", this.productVariants.length);
      } catch (error) {
        console.error("Lỗi khi tải danh sách sản phẩm:", error);
        this.productVariants = [];
        if (this.$refs.appModal) this.$refs.appModal.show({ title: 'Lỗi', message: 'Không thể tải danh sách sản phẩm.' });
      }
    },

    addToCart(product) {
      if (!this.currentOrder) return;

      if (product.stock <= 0) {
        if(this.$refs.appModal) this.$refs.appModal.show({ title: 'Hết hàng', message: 'Sản phẩm này đã hết hàng.' });
        return;
      }

      const existing = this.currentOrder.cart.find(item => item.productDetailId === product.id);

      if (existing) {
        if (existing.quantity < existing.stock) {
          existing.quantity += 1;
        } else {
          if(this.$refs.appModal) this.$refs.appModal.show({ title: 'Thông báo', message: 'Đã đạt số lượng tồn kho tối đa.' });
        }
      } else {
        this.currentOrder.cart.push({
          cartItemId: new Date().getTime(),
          productDetailId: product.id,
          name: product.productName,
          color: product.colorName,
          size: product.sizeName,
          price: product.price,
          quantity: 1,
          timestamp: Date.now(),
          stock: product.stock
        });
      }
      console.log("Đã thêm vào giỏ hàng:", product);
    },

    async fetchCustomers() {
      try {
        const response = await CustomerService.getAllCustomers();
        this.customers = response.data;
        this.customerKhachLe = this.customers.find(c => c.id === 1)
          || this.customers.find(c => c.name?.toLowerCase() === 'khách lẻ')
          || { id: 1, name: 'Khách lẻ', phone: 'N/A' };
      } catch (error) {
        console.error("Lỗi khi tải danh sách khách hàng:", error);
        this.customerKhachLe = { id: 1, name: 'Khách lẻ', phone: 'N/A' };
        this.customers = [this.customerKhachLe];
        if (this.$refs.appModal) this.$refs.appModal.show({ title: 'Lỗi', message: 'Không thể tải danh sách khách hàng.' });
      }
    },

    async fetchPaymentMethods() {
      try {
        const response = await PaymentMethodService.getActivePaymentMethods();
        this.paymentMethods = response.data
          .filter(method => method.code === 'PAYM0001' || method.code === 'PAYM0002')
          .map(method => ({
            ...method,
            code: method.code || method.name?.toLowerCase().replace(/\s+/g, '') || `method_${method.id}`
          }));
      } catch (error) {
        console.error("Lỗi khi tải phương thức thanh toán:", error);
        this.paymentMethods = [
          { id: 1, name: 'Tiền mặt', code: 'PAYM0001' },
          { id: 2, name: 'Chuyển khoản', code: 'PAYM0002' }
        ];
        if (this.$refs.appModal) this.$refs.appModal.show({ title: 'Lỗi', message: 'Không thể tải PTTT. Dùng dữ liệu tạm.' });
      }
    },

    async fetchCurrentStaff() {
      try {
        const response = await StaffService.getById(1);
        if (response.data) {
          this.currentStaff = {
            id: response.data.id,
            name: response.data.name || response.data.fullname || `Staff ${response.data.id}`
          };
          console.log("Current staff (Admin) fetched:", this.currentStaff);
        } else {
          throw new Error("Không tìm thấy nhân viên Admin (ID=1)");
        }
      } catch (error) {
        console.error("Lỗi khi tải thông tin nhân viên Admin:", error);
        if (this.$refs.appModal) {
          this.$refs.appModal.show({
            title: 'Lỗi tải Nhân viên',
            message: 'Không thể tải thông tin nhân viên. Sử dụng thông tin tạm thời.'
          });
        }
        this.currentStaff = { id: 0, name: 'Nhân viên tạm' };
      }
    },

    async fetchVouchers() {
      try {
        const response = await VoucherService.getAllVouchers();
        const today = new Date().toISOString().split('T')[0];
        console.log("Raw vouchers from API:", response.data);

        this.vouchers = response.data.filter(v => {
          const isValidStartDate = v.startDate && v.startDate <= today;
          const isValidEndDate = v.endDate && v.endDate >= today;

          // SỬA Ở ĐÂY: Đổi 'true' thành 1
          const isActive = v.status === 1;

          // THÊM MỚI: Kiểm tra số lượng còn lại
          const isNotOutOfStock = v.quantity === null || (v.usageCount < v.quantity);

          // Trả về voucher nếu tất cả điều kiện đều đúng
          return isActive && isValidStartDate && isValidEndDate && isNotOutOfStock;

        }).map(v => ({
          ...v,
          // Đảm bảo tên trường này khớp (lần trước đã đổi trong Entity)
          maxDiscountAmount: v.maxDiscountAmount
        }));

        console.log("Filtered active vouchers loaded:", this.vouchers.length);

      } catch (error) {
        console.error("Lỗi khi tải danh sách voucher:", error);
        this.vouchers = [];
        if (this.$refs.appModal) {
          this.$refs.appModal.show({
            title: 'Lỗi tải Voucher',
            message: 'Không thể tải danh sách voucher từ máy chủ.'
          });
        }
      }
    },
    initializeFirstOrder() {
      if (this.currentStaff && this.customerKhachLe && this.pendingOrders.length === 0) {
        const firstOrder = createEmptyOrderObject(1, this.currentStaff, this.customerKhachLe);
        this.pendingOrders.push(firstOrder);
        this.currentOrderIndex = 0;
        console.log("Initialized first order with staff and default customer.");
      } else if (this.pendingOrders.length === 0) {
        console.warn("Chưa thể khởi tạo đơn hàng đầu tiên, thiếu staff hoặc khách lẻ.");
      } else {
        console.log("Đã có đơn hàng.");
        if (this.currentOrder) {
          if(!this.currentOrder.staff && this.currentStaff) this.currentOrder.staff = this.currentStaff;
          if(!this.currentOrder.customer && this.customerKhachLe) this.currentOrder.customer = this.customerKhachLe;
        }
      }
    },

    addNewOrder() {
      if (this.currentStaff && this.customerKhachLe && this.pendingOrders.length < 5) {
        const maxId = this.pendingOrders.reduce((max, order) => Math.max(max, order ? order.id : 0), 0);
        const newId = maxId + 1;
        this.pendingOrders.push(createEmptyOrderObject(newId, this.currentStaff, this.customerKhachLe));
        this.currentOrderIndex = this.pendingOrders.length - 1;
      } else if (!this.currentStaff || !this.customerKhachLe) {
        if (this.$refs.appModal) {
          this.$refs.appModal.show({ title: 'Thông báo', message: 'Đang tải dữ liệu cần thiết, vui lòng đợi.' });
        }
      }
    },

    switchOrder(index) {
      this.currentOrderIndex = index;
    },

    clearOrder(index) {
      if (this.currentStaff && this.customerKhachLe) {
        if (index >= 0 && index < this.pendingOrders.length && this.pendingOrders[index]) {
          const orderId = this.pendingOrders[index].id;
          const newOrder = createEmptyOrderObject(orderId, this.currentStaff, this.customerKhachLe);
          this.pendingOrders[index] = newOrder;
        } else {
          console.error("Index không hợp lệ để clear:", index);
        }
      }
    },

    async applyVoucher(code) {
      if (!this.currentOrder) return;
      const upperCaseCode = code ? code.toUpperCase() : '';
      if (!upperCaseCode) {
        this.currentOrder.discountAmount = 0;
        this.currentOrder.voucherCode = '';
        console.log("Mã voucher bị xóa.");
        return;
      }
      const voucher = this.vouchers.find(v => v.code && v.code.toUpperCase() === upperCaseCode);

      if (voucher) {
        const minAmount = Number(voucher.minOrderAmount) || 0;
        if (this.subtotal < minAmount) {
          if (this.$refs.appModal) await this.$refs.appModal.show({
            title: 'Chưa đủ điều kiện',
            message: `Đơn hàng chưa đủ ${this.formatCurrency(minAmount)} để áp dụng voucher "${code}".`
          });
          if (this.currentOrder.voucherCode !== voucher.code) {
            this.currentOrder.discountAmount = 0;
          }
          return;
        }

        let discount = 0;
        const discountValue = Number(voucher.discountValue) || 0;
        const discountTypeUpper = voucher.discountType ? voucher.discountType.toUpperCase() : '';

        if (discountTypeUpper === 'PERCENT' || discountTypeUpper === 'PERCENTAGE') {
          discount = this.subtotal * (discountValue / 100);
        } else if (discountTypeUpper === 'FIXED' || discountTypeUpper === 'AMOUNT') {
          discount = discountValue;
        }
        const maxDiscount = Number(voucher.maxDiscountAmount) || Infinity;
        discount = Math.min(discount, maxDiscount);
        discount = Math.min(discount, this.subtotal);

        this.currentOrder.discountAmount = discount;
        this.currentOrder.voucherCode = voucher.code;
        console.log(`Áp dụng voucher ${voucher.code}, giảm giá: ${discount}`);

      } else {
        this.currentOrder.discountAmount = 0;
        this.currentOrder.voucherCode = code;
        if (this.$refs.appModal) await this.$refs.appModal.show({
          title: 'Voucher không hợp lệ',
          message: `Mã voucher "${code}" không tồn tại, đã hết hạn hoặc không hoạt động.`
        });
        console.log(`Mã voucher ${code} không hợp lệ.`);
      }
    },

    async autoApplyVoucher() {
      if (!this.currentOrder || this.currentOrder.cart.length === 0) {
        if (this.currentOrder) {
          this.currentOrder.discountAmount = 0;
          this.currentOrder.voucherCode = '';
        }
        return;
      }

      let bestVoucher = null;
      let maxDiscount = 0;
      const currentSubtotal = this.subtotal;

      console.log("Bắt đầu auto-apply voucher. Subtotal:", currentSubtotal);

      for (const voucher of this.vouchers) {
        const minAmount = Number(voucher.minOrderAmount) || 0;
        if (currentSubtotal < minAmount) {
          continue;
        }

        let currentDiscount = 0;
        const discountValue = Number(voucher.discountValue) || 0;
        const discountTypeUpper = voucher.discountType ? voucher.discountType.toUpperCase() : '';

        if (discountTypeUpper === 'PERCENT' || discountTypeUpper === 'PERCENTAGE') {
          currentDiscount = currentSubtotal * (discountValue / 100);
        } else if (discountTypeUpper === 'FIXED' || discountTypeUpper === 'AMOUNT') {
          currentDiscount = discountValue;
        }

        const maxDiscountLimit = Number(voucher.maxDiscountAmount) || Infinity;
        currentDiscount = Math.min(currentDiscount, maxDiscountLimit);
        currentDiscount = Math.min(currentDiscount, currentSubtotal);

        if (currentDiscount > maxDiscount) {
          maxDiscount = currentDiscount;
          bestVoucher = voucher;
        }
      }

      if (bestVoucher) {
        this.currentOrder.discountAmount = maxDiscount;
        this.currentOrder.voucherCode = bestVoucher.code;
        console.log(`Auto-applied best voucher: ${bestVoucher.code}, discount: ${maxDiscount}`);
      } else {
        const manuallyEnteredVoucherIsValid = this.currentOrder.voucherCode && this.vouchers.some(v => v.code === this.currentOrder.voucherCode);
        if (!manuallyEnteredVoucherIsValid) {
          this.currentOrder.discountAmount = 0;
          this.currentOrder.voucherCode = '';
        }
        console.log("No better suitable voucher found for auto-apply.");
      }
    },

    // --- Xử lý Modal (Customer, Payment, EndShift) ---
    openCustomerModal() {
      this.modals.showCustomer = true;
    },
    closeCustomerModal() {
      this.modals.showCustomer = false;
    },
    handleCustomerSelected(customer) {
      if (!this.currentOrder) return;
      this.currentOrder.customer = customer;
      this.modals.showCustomer = false;
      if (customer && !this.customers.find(c => c.id === customer.id)) {
        this.customers.push(customer);
      }
    },

    // --- CÁC HÀM MỚI ĐỂ ĐIỀU KHIỂN MODAL VOUCHER ---
    openVoucherListModal() {
      // Dùng computed 'availableVouchers' để chỉ hiển thị voucher phù hợp
      if (this.availableVouchers.length === 0) {
        if(this.$refs.appModal) this.$refs.appModal.show({ title: 'Thông báo', message: 'Không có voucher nào phù hợp với đơn hàng này.' });
        return;
      }
      this.modals.showVoucherList = true;
    },

    closeVoucherListModal() {
      this.modals.showVoucherList = false;
    },

    handleVoucherSelected(voucher) {
      if (this.currentOrder) {
        // Tự động điền mã voucher vào ô input
        this.currentOrder.voucherCode = voucher.code;
        // Chạy hàm áp dụng voucher
        this.applyVoucher(voucher.code);
      }
      // Đóng modal sau khi chọn
      this.closeVoucherListModal();
    },

    // Hàm helper mới để hiển thị mô tả voucher
    getVoucherDescription(voucher) {
      const discountValue = Number(voucher.discountValue) || 0;
      const discountTypeUpper = voucher.discountType ? voucher.discountType.toUpperCase() : '';
      let desc = '';

      if (discountTypeUpper === 'PERCENT' || discountTypeUpper === 'PERCENTAGE') {
        desc = `Giảm ${discountValue}%`;
        const maxDiscount = Number(voucher.maxDiscountAmount) || 0;
        if (maxDiscount > 0) {
          desc += ` (tối đa ${this.formatCurrency(maxDiscount)})`;
        }
      } else if (discountTypeUpper === 'FIXED' || discountTypeUpper === 'AMOUNT') {
        desc = `Giảm ${this.formatCurrency(discountValue)}`;
      }

      const minAmount = Number(voucher.minOrderAmount) || 0;
      if (minAmount > 0) {
        desc += ` cho đơn từ ${this.formatCurrency(minAmount)}`;
      }
      return desc;
    },
    // --- KẾT THÚC CÁC HÀM MỚI ---

    openPaymentModal() {
      if (!this.isOrderValid) return;
      this.paymentModal = { selectedMethodId: null, selectedMethodCode: null, cashReceived: 0 };
      this.modals.showPayment = true;
    },

    selectPaymentMethod(method) {
      this.paymentModal.selectedMethodId = method.id;
      this.paymentModal.selectedMethodCode = method.code;
      this.paymentModal.cashReceived = 0;
    },

    setCashReceived(amount) {
      this.paymentModal.cashReceived = amount;
    },

    async completeOrder() {
      if (!this.currentStaff || !this.currentOrder || !this.paymentModal.selectedMethodId) {
        let message = 'Lỗi không xác định.';
        if (!this.currentStaff) message = 'Không thể xác định nhân viên.';
        else if (!this.currentOrder) message = 'Không tìm thấy đơn hàng hiện tại.';
        else if (!this.paymentModal.selectedMethodId) message = 'Vui lòng chọn phương thức thanh toán.';
        if (this.$refs.appModal) await this.$refs.appModal.show({ title: 'Lỗi', message: message });
        return;
      }

      const selectedMethod = this.paymentMethods.find(m => m.id === this.paymentModal.selectedMethodId);
      const selectedMethodCode = selectedMethod ? selectedMethod.code : null;
      const usedVoucher = this.vouchers.find(
        v => v.code === this.currentOrder.voucherCode
      );
      if (selectedMethodCode === 'PAYM0001' && this.paymentModal.cashReceived < this.totalAmount) {
        if (this.$refs.appModal) await this.$refs.appModal.show({
          title: 'Lỗi thanh toán',
          message: 'Tiền khách đưa không đủ. Vui lòng kiểm tra lại.'
        });
        return;
      }

      const billPayload = {
        staff: { id: this.currentStaff.id },
        customer: { id: this.currentOrder.customer.id },
        paymentMethod: { id: this.paymentModal.selectedMethodId },
        voucherId: usedVoucher ? usedVoucher.id : null,
        orderType: 0,
        billDetails: this.currentOrder.cart.map(item => ({
          productDetail: { id: item.productDetailId },
          quantity: item.quantity,
          priceAtPurchase: item.price
        })),

        grandTotal: this.totalAmount,
        subTotal: this.subtotal,
        discountValue: this.currentOrder.discountAmount,

        shippingFee: 0,
        consigneeName: this.currentOrder.customer.name,
        email: this.currentOrder.customer.email || null,
        phoneNumber: this.currentOrder.customer.phone,
        shippingAddress: this.currentOrder.customer.address || 'Bán tại quầy'
      };

      console.log('ĐANG GỬI HÓA ĐƠN :', JSON.stringify(billPayload, null, 2));

      try {
        const response = await BillService.createBill(billPayload);
        console.log('Thanh toán thành công :', response.data);
        const billCode = response.data?.code || 'mới';
        console.log('Tạo Bill Code:', billCode);

        this.sessionSales.total += this.totalAmount;
        this.sessionSales.orderCount++;
        if (selectedMethodCode === 'PAYM0001') {
          this.sessionSales.cash += this.totalAmount;
        } else {
          this.sessionSales.transfer += this.totalAmount;
        }

        if (this.settings.autoPrintInvoice) this.printInvoice(response.data);
        if (this.settings.autoPrintQR) this.printQR(response.data);

        await this.fetchProducts();
        await this.fetchVouchers();
        await this.updateStockInAllCarts(true);
        this.modals.showPayment = false;

        const completedOrderIndex = this.currentOrderIndex;
        if (this.pendingOrders.length > 1) {
          this.pendingOrders.splice(completedOrderIndex, 1);
          this.currentOrderIndex = Math.max(0, completedOrderIndex - 1);
          if (this.currentOrderIndex >= this.pendingOrders.length && this.pendingOrders.length > 0) {
            this.currentOrderIndex = this.pendingOrders.length - 1;
          }
        } else if (this.pendingOrders.length === 1) {
          this.clearOrder(completedOrderIndex);
        }
        if (this.pendingOrders.length === 0) {
          this.addNewOrder();
        }

        if (this.$refs.appModal) await this.$refs.appModal.show({
          title: 'Thành công',
          message: `Đã tạo hóa đơn ${billCode} thành công!`
        });
      }
      catch (error) {
        console.error('Lỗi khi tạo hóa đơn:', error.response?.data || error.message);
        if (this.$refs.appModal) await this.$refs.appModal.show({
          title: 'Lỗi Tạo Hóa Đơn',
          message: `Không thể lưu hóa đơn. ${error.response?.data?.message || error.response?.data || 'Vui lòng thử lại.'}`
        });
      }
    },

    printInvoice(orderData) {
      console.log("Dữ liệu in hóa đơn:", orderData);
      if (this.$refs.appModal) this.$refs.appModal.show({ title: 'Thông báo', message: 'Đang giả lập mở cửa sổ in Hóa đơn...' });
    },
    printQR(orderData) {
      console.log("Dữ liệu in QR:", orderData);
      if (this.$refs.appModal) this.$refs.appModal.show({ title: 'Thông báo', message: 'Đang giả lập mở cửa sổ in mã QR vận đơn...' });
    },
    openEndShiftModal() { this.modals.showEndShift = true; },
    async confirmEndShift() {
      if (this.$refs.appModal) await this.$refs.appModal.show({ title: 'Thông báo', message: 'Đã kết ca! Đang đăng xuất...' });
      this.sessionSales = { total: 0, orderCount: 0, cash: 0, transfer: 0 };
      this.modals.showEndShift = false;
    }
  },

  async created() {
    console.log("Component created. Fetching initial data...");
    await Promise.all([
      this.fetchCurrentStaff(),
      this.fetchCustomers(),
      this.fetchPaymentMethods(),
      this.fetchVouchers(),
      this.fetchProducts()
    ]);
    console.log("Initial data fetching complete.");

    this.initializeFirstOrder();

    if (this.currentOrder && this.currentOrder.cart.length > 0 && this.vouchers.length > 0) {
      await this.autoApplyVoucher();
    } else if (this.currentOrder && this.currentOrder.cart.length > 0) {
      console.log("Chưa có voucher để auto-apply khi khởi tạo.")
    }
  }
};
</script>

<style>
/* CSS toàn cục (Global) */
@import url('https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,100..700,0..1,-50..200');

:root {
  --primary-color: #007bff;
  --success-color: #5cb85c;
  --danger-color: #d9534f;
  --warning-color: #f0ad4e;
  --light-gray: #f9f9f9;
  --border-color: #dee2e6;
  --text-color: #333;
  --text-secondary: #666;
  --text-muted: #888;
  --base-font-size: 14px;
}

.modal-overlay {
  position: fixed; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center; justify-content: center; z-index: 1000;
  backdrop-filter: blur(2px);
}
.modal-content {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.modal-content.modal-lg { max-width: 700px; }

.modal-content h3 {
  margin: 0;
  padding: 20px 30px;
  font-size: 1.3em;
  font-weight: 600;
  color: var(--text-color);
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}
.modal-content p{
  margin: 10px 0 0 0 ;
  padding: 0 30px;
}

.modal-content h4 {
  font-size: 1.1em;
  font-weight: 600;
  margin-top: 20px;
  margin-bottom: 10px;
}

.form-group {
  margin-bottom: 16px;
}
.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  font-size: 0.95em;
  color: var(--text-secondary);
}
.form-group input, .form-group select {
  width: 100%;
  padding: 12px 14px;
  border-radius: 6px;
  border: 1px solid #ccc;
  font-size: 1em;
  box-sizing: border-box;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.form-group input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(0, 123, 255, 0.2);
}

.modal-actions {
  margin-top: 20px;
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  flex-shrink: 0;
  background-color: #f8f9fa;
  padding: 20px 30px;
  border-top: 1px solid var(--border-color);
}
.modal-actions button {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.95em;
  font-weight: 600;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.modal-actions button .material-symbols-outlined {
  font-size: 1.2em;
  margin-right: 0;
}
.btn-confirm {
  background-color: var(--primary-color);
  color: white;
}
.btn-confirm:hover {
  background-color: #0056b3;
}
.btn-cancel {
  background-color: #e9ecef;
  color: var(--text-color);
  border: 1px solid #ccc;
}
.btn-cancel:hover {
  background-color: #d6d8db;
}

.tab-buttons {
  display: flex;
  margin: 0;
  padding: 0 30px;
  border-bottom: 1px solid var(--border-color);
  background-color: #fdfdfd;
}
.tab-buttons button {
  padding: 14px 10px;
  margin-right: 20px;
  border: none;
  background: transparent;
  font-size: 1em;
  cursor: pointer;
  border-bottom: 3px solid transparent;
  color: var(--text-secondary);
  margin-bottom: -1px;
  font-weight: 500;
}
.tab-buttons button.active {
  font-weight: 600;
  border-bottom-color: var(--primary-color);
  color: var(--primary-color);
}
.modal-content > .payment-details,
.modal-content > div[v-if]:not(.payment-details):not(.shift-summary) {
  padding: 25px 30px;
}


.search-group {
  display: flex;
}
.search-group input {
  width: auto;
  flex: 1;
  border-radius: 6px 0 0 6px;
  border-right: none;
}
.search-group button {
  border-radius: 0 6px 6px 0;
  padding: 12px 20px;
  border: 1px solid var(--primary-color);
  border-left: none;
  box-sizing: border-box;
  color: white;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 0.95em;
  font-weight: 500;
}
.search-group input:focus + button {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(0, 123, 255, 0.2);
}

.customer-result {
  margin-top: 20px;
  font-size: 1em;
  color: var(--text-color);
  background: #f8f9fa;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  padding: 15px 20px;
}
.customer-result p { margin: 8px 0; }
.purchase-history {
  list-style: none; padding: 0; margin-top: 15px;
  max-height: 150px; overflow-y: auto;
  border: 1px solid var(--border-color);
  padding: 15px;
  border-radius: 6px;
  font-size: 0.9em;
  background: #fdfdfd;
}
.purchase-history li { padding: 8px 0; border-bottom: 1px solid #f0f0f0; }
.purchase-history li:last-child { border-bottom: none; }
.purchase-history .order-date { font-weight: bold; }
.purchase-history .order-total { color: var(--danger-color); }
.purchase-history .order-id { font-size: 0.9em; color: var(--text-muted); }
.no-result { text-align: center; color: var(--text-muted); margin-top: 20px; }

/* --- CSS THANH TOÁN --- */
.payment-total {
  padding: 20px 30px;
  background: #f9f9f9;
  font-size: 1.2em;
  display: flex;
  justify-content: space-between;
  border-bottom: 1px solid var(--border-color);
}
.payment-methods {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(100px, 1fr));
  gap: 12px;
  padding: 20px 30px;
}
.payment-methods button {
  padding: 16px 10px;
  font-size: 0.95em;
  font-weight: 500;
  border: 1px solid #ccc;
  border-radius: 8px;
  background: #fcfcfc;
  cursor: pointer;
  text-align: center;
}
.payment-methods button.active,
.payment-methods button:hover {
  background-color: #e9f2ff;
  border-color: var(--primary-color);
  color: var(--primary-color);
}
.loading-payment-methods {
  grid-column: 1 / -1;
  text-align: center;
  color: var(--text-muted);
  padding: 20px;
}
.payment-details {
  padding: 0 20px 20px;
  flex-grow: 1;
  overflow-y: auto;
}
.payment-cash .cash-shortcuts {
  display: flex;
  gap: 8px;
  margin: -8px 0 16px;
}
.payment-cash .cash-shortcuts button {
  flex: 1;
  padding: 8px;
  background: #f1f1f1;
  border: 1px solid #ccc;
  border-radius: 6px;
  cursor: pointer;
}
.payment-cash .cash-shortcuts button:hover {
  background: #e0e0e0;
}

.payment-qr-display {
  text-align: center;
  padding: 10px 0;
}

.payment-qr-display p {
  padding: 0;
  margin: 6px 0;
}

.qr-code-image {
  width: 180px;
  height: 180px;
  margin: 10px auto;
  display: block;
}

.payment-divider {
  margin: 16px auto;
  border: none;
  border-top: 1px dashed #ccc;
  width: 80%;
}

.waiting-text {
  color: var(--warning-color);
  font-weight: 600;
}
.btn-complete-order:disabled {
  background-color: #aaa;
  cursor: not-allowed;
}

/* --- CSS KẾT CA --- */
.modal-content.modal-end-shift {
  max-width: 500px;
}

.shift-summary {
  padding: 10px 30px;
  margin: 20px 30px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background: #fdfdfd;
}
.shift-summary h4 {
  margin-top: 10px;
  text-align: center;
}
.summary-item {
  display: flex;
  justify-content: space-between;
  font-size: 1.05em;
  padding: 8px 0;
}
.summary-item .label {
  color: var(--text-secondary);
}
.summary-item .value {
  font-weight: 600;
}
.summary-item .amount {
  color: var(--success-color);
}
.end-shift-actions {
  justify-content: space-between;
}

/* --- CSS Icons --- */
.material-symbols-outlined {
  font-variation-settings:
    'FILL' 0,
    'wght' 400,
    'GRAD' 0,
    'opsz' 24;
  vertical-align: middle;
  font-size: inherit;
}


/* === 4. THÊM CSS MỚI CHO MODAL VOUCHER (GLOBAL) === */
.voucher-list-container {
  padding: 10px 30px 20px;
  flex-grow: 1;
  overflow-y: auto;
  background: #fdfdfd;
}
.voucher-list {
  list-style: none;
  padding: 0;
  margin: 0;
}
.voucher-item {
  background: #fff;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  margin-bottom: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  border-left: 5px solid var(--primary-color);
}
.voucher-item:hover {
  background-color: #f9f9f9;
  box-shadow: 0 4px 8px rgba(0,0,0,0.05);
  transform: translateY(-2px);
}
.voucher-code {
  font-size: 1.1em;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 8px;
}
.voucher-desc {
  font-size: 0.95em;
  color: var(--text-color);
  margin-bottom: 8px;
}
.voucher-expiry {
  font-size: 0.85em;
  color: var(--text-muted);
}
.no-vouchers {
  text-align: center;
  padding: 30px;
  color: var(--text-muted);
}
/* === KẾT THÚC THAY ĐỔI 4 (GLOBAL) === */

</style>

<style scoped>
/* CSS cục bộ (Scoped) */
.pos-container {
  display: flex;
  height: 100vh;
  font-family: Arial, sans-serif;
  background-color: #f4f7f6;
  font-size: var(--base-font-size);
}

.order-panel {
  flex: 2;
  display: flex;
  flex-direction: column;
  background-color: #ffffff;
  height: 100vh;
  box-shadow: -2px 0 5px rgba(0,0,0,0.05);
}

.order-tabs {
  display: flex;
  flex-shrink: 0;
  background-color: #f1f1f1;
  padding: 8px 8px 0 8px;
  gap: 4px;
}
.order-tab {
  padding: 10px 16px;
  border: none;
  border-radius: 8px 8px 0 0;
  background-color: #e0e0e0;
  cursor: pointer;
  font-weight: 500;
  color: var(--text-secondary);
  transition: background-color 0.2s, color 0.2s;
}
.order-tab.active {
  background-color: #fff;
  color: var(--text-color);
  font-weight: 600;
}
.btn-new-order {
  background: none;
  border: none;
  border-radius: 8px 8px 0 0;
  padding: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--success-color);
}
.btn-new-order .material-symbols-outlined {
  font-size: 1.6em;
  margin: 0;
}
.btn-new-order:hover {
  background-color: #e0e0e0;
}

.order-context {
  display: flex;
  flex-direction: column;
  flex-grow: 1;
  overflow: hidden;
}

.order-context-empty {
  text-align: center;
  padding: 40px;
  color: var(--text-muted);
}

.order-info-group, .customer-info-box {
  padding: 12px 24px;
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
}
.order-info-group {
  display: flex;
  align-items: center;
  gap: 8px;
}
.order-info-group label {
  font-weight: 600;
  color: var(--text-secondary);
  min-width: 60px;
}
.staff-display {
  flex-grow: 1;
  border: none;
  background: #f9f9f9;
  padding: 8px 12px;
  border-radius: 6px;
  font-weight: 500;
  cursor: default;
}

.customer-info-box {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fdfdfd;
}
.customer-details {
  font-size: 0.95em;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex-grow: 1;
  margin-right: 10px;
}
.customer-details strong{
  color: var(--text-color);
}
.customer-details span {
  color: var(--text-secondary);
  margin-left: 8px;
}

.btn-find-customer {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  background-color: #e9f2ff;
  color: var(--primary-color);
  border: 1px solid #b3d1ff;
  border-radius: 6px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s;
  white-space: nowrap;
  flex-shrink: 0;
}
.btn-find-customer .material-symbols-outlined {
  font-size: 1.2em;
  margin-right: 4px;
}
.btn-find-customer:hover {
  background-color: #dbe9ff;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 24px;
  background: #f9f9f9;
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
}
.cart-header h4 {
  margin: 0;
  font-size: 1.1em;
}
.btn-sort {
  background: none;
  border: none;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--text-secondary);
  font-weight: 500;
}
.btn-sort .material-symbols-outlined {
  font-size: 1.2em;
  margin-right: 2px;
}
.btn-sort:hover {
  color: var(--text-color);
}

.cart-table {
  width: 100%;
  border-collapse: collapse;
  flex-grow: 1;
  display: block;
  overflow-y: auto;
}
.cart-table thead, .cart-table tbody tr {
  display: table;
  width: 100%;
  table-layout: fixed;
}
.cart-table thead {
  background-color: #fcfcfc;
  position: sticky;
  top: 0;
  z-index: 1;
}
.cart-table tbody {
  display: block;
  width: 100%;
}
.cart-table th, .cart-table td {
  padding: 10px 12px;
  text-align: left;
  border-bottom: 1px solid var(--border-color);
  font-size: 0.95em;
  vertical-align: middle;
}
.cart-table th {
  font-weight: 600;
  color: var(--text-secondary);
  font-size: 0.9em;
  text-transform: uppercase;
  padding-top: 10px;
  padding-bottom: 10px;
}
.cart-item-variant {
  display: block;
  font-size: 0.9em;
  color: var(--text-muted);
}

.cell-center { text-align: center; }
.cell-right { text-align: right; }

.col-stt { width: 8%; }
.col-name { width: 32%; }
.col-qty { width: 20%; }
.col-price { width: 15%; }
.col-total { width: 15%; }
.col-action { width: 10%; }

.icon-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: var(--text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 4px;
  border-radius: 50%;
  transition: background-color 0.2s, color 0.2s;
}
.icon-btn .material-symbols-outlined { font-size: 1.25rem; margin: 0; }
.icon-btn:hover {
  background-color: #f1f1f1;
  color: var(--text-color);
}
.btn-delete-item:hover {
  background-color: #ffebee;
  color: var(--danger-color);
}
.item-controls {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.item-quantity {
  font-weight: 600;
  min-width: 20px;
  text-align: center;
}

.cart-empty {
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
  font-style: italic;
}

.summary-section {
  flex-shrink: 0;
  background: #fdfdfd;
  border-top: 1px solid var(--border-color);
  padding: 16px 24px;
}

.voucher-section {
  display: flex;
  align-items: center;
  gap: 6px; /* Giảm gap để vừa 3 nút */
  margin-bottom: 16px;
}
.voucher-icon {
  color: var(--text-secondary);
  font-size: 1.3em;
}
.voucher-input {
  flex-grow: 1;
  padding: 10px 12px;
  border: 1px solid #ccc;
  border-radius: 6px;
}

/* === 4. THÊM CSS MỚI CHO NÚT (SCOPED) === */
.btn-list-voucher {
  padding: 8px; /* Chỉ icon, không cần text */
  background-color: #f0f0f0;
  border: 1px solid #ccc;
  border-radius: 6px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 500;
  transition: background-color 0.2s;
  color: var(--primary-color);
  flex-shrink: 0; /* Ngăn nút bị co lại */
}
.btn-list-voucher .material-symbols-outlined {
  font-size: 1.2em;
  margin: 0;
}
.btn-list-voucher:hover {
  background-color: #e0e0e0;
}
/* === KẾT THÚC THAY ĐỔI 4 (SCOPED) === */


.btn-auto-voucher {
  padding: 8px 12px;
  background-color: #f0f0f0;
  border: 1px solid #ccc;
  border-radius: 6px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-weight: 500;
  transition: background-color 0.2s;
  flex-shrink: 0; /* Ngăn nút bị co lại */
}
.btn-auto-voucher .material-symbols-outlined {
  font-size: 1.2em;
  margin-right: 2px;
}
.btn-auto-voucher:hover {
  background-color: #e0e0e0;
}

.order-summary .summary-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 1em;
}
.order-summary .summary-row span:first-child {
  color: var(--text-secondary);
}
.order-summary .summary-row span:last-child {
  font-weight: 600;
}
.order-summary .summary-row.discount span:last-child {
  color: var(--success-color);
}
.order-summary .summary-row.total {
  font-size: 1.25em;
  font-weight: 700;
  border-top: 1px dashed #ccc;
  padding-top: 10px;
  margin-top: 6px;
}
.order-summary .summary-row.total span:last-child {
  color: var(--danger-color);
}

.order-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid var(--border-color);
  background: #f8f9fa;
  flex-shrink: 0;
}

.order-actions button {
  padding: 14px;
  font-size: 1.05em;
  font-weight: 600;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: opacity 0.2s, background-color 0.2s;
}
.order-actions button .material-symbols-outlined {
  font-size: 1.3em;
  margin-right: 4px;
}

.btn-checkout {
  background-color: var(--primary-color);
  color: white;
}
.btn-checkout:disabled {
  background-color: #b0cfff;
  cursor: not-allowed;
  opacity: 0.7;
}
.btn-checkout:not(:disabled):hover {
  background-color: #0056b3;
}


.btn-clear {
  background-color: #f1f1f1;
  color: var(--danger-color);
  border: 1px solid #f1f1f1;
}
.btn-clear:hover {
  background-color: #ffebee;
  border-color: #ffcdd2;
}
</style>
