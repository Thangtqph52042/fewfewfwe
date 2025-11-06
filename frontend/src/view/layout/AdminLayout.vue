<template>
  <div id="admin-layout" :class="{ 'sidebar-closed': isClosed }">
    <nav :class="['sidebar', { close: isClosed }]" id="sidebar">
      <ul>
        <li>
          <span class="logo">Chatt</span>
          <button @click="toggleSidebar" id="toggle-btn" :class="{ rotate: isClosed }">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#1f1f1f"><path d="M120-240v-80h720v80H120Zm0-200v-80h720v80H120Zm0-200v-80h720v80H120Z"/></svg>
          </button>
        </li>

        <li>
          <router-link :to="{ name: 'AdminRoot' }" class="nav-link">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#e8eaed">
              <path
                d="M240-200h120v-200q0-17 11.5-28.5T400-440h160q17 0 28.5 11.5T600-400v200h120v-360L480-740 240-560v360Zm-80 0v-360q0-19 8.5-36t23.5-28l240-180q21-16 48-16t48 16l240 180q15 11 23.5 28t8.5 36v360q0 33-23.5 56.5T720-120H560q-17 0-28.5-11.5T520-160v-200h-80v200q0 17-11.5 28.5T400-120H240q-33 0-56.5-23.5T160-200Zm320-270Z"
              />
            </svg>
            <span>Bảng điều khiển</span>
          </router-link>
        </li>

        <li>
          <router-link :to="{ name: 'PosSystem' }" class="nav-link">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#e8eaed">
              <path
                d="M520-640v-160q0-17 11.5-28.5T560-840h240q17 0 28.5 11.5T840-800v160q0 17-11.5 28.5T800-600H560q-17 0-28.5-11.5T520-640ZM120-480v-320q0-17 11.5-28.5T160-840h240q17 0 28.5 11.5T440-800v320q0 17-11.5 28.5T400-440H160q-17 0-28.5-11.5T120-480Zm400 320v-320q0-17 11.5-28.5T560-520h240q17 0 28.5 11.5T840-480v320q0 17-11.5 28.5T800-120H560q-17 0-28.5-11.5T520-160Zm-400 0v-160q0-17 11.5-28.5T160-360h240q17 0 28.5 11.5T440-320v160q0 17-11.5 28.5T400-120H160q-17 0-28.5-11.5T120-160Zm80-360h160v-240H200v240Zm400 320h160v-240H600v240Zm0-480h160v-80H600v80ZM200-200h160v-80H200v80Zm160-320Zm240-160Zm0 240ZM360-280Z"
              />
            </svg>
            <span>Bán hàng tại quầy</span>
          </router-link>
        </li>

        <li v-for="(menu, index) in menus" :key="index">
          <button @click="toggleSubMenu(index)" class="dropdown-btn" :class="{ rotate: menu.show }">
            <span v-html="menu.icon"></span>
            <span>{{ menu.title }}</span>
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#e8eaed">
              <path
                d="M480-361q-8 0-15-2.5t-13-8.5L268-556q-11-11-11-28t11-28q11-11 28-11t28 11l156 156 156-156q11-11 28-11t28 11q11 11 11 28t-11 28L508-372q-6 6-13 8.5t-15 2.5Z"
              />
            </svg>
          </button>
          <ul class="sub-menu" :class="{ show: menu.show }">
            <div>
              <li v-for="(item, i) in menu.items" :key="i">
                <router-link :to="{ name: item.routeName }">
                  {{ item.name }}
                </router-link>
              </li>
            </div>
          </ul>
        </li>

        <li>
          <router-link to="/admin/statistics"  class="nav-link">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#1f1f1f"><path d="M320-414v-306h120v306l-60-56-60 56Zm200 60v-526h120v406L520-354ZM120-216v-344h120v224L120-216Zm0 98 258-258 142 122 224-224h-64v-80h200v200h-80v-64L524-146 382-268 232-118H120Z"/></svg>
            <span>Thống kê</span>
          </router-link>
        </li>

        <li>
          <button @click="confirmLogout" class="nav-link logout-btn">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#e8eaed">
              <path
                d="M480-480q-66 0-113-47t-47-113q0-66 47-113t113-47q66 0 113 47t47 113q0 66-47 113t-113 47ZM160-240v-32q0-34 17.5-62.5T224-378q62-31 126-46.5T480-440q66 0 130 15.5T736-378q29 15 46.5 43.5T800-272v32q0 33-23.5 56.5T720-160H240q-33 0-56.5-23.5T160-240Z"
              />
            </svg>
            <span>Đăng xuất</span>
          </button>
        </li>
      </ul>
    </nav>

    <main>
      <header class="topbar">
        <div class="topbar-left">

        </div>
        <div class="topbar-right">
          <div class="notification-bell">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#1f1f1f"><path d="M160-200v-80h80v-280q0-83 50-147.5T420-792v-28q0-25 17.5-42.5T480-880q25 0 42.5 17.5T540-820v28q80 20 130 84.5T720-560v280h80v80H160Zm320-300Zm0 420q-33 0-56.5-23.5T400-160h160q0 33-23.5 56.5T480-80ZM320-280h320v-280q0-66-47-113t-113-47q-66 0-113 47t-47 113v280Z"/></svg>
            <span class="notification-dot"></span>
          </div>

          <div class="user-profile">
            <img src="@/assets/images/Avatar/av1.jpg" alt="User Avatar">
            <div class="user-info">
              <span>Chung</span>
              <small>Administrator</small>
            </div>
          </div>
        </div>
      </header>
      <router-view />
    </main>

    <AppModal ref="appModal" />
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import AppModal from "@/components/AppModal.vue";

