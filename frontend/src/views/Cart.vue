<template>
  <div class="cart-page">
    <h2 class="page-title">我的购物车</h2>

    <!-- 空状态 -->
    <div v-if="!loading && cartItems.length === 0" class="empty-state">
      <div class="empty-icon">🛒</div>
      <div class="empty-title">购物车空空如也</div>
      <div class="empty-sub">快去挑选你喜欢的美食吧</div>
      <el-button class="btn-go" @click="$router.push('/')">去点餐</el-button>
    </div>

    <template v-else>
      <!-- 表格 -->
      <div class="cart-table">
        <div class="cart-thead">
          <span class="col-name">商品名称</span>
          <span class="col-price">单价</span>
          <span class="col-qty">数量</span>
          <span class="col-sub">小计</span>
          <span class="col-op">操作</span>
        </div>
        <div v-for="item in cartItems" :key="item.id" class="cart-row">
          <span class="col-name">
            <span class="item-emoji">{{ imgEmoji(item.productName || '') }}</span>
            {{ item.productName || '商品 #' + item.productId }}
          </span>
          <span class="col-price">¥{{ item.price ? Number(item.price).toFixed(2) : '--' }}</span>
          <span class="col-qty">
            <div class="qty-ctrl">
              <button class="qty-btn" @click="changeQty(item, -1)">−</button>
              <span class="qty-num">{{ item.quantity }}</span>
              <button class="qty-btn" @click="changeQty(item, 1)">+</button>
            </div>
          </span>
          <span class="col-sub">
            ¥{{ item.price ? (Number(item.price) * item.quantity).toFixed(2) : '--' }}
          </span>
          <span class="col-op">
            <el-button type="danger" link @click="removeItem(item)">删除</el-button>
          </span>
        </div>
      </div>

      <!-- 底部结算栏 -->
      <div class="cart-footer">
        <span class="cart-summary">共 <b>{{ totalCount }}</b> 件商品</span>
        <div class="cart-total-area">
          <span class="cart-total-label">合计：</span>
          <span class="cart-total-price">¥{{ totalAmount }}</span>
          <el-button class="btn-checkout" @click="checkout" :loading="checkoutLoading">
            立即结算 →
          </el-button>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { cart, orders } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const cartItems = ref([])
const loading = ref(false)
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

const loadCart = async () => {
  loading.value = true
  const userId = sessionStorage.getItem('userId')
  if (!userId) { loading.value = false; return }
  try {
    const { data } = await cart.get(userId)
    cartItems.value = data || []
  } catch {
    ElMessage.error('加载购物车失败')
  } finally {
    loading.value = false
  }
}

const changeQty = async (item, delta) => {
  const newQty = item.quantity + delta
  if (newQty <= 0) { removeItem(item); return }
  item.quantity = newQty
}

const removeItem = async (item) => {
  try {
    await ElMessageBox.confirm(`确认删除「${item.productName || '该商品'}」？`, '提示', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    cartItems.value = cartItems.value.filter(i => i.id !== item.id)
    ElMessage.success('已删除')
  } catch {}
}

const checkout = async () => {
  if (cartItems.value.length === 0) return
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

onMounted(loadCart)
</script>

<style scoped>
.cart-page { padding: 0; }

.page-title {
  font-size: 18px;
  font-weight: 700;
  color: #333;
  margin-bottom: 20px;
}

.cart-table {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.cart-thead {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  background: #FFF8F5;
  font-size: 13px;
  color: #999;
  font-weight: 600;
  border-bottom: 1px solid #f0e8e4;
}

.cart-row {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f9f0ec;
  transition: background 0.15s;
}

.cart-row:last-child { border-bottom: none; }
.cart-row:hover { background: #fffaf8; }

.col-name { flex: 3; display: flex; align-items: center; gap: 8px; font-size: 14px; color: #333; font-weight: 500; }
.col-price { flex: 1; text-align: center; font-size: 14px; color: #666; }
.col-qty { flex: 1.5; display: flex; justify-content: center; }
.col-sub { flex: 1; text-align: center; font-size: 14px; font-weight: 600; color: #FF3C00; }
.col-op { flex: 1; text-align: center; }

.item-emoji { font-size: 20px; }

.qty-ctrl {
  display: flex;
  align-items: center;
  gap: 0;
  border: 1px solid #e0d8d4;
  border-radius: 20px;
  overflow: hidden;
}

.qty-btn {
  width: 28px;
  height: 28px;
  border: none;
  background: #fff;
  cursor: pointer;
  font-size: 16px;
  color: #FF6034;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.15s;
}

.qty-btn:hover { background: #fff5f2; }

.qty-num {
  min-width: 28px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.cart-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.cart-summary { font-size: 14px; color: #666; }
.cart-summary b { color: #FF3C00; }

.cart-total-area { display: flex; align-items: center; gap: 12px; }

.cart-total-label { font-size: 14px; color: #666; }

.cart-total-price {
  font-size: 22px;
  font-weight: 700;
  color: #FF3C00;
}

.btn-checkout {
  background: linear-gradient(90deg, #FF6034, #FF3C00) !important;
  color: #fff !important;
  border: none !important;
  border-radius: 24px !important;
  padding: 10px 28px !important;
  font-size: 15px !important;
  font-weight: 600 !important;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 0;
}
.empty-icon { font-size: 56px; margin-bottom: 16px; }
.empty-title { font-size: 16px; color: #666; font-weight: 600; margin-bottom: 6px; }
.empty-sub { font-size: 13px; color: #bbb; margin-bottom: 24px; }
.btn-go {
  background: linear-gradient(90deg, #FF6034, #FF3C00) !important;
  color: #fff !important;
  border: none !important;
  border-radius: 24px !important;
  padding: 10px 32px !important;
  font-size: 14px !important;
}
</style>
