<template>
  <div class="cart-panel">
    <div class="cart-panel-header">
      <span class="cart-panel-title">🛒 购物车</span>
      <span class="cart-count" v-if="cartItems.length > 0">{{ totalCount }} 件</span>
    </div>

    <div v-if="cartItems.length === 0" class="cart-empty">
      <div class="cart-empty-icon">🛒</div>
      <div class="cart-empty-text">购物车空空如也</div>
    </div>

    <template v-else>
      <div class="cart-items">
        <div v-for="item in cartItems" :key="item.id" class="cart-item">
          <span class="ci-emoji">{{ imgEmoji(item.productName || '') }}</span>
          <div class="ci-info">
            <div class="ci-name">{{ item.productName || '商品 #' + item.productId }}</div>
            <div class="ci-price">¥{{ item.price ? Number(item.price).toFixed(2) : '--' }}</div>
          </div>
          <div class="ci-qty">
            <button class="qty-btn" @click="changeQty(item, -1)">−</button>
            <span class="qty-num">{{ item.quantity }}</span>
            <button class="qty-btn" @click="changeQty(item, 1)">+</button>
          </div>
        </div>
      </div>

      <div class="cart-footer">
        <div class="cart-total">
          合计：<span class="cart-total-price">¥{{ totalAmount }}</span>
        </div>
        <el-button class="btn-checkout" @click="checkout" :loading="checkoutLoading">
          立即结算 →
        </el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, defineExpose } from 'vue'
import { useRouter } from 'vue-router'
import { cart, orders } from '../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const cartItems = ref([])
const checkoutLoading = ref(false)

const emojiMap = {
  '鸡': '🍗', '牛': '🥩', '炒饭': '🍚', '面': '🍜', '饺': '🥟',
  '薯': '🍟', '奶茶': '🧋', '可乐': '🥤', '橙汁': '🍊', '布丁': '🍮'
}
const imgEmoji = (name) => {
  for (const [key, emoji] of Object.entries(emojiMap)) {
    if (name.includes(key)) return emoji
  }
  return '🍱'
}

const totalCount = computed(() => cartItems.value.reduce((s, i) => s + i.quantity, 0))
const totalAmount = computed(() => {
  const sum = cartItems.value.reduce((s, i) => s + (Number(i.price) || 0) * i.quantity, 0)
  return sum.toFixed(2)
})

const reload = async () => {
  const userId = sessionStorage.getItem('userId')
  if (!userId) return
  try {
    const { data } = await cart.get(userId)
    cartItems.value = data || []
  } catch {}
}

const changeQty = async (item, delta) => {
  const newQty = item.quantity + delta
  if (newQty <= 0) {
    cartItems.value = cartItems.value.filter(i => i.id !== item.id)
  } else {
    item.quantity = newQty
    await cart.updateQuantity(item.id, newQty)
  }
}

const checkout = async () => {
  checkoutLoading.value = true
  const userId = sessionStorage.getItem('userId')
  try {
    await orders.create({
      userId: Number(userId),
      totalAmount: Number(totalAmount.value),
      address: '默认地址'
    })
    await cart.clear(userId)
    cartItems.value = []
    ElMessage.success('订单创建成功！')
    router.push('/orders')
  } catch {
    ElMessage.error('结算失败，请重试')
  } finally {
    checkoutLoading.value = false
  }
}

onMounted(reload)
defineExpose({ reload })
</script>

<style scoped>
.cart-panel {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  overflow: hidden;
  position: sticky;
  top: 80px;
}

.cart-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: linear-gradient(90deg, #FF6034, #FF3C00);
  color: #fff;
}

.cart-panel-title { font-size: 15px; font-weight: 700; }

.cart-count {
  font-size: 12px;
  background: rgba(255,255,255,0.25);
  padding: 2px 8px;
  border-radius: 10px;
}

.cart-empty {
  text-align: center;
  padding: 40px 16px;
  color: #ccc;
}

.cart-empty-icon { font-size: 36px; margin-bottom: 8px; }
.cart-empty-text { font-size: 13px; }

.cart-items {
  max-height: 400px;
  overflow-y: auto;
  padding: 8px 0;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  gap: 10px;
  border-bottom: 1px solid #f9f0ec;
}

.cart-item:last-child { border-bottom: none; }

.ci-emoji { font-size: 22px; flex-shrink: 0; }

.ci-info { flex: 1; min-width: 0; }

.ci-name {
  font-size: 13px;
  font-weight: 500;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ci-price { font-size: 12px; color: #FF3C00; margin-top: 2px; }

.ci-qty {
  display: flex;
  align-items: center;
  border: 1px solid #e0d8d4;
  border-radius: 16px;
  overflow: hidden;
  flex-shrink: 0;
}

.qty-btn {
  width: 24px;
  height: 24px;
  border: none;
  background: #fff;
  cursor: pointer;
  font-size: 14px;
  color: #FF6034;
  display: flex;
  align-items: center;
  justify-content: center;
}

.qty-btn:hover { background: #fff5f2; }

.qty-num {
  min-width: 24px;
  text-align: center;
  font-size: 13px;
  font-weight: 600;
  color: #333;
}

.cart-footer {
  padding: 12px 16px;
  border-top: 1px solid #f0e8e4;
  background: #fffaf8;
}

.cart-total {
  font-size: 13px;
  color: #666;
  margin-bottom: 10px;
}

.cart-total-price {
  font-size: 18px;
  font-weight: 700;
  color: #FF3C00;
}

.btn-checkout {
  width: 100%;
  background: linear-gradient(90deg, #FF6034, #FF3C00) !important;
  color: #fff !important;
  border: none !important;
  border-radius: 20px !important;
  font-size: 14px !important;
  font-weight: 600 !important;
}
</style>
