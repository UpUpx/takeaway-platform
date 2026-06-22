<template>
  <div class="admin-shell">
    <aside class="sidebar">
      <div class="sidebar-title">平台管理后台</div>
      <nav>
        <router-link to="/admin/dashboard" class="nav-item">数据概览</router-link>
        <router-link to="/admin/products" class="nav-item">菜品管理</router-link>
        <router-link to="/admin/orders" class="nav-item">订单管理</router-link>
        <router-link to="/admin/users" class="nav-item">用户列表</router-link>
      </nav>
      <button class="btn-logout" @click="logout">退出登录</button>
    </aside>
    <main class="admin-main">
      <div class="merchant-filter-bar">
        <span class="filter-label">商家筛选：</span>
        <el-select
          v-model="selectedIds"
          multiple
          collapse-tags
          collapse-tags-tooltip
          placeholder="全部商家"
          style="width: 280px"
          clearable
        >
          <el-option v-for="m in merchants" :key="m.id" :label="m.username" :value="m.id" />
        </el-select>
      </div>
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { auth } from '../../api'
import { useMerchantFilter } from '../../composables/useMerchantFilter'

const router = useRouter()
const { merchants, selectedIds } = useMerchantFilter()

onMounted(async () => {
  if (merchants.value.length === 0) {
    const { data } = await auth.getMerchants()
    merchants.value = data
  }
})

const logout = () => { sessionStorage.clear(); router.push('/login') }
</script>

<style scoped>
.admin-shell { display: flex; min-height: 100vh; }
.sidebar {
  width: 200px; background: #1a1a2e; color: #fff;
  display: flex; flex-direction: column; padding: 24px 0; flex-shrink: 0;
}
.sidebar-title { font-size: 15px; font-weight: 700; padding: 0 20px 24px; color: #FF6034; }
.nav-item { display: block; padding: 12px 20px; color: #ccc; text-decoration: none; font-size: 14px; transition: all 0.15s; }
.nav-item:hover, .nav-item.router-link-active { background: #FF6034; color: #fff; }
.btn-logout { margin: auto 20px 0; padding: 10px; background: transparent; border: 1px solid #555; color: #aaa; border-radius: 6px; cursor: pointer; font-size: 13px; }
.btn-logout:hover { border-color: #FF6034; color: #FF6034; }
.admin-main { flex: 1; background: #f5f5f5; padding: 28px; overflow-y: auto; }
.merchant-filter-bar {
  display: flex; align-items: center; gap: 10px;
  background: #fff; border-radius: 10px; padding: 12px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); margin-bottom: 20px;
}
.filter-label { font-size: 13px; color: #666; white-space: nowrap; }
</style>
