<template>
  <el-form @submit.prevent="handleLogin" style="max-width: 400px; margin: 50px auto">
    <h2>登录</h2>
    <el-form-item>
      <el-input v-model="form.username" placeholder="用户名" />
    </el-form-item>
    <el-form-item>
      <el-input v-model="form.password" type="password" placeholder="密码" />
    </el-form-item>
    <el-button type="primary" native-type="submit">登录</el-button>
    <el-button @click="handleRegister">注册</el-button>
  </el-form>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { auth } from '../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const form = ref({ username: '', password: '' })

const handleLogin = async () => {
  try {
    const { data } = await auth.login(form.value)
    localStorage.setItem('token', data.token)
    localStorage.setItem('userId', data.user.id)
    ElMessage.success('登录成功')
    router.push('/')
  } catch {
    ElMessage.error('登录失败')
  }
}

const handleRegister = async () => {
  try {
    await auth.register(form.value)
    ElMessage.success('注册成功，请登录')
  } catch {
    ElMessage.error('注册失败')
  }
}
</script>
