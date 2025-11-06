import { createRouter, createWebHistory } from 'vue-router'

// Import các layout và view của bạn
import AdminDashboardLayout from '@/view/layout/AdminLayout.vue'
import BillList from '@/view/dashboard/bill/BillList.vue'
import BillDetail from '@/view/dashboard/bill/BillDetail.vue'
import Control from '@/view/dashboard/control/Control.vue'
import ProductList from '@/view/dashboard/product/ProductList.vue'
import ProductEdit from '@/view/dashboard/product/ProductEdit.vue'
import ProductAdd from '@/view/dashboard/product/ProductAdd.vue'
import ProductDetailList from '@/view/dashboard/product-detail/ProductDetailList.vue'
import ProductDetailEdit from '@/view/dashboard/product-detail/ProductDetailEdit.vue'
import ProductDetailAdd from '@/view/dashboard/product-detail/ProductDetailAdd.vue'
import ComingSoon from '@/view/dashboard/ComingSoon.vue'
import ColorList from '@/view/dashboard/color/ColorList.vue'
import ColorAdd from '@/view/dashboard/color/ColorAdd.vue'
import ColorEdit from '@/view/dashboard/color/ColorEdit.vue'
import MaterialList from '@/view/dashboard/material/MaterialList.vue'
import MaterialAdd from '@/view/dashboard/material/MaterialAdd.vue'
import MaterialEdit from '@/view/dashboard/material/MaterialEdit.vue'
import SizeList from '@/view/dashboard/size/SizeList.vue'
import SizeAdd from '@/view/dashboard/size/SizeAdd.vue'
import SizeEdit from '@/view/dashboard/size/SizeEdit.vue'
import CategoryList from '@/view/dashboard/category/CategoryList.vue'
import CategoryAdd from '@/view/dashboard/category/CategoryAdd.vue'
import CategoryEdit from '@/view/dashboard/category/CategoryEdit.vue'
import BrandList from '@/view/dashboard/brand/BrandList.vue'
import BrandEdit from '@/view/dashboard/brand/BrandEdit.vue'
import BrandAdd from '@/view/dashboard/brand/BrandAdd.vue'
import PromotionList from '@/view/dashboard/promotion/PromotionList.vue'
import PromotionAdd from '@/view/dashboard/promotion/PromotionAdd.vue'
import PromotionEdit from '@/view/dashboard/promotion/PromotionEdit.vue'
import StaffList from '@/view/dashboard/staff/StaffList.vue'
import VoucherList from '@/view/dashboard/voucher/VoucherList.vue'
import PosSystem from '@/view/dashboard/possystem/PosSystem.vue'
import CustomerList from '@/view/dashboard/customer/CustomerList.vue'
import Statis from '@/view/dashboard/statis/Statis.vue' // Trang Dashboard
import Login from '@/view/dashboard/login/Login.vue' // Trang Login
import ForgotPassword from '@/view/dashboard/login/ForgotPassword.vue' // Trang Quên MK
import CategoriesHomePage from '@/view/layout/CategoriesHome.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
   {
        path: '/categories-home-page',
        name: 'CategoriesHome',
        component: CategoriesHomePage,
      },
    {
      path: '/login',
      name: 'Login',
      component: Login,
    },
    {
      path: '/forgot-password',
      name: 'ForgotPassword',
      component: ForgotPassword,
    },
    // Chuyển hướng trang gốc (/) về login
    {
      path: '/',
      redirect: '/login'
    },

    // --- CÁC ROUTE ADMIN (CẦN ĐĂNG NHẬP) ---
    {
      path: '/admin',
      component: AdminDashboardLayout,
      meta: { requiresAuth: true }, // <-- 1. ĐÁNH DẤU ROUTE NÀY CẦN ĐĂNG NHẬP
      children: [
        // Sửa: Trang chủ admin là Bảng điều khiển (Statis)
        { path: '', name: 'AdminRoot', component: Control },
        { path: 'dashboard', name: 'Control', component: Control },

        { path: 'product-list', name: 'ProductList', component: ProductList, },
        { path: 'product-edit/:id', name: 'ProductEdit', component: ProductEdit, props: true },
        { path: 'product-add', name: 'ProductAdd', component: ProductAdd },

        { path: 'product-detail-list/:id', name: 'ProductDetailList', component: ProductDetailList, props: true},
        { path: 'product-detail-edit/:id', name: 'ProductDetailEdit', component: ProductDetailEdit, props: true },
        { path: 'product-detail-add/:id', name: 'ProductDetailAdd', component: ProductDetailAdd, props: true  },

        { path: 'category-list', name: 'CategoryList', component: CategoryList },
        { path: 'category-add', name: 'CategoryAdd', component: CategoryAdd },
        { path: 'category-edit/:id', name: 'CategoryEdit', component: CategoryEdit, props: true },


        { path: 'brand-list', name: 'BrandList', component: BrandList },
        { path: 'brand-add', name: 'BrandAdd', component: BrandAdd },
        { path: 'brand-edit/:id', name: 'BrandEdit', component: BrandEdit, props: true},

        { path: 'color-list', name: 'ColorList', component: ColorList },
        { path: 'color-add', name: 'ColorAdd', component: ColorAdd },
        { path: 'color-edit/:id', name: 'ColorEdit', component: ColorEdit, props: true},

        { path: 'size-list', name: 'SizeList', component: SizeList },
        { path: 'size-add', name: 'SizeAdd', component: SizeAdd },
        { path: 'size-edit/:id', name: 'SizeEdit', component: SizeEdit, props: true},

        { path: 'material-list', name: 'MaterialList', component: MaterialList },
        { path: 'material-add', name: 'MaterialAdd', component: MaterialAdd },
        { path: 'material-edit/:id', name: 'MaterialEdit', component: MaterialEdit, props: true},

        { path: 'bill-list', name: 'BillList', component: BillList },
        { path: 'bill-detail/:id', name: 'BillDetail', component: BillDetail, props: true },

        { path: 'customer-list', name: 'CustomerList', component: CustomerList },

        { path: 'promotion-list', name: 'PromotionList', component: PromotionList },
        { path: 'promotion-add', name: 'PromotionAdd', component: PromotionAdd },
        { path: 'promotion-edit/:id', name: 'PromotionEdit', component: PromotionEdit, props: true},

        { path: 'voucher-list', name: 'VoucherList', component: VoucherList },
        { path: 'staff-list', name: 'StaffList', component: StaffList },

        { path: 'statistics', name: 'Statis', component: Statis },
        { path: 'control', name: 'Control', component: Control },
        { path: 'possystem', name: 'PosSystem', component: PosSystem },
      ],
    },
  ],
})

// --- 2. THÊM BỘ BẢO VỆ (NAVIGATION GUARD) ---
router.beforeEach((to, from, next) => {
  // Lấy token từ localStorage (hoặc nơi bạn lưu trữ)
  const isAuthenticated = !!localStorage.getItem('authToken');

  // 1. Kiểm tra xem route sắp tới CÓ CẦN đăng nhập không
  if (to.meta.requiresAuth) {

    if (isAuthenticated) {
      // 1a. Nếu CẦN đăng nhập VÀ ĐÃ đăng nhập -> cho phép đi tiếp
      next();
    } else {
      // 1b. Nếu CẦN đăng nhập MÀ CHƯA đăng nhập -> đá về trang Login
      next({ name: 'Login' });
    }

  } else {
    // 2. (Tùy chọn) Nếu KHÔNG CẦN đăng nhập (ví dụ trang Login)
    //    nhưng người dùng ĐÃ đăng nhập -> đá về trang Dashboard
    if (isAuthenticated && (to.name === 'Login' || to.name === 'ForgotPassword')) {
      next({ name: 'AdminRoot' });
    } else {
      // 2b. Cho phép đi tiếp (vào trang Login, ForgotPassword...)
      next();
    }
  }
});

export default router
