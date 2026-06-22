<template>
  <div class="orders-page">
    <h2 class="page-title">我的订单</h2>

    <div v-if="loading" class="empty-state">
      <div class="empty-icon">⏳</div>
      <div class="empty-title">加载中...</div>
    </div>

    <div v-else-if="orderList.length === 0" class="empty-state">
      <div class="empty-icon">📦</div>
      <div class="empty-title">还没有订单</div>
      <div class="empty-sub">去选购美食，开始你的第一单</div>
      <el-button class="btn-go" @click="$router.push('/')">去点餐</el-button>
    </div>

    <div v-else class="order-list">
      <div v-for="order in orderList" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-id">订单 #{{ order.id }}</span>
          <span class="order-time">{{ formatTime(order.createTime) }}</span>
          <span class="order-status" :class="statusClass(order.status)">
            {{ statusLabel(order.status) }}
          </span>
        </div>
        <div class="order-body">
          <span class="order-address">📍 {{ order.address || '默认地址' }}</span>
        </div>
        <div class="order-footer">
          <div class="order-total-area">
            <span class="order-total-label">合计：</span>
            <span class="order-total">¥{{ Number(order.totalAmount).toFixed(2) }}</span>
          </div>
          <div class="order-actions">
            <el-button
              v-if="order.status === 'PENDING_PAYMENT'"
              class="btn-pay"
              @click="openPayDialog(order)"
            >去支付</el-button>
            <el-button
              v-if="order.status === 'DELIVERING'"
              class="btn-complete"
              @click="handleComplete(order)"
            >确认收货</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 支付弹窗 -->
    <el-dialog
      v-model="payDialog.visible"
      title="订单支付"
      width="360px"
      :close-on-click-modal="false"
    >
      <div class="pay-amount">
        <span class="pay-amount-label">支付金额</span>
        <span class="pay-amount-value">¥{{ payDialog.order?.totalAmount }}</span>
      </div>
      <div class="pay-methods">
        <div
          v-for="m in payMethods"
          :key="m.value"
          class="pay-method-item"
          :class="{ active: payDialog.method === m.value }"
          @click="payDialog.method = m.value"
        >
          <span class="pay-method-icon">{{ m.icon }}</span>
          <span class="pay-method-name">{{ m.label }}</span>
          <span class="pay-method-check" v-if="payDialog.method === m.value">✓</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="payDialog.visible = false">取消</el-button>
        <el-button class="btn-confirm-pay" :loading="payDialog.loading" @click="confirmPay">
          确认支付
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { orders } from '../api'
import { ElMessage } from 'element-plus'

const orderList = ref([])
const loading = ref(false)

const payMethods = [
  { value: 'wechat', icon: '💚', label: '微信支付' },
  { value: 'alipay', icon: '💙', label: '支付宝' },
  { value: 'balance', icon: '💰', label: '余额支付' }
]

const payDialog = reactive({
  visible: false,
  order: null,
  method: 'wechat',
  loading: false
})

const statusLabel = (s) => ({ PENDING_PAYMENT: '待支付', PAID: '待接单', ACCEPTED: '待配送', DELIVERING: '配送中', DONE: '已完成' })[s] ?? '待支付'
const statusClass = (s) => ({ PENDING_PAYMENT: 'status-pending', PAID: 'status-delivering', ACCEPTED: 'status-accepted', DELIVERING: 'status-delivering2', DONE: 'status-done' })[s] ?? 'status-pending'

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  if (isNaN(d)) return t
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
}

