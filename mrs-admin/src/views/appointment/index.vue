<template>
  <div class="page">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <div class="toolbar">
            <div style="display:flex;gap:8px;align-items:center">
              <el-button @click="prevMonth"><el-icon><ArrowLeft /></el-icon></el-button>
              <span style="font-size:18px;font-weight:bold">{{ year }}年 {{ month }}月</span>
              <el-button @click="nextMonth"><el-icon><ArrowRight /></el-icon></el-button>
            </div>
            <el-button type="primary" @click="showCreateDialog">新增预约</el-button>
          </div>

          <!-- 简易月历 -->
          <div class="calendar">
            <div class="cal-header">
              <div v-for="d in dayNames" :key="d" class="cal-cell cal-day-name">{{ d }}</div>
            </div>
            <div v-for="(week, wi) in calendarWeeks" :key="wi" class="cal-row">
              <div
                v-for="(day, di) in week"
                :key="di"
                class="cal-cell"
                :class="{
                  'cal-other': !day.currentMonth,
                  'cal-today': day.isToday,
                  'cal-selected': selectedDate === day.dateStr,
                  'cal-has-appt': day.apptCount > 0
                }"
                @click="selectDate(day)"
              >
                <div class="cal-date">{{ day.day }}</div>
                <div v-if="day.apptCount > 0" class="cal-badge">{{ day.apptCount }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card :title="selectedDate ? `${selectedDate} 预约` : '当日预约'">
          <div v-if="!selectedDate" style="color:#909399;text-align:center;padding:20px">
            请选择日期
          </div>
          <div v-else-if="appointments.length === 0" style="color:#909399;text-align:center;padding:20px">
            该日无预约
          </div>
          <div v-for="appt in appointments" :key="appt.id" class="appt-item">
            <div class="appt-time">{{ appt.apptTime }}</div>
            <div class="appt-info">
              <div class="appt-title">
                {{ appt.memberName }} - {{ appt.serviceName }}
                <el-tag :type="statusTag(appt.status)" size="small">{{ appt.statusName }}</el-tag>
              </div>
              <div class="appt-sub">宠物: {{ appt.petName }} · 时长: {{ appt.serviceDuration }}分钟</div>
              <div v-if="appt.remark" class="appt-remark">备注: {{ appt.remark }}</div>
            </div>
            <div class="appt-actions">
              <template v-if="appt.status === 'PENDING'">
                <el-button type="success" size="small" @click="handleConfirm(appt.id)">确认</el-button>
                <el-button type="danger" size="small" @click="handleCancel(appt.id)">取消</el-button>
              </template>
              <el-button v-if="appt.status === 'CONFIRMED'" type="primary" size="small"
                @click="handleComplete(appt.id)">完成</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增预约弹窗 -->
    <el-dialog v-model="dialogVisible" title="新增预约" width="500px">
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="会员" required>
          <el-select v-model="form.memberId" filterable remote
            :remote-method="searchMembers" placeholder="搜索手机号/姓名" style="width:100%"
            @change="onMemberChange">
            <el-option v-for="m in memberOptions" :key="m.id"
              :label="`${m.name} - ${m.phone}`" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="宠物" required>
          <el-select v-model="form.petId" placeholder="请先选会员" style="width:100%">
            <el-option v-for="p in petOptions" :key="p.id"
              :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务" required>
          <el-select v-model="form.serviceId" placeholder="选择服务" style="width:100%">
            <el-option v-for="s in serviceOptions" :key="s.id"
              :label="`${s.name} (${s.duration}分钟 ¥${s.price})`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="日期">
              <el-date-picker v-model="form.apptDate" type="date"
                value-format="YYYY-MM-DD" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="时段">
              <el-select v-model="form.apptTime" style="width:100%">
                <el-option v-for="t in timeSlots" :key="t" :label="t" :value="t" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMemberList, type MemberVO } from '@/api/member'
import { getPetList, type Pet } from '@/api/pet'
import { getServiceList, type ServiceItem } from '@/api/product'
import {
  getAppointmentsByMonth, getAppointmentsByDate,
  createAppointment, confirmAppointment, completeAppointment, cancelAppointment,
  type AppointmentVO
} from '@/api/appointment'

const dayNames = ['日', '一', '二', '三', '四', '五', '六']
const timeSlots = ['09:00-10:00', '10:00-11:00', '11:00-12:00', '13:00-14:00',
  '14:00-15:00', '15:00-16:00', '16:00-17:00', '17:00-18:00']

const now = new Date()
const year = ref(now.getFullYear())
const month = ref(now.getMonth() + 1)
const selectedDate = ref('')
const appointments = ref<AppointmentVO[]>([])
const monthAppts = ref<AppointmentVO[]>([])

function prevMonth() {
  if (month.value === 1) { year.value--; month.value = 12 }
  else month.value--
  loadMonthData()
}
function nextMonth() {
  if (month.value === 12) { year.value++; month.value = 1 }
  else month.value++
  loadMonthData()
}

async function loadMonthData() {
  monthAppts.value = await getAppointmentsByMonth(year.value, month.value)
}
async function selectDate(day: any) {
  if (!day.currentMonth) return
  selectedDate.value = day.dateStr
  appointments.value = await getAppointmentsByDate(day.dateStr)
}

function statusTag(status: string) {
  const map: Record<string, string> = { PENDING: 'info', CONFIRMED: 'warning', COMPLETED: 'success', CANCELLED: 'danger' }
  return map[status] || ''
}