const router = useRouter();
const appModal = ref(null);
const isClosed = ref(false);

const menus = ref([
  {
    title: "Quản lý sản phẩm",
    show: false,
    icon: `<svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#fff"><path d="M200-80q-33 0-56.5-23.5T120-160v-480q0-33 23.5-56.5T200-720h80q0-83 58.5-141.5T480-920q83 0 141.5 58.5T680-720h80q33 0 56.5 23.5T840-640v480q0 33-23.5 56.5T760-80H200Zm0-80h560v-480H200v480Zm280-240q83 0 141.5-58.5T680-600h-80q0 50-35 85t-85 35q-50 0-85-35t-35-85h-80q0 83 58.5 141.5T480-400ZM360-720h240q0-50-35-85t-85-35q-50 0-85 35t-35 85ZM200-160v-480 480Z"/></svg>`,
    items: [
      { name: "Danh sách sản phẩm", routeName: 'ProductList' },
      { name: "Thương hiệu", routeName: 'BrandList' },
      { name: "Màu sắc", routeName: 'ColorList' },
      { name: "Chất liệu", routeName: 'MaterialList' },
      { name: "Kích cỡ", routeName: 'SizeList' },
      { name: "Loại", routeName: 'CategoryList' },
    ],
  },
  {
    title: "Quản lý đơn hàng",
    show: false,
    icon: `<svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#e8eaed">
      <path d="M560-320h80v-80h80v-80h-80v-80h-80v80h-80v80h80v80ZM160-160q-33 0-56.5-23.5T80-240v-480q0-33
      23.5-56.5T160-800h240l80 80h320q33 0 56.5 23.5T880-640v400q0 33-23.5 56.5T800-160H160Z"/>
    </svg>`,
    items: [
      { name: "Danh sách đơn hàng", routeName: 'BillList'},
    ],
  },
  {
    title: "Quản lý người dùng",
    show: false,
    icon: `<svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#fff"><path d="M40-160v-112q0-34 17.5-62.5T104-378q62-31 126-46.5T360-440q66 0 130 15.5T616-378q29 15 46.5 43.5T680-272v112H40Zm720 0v-120q0-44-24.5-84.5T666-434q51 6 96 20.5t84 35.5q36 20 55 44.5t19 53.5v120H760ZM360-480q-66 0-113-47t-47-113q0-66 47-113t113-47q66 0 113 47t47 113q0 66-47 113t-113 47Zm400-160q0 66-47 113t-113 47q-11 0-28-2.5t-28-5.5q27-32 41.5-71t14.5-81q0-42-14.5-81T544-792q14-5 28-6.5t28-1.5q66 0 113 47t47 113ZM120-240h480v-32q0-11-5.5-20T580-306q-54-27-109-40.5T360-360q-56 0-111 13.5T140-306q-9 5-14.5 14t-5.5 20v32Zm240-320q33 0 56.5-23.5T440-640q0-33-23.5-56.5T360-720q-33 0-56.5 23.5T280-640q0 33 23.5 56.5T360-560Zm0 320Zm0-400Z"/></svg>`,
    items: [
      { name: "Danh sách khách hàng", routeName: 'CustomerList'},
      { name: "Danh sách nhân viên", routeName: 'StaffList'},
    ],
  },
  {
    title: "Khuyến mãi",
    show: false,
    icon: `<svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#FFFFFF"><path d="M222-200 80-342l56-56 85 85 170-170 56 57-225 226Zm0-320L80-662l56-56 85 85 170-170 56 57-225 226Zm298 240v-80h360v80H520Zm0-320v-80h360v80H520Z"/></svg>`,
    items: [
      { name: "Quản lý mã giảm giá", routeName: 'VoucherList' },
      { name: "Quản lý chương trình khuyến mãi", routeName: 'PromotionList' },
    ],
  }
]);

