<template>
  <div>
    <h2>我的订单</h2>
    <el-table :data="orderList">
      <el-table-column prop="id" label="订单号" />
      <el-table-column prop="totalAmount" label="金额" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="createTime" label="创建时间" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orders } from '../api'

const orderList = ref([])

const loadOrders = async () => {
  const userId = localStorage.getItem('userId')
  const { data } = await orders.getByUser(userId)
  orderList.value = data
}

onMounted(loadOrders)
</script>
