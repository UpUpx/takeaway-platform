<template>
  <div>
    <h2 style="margin-bottom:20px">订单管理</h2>
    <el-table :data="orders" stripe>
      <el-table-column prop="id" label="订单号" width="80" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="totalAmount" label="金额" width="100">
        <template #default="{ row }">¥{{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="地址" />
      <el-table-column prop="createTime" label="下单时间" width="160" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PAID'" size="small" type="primary" @click="accept(row.id)">接单</el-button>
          <el-button v-if="row.status === 'ACCEPTED'" size="small" type="success" @click="deliver(row.id)">发货</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { merchant } from '../../api/merchant'
import { ElMessage } from 'element-plus'

const orders = ref([])

const load = async () => {
  try {
    const { data } = await merchant.getOrders()
    orders.value = data
  } catch (e) {
    console.error('[merchant poll error]', e?.response?.status, e?.response?.data, e)
  }
}

const accept = async (id) => { await merchant.acceptOrder(id); ElMessage.success('已接单'); load() }
const deliver = async (id) => { await merchant.deliverOrder(id); ElMessage.success('已发货'); load() }

const statusLabel = (s) => ({ PENDING_PAYMENT: '待付款', PAID: '已付款', ACCEPTED: '已接单', DELIVERING: '配送中', DONE: '已完成' }[s] || s)
const statusType = (s) => ({ PENDING_PAYMENT: 'info', PAID: 'warning', ACCEPTED: 'primary', DELIVERING: 'success', DONE: '' }[s] || 'info')

let timer
onMounted(() => { load(); timer = setInterval(load, 2000) })
onUnmounted(() => clearInterval(timer))
</script>