const toggleSidebar = () => {
  isClosed.value = !isClosed.value;
  closeAllSubMenus();
};

const toggleSubMenu = (index) => {
  menus.value.forEach((menu, i) => {
    if (i !== index) menu.show = false;
  });
  menus.value[index].show = !menus.value[index].show;
  if (isClosed.value) isClosed.value = false;
};

const closeAllSubMenus = () => {
  menus.value.forEach((m) => (m.show = false));
};

const confirmLogout = async () => {
  if (!appModal.value) return;

  const confirmed = await appModal.value.show({
    title: 'Xác nhận Đăng xuất',
    message: 'Bạn có chắc chắn muốn đăng xuất?',
    isConfirm: true
  });

  if (confirmed) {
    localStorage.removeItem('authToken');
    localStorage.removeItem('user');
    router.push({ name: 'Login' });
  }
};
</script>

<style>
:root {
  --base-clr: #11121a;
  --line-clr: #42434a;
  --hover-clr: #222533;
  --text-clr: #e6e6ef;
  --accent-clr: #5e63ff;
  --secondary-text-clr: #b0b3c1;
}
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: "Roboto", sans-serif;
  font-optical-sizing: auto;
  line-height: 0.8rem;
  font-style: normal;
  font-size:14px;
}
</style>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Great+Vibes&family=Roboto:ital,wght@0,100..900;1,100..900&display=swap');

body {
  min-height: 100vh;
  min-height: 100dvh;
  background-color: var(--base-clr);
  color: var(--text-clr);
  display: grid;
  grid-template-columns: auto 1fr;
}

#admin-layout {
  display: grid;
  grid-template-columns: 300px 1fr;
  transition: grid-template-columns 300ms ease-in-out;
  margin: 0;
  padding: 0;
}
#admin-layout.sidebar-closed {
  grid-template-columns: 60px 1fr;
}

#sidebar {
  height: 100vh;
  width: 300px;
  padding: 5px 1em;
  background-color: var(--base-clr);
  border-right: 1px solid var(--line-clr);
  position: sticky;
  top: 0;
  align-self: start;
  transition: 300ms ease-in-out;
  overflow: hidden;
  text-wrap: nowrap;
}

#sidebar.close {
  padding: 5px;
  width: 60px;
}

#sidebar ul {
  list-style: none;
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 0;
}

#sidebar ul .logo{
  font-family: "Great Vibes", cursive;
  font-weight: 300;
  font-style: normal;
  font-size: 26px;
}
#sidebar > ul > li:first-child {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

#sidebar > ul > li:first-child .logo {
  font-weight: 600;
}

#sidebar > ul > li:last-child {
  margin-top: auto;
  padding-top: 1rem;
  border-top: 1px solid var(--line-clr);
}

#sidebar.close > ul > li:last-child {
  border-top: none;
  padding-top: 0;
  margin-bottom: 0.5rem;
}


#sidebar a,
#sidebar .dropdown-btn,
#sidebar .logo,
.logout-btn {
  border-radius: 0.5em;
  padding: 0.85em;
  text-decoration: none;
  color: var(--text-clr);
  display: flex;
  align-items: center;
  gap: 1em;
}

.logout-btn {
  width: 100%;
  background: none;
  border: none;
  cursor: pointer;
  font: inherit;
  font-size: 14px;
}

.dropdown-btn {
  width: 100%;
  text-align: left;
  background: none;
  border: none;
  font: inherit;
  cursor: pointer;
}

#sidebar svg {
  flex-shrink: 0;
  fill: var(--text-clr);
}

#sidebar a span,
#sidebar .dropdown-btn span {
  flex-grow: 1;
}

#sidebar a:hover,
#sidebar .dropdown-btn:hover,
#sidebar .router-link-exact-active,
#sidebar .logout-btn:hover {
  background-color: var(--hover-clr);
}

#sidebar .router-link-exact-active {
  color: var(--accent-clr);
}

#sidebar .router-link-exact-active svg {
  fill: var(--accent-clr);
}

#sidebar .logout-btn:hover {
  color: var(--text-clr);
}
#sidebar .logout-btn.router-link-exact-active svg {
  fill: var(--accent-clr);
}


#sidebar .sub-menu {
  display: grid;
  grid-template-rows: 0fr;
  transition: 300ms ease-in-out;
}

#sidebar .sub-menu > div {
  overflow: hidden;
}

#sidebar .sub-menu.show {
  grid-template-rows: 1fr;
}

.dropdown-btn svg {
  transition: 200ms ease;
}

.rotate svg:last-child {
  rotate: 180deg;
}

#sidebar .sub-menu a {
  padding-left: 2em;
}

#toggle-btn {
  margin-left: auto;
  padding: 1em;
  border: none;
  border-radius: 0.5em;
  background: none;
  cursor: pointer;
}

