<template>
  <div class="page">
    <h2>数据报表</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin:20px 0">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 营收趋势 -->
    <el-card style="margin-bottom:20px">
      <template #header>
        <div class="card-header">
          <span>营收趋势</span>
          <el-radio-group v-model="revenueType" @change="loadRevenue" size="small">
            <el-radio-button value="day">近7天</el-radio-button>
            <el-radio-button value="week">近4周</el-radio-button>
            <el-radio-button value="month">近6月</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <div ref="revenueChartRef" style="height:320px"></div>
    </el-card>

    <el-row :gutter="20">
      <!-- 会员增长 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>会员增长</span>
              <el-radio-group v-model="memberType" @change="loadMember" size="small">
                <el-radio-button value="day">近7天</el-radio-button>
                <el-radio-button value="week">近4周</el-radio-button>
                <el-radio-button value="month">近6月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="memberChartRef" style="height:280px"></div>
        </el-card>
      </el-col>

      <!-- 销售排行 -->
      <el-col :span="12">
        <el-card>
          <template #header><span>销售排行 TOP10</span></template>
          <div ref="salesChartRef" style="height:280px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboard, getRevenueTrend, getMemberGrowth, getSalesRanking, type DashboardData } from '@/api/report'

const revenueChartRef = ref<HTMLDivElement>()
const memberChartRef = ref<HTMLDivElement>()
const salesChartRef = ref<HTMLDivElement>()
let revenueChart: echarts.ECharts | null = null
let memberChart: echarts.ECharts | null = null
let salesChart: echarts.ECharts | null = null

const statCards = ref([
  { label: '今日营收', value: '¥0.00' },
  { label: '会员总数', value: '0' },
  { label: '寄养中', value: '0' },
  { label: '今日预约', value: '0' }
])

const revenueType = ref('day')
const memberType = ref('day')

async function loadDashboard() {
  const d: DashboardData = await getDashboard()
  statCards.value = [
    { label: '今日营收', value: `¥${d.todayRevenue.toFixed(2)}` },
    { label: '会员总数', value: String(d.totalMembers) },
    { label: '寄养中', value: String(d.boardingCount) },
    { label: '今日预约', value: String(d.todayAppts) }
  ]
}

async function loadRevenue() {
  const list = await getRevenueTrend(revenueType.value)
  const dates = list.map(r => r.date)
  const amounts = list.map(r => r.amount)
  revenueChart?.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', name: '元' },
    series: [{
      type: 'line', data: amounts, smooth: true,
      areaStyle: { color: 'rgba(64,158,255,0.15)' },
      itemStyle: { color: '#409EFF' }
    }]
  })
}

async function loadMember() {
  const list = await getMemberGrowth(memberType.value)
  const dates = list.map(r => r.date)
  const counts = list.map(r => r.count)
  memberChart?.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', name: '人' },
    series: [{
      type: 'bar', data: counts,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#67C23A' },
          { offset: 1, color: '#b3e19d' }
        ])
      }
    }]
  })
}

async function loadSales() {
  const list = await getSalesRanking()
  const names = list.map(r => r.name)
  const amounts = list.map(r => r.amount)
  salesChart?.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 100, right: 20, top: 10, bottom: 20 },
    xAxis: { type: 'value', name: '元' },
    yAxis: { type: 'category', data: names, inverse: true,
      axisLabel: { width: 90, overflow: 'truncate' } },
    series: [{
      type: 'bar', data: amounts,
      itemStyle: { color: '#e6a23c' }
    }]
  })
}

function handleResize() {
  revenueChart?.resize()
  memberChart?.resize()
  salesChart?.resize()
}

onMounted(async () => {
  await loadDashboard()
  await nextTick()
  revenueChart = echarts.init(revenueChartRef.value!)
  memberChart = echarts.init(memberChartRef.value!)
  salesChart = echarts.init(salesChartRef.value!)
  window.addEventListener('resize', handleResize)
  loadRevenue()
  loadMember()
  loadSales()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  revenueChart?.dispose()
  memberChart?.dispose()
  salesChart?.dispose()
})
</script>

<style scoped>
.page h2 { margin-bottom: 0; }
.stat-card { text-align: center; }
.stat-value { font-size: 28px; font-weight: bold; color: #409EFF; }
.stat-label { margin-top: 8px; color: #909399; font-size: 14px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
