import { createRouter, createWebHistory } from 'vue-router'
import { projectName } from '../../config/config.default.js'

/* 三端首页 / 登录页映射，守卫与登录成功回跳都用这里 */
export const HOME_BY_ROLE = {
  ROLE_USER: '/front/home',
  ROLE_SELLER: '/seller/home',
  ROLE_ADMIN: '/admin/home',
}

export const LOGIN_BY_ROLE = {
  ROLE_USER: '/login',
  ROLE_SELLER: '/seller/login',
  ROLE_ADMIN: '/admin/login',
}

const AUTH_PAGES = ['/login', '/register', '/seller/login', '/admin/login']

// /login 未设置 meta.role，约定它是买家登录页
const LOGIN_PAGE_ROLE = { '/login': 'ROLE_USER' }

function readAccount() {
  try {
    return JSON.parse(localStorage.getItem('account') || 'null')
  } catch (e) {
    return null
  }
}

const routes = [
  { path: '/', redirect: '/front/home' },

  {
    path: '/login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' },
  },
  {
    path: '/seller/login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '商家登录', role: 'ROLE_SELLER' },
  },
  {
    path: '/admin/login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '管理员登录', role: 'ROLE_ADMIN' },
  },
  {
    path: '/register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' },
  },

  /* ---------------- 买家端 ---------------- */
  {
    path: '/front',
    component: () => import('@/views/Front.vue'),
    meta: { role: 'ROLE_USER' },
    children: [
      { path: '', redirect: '/front/home' },
      { path: 'home', component: () => import('@/views/front/Home.vue'), meta: { title: '首页' } },
      { path: 'goods', component: () => import('@/views/front/Search.vue'), meta: { title: '商品列表' } },
      { path: 'goods/:id', component: () => import('@/views/front/GoodsDetail.vue'), meta: { title: '商品详情' } },
      { path: 'cart', component: () => import('@/views/front/Cart.vue'), meta: { title: '购物车' } },
      { path: 'order/confirm', component: () => import('@/views/front/Confirm.vue'), meta: { title: '确认订单' } },
      { path: 'order/pay/:id', component: () => import('@/views/front/Pay.vue'), meta: { title: '收银台' } },
      { path: 'user/orders', component: () => import('@/views/front/Orders.vue'), meta: { title: '我的订单' } },
      { path: 'user/orders/:id', component: () => import('@/views/front/OrderDetail.vue'), meta: { title: '订单详情' } },
      { path: 'user/address', component: () => import('@/views/front/Address.vue'), meta: { title: '收货地址' } },
      { path: 'user/coupons', component: () => import('@/views/front/Coupons.vue'), meta: { title: '我的优惠券' } },
      { path: 'user/notices', component: () => import('@/views/front/Message.vue'), meta: { title: '消息中心' } },
      { path: 'seller/:id', component: () => import('@/views/front/SellerHome.vue'), meta: { title: '商家主页' } },
      { path: 'chat', component: () => import('@/views/front/Chat.vue'), meta: { title: '在线客服' } },
      { path: 'person', component: () => import('@/views/front/Person.vue'), meta: { title: '个人中心' } },
      { path: 'password', component: () => import('@/views/front/Password.vue'), meta: { title: '修改密码' } },
    ],
  },

  /* ---------------- 商家端 ---------------- */
  {
    path: '/seller',
    component: () => import('@/views/SellerLayout.vue'),
    meta: { role: 'ROLE_SELLER' },
    children: [
      { path: '', redirect: '/seller/home' },
      { path: 'home', component: () => import('@/views/seller/Home.vue'), meta: { title: '工作台' } },
      { path: 'goods', component: () => import('@/views/seller/Goods.vue'), meta: { title: '商品管理' } },
      { path: 'goods/edit', component: () => import('@/views/seller/GoodsEdit.vue'), meta: { title: '发布商品' } },
      { path: 'orders', component: () => import('@/views/seller/Orders.vue'), meta: { title: '订单管理' } },
      { path: 'reviews', component: () => import('@/views/seller/Reviews.vue'), meta: { title: '评价管理' } },
      { path: 'notices', component: () => import('@/views/front/Message.vue'), meta: { title: '消息中心' } },
      { path: 'chat', component: () => import('@/views/front/Chat.vue'), meta: { title: '客服会话' } },
      { path: 'profile', component: () => import('@/views/seller/Profile.vue'), meta: { title: '店铺设置' } },
      { path: 'password', component: () => import('@/views/front/Password.vue'), meta: { title: '修改密码' } },
    ],
  },

  /* ---------------- 管理端 ---------------- */
  {
    path: '/admin',
    component: () => import('@/views/Back.vue'),
    meta: { role: 'ROLE_ADMIN' },
    children: [
      { path: '', redirect: '/admin/home' },
      { path: 'home', component: () => import('@/views/back/Home.vue'), meta: { title: '数据看板' } },
      { path: 'user', component: () => import('@/views/back/User.vue'), meta: { title: '用户管理' } },
      { path: 'seller', component: () => import('@/views/back/Seller.vue'), meta: { title: '商家管理' } },
      { path: 'admin', component: () => import('@/views/back/Admin.vue'), meta: { title: '管理员管理' } },
      { path: 'goods', component: () => import('@/views/back/Goods.vue'), meta: { title: '商品管理' } },
      { path: 'orders', component: () => import('@/views/back/Orders.vue'), meta: { title: '订单管理' } },
      { path: 'orderLog', component: () => import('@/views/back/OrderLog.vue'), meta: { title: '操作日志' } },
      { path: 'type', component: () => import('@/views/back/Type.vue'), meta: { title: '分类管理' } },
      { path: 'banner', component: () => import('@/views/back/Banner.vue'), meta: { title: '轮播管理' } },
      { path: 'notice', component: () => import('@/views/back/Notice.vue'), meta: { title: '公告管理' } },
      { path: 'coupon', component: () => import('@/views/back/Coupon.vue'), meta: { title: '优惠券模板' } },
      { path: 'userCoupon', component: () => import('@/views/back/UserCoupon.vue'), meta: { title: '用户优惠券' } },
      { path: 'person', component: () => import('@/views/back/Person.vue'), meta: { title: '个人中心' } },
      { path: 'password', component: () => import('@/views/front/Password.vue'), meta: { title: '修改密码' } },
    ],
  },

  { path: '/404', component: () => import('@/views/404.vue'), meta: { title: '页面不存在' } },
  { path: '/:pathMatch(.*)*', redirect: '/404' },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - ${projectName}` : projectName

  const account = readAccount()
  const logged = Boolean(account && account.token)

  if (AUTH_PAGES.includes(to.path)) {
    if (!logged) return true
    // 登录页只拦“同一身份”的重复登录，访问其他身份的登录页允许通过，方便切换角色
    const pageRole = to.meta.role || LOGIN_PAGE_ROLE[to.path]
    if (pageRole && pageRole !== account.role) return true
    return HOME_BY_ROLE[account.role] || '/front/home'
  }

  const needRole = to.meta.role
  if (!needRole) return true

  if (!logged) {
    return { path: LOGIN_BY_ROLE[needRole], query: { redirect: to.fullPath } }
  }
  if (account.role !== needRole) {
    return HOME_BY_ROLE[account.role] || '/front/home'
  }
  return true
})

export default router
