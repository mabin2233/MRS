<template>
  <div class="page">
    <el-card>
      <div class="toolbar">
        <div style="display:flex;gap:12px;align-items:center">
          <el-select v-model="statusFilter" placeholder="寄养状态" clearable style="width:120px" @change="loadData">
            <el-option label="待入住" value="PENDING" />
            <el-option label="寄养中" value="BOARDING" />
            <el-option label="已接走" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
          <el-input
            v-model="keyword"
            placeholder="搜索会员/宠物"
            clearable
            style="width:200px"
            prefix-icon="Search"
            @keyup.enter="loadData"
          />
        </div>
        <el-button type="primary" @click="showCreateDialog">新增寄养</el-button>
      </div>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="memberName" label="会员" width="100" />
        <el-table-column prop="memberPhone" label="手机号" width="130" />
        <el-table-column prop="petName" label="宠物" width="100" />
        <el-table-column prop="petBreed" label="品种" width="80" />
        <el-table-column prop="checkInDate" label="入住日期" width="120" />
        <el-table-column prop="checkOutDate" label="预计离店" width="120" />
        <el-table-column prop="actualCheckOut" label="实际离店" width="120" />
        <el-table-column prop="dailyRate" label="每日费用" width="90">
          <template #default="{ row }">
            <span style="color:#e6a23c">¥{{ row.dailyRate }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="days" label="天数" width="60" />
        <el-table-column prop="totalAmount" label="总费用" width="100">
          <template #default="{ row }">
            <strong v-if="row.totalAmount" style="color:#f56c6c">¥{{ row.totalAmount }}</strong>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING' || row.status === 'BOARDING'"
              type="success"
              link
              size="small"
              @click="showCheckoutDialog(row)"
            >
              接走
            </el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger"
              link
              size="small"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增寄养弹窗 -->
    <el-dialog v-model="createVisible" title="新增寄养" width="550px" @close="resetCreateForm">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="100px">
        <!-- 选择会员 -->
        <el-form-item label="会员" prop="memberId">
          <el-select
            v-model="createForm.memberId"
            filterable
            remote
            :remote-method="searchMembers"
            placeholder="搜索手机号/姓名"
            style="width:100%"
            @change="onMemberSelected"
          >
            <el-option
              v-for="m in memberOptions"
              :key="m.id"
              :label="`${m.name} - ${m.phone}`"
              :value="m.id"
            />
          </el-select>
        </el-form-item>
        <!-- 选择宠物 -->
        <el-form-item label="宠物" prop="petId">
          <el-select v-model="createForm.petId" placeholder="请先选择会员" style="width:100%">
            <el-option
              v-for="p in petOptions"
              :key="p.id"
              :label="`${p.name} (${p.breed || '未知'})`"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="入住日期" prop="checkInDate">
              <el-date-picker
                v-model="createForm.checkInDate"
                type="date"
                value-format="YYYY-MM-DD"
                style="width:100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计离店" prop="checkOutDate">
              <el-date-picker
                v-model="createForm.checkOutDate"
                type="date"
                value-format="YYYY-MM-DD"
                style="width:100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="每日费用" prop="dailyRate">
          <el-input-number
            v-model="createForm.dailyRate"
            :precision="2"
            :step="10"
            :min="0"
            style="width:200px"
          />
          <span style="margin-left:8px;color:#909399">元/天</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="createForm.remark"
            type="textarea"
            :rows="2"
            placeholder="特殊饮食、用药提醒等"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>

    <!-- 接走弹窗 -->
    <el-dialog v-model="checkoutVisible" title="宠物接走" width="400px">
      <el-form label-width="80px">
        <el-form-item label="实际离店日期">
          <el-date-picker
            v-model="checkoutDate"
            type="date"
            value-format="YYYY-MM-DD"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item v-if="checkoutDays > 0" label="寄养天数">
          <span style="font-size:18px;color:#409EFF">{{ checkoutDays }} 天</span>
        </el-form-item>
        <el-form-item v-if="checkoutAmount > 0" label="预估费用">
          <span style="font-size:20px;color:#f56c6c;font-weight:bold">
            ¥{{ checkoutAmount.toFixed(2) }}
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkoutVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCheckout">确认接走</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMemberList, type MemberVO } from '@/api/member'
import { getPetList, type Pet } from '@/api/pet'
import {
  getBoardingList, createBoarding, checkOutBoarding, cancelBoarding,
  type BoardingVO
} from '@/api/boarding'

const list = ref<BoardingVO[]>([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const statusFilter = ref('')
const keyword = ref('')

function statusTagType(status: string) {
  const map: Record<string, string> = {
    PENDING: 'info', BOARDING: 'warning', COMPLETED: 'success', CANCELLED: 'danger'
  }
  return map[status] || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const res = await getBoardingList({
      page: page.value, size: size.value,
      status: statusFilter.value || undefined,
      keyword: keyword.value || undefined
    })
    list.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

// 新增寄养
const createVisible = ref(false)
const creating = ref(false)
const createFormRef = ref()
const memberOptions = ref<MemberVO[]>([])
const petOptions = ref<Pet[]>([])

const createForm = reactive({
  memberId: null as number | null,
  petId: null as number | null,
  checkInDate: new Date().toISOString().slice(0, 10),
  checkOutDate: '',
  dailyRate: 50,
  remark: ''
})

const createRules = {
  memberId: [{ required: true, message: '请选择会员', trigger: 'change' }],
  petId: [{ required: true, message: '请选择宠物', trigger: 'change' }],
  checkInDate: [{ required: true, message: '请选择入住日期', trigger: 'change' }],
  checkOutDate: [{ required: true, message: '请选择预计离店日期', trigger: 'change' }],
  dailyRate: [{ required: true, message: '请输入每日费用', trigger: 'blur' }]
}

async function searchMembers(query: string) {
  if (!query || query.length < 1) return
  const res = await getMemberList({ page: 1, size: 20, keyword: query })
  memberOptions.value = res.records
}

async function onMemberSelected(memberId: number) {
  createForm.petId = null
  petOptions.value = await getPetList(memberId)
}

function showCreateDialog() {
  resetCreateForm()
  createVisible.value = true
}

function resetCreateForm() {
  createForm.memberId = null
  createForm.petId = null
  createForm.checkInDate = new Date().toISOString().slice(0, 10)
  createForm.checkOutDate = ''
  createForm.dailyRate = 50
  createForm.remark = ''
  petOptions.value = []
  memberOptions.value = []
}

async function handleCreate() {
  const valid = await createFormRef.value?.validate().catch(() => false)
  if (!valid) return
  creating.value = true
  try {
    await createBoarding({
      memberId: createForm.memberId!,
      petId: createForm.petId!,
      checkInDate: createForm.checkInDate,
      checkOutDate: createForm.checkOutDate,
      dailyRate: createForm.dailyRate,
      remark: createForm.remark
    })
    ElMessage.success('寄养登记成功')
    createVisible.value = false
    loadData()
  } finally {
    creating.value = false
  }
}

// 接走
const checkoutVisible = ref(false)
const checkoutId = ref(0)
const checkoutDate = ref('')
const checkoutDailyRate = ref(0)
const checkoutCheckInDate = ref('')

const checkoutDays = computed(() => {
  if (!checkoutDate.value || !checkoutCheckInDate.value) return 0
  const start = new Date(checkoutCheckInDate.value)
  const end = new Date(checkoutDate.value)
  const diff = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24))
  return Math.max(1, diff)
})

const checkoutAmount = computed(() => {
  return checkoutDays.value * checkoutDailyRate.value
})

function showCheckoutDialog(row: BoardingVO) {
  checkoutId.value = row.id
  checkoutDate.value = row.actualCheckOut || new Date().toISOString().slice(0, 10)
  checkoutDailyRate.value = row.dailyRate
  checkoutCheckInDate.value = row.checkInDate
  checkoutVisible.value = true
}

async function handleCheckout() {
  await checkOutBoarding(checkoutId.value, checkoutDate.value)
  ElMessage.success('接走成功')
  checkoutVisible.value = false
  loadData()
}

async function handleCancel(row: BoardingVO) {
  await ElMessageBox.confirm('确定取消该寄养记录吗？', '提示', { type: 'warning' })
  await cancelBoarding(row.id)
  ElMessage.success('已取消')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
