<template>
  <div>
    <h2 class="page-title">订单管理</h2>
    <div class="filter-tabs">
      <span v-for="tab in tabs" :key="tab.value"
        class="tab" :class="{ active: activeTab === tab.value }"
        @click="activeTab = tab.value">{{ tab.label }}</span>
    </div>
    <el-table :data="filtered" border style="width:100%">
      <el-table-column prop="id" label="订单ID" width="80" />
      <el-table-column label="商家" width="120">
        <template #default="{ row }">{{ merchantName(row.merchantId) }}</template>
      </el-table-column>
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="address" label="地址" />
      <el-table-column label="金额" width="100">
        <template #default="{ row }">¥{{ Number(row.totalAmount).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="status-tag" :class="statusClass(row.status)">{{ statusLabel(row.status) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PAID'" size="small" class="btn-accept" @click="accept(row)">接单</el-button>
          <el-button v-if="row.status === 'ACCEPTED'" size="small" class="btn-deliver" @click="deliver(row)">发货</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { admin } from '../../api'
import { useMerchantFilter } from '../../composables/useMerchantFilter'
import { ElMessage } from 'element-plus'

const { merchants, effectiveIds } = useMerchantFilter()
const orders = ref([])
const activeTab = ref('ALL')

const tabs = [
  { value: 'ALL', label: '全部' },
  { value: 'PAID', label: '待接单' },
  { value: 'ACCEPTED', label: '待配送' },
  { value: 'DELIVERING', label: '配送中' },
  { value: 'DONE', label: '已完成' }
]

const filtered = computed(() =>
  activeTab.value === 'ALL' ? orders.value : orders.value.filter(o => o.status === activeTab.value)
)

const merchantName = (id) => merchants.value.find(m => m.id === id)?.username ?? id ?? '-'
const statusLabel = s => ({ PENDING_PAYMENT:'待支付', PAID:'待接单', ACCEPTED:'待配送', DELIVERING:'配送中', DONE:'已完成' })[s] ?? s
const statusClass = s => ({ PENDING_PAYMENT:'s-pending', PAID:'s-paid', ACCEPTED:'s-accepted', DELIVERING:'s-delivering', DONE:'s-done' })[s] ?? ''

const formatTime = t => {
  if (!t) return ''
  const d = new Date(t)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
}

const load = async () => {
  try {
    const { data } = await admin.getAllOrders(effectiveIds.value)
    orders.value = data
  } catch (e) {
    console.error('[admin orders error]', e?.response?.status, e)
  }
}

const accept = async (order) => {
  const { data } = await admin.acceptOrder(order.id)
  const idx = orders.value.findIndex(o => o.id === data.id)
  if (idx !== -1) orders.value[idx] = data
  ElMessage.success('已接单')
}

const deliver = async (order) => {
  const { data } = await admin.deliverOrder(order.id)
  const idx = orders.value.findIndex(o => o.id === data.id)
  if (idx !== -1) orders.value[idx] = data
  ElMessage.success('已发货')
}

let timer
onMounted(() => { load(); timer = setInterval(load, 2000) })
onUnmounted(() => clearInterval(timer))
watch(effectiveIds, load)
</script>

<style scoped>
.page-title { font-size: 18px; font-weight: 700; color: #333; margin-bottom: 16px; }
.filter-tabs { display: flex; gap: 8px; margin-bottom: 16px; }
.tab { padding: 6px 16px; border-radius: 20px; cursor: pointer; font-size: 13px; background: #f0f0f0; color: #666; }
.tab.active { background: #FF6034; color: #fff; }
.status-tag { padding: 2px 8px; border-radius: 10px; font-size: 12px; font-weight: 600; }
.s-pending { background:#fff3e0; color:#FF6034; }
.s-paid { background:#e6f4ff; color:#1890FF; }
.s-accepted { background:#f0e6ff; color:#722ED1; }
.s-delivering { background:#e6fffb; color:#13C2C2; }
.s-done { background:#f0fff4; color:#52C41A; }
.btn-accept { background:#1890FF !important; color:#fff !important; border:none !important; }
.btn-deliver { background:#722ED1 !important; color:#fff !important; border:none !important; }
</style>
