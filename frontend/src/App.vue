<template>
  <div class="app-wrapper">
    <header class="top-nav">
      <div class="nav-left">
        <span class="nav-logo">🍜</span>
        <span class="nav-brand">快点外卖</span>
      </div>
      <nav class="nav-links" v-if="token && role !== 'MERCHANT' && role !== 'ADMIN'">
        <router-link to="/" class="nav-item">商品</router-link>
        <router-link to="/cart" class="nav-item">
          <el-badge :value="cartCount" :hidden="cartCount === 0" type="danger">
            购物车
          </el-badge>
        </router-link>
        <router-link to="/orders" class="nav-item">我的订单</router-link>
      </nav>
      <div class="nav-right">
        <el-button v-if="!token" @click="$router.push('/login')" class="nav-btn-login">登录</el-button>
        <el-button v-else @click="logout" class="nav-btn-logout">退出</el-button>
      </div>
    </header>
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { cart } from './api/index.js'

const router = useRouter()
const route = useRoute()
const token = ref(sessionStorage.getItem('token'))
const role = ref(sessionStorage.getItem('role'))
const cartCount = ref(0)

const fetchCartCount = async () => {
  const userId = sessionStorage.getItem('userId')
  if (!userId || !token.value) { cartCount.value = 0; return }
  try {
    const res = await cart.get(userId)
    cartCount.value = res.data?.length ?? 0
  } catch {
    cartCount.value = 0
  }
}

const logout = () => {
  sessionStorage.removeItem('token')
  sessionStorage.removeItem('userId')
  token.value = null
  cartCount.value = 0
  router.push('/login')
}

onMounted(() => {
  token.value = sessionStorage.getItem('token')
  fetchCartCount()
})

watch(route, () => {
  token.value = sessionStorage.getItem('token')
  role.value = sessionStorage.getItem('role')
  fetchCartCount()
})
</script>

<style>
* { box-sizing: border-box; margin: 0; padding: 0; }

body {
  background: #FFF8F5;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.app-wrapper {
  min-height: 100vh;
  background: #FFF8F5;
}

.top-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  height: 60px;
  background: linear-gradient(90deg, #FF6034 0%, #FF3C00 100%);
  box-shadow: 0 2px 8px rgba(255, 60, 0, 0.25);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-logo { font-size: 24px; }

.nav-brand {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-item {
  color: rgba(255,255,255,0.85);
  text-decoration: none;
  font-size: 15px;
  padding: 6px 16px;
  border-radius: 20px;
  transition: all 0.2s;
}

.nav-item:hover {
  color: #fff;
  background: rgba(255,255,255,0.15);
}

.nav-item.router-link-active {
  color: #fff;
  font-weight: 600;
  background: rgba(255,255,255,0.2);
  border-bottom: 2px solid #fff;
}

.nav-right { display: flex; align-items: center; }

.nav-btn-login {
  background: rgba(255,255,255,0.2) !important;
  border: 1px solid rgba(255,255,255,0.6) !important;
  color: #fff !important;
  border-radius: 20px !important;
}

.nav-btn-logout {
  background: transparent !important;
  border: 1px solid rgba(255,255,255,0.5) !important;
  color: rgba(255,255,255,0.85) !important;
  border-radius: 20px !important;
  font-size: 13px !important;
}

.nav-btn-logout:hover {
  background: rgba(255,255,255,0.15) !important;
  color: #fff !important;
}

.main-content {
  max-width: 1100px;
  margin: 0 auto;
  padding: 24px 16px;
}

/* 让 ElMessage 出现在导航栏下方 */
.el-message {
  top: 72px !important;
}
</style>
