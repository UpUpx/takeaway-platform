<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-banner">
        <span class="banner-logo">🍜</span>
        <span class="banner-title">快点外卖</span>
        <p class="banner-sub">美食，快人一步</p>
      </div>
      <div class="login-form">
        <el-form @submit.prevent="handleLogin">
          <el-form-item>
            <el-input
              v-model="form.username"
              placeholder="用户名"
              size="large"
              prefix-icon="User"
            />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <div class="form-hint">演示账号：demo / 123456</div>
          <el-form-item>
            <el-radio-group v-model="form.role" size="small">
              <el-radio-button value="USER">顾客</el-radio-button>
              <el-radio-button value="MERCHANT">商家</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <div class="btn-group">
            <el-button
              type="primary"
              native-type="submit"
              size="large"
              class="btn-login"
              :loading="loading"
            >登录</el-button>
            <el-button
              size="large"
              class="btn-register"
              @click="handleRegister"
              :loading="regLoading"
            >注册</el-button>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { auth } from '../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const form = ref({ username: '', password: '', role: 'USER' })
const loading = ref(false)
const regLoading = ref(false)

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const { data } = await auth.login(form.value)
    sessionStorage.setItem('token', data.token)
    sessionStorage.setItem('userId', data.user.id)
    sessionStorage.setItem('role', data.role)
    ElMessage.success('登录成功')
    const dest = data.role === 'ADMIN' ? '/admin' : data.role === 'MERCHANT' ? '/merchant' : '/'
    router.push(dest)
  } catch {
    ElMessage.error('用户名或密码错误')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  regLoading.value = true
  try {
    await auth.register(form.value)
    // 注册成功后自动登录
    const { data } = await auth.login(form.value)
    sessionStorage.setItem('token', data.token)
    sessionStorage.setItem('userId', data.user.id)
    sessionStorage.setItem('role', data.role)
    ElMessage.success('注册成功')
    const dest = data.role === 'MERCHANT' ? '/merchant' : '/'
    router.push(dest)
  } catch {
    ElMessage.error('注册失败，用户名可能已存在')
  } finally {
    regLoading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: calc(100vh - 60px);
  display: flex;
  align-items: center;
  justify-content: center;
  background: #FFF8F5;
}

.login-card {
  width: 400px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(255, 96, 52, 0.15);
  background: #fff;
}

.login-banner {
  background: linear-gradient(135deg, #FF6034 0%, #FF3C00 100%);
  padding: 36px 32px 28px;
  text-align: center;
  color: #fff;
}

.banner-logo { font-size: 40px; display: block; margin-bottom: 8px; }

.banner-title {
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 2px;
  display: block;
}

.banner-sub {
  margin-top: 6px;
  font-size: 13px;
  opacity: 0.85;
}

.login-form {
  padding: 32px 32px 28px;
}

.form-hint {
  font-size: 12px;
  color: #999;
  margin-bottom: 16px;
  text-align: center;
}

.btn-group {
  display: flex;
  gap: 12px;
}

.btn-login {
  flex: 1;
  background: linear-gradient(90deg, #FF6034, #FF3C00) !important;
  border: none !important;
  border-radius: 8px !important;
  font-size: 15px !important;
}

.btn-register {
  flex: 1;
  border-radius: 8px !important;
  font-size: 15px !important;
  color: #FF6034 !important;
  border-color: #FF6034 !important;
}

.btn-register:hover {
  background: #fff5f2 !important;
}
</style>
