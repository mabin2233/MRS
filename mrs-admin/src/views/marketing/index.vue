<template>
  <div class="page">
    <el-card>
      <div class="toolbar">
        <span></span>
        <el-button type="primary" @click="showCouponDialog(null)">新增优惠券</el-button>
      </div>

      <el-table :data="coupons" stripe>
        <el-table-column prop="name" label="优惠券名称" width="160" />
        <el-table-column prop="typeName" label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.type === 'FULL_REDUCTION' ? 'success' : 'warning'">
              {{ row.typeName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="规则" width="200">
          <template #default="{ row }">
            <template v-if="row.type === 'FULL_REDUCTION'">
              满 ¥{{ row.threshold }} 减 ¥{{ row.discountValue }}
            </template>
            <template v-else>
              满 ¥{{ row.threshold }} 打 {{ (row.discountValue * 100).toFixed(0) }} 折
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="validDays" label="有效天数" width="80" />
        <el-table-column label="发放/使用" width="100">
          <template #default="{ row }">{{ row.usedCount || 0 }}/{{ row.totalCount || '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="70">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showGrantDialog(row)">发放</el-button>
            <el-button type="warning" link size="small" @click="showCouponDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 优惠券弹窗 -->
    <el-dialog v-model="couponVisible" :title="editingCoupon ? '编辑优惠券' : '新增优惠券'" width="500px">
      <el-form :model="couponForm" label-width="100px">
        <el-form-item label="名称" required>
          <el-input v-model="couponForm.name" placeholder="如: 新会员满100减20" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-radio-group v-model="couponForm.type">
            <el-radio value="FULL_REDUCTION">满减券</el-radio>
            <el-radio value="DISCOUNT">折扣券</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="使用门槛">
              <el-input-number v-model="couponForm.threshold" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="couponForm.type === 'FULL_REDUCTION' ? '减免金额' : '折扣'">
              <el-input-number v-model="couponForm.discountValue" :min="0"
                :precision="2" :step="couponForm.type === 'FULL_REDUCTION' ? 10 : 0.1"
                :max="couponForm.type === 'FULL_REDUCTION' ? 9999 : 1"
              />
              <span v-if="couponForm.type === 'DISCOUNT'" style="margin-left:4px;color:#909399">
                ({{ (couponForm.discountValue * 100).toFixed(0) }}折)
              </span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="发放数量">
              <el-input-number v-model="couponForm.totalCount" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有效天数">
              <el-input-number v-model="couponForm.validDays" :min="1" :max="365" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-switch v-model="couponForm.statusBool" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="couponVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCouponSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 发放弹窗 -->
    <el-dialog v-model="grantVisible" title="发放优惠券" width="400px">
      <el-form label-width="80px">
        <el-form-item label="优惠券">
          <span>{{ grantCouponName }}</span>
        </el-form-item>
        <el-form-item label="会员">
          <el-select v-model="grantMemberId" filterable remote
            :remote-method="searchMembers" placeholder="搜索手机号/姓名" style="width:100%">
            <el-option v-for="m in memberOptions" :key="m.id"
              :label="`${m.name} - ${m.phone}`" :value="m.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="grantVisible = false">取消</el-button>
        <el-button type="primary" @click="handleGrant" :disabled="!grantMemberId">发放</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMemberList, type MemberVO } from '@/api/member'
import {
  getCouponList, createCoupon, updateCoupon, deleteCoupon, grantCoupon,
  type CouponVO
} from '@/api/marketing'

const coupons = ref<CouponVO[]>([])

async function loadData() {
  coupons.value = await getCouponList()
}

// 优惠券弹窗
const couponVisible = ref(false)
const editingCoupon = ref<CouponVO | null>(null)
const couponForm = reactive({
  name: '', type: 'FULL_REDUCTION', threshold: 100, discountValue: 20,
  totalCount: 100, validDays: 30, statusBool: true
})

function showCouponDialog(row: CouponVO | null) {
  if (row) {
    editingCoupon.value = row
    couponForm.name = row.name; couponForm.type = row.type
    couponForm.threshold = row.threshold; couponForm.discountValue = row.discountValue
    couponForm.totalCount = row.totalCount || 100; couponForm.validDays = row.validDays || 30
    couponForm.statusBool = row.status === 1
  } else {
    editingCoupon.value = null
    couponForm.name = ''; couponForm.type = 'FULL_REDUCTION';
    couponForm.threshold = 100; couponForm.discountValue = 20
    couponForm.totalCount = 100; couponForm.validDays = 30; couponForm.statusBool = true
  }
  couponVisible.value = true
}

async function handleCouponSubmit() {
  const data = {
    name: couponForm.name, type: couponForm.type,
    threshold: couponForm.threshold, discountValue: couponForm.discountValue,
    totalCount: couponForm.totalCount, validDays: couponForm.validDays,
    status: couponForm.statusBool ? 1 : 0
  }
  if (editingCoupon.value) {
    await updateCoupon(editingCoupon.value.id, data)
  } else {
    await createCoupon(data)
  }
  ElMessage.success(editingCoupon.value ? '编辑成功' : '创建成功')
  couponVisible.value = false; editingCoupon.value = null
  loadData()
}

async function handleDelete(row: CouponVO) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteCoupon(row.id)
  ElMessage.success('删除成功')
  loadData()
}

// 发放
const grantVisible = ref(false)
const grantCouponId = ref(0)
const grantCouponName = ref('')
const grantMemberId = ref<number | null>(null)
const memberOptions = ref<MemberVO[]>([])

function showGrantDialog(row: CouponVO) {
  grantCouponId.value = row.id
  grantCouponName.value = row.name
  grantMemberId.value = null
  grantVisible.value = true
}

async function searchMembers(query: string) {
  if (!query) return
  const res = await getMemberList({ page: 1, size: 10, keyword: query })
  memberOptions.value = res.records
}

async function handleGrant() {
  await grantCoupon(grantCouponId.value, grantMemberId.value!)
  ElMessage.success('发放成功')
  grantVisible.value = false
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
</style>
