import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Products from '../views/Products.vue'
import Cart from '../views/Cart.vue'
import Orders from '../views/Orders.vue'

const routes = [
  { path: '/login', component: Login },
  { path: '/', component: Products },
  { path: '/cart', component: Cart },
  { path: '/orders', component: Orders }
]

export default createRouter({
  history: createWebHistory(),
  routes
})