#toggle-btn svg {
  transition: rotate 150ms ease;
}

#toggle-btn:hover {
  background-color: var(--hover-clr);
}

main {
  padding: 0;
  background-color: #f5f5f5;
  min-height: 100vh;
  box-sizing: border-box;
  overflow-x: hidden;
}

main p {
  color: var(--secondary-text-clr);
  margin-top: 5px;
  margin-bottom: 15px;
}

.container {
  border: 1px solid var(--line-clr);
  border-radius: 1em;
  margin-bottom: 20px;
  padding: min(3em, 15%);
}

.container h2,
.container p {
  margin-top: 1em;
}

@media (max-width: 800px) {
  body {
    grid-template-columns: 1fr;
  }

  main {
    padding: 2em 1em 60px 1em;
  }

  .container {
    border: none;
    padding: 0;
  }

  #sidebar {
    height: 60px;
    width: 100%;
    border-right: none;
    border-top: 1px solid var(--line-clr);
    padding: 0;
    position: fixed;
    bottom: 0;
    top: unset;
  }

  #sidebar > ul {
    padding: 0;
    display: grid;
    grid-auto-columns: 60px;
    grid-auto-flow: column;
    align-items: center;
    overflow-x: scroll;
    height: 100%;
  }

  #sidebar > ul > li:last-child {
    margin-top: 0;
    border-top: none;
    padding-top: 0;
    margin-bottom: 0;
  }

  #sidebar ul li {
    height: 100%;
  }

  #sidebar ul a,
  #sidebar ul .dropdown-btn {
    width: 60px;
    height: 60px;
    padding: 0;
    border-radius: 0;
    justify-content: center;
  }

  #sidebar ul li span,
  #sidebar ul li:first-child,
  #sidebar .dropdown-btn svg:last-child {
    display: none;
  }

  #sidebar ul li .sub-menu.show {
    position: fixed;
    bottom: 60px;
    left: 0;
    height: 60px;
    width: 100%;
    background-color: var(--hover-clr);
    border-top: 1px solid var(--line-clr);
    display: flex;
    justify-content: center;
  }

  #sidebar ul li .sub-menu.show > div {
    overflow-x: auto;
  }

  #sidebar ul li .sub-menu.show li {
    display: inline-flex;
  }

  #sidebar ul li .sub-menu.show a {
    box-sizing: border-box;
    padding: 1em;
    width: auto;
    justify-content: center;
  }
}

.topbar {
  position: sticky;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
  border-bottom: 1px solid #e0e0e0;
  padding: 10px 25px;
  margin: 0;
  width: 100%;
  box-sizing: border-box;
}

.topbar-left, .topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
main {
  padding-top: 0 !important;
}

.hamburger-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.title-group h1 {
  font-size: 22px;
  color: #333;
  margin: 0;
  line-height: 1;
}

.title-group p {
  font-size: 14px;
  color: #757575;
  margin: 4px 0 0;
}

.search-wrapper {
  display: flex;
  align-items: center;
  background-color: #f5f5f5;
  padding: 8px 12px;
  border-radius: 8px;
  height: 35px;
}

.search-wrapper input {
  border: none;
  background: none;
  outline: none;
  margin-left: 8px;
  color: #333;
  width: 350px;
}

.new-btn {
  background: #fff;
  border: 1px solid #757575;
  padding: 7px 7px;
  border-radius: 50%;
  cursor: pointer;
  font-weight: bold;
}

.notification-bell {
  position: relative;
  cursor: pointer;
}

.notification-dot {
  position: absolute;
  top: 0;
  right: 0;
  width: 8px;
  height: 8px;
  background-color: #f44336;
  border-radius: 50%;
  border: 2px solid white;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-profile img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.user-info span {
  display: block;
  font-weight: bold;
  color: #333;
  font-size: 14px;
}

.user-info small {
  color: #757575;
  font-size: 12px;
}

#sidebar .nav-link > svg:first-child,
#sidebar .dropdown-btn > span:first-child {
  min-width: 24px;
  max-width: 24px;

  display: inline-flex;
  justify-content: center;
  align-items: center;
}
#sidebar.close .logo {
  display: none;
}
#sidebar.close > ul > li:first-child {
  justify-content: center;
}
#sidebar.close a span,
#sidebar.close .dropdown-btn span:nth-of-type(2),
#sidebar.close .dropdown-btn svg:last-child {
  display: none;
}

#sidebar.close .nav-link,
#sidebar.close .dropdown-btn {
  justify-content: center;
}

#sidebar .router-link-exact-active {
  color: var(--accent-clr);
}

#sidebar .router-link-exact-active svg {
  fill: var(--accent-clr);
}
</style>
