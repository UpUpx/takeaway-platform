import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Products from '../views/Products.vue'
import Cart from '../views/Cart.vue'
import Orders from '../views/Orders.vue'
import AdminLayout from '../views/admin/AdminLayout.vue'
import Dashboard from '../views/admin/Dashboard.vue'
import AdminProducts from '../views/admin/AdminProducts.vue'
import AdminOrders from '../views/admin/AdminOrders.vue'
import AdminUsers from '../views/admin/AdminUsers.vue'
import MerchantLayout from '../views/merchant/MerchantLayout.vue'
import MerchantProducts from '../views/merchant/MerchantProducts.vue'
import MerchantOrders from '../views/merchant/MerchantOrders.vue'

const routes = [
  { path: '/login', component: Login },
  { path: '/', component: Products },
  { path: '/cart', component: Cart },
  { path: '/orders', component: Orders },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresRole: 'ADMIN' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: Dashboard },
      { path: 'products', component: AdminProducts },
      { path: 'orders', component: AdminOrders },
      { path: 'users', component: AdminUsers }
    ]
  },
  {
    path: '/merchant',
    component: MerchantLayout,
    meta: { requiresRole: 'MERCHANT' },
    children: [
      { path: '', redirect: '/merchant/products' },
      { path: 'products', component: MerchantProducts },
      { path: 'orders', component: MerchantOrders }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const role = sessionStorage.getItem('role')
  const token = sessionStorage.getItem('token')
  if (!token && to.path !== '/login') return '/login'
  if (to.meta.requiresRole && role !== to.meta.requiresRole) return '/login'
  // 商家不应访问顾客页面
  if (token && role === 'MERCHANT' && ['/', '/cart', '/orders'].includes(to.path)) return '/merchant'
})

export default router

