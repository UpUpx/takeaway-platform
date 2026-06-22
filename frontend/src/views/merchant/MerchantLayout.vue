<template>
  <div class="merchant-shell">
    <aside class="sidebar">
      <div class="sidebar-title">商家管理后台</div>
      <nav>
        <router-link to="/merchant/products" class="nav-item">菜品管理</router-link>
        <router-link to="/merchant/orders" class="nav-item">订单管理</router-link>
      </nav>
      <button class="btn-logout" @click="logout">退出登录</button>
    </aside>
    <main class="merchant-main"><router-view /></main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
const logout = () => { sessionStorage.clear(); router.push('/login') }
</script>

<style scoped>
.merchant-shell { display: flex; min-height: 100vh; }
.sidebar { width: 200px; background: #1a1a2e; color: #fff; display: flex; flex-direction: column; padding: 24px 0; flex-shrink: 0; }
.sidebar-title { font-size: 15px; font-weight: 700; padding: 0 20px 24px; color: #FF6034; }
.nav-item { display: block; padding: 12px 20px; color: #ccc; text-decoration: none; font-size: 14px; transition: all 0.15s; }
.nav-item:hover, .nav-item.router-link-active { background: #FF6034; color: #fff; }
.btn-logout { margin: auto 20px 0; padding: 10px; background: transparent; border: 1px solid #555; color: #aaa; border-radius: 6px; cursor: pointer; font-size: 13px; }
.btn-logout:hover { border-color: #FF6034; color: #FF6034; }
.merchant-main { flex: 1; background: #f5f5f5; padding: 28px; overflow-y: auto; }
</style>
