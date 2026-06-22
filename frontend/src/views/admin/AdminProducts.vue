<template>
  <div>
    <div class="header-row">
      <h2 class="page-title">菜品管理</h2>
      <el-button class="btn-add" @click="openDialog(null)">+ 新增菜品</el-button>
    </div>
    <el-table :data="products" border style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="商家" width="120">
        <template #default="{ row }">{{ merchantName(row.merchantId) }}</template>
      </el-table-column>
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="description" label="描述" />
      <el-table-column label="价格" width="90">
        <template #default="{ row }">¥{{ Number(row.price).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog.visible" :title="dialog.id ? '编辑菜品' : '新增菜品'" width="400px">
      <el-form :model="dialog" label-width="70px">
        <el-form-item label="商家">
          <el-select v-model="dialog.merchantId" placeholder="选择商家" style="width:100%">
            <el-option v-for="m in merchants" :key="m.id" :label="m.username" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="dialog.name" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="dialog.description" /></el-form-item>
        <el-form-item label="价格"><el-input v-model="dialog.price" type="number" /></el-form-item>
        <el-form-item label="库存"><el-input v-model="dialog.stock" type="number" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button class="btn-add" :loading="dialog.loading" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { admin } from '../../api'
import { useMerchantFilter } from '../../composables/useMerchantFilter'
import { ElMessage, ElMessageBox } from 'element-plus'

const { merchants, effectiveIds } = useMerchantFilter()
const products = ref([])
const dialog = reactive({ visible: false, id: null, merchantId: null, name: '', description: '', price: '', stock: '', loading: false })

const merchantName = (id) => merchants.value.find(m => m.id === id)?.username ?? id ?? '-'

const load = async () => {
  try {
    const { data } = await admin.getProducts(effectiveIds.value)
    products.value = data
  } catch (e) {
    console.error(e)
  }
}

const openDialog = (row) => {
  if (row) {
    Object.assign(dialog, { id: row.id, merchantId: row.merchantId, name: row.name, description: row.description, price: row.price, stock: row.stock })
  } else {
    Object.assign(dialog, { id: null, merchantId: effectiveIds.value.length === 1 ? effectiveIds.value[0] : null, name: '', description: '', price: '', stock: '' })
  }
  dialog.visible = true
}

const handleSave = async () => {
  dialog.loading = true
  try {
    const payload = { merchantId: dialog.merchantId, name: dialog.name, description: dialog.description, price: dialog.price, stock: dialog.stock }
    if (dialog.id) {
      const { data } = await admin.updateProduct(dialog.id, payload)
      const idx = products.value.findIndex(p => p.id === data.id)
      if (idx !== -1) products.value[idx] = data
    } else {
      const { data } = await admin.createProduct(payload)
      products.value.push(data)
    }
    dialog.visible = false
    ElMessage.success('保存成功')
  } catch {
    ElMessage.error('保存失败')
  } finally {
    dialog.loading = false
  }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该菜品？', '提示', { type: 'warning' })
  await admin.deleteProduct(id)
  products.value = products.value.filter(p => p.id !== id)
  ElMessage.success('已删除')
}

onMounted(load)
watch(effectiveIds, load)
</script>

<style scoped>
.header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-title { font-size: 18px; font-weight: 700; color: #333; margin: 0; }
.btn-add { background: linear-gradient(90deg,#FF6034,#FF3C00) !important; color:#fff !important; border:none !important; border-radius:20px !important; }
</style>