const loadOrders = async () => {
  loading.value = true
  const userId = sessionStorage.getItem('userId')
  if (!userId) { loading.value = false; return }
  try {
    const { data } = await orders.getByUser(userId)
    orderList.value = (data || []).slice().reverse()
  } catch {
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

const openPayDialog = (order) => {
  payDialog.order = order
  payDialog.method = 'wechat'
  payDialog.visible = true
}

const confirmPay = async () => {
  payDialog.loading = true
  try {
    const { data } = await orders.pay(payDialog.order.id)
    const idx = orderList.value.findIndex(o => o.id === data.id)
    if (idx !== -1) orderList.value[idx] = data
    payDialog.visible = false
    ElMessage.success('支付成功！')
  } catch {
    ElMessage.error('支付失败，请重试')
  } finally {
    payDialog.loading = false
  }
}

const handleComplete = async (order) => {
  try {
    const { data } = await orders.complete(order.id)
    const idx = orderList.value.findIndex(o => o.id === data.id)
    if (idx !== -1) orderList.value[idx] = data
    ElMessage.success('已确认收货')
  } catch {
    ElMessage.error('操作失败，请重试')
  }
}

let timer
onMounted(() => { loadOrders(); timer = setInterval(loadOrders, 5000) })
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.orders-page { padding: 0; }

.page-title { font-size: 18px; font-weight: 700; color: #333; margin-bottom: 20px; }

.order-list { display: flex; flex-direction: column; gap: 14px; }

.order-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  overflow: hidden;
  transition: box-shadow 0.2s;
}

.order-card:hover { box-shadow: 0 4px 16px rgba(255,96,52,0.1); }

.order-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px 12px;
  border-bottom: 1px solid #f9f0ec;
  background: #fffaf8;
}

.order-id { font-size: 14px; font-weight: 600; color: #333; }
.order-time { font-size: 12px; color: #bbb; flex: 1; }

.order-status {
  font-size: 12px; font-weight: 600;
  padding: 3px 10px; border-radius: 12px;
}

.status-pending { background: #fff3e0; color: #FF6034; }
.status-delivering { background: #e6f4ff; color: #1890FF; }
.status-accepted { background: #f0e6ff; color: #722ED1; }
.status-delivering2 { background: #e6fffb; color: #13C2C2; }
.status-done { background: #f0fff4; color: #52C41A; }

.order-body {
  padding: 12px 20px;
  font-size: 13px; color: #666;
  border-bottom: 1px solid #f9f0ec;
}

.order-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
}

.order-total-area { display: flex; align-items: center; gap: 4px; }
.order-total-label { font-size: 13px; color: #999; }
.order-total { font-size: 18px; font-weight: 700; color: #FF3C00; }

.order-actions { display: flex; gap: 8px; }

.btn-pay {
  background: linear-gradient(90deg, #FF6034, #FF3C00) !important;
  color: #fff !important; border: none !important;
  border-radius: 20px !important; padding: 6px 20px !important;
  font-size: 13px !important; font-weight: 600 !important;
}

.btn-complete {
  background: #e6f4ff !important;
  color: #1890FF !important; border: 1px solid #91caff !important;
  border-radius: 20px !important; padding: 6px 20px !important;
  font-size: 13px !important;
}

/* 支付弹窗 */
.pay-amount {
  text-align: center;
  padding: 16px 0 24px;
  border-bottom: 1px solid #f0e8e4;
  margin-bottom: 16px;
}

.pay-amount-label { display: block; font-size: 13px; color: #999; margin-bottom: 6px; }
.pay-amount-value { font-size: 32px; font-weight: 700; color: #FF3C00; }

.pay-methods { display: flex; flex-direction: column; gap: 10px; }

.pay-method-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border: 1.5px solid #f0e8e4;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.15s;
}

.pay-method-item.active {
  border-color: #FF6034;
  background: #fff8f5;
}

.pay-method-icon { font-size: 20px; }
.pay-method-name { flex: 1; font-size: 14px; color: #333; font-weight: 500; }
.pay-method-check { color: #FF6034; font-weight: 700; }

.btn-confirm-pay {
  background: linear-gradient(90deg, #FF6034, #FF3C00) !important;
  color: #fff !important; border: none !important;
  border-radius: 20px !important; padding: 8px 28px !important;
  font-size: 14px !important; font-weight: 600 !important;
}

/* 空状态 */
.empty-state { text-align: center; padding: 80px 0; }
.empty-icon { font-size: 56px; margin-bottom: 16px; }
.empty-title { font-size: 16px; color: #666; font-weight: 600; margin-bottom: 6px; }
.empty-sub { font-size: 13px; color: #bbb; margin-bottom: 24px; }
.btn-go {
  background: linear-gradient(90deg, #FF6034, #FF3C00) !important;
  color: #fff !important; border: none !important;
  border-radius: 24px !important; padding: 10px 32px !important; font-size: 14px !important;
}
</style>
