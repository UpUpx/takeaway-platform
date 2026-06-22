<template>
  <div>
    <h2 class="page-title">用户列表</h2>
    <el-table :data="users" border style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="address" label="地址" />
      <el-table-column prop="role" label="角色" width="90">
        <template #default="{ row }">
          <span :class="row.role === 'ADMIN' ? 'role-admin' : 'role-user'">{{ row.role }}</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { admin } from '../../api'

const users = ref([])
onMounted(async () => {
  const { data } = await admin.getAllUsers()
  users.value = data
})
</script>

<style scoped>
.page-title { font-size: 18px; font-weight: 700; color: #333; margin-bottom: 20px; }
.role-admin { background: #fff3e0; color: #FF6034; padding: 2px 8px; border-radius: 10px; font-size: 12px; font-weight: 600; }
.role-user { background: #f0f0f0; color: #666; padding: 2px 8px; border-radius: 10px; font-size: 12px; }
</style>
