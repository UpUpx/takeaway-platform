<template>
  <div>
    <h2>购物车</h2>
    <el-table :data="cartItems">
      <el-table-column prop="productId" label="商品ID" />
      <el-table-column prop="quantity" label="数量" />
    </el-table>
    <el-button @click="checkout">结算</el-button>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { cart, orders } from '../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const cartItems = ref([])

const loadCart = async () => {
  const userId = localStorage.getItem('userId')
  const { data } = await cart.get(userId)
  cartItems.value = data
}

const checkout = async () => {
  const userId = localStorage.getItem('userId')
  await orders.create({ userId, totalAmount: 100, address: '默认地址' })
  await cart.clear(userId)
  ElMessage.success('订单创建成功')
  router.push('/orders')
}

onMounted(loadCart)
</script>
