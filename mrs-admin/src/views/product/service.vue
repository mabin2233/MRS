<template>
  <div class="page">
    <el-card>
      <div class="toolbar">
        <span></span>
        <el-button type="primary" @click="showDialog(null)">新增服务</el-button>
      </div>

      <el-table :data="list" stripe>
        <el-table-column prop="name" label="服务名称" width="140" />
        <el-table-column prop="price" label="标准价" width="80">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="70">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button type="warning" link size="small" @click="showPriceDialog(row)">会员价</el-button>
            <el-button type="primary" link size="small" @click="showDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 服务弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editingItem ? '编辑服务' : '新增服务'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="标准价">
              <el-input-number v-model="form.price" :precision="2" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="时长(分)">
              <el-input-number v-model="form.duration" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.statusBool" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 会员价弹窗 -->
    <el-dialog v-model="priceVisible" title="会员等级定价" width="400px">
      <el-form label-width="100px">
        <el-form-item v-for="(label, lv) in levelLabels" :key="lv" :label="label">
          <el-input-number v-model="priceForm[lv]" :precision="2" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="priceVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePrices">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getServiceList, addService, updateService, deleteService,
  getServicePrices, saveServicePrices,
  type ServiceItem, type ServicePrice
} from '@/api/product'

const levelLabels: Record<number, string> = { 0: '普通会员', 1: '银卡会员', 2: '金卡会员', 3: '钻石会员' }
const list = ref<ServiceItem[]>([])

async function loadData() {
  list.value = await getServiceList()
}

const dialogVisible = ref(false)
const editingItem = ref<ServiceItem | null>(null)
const form = reactive({
  name: '', price: 0, duration: null as number | null, description: '', statusBool: true
})

function showDialog(row: ServiceItem | null) {
  if (row) {
    editingItem.value = row
    form.name = row.name; form.price = row.price; form.duration = row.duration
    form.description = row.description || ''; form.statusBool = row.status === 1
  } else {
    editingItem.value = null
    form.name = ''; form.price = 0; form.duration = null; form.description = ''; form.statusBool = true
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const data = {
    name: form.name, price: form.price, duration: form.duration,
    description: form.description, status: form.statusBool ? 1 : 0
  }
  if (editingItem.value) {
    await updateService(editingItem.value.id, data)
  } else {
    await addService(data)
  }
  ElMessage.success(editingItem.value ? '编辑成功' : '新增成功')
  dialogVisible.value = false; editingItem.value = null
  loadData()
}

async function handleDelete(row: ServiceItem) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteService(row.id)
  ElMessage.success('删除成功')
  loadData()
}

// 会员价
const priceVisible = ref(false)
const priceServiceId = ref(0)
const priceForm = reactive<Record<number, number>>({ 0: 0, 1: 0, 2: 0, 3: 0 })

async function showPriceDialog(row: ServiceItem) {
  priceServiceId.value = row.id
  // 默认值
  priceForm[0] = row.price; priceForm[1] = row.price; priceForm[2] = row.price; priceForm[3] = row.price
  try {
    const prices = await getServicePrices(row.id)
    for (const p of prices) {
      priceForm[p.memberLevel] = p.price
    }
  } catch { /* 忽略 */ }
  priceVisible.value = true
}

async function handleSavePrices() {
  const prices: ServicePrice[] = []
  for (const [lv, price] of Object.entries(priceForm)) {
    prices.push({ id: 0, serviceId: priceServiceId.value, memberLevel: Number(lv), price } as ServicePrice)
  }
  await saveServicePrices(priceServiceId.value, prices)
  ElMessage.success('会员价保存成功')
  priceVisible.value = false
}

onMounted(loadData)
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
</style>
