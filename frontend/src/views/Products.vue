<template>
  <div>
    <h2>商品列表</h2>
    <el-row :gutter="20">
      <el-col :span="6" v-for="product in productList" :key="product.id">
        <el-card>
          <h3>{{ product.name }}</h3>
          <p>{{ product.description }}</p>
          <p>价格: ¥{{ product.price }}</p>
          <el-button @click="addToCart(product)">加入购物车</el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { products, cart } from '../api'
import { ElMessage } from 'element-plus'

const productList = ref([])

const loadProducts = async () => {
  const { data } = await products.getAll()
  productList.value = data
}

const addToCart = async (product) => {
  const userId = localStorage.getItem('userId')
  await cart.add({ userId, productId: product.id, quantity: 1 })
  ElMessage.success('已加入购物车')
}

onMounted(loadProducts)
</script>
