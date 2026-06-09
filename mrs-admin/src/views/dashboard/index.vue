<template>
  <div class="dashboard">
    <h2>工作台</h2>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="6" v-for="card in cards" :key="card.label">
        <el-card shadow="hover" class="stat-card" v-loading="loading">
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getDashboard, type DashboardData } from '@/api/report'

const loading = ref(false)
const data = ref<DashboardData>({ todayRevenue: 0, totalMembers: 0, boardingCount: 0, todayAppts: 0 })

const cards = computed(() => [
  { label: '今日营收', value: `¥${data.value.todayRevenue.toFixed(2)}` },
  { label: '会员总数', value: String(data.value.totalMembers) },
  { label: '寄养中宠物', value: String(data.value.boardingCount) },
  { label: '今日预约', value: String(data.value.todayAppts) }
])

onMounted(async () => {
  loading.value = true
  try {
    data.value = await getDashboard()
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.dashboard h2 { margin-bottom: 0; }
.stat-card { text-align: center; }
.stat-value { font-size: 28px; font-weight: bold; color: #409EFF; }
.stat-label { margin-top: 8px; color: #909399; font-size: 14px; }
</style>