// 月历生成
interface CalDay { day: number; dateStr: string; currentMonth: boolean; isToday: boolean; apptCount: number }
const calendarWeeks = computed(() => {
  const firstDay = new Date(year.value, month.value - 1, 1)
  const lastDay = new Date(year.value, month.value, 0)
  const startDayOfWeek = firstDay.getDay()
  const totalDays = lastDay.getDate()

  const todayStr = new Date().toISOString().slice(0, 10)

  // 按日期统计预约数
  const countMap: Record<string, number> = {}
  for (const a of monthAppts.value) {
    countMap[a.apptDate] = (countMap[a.apptDate] || 0) + 1
  }

  const days: CalDay[] = []
  // 上月填充
  for (let i = startDayOfWeek - 1; i >= 0; i--) {
    const d = new Date(year.value, month.value - 1, -i)
    days.push({ day: d.getDate(), dateStr: d.toISOString().slice(0, 10), currentMonth: false, isToday: false, apptCount: 0 })
  }
  // 本月
  for (let i = 1; i <= totalDays; i++) {
    const dateStr = `${year.value}-${String(month.value).padStart(2, '0')}-${String(i).padStart(2, '0')}`
    days.push({
      day: i, dateStr, currentMonth: true,
      isToday: dateStr === todayStr,
      apptCount: countMap[dateStr] || 0
    })
  }
  // 下月填充
  const remaining = 7 - (days.length % 7)
  if (remaining < 7) {
    for (let i = 1; i <= remaining; i++) {
      const d = new Date(year.value, month.value, i)
      days.push({ day: d.getDate(), dateStr: d.toISOString().slice(0, 10), currentMonth: false, isToday: false, apptCount: 0 })
    }
  }

  const weeks: CalDay[][] = []
  for (let i = 0; i < days.length; i += 7) {
    weeks.push(days.slice(i, i + 7))
  }
  return weeks
})

// 创建预约
const dialogVisible = ref(false)
const memberOptions = ref<MemberVO[]>([])
const petOptions = ref<Pet[]>([])
const serviceOptions = ref<ServiceItem[]>([])
const form = reactive({
  memberId: null as number | null, petId: null as number | null,
  serviceId: null as number | null, apptDate: '', apptTime: '09:00-10:00', remark: ''
})

async function searchMembers(query: string) {
  if (!query) return
  const res = await getMemberList({ page: 1, size: 10, keyword: query })
  memberOptions.value = res.records
}
async function onMemberChange(id: number) {
  form.petId = null
  petOptions.value = await getPetList(id)
}

function showCreateDialog() {
  form.memberId = null; form.petId = null; form.serviceId = null
  form.apptDate = selectedDate.value || new Date().toISOString().slice(0, 10)
  form.apptTime = '09:00-10:00'; form.remark = ''
  getServiceList().then(s => serviceOptions.value = s)
  dialogVisible.value = true
}

async function handleCreate() {
  await createAppointment({
    memberId: form.memberId!, petId: form.petId!, serviceId: form.serviceId!,
    apptDate: form.apptDate, apptTime: form.apptTime, remark: form.remark
  })
  ElMessage.success('预约创建成功')
  dialogVisible.value = false
  loadMonthData()
  if (selectedDate.value) appointments.value = await getAppointmentsByDate(selectedDate.value)
}

async function handleConfirm(id: number) {
  await confirmAppointment(id)
  ElMessage.success('已确认')
  appointments.value = await getAppointmentsByDate(selectedDate.value)
  loadMonthData()
}
async function handleComplete(id: number) {
  await completeAppointment(id)
  ElMessage.success('已完成')
  appointments.value = await getAppointmentsByDate(selectedDate.value)
  loadMonthData()
}
async function handleCancel(id: number) {
  await cancelAppointment(id)
  ElMessage.success('已取消')
  appointments.value = await getAppointmentsByDate(selectedDate.value)
  loadMonthData()
}

onMounted(loadMonthData)
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.calendar { border: 1px solid #ebeef5; border-radius: 4px; }
.cal-header { display: grid; grid-template-columns: repeat(7, 1fr); background: #f5f7fa; }
.cal-day-name { padding: 8px 0; text-align: center; font-weight: bold; font-size: 13px; }
.cal-row { display: grid; grid-template-columns: repeat(7, 1fr); }
.cal-cell { min-height: 60px; padding: 4px; cursor: pointer; border-right: 1px solid #f0f0f0; border-bottom: 1px solid #f0f0f0; position: relative; }
.cal-cell:nth-child(7n) { border-right: none; }
.cal-other { background: #fafafa; cursor: default; }
.cal-other .cal-date { color: #c0c4cc; }
.cal-today { background: #ecf5ff; }
.cal-today .cal-date { color: #409EFF; font-weight: bold; }
.cal-selected { outline: 2px solid #409EFF; outline-offset: -2px; }
.cal-date { font-size: 14px; }
.cal-badge {
  position: absolute; top: 2px; right: 4px;
  background: #f56c6c; color: #fff; font-size: 10px;
  width: 18px; height: 18px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
}
.appt-item {
  display: flex; gap: 12px; padding: 12px 0; border-bottom: 1px solid #f0f0f0;
}
.appt-time { font-weight: bold; color: #409EFF; white-space: nowrap; min-width: 80px; }
.appt-info { flex: 1; }
.appt-title { display: flex; gap: 8px; align-items: center; margin-bottom: 4px; }
.appt-sub { font-size: 12px; color: #909399; }
.appt-remark { font-size: 12px; color: #e6a23c; margin-top: 2px; }
.appt-actions { display: flex; flex-direction: column; gap: 4px; }
</style>
