<template>
  <div class="products-layout">
    <!-- 左侧：商品列表 -->
    <div class="products-main">
      <div class="page-header">
        <h2 class="page-title">商品列表</h2>
        <div style="display:flex;gap:12px;align-items:center">
          <el-select v-model="selectedMerchant" placeholder="全部商家" clearable style="width:160px" @change="loadProducts">
            <el-option v-for="m in merchants" :key="m.id" :label="m.username" :value="m.id" />
          </el-select>
          <el-input
            v-model="searchText"
            placeholder="搜索商品..."
            class="search-input"
            clearable
          >
            <template #prefix>🔍</template>
          </el-input>
        </div>
      </div>

      <div v-if="loading" class="product-list">
        <div v-for="i in 4" :key="i" class="product-card skeleton-card">
          <div class="skeleton-img"></div>
          <div class="skeleton-body">
            <div class="skeleton-line w60"></div>
            <div class="skeleton-line w80"></div>
            <div class="skeleton-line w40"></div>
          </div>
        </div>
      </div>

      <div v-else-if="filteredList.length === 0" class="empty-state">
        <div class="empty-icon">🍽️</div>
        <div class="empty-title">暂时没有商品</div>
        <div class="empty-sub">商家正在努力备货中</div>
      </div>

      <div v-else class="product-list">
        <div v-for="product in filteredList" :key="product.id" class="product-card">
          <div class="product-img" :style="{ background: imgColor(product.id) }">
            <span class="product-emoji">{{ imgEmoji(product.name) }}</span>
          </div>
          <div class="product-info">
            <div class="product-name">{{ product.name }}</div>
            <div class="product-desc">{{ product.description }}</div>
            <div class="product-meta">
              <span class="product-price">¥{{ product.price }}</span>
              <span class="product-stock">库存: {{ product.stock }}</span>
              <span
                v-if="merchantMap[product.merchantId]"
                class="product-merchant"
                @click="selectedMerchant = product.merchantId; loadProducts()"
              >🏪 {{ merchantMap[product.merchantId] }}</span>
            </div>
          </div>
          <div class="product-action">
            <el-button class="btn-add" @click="addToCart(product)" :disabled="product.stock === 0">
              + 加入
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧：购物车面板 -->
    <div class="cart-sidebar">
      <CartPanel ref="cartPanelRef" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { products, auth, cart } from '../api'
import { ElMessage } from 'element-plus'
import CartPanel from '../components/CartPanel.vue'

const productList = ref([])
const searchText = ref('')
const loading = ref(false)
const cartPanelRef = ref(null)
const merchants = ref([])
const selectedMerchant = ref(null)

const merchantMap = computed(() => Object.fromEntries(merchants.value.map(m => [m.id, m.username])))

const filteredList = computed(() => {
  if (!searchText.value) return productList.value
  return productList.value.filter(p =>
    p.name.includes(searchText.value) || (p.description && p.description.includes(searchText.value))
  )
})

const imgColors = ['#FFE0D0', '#FFD6C2', '#FFECD5', '#FFE8D6', '#FFD9C0']
const imgColor = (id) => imgColors[id % imgColors.length]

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

const loadProducts = async () => {
  loading.value = true
  try {
    const { data } = await products.getAll(selectedMerchant.value)
    productList.value = data
  } catch {
    ElMessage.error('加载商品失败')
  } finally {
    loading.value = false
  }
}

const loadMerchants = async () => {
  try {
    const { data } = await auth.getMerchants()
    merchants.value = data
  } catch {}
}

const addToCart = async (product) => {
  const userId = sessionStorage.getItem('userId')
  if (!userId) { ElMessage.warning('请先登录'); return }
  try {
    await cart.add({ userId: Number(userId), productId: product.id, quantity: 1 })
    ElMessage.success(`已将「${product.name}」加入购物车`)
    cartPanelRef.value?.reload()
  } catch {
    ElMessage.error('加入失败，请重试')
  }
}

onMounted(() => { loadProducts(); loadMerchants() })
</script>

<style scoped>
.products-layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.products-main { flex: 1; min-width: 0; }

.cart-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.page-title { font-size: 18px; font-weight: 700; color: #333; }
.search-input { width: 200px; }

.product-list { display: flex; flex-direction: column; gap: 12px; }

.product-card {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: box-shadow 0.2s;
}

.product-card:hover { box-shadow: 0 4px 16px rgba(255,96,52,0.12); }

.product-img {
  width: 64px; height: 64px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0; background: #FFE0D0;
}

.product-emoji { font-size: 28px; }

.product-info { flex: 1; margin: 0 16px; }

.product-name { font-size: 15px; font-weight: 600; color: #333; margin-bottom: 4px; }

.product-desc {
  font-size: 13px; color: #999; margin-bottom: 6px;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 320px;
}

.product-meta { display: flex; align-items: center; gap: 12px; }
.product-price { font-size: 16px; font-weight: 700; color: #FF3C00; }
.product-stock { font-size: 12px; color: #bbb; }
.product-merchant {
  font-size: 12px; color: #FF6034; cursor: pointer;
  padding: 2px 8px; border-radius: 10px; background: #FFF0EB;
}
.product-merchant:hover { background: #FFE0D0; }

.btn-add {
  background: linear-gradient(90deg, #FF6034, #FF3C00) !important;
  color: #fff !important; border: none !important;
  border-radius: 20px !important; padding: 8px 18px !important;
  font-size: 13px !important; white-space: nowrap;
}

.btn-add:disabled { background: #ddd !important; color: #999 !important; }

/* 骨架屏 */
.skeleton-card { pointer-events: none; }
.skeleton-img {
  width: 64px; height: 64px; border-radius: 10px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%; animation: shimmer 1.2s infinite;
}
.skeleton-body { flex: 1; margin: 0 16px; }
.skeleton-line {
  height: 12px; border-radius: 6px; margin-bottom: 8px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%; animation: shimmer 1.2s infinite;
}
.w60 { width: 60%; } .w80 { width: 80%; } .w40 { width: 40%; }
@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* 空状态 */
.empty-state { text-align: center; padding: 80px 0; }
.empty-icon { font-size: 56px; margin-bottom: 16px; }
.empty-title { font-size: 16px; color: #666; font-weight: 600; margin-bottom: 6px; }
.empty-sub { font-size: 13px; color: #bbb; }
</style>
