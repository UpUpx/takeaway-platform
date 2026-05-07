<template>
  <el-container>
    <el-header>
      <h2>外卖平台</h2>
      <el-button v-if="!token" @click="$router.push('/login')">登录</el-button>
      <el-button v-else @click="logout">退出</el-button>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const token = ref(localStorage.getItem('token'))

const logout = () => {
  localStorage.removeItem('token')
  token.value = null
  router.push('/login')
}

onMounted(() => {
  token.value = localStorage.getItem('token')
})
</script>

<style>
.el-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
