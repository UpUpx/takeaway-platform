<template>
  <div>
    <h2 class="page-title">数据概览</h2>
    <el-table :data="stats" border style="width:100%">
      <el-table-column prop="merchantName" label="商家" width="140" />
      <el-table-column prop="todayOrders" label="今日订单" width="100" />
      <el-table-column label="今日营业额" width="140">
        <template #default="{ row }">
          <span class="revenue">¥{{ Number(row.todayRevenue).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="pendingOrders" label="待接单" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.pendingOrders > 0" type="warning">{{ row.pendingOrders }}</el-tag>
          <span v-else class="zero">0</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { admin } from '../../api'
import { useMerchantFilter } from '../../composables/useMerchantFilter'

const { effectiveIds } = useMerchantFilter()
const stats = ref([])

const load = async () => {
  try {
    const { data } = await admin.getStats(effectiveIds.value)
    stats.value = data
  } catch (e) {
    console.error(e)
  }
}

onMounted(load)
watch(effectiveIds, load)
</script>

<style scoped>
.page-title { font-size: 18px; font-weight: 700; color: #333; margin-bottom: 20px; }
.revenue { font-weight: 700; color: #FF3C00; }
.zero { color: #bbb; }
</style>
