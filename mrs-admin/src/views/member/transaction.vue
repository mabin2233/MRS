<template>
  <div class="page">
    <el-row :gutter="20">
      <el-col :span="14">
        <el-card header="交易流水">
          <el-table :data="list" v-loading="loading" size="small" max-height="500">
            <el-table-column prop="orderNo" label="单号" width="180" />
            <el-table-column prop="type" label="类型" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="typeTag(row.type)">{{ typeLabel(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" width="90">
              <template #default="{ row }">¥{{ row.amount }}</template>
            </el-table-column>
            <el-table-column prop="points" label="积分" width="80" />
            <el-table-column prop="balanceAfter" label="余额" width="90">
              <template #default="{ row }">¥{{ row.balanceAfter }}</template>
            </el-table-column>
            <el-table-column prop="pointsAfter" label="积分结余" width="80" />
            <el-table-column prop="remark" label="备注" />
            <el-table-column prop="createTime" label="时间" width="170" />
          </el-table>
          <div class="pagination">
            <el-pagination v-model:current-page="page" v-model:page-size="size"
              :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next"
              @change="loadData" size="small" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card header="会员储值充值">
          <el-form label-width="80px">
            <el-form-item label="会员">
              <el-select v-model="rechargeMemberId" filterable remote
                :remote-method="searchMembers" placeholder="搜索手机号/姓名" style="width:100%">
                <el-option v-for="m in memberOptions" :key="m.id"
                  :label="`${m.name} - ${m.phone}`" :value="m.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="充值金额">
              <el-input-number v-model="rechargeAmount" :min="0" :step="100" style="width:200px" />
            </el-form-item>
            <el-form-item label="赠送金额">
              <el-input-number v-model="rechargeBonus" :min="0" :step="10" style="width:200px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleRecharge" :disabled="!rechargeMemberId || rechargeAmount <= 0">
                确认充值
              </el-button>
            </el-form-item>
          </el-form>
          <el-divider />

          <el-form label-width="80px">
            <el-form-item label="会员">
              <el-select v-model="pointsMemberId" filterable remote
                :remote-method="searchPointsMembers" placeholder="搜索手机号/姓名" style="width:100%">
                <el-option v-for="m in pointsMemberOptions" :key="m.id"
                  :label="`${m.name} - ${m.phone} [${m.points}分]`" :value="m.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="兑换积分">
              <el-input-number v-model="pointsToRedeem" :min="100" :step="100" style="width:200px" />
              <span style="margin-left:8px;color:#909399;font-size:12px">
                100积分 = 1元，可兑换 ¥{{ (pointsToRedeem / 100).toFixed(2) }}
              </span>
            </el-form-item>
            <el-form-item>
              <el-button type="warning" @click="handleRedeem" :disabled="!pointsMemberId || pointsToRedeem < 100">
                积分兑换余额
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMemberList, type MemberVO } from '@/api/member'
import { getTransactionList, recharge, redeemPoints, type Transaction } from '@/api/transaction'

const list = ref<Transaction[]>([])
const loading = ref(false)
const page = ref(1); const size = ref(10); const total = ref(0)

function typeTag(type: string) {
  const map: Record<string, string> = { RECHARGE: 'success', CONSUME: 'danger', REFUND: 'info', POINTS_EARN: '', POINTS_REDEEM: 'warning' }
  return map[type] || ''
}
function typeLabel(type: string) {
  const map: Record<string, string> = { RECHARGE: '充值', CONSUME: '消费', REFUND: '退款', POINTS_EARN: '积分获取', POINTS_REDEEM: '积分兑换' }
  return map[type] || type
}

async function loadData() {
  loading.value = true
  try {
    const res = await getTransactionList({ page: page.value, size: size.value })
    list.value = res.records; total.value = res.total
  } finally { loading.value = false }
}

// 充值
const rechargeMemberId = ref<number | null>(null)
const rechargeAmount = ref(100)
const rechargeBonus = ref(0)
const memberOptions = ref<MemberVO[]>([])

async function searchMembers(query: string) {
  if (!query) return
  const res = await getMemberList({ page: 1, size: 10, keyword: query })
  memberOptions.value = res.records
}

async function handleRecharge() {
  await recharge({ memberId: rechargeMemberId.value!, amount: rechargeAmount.value, bonus: rechargeBonus.value })
  ElMessage.success(`充值成功！到账 ¥${(rechargeAmount.value + rechargeBonus.value).toFixed(2)}`)
  rechargeMemberId.value = null; rechargeAmount.value = 100; rechargeBonus.value = 0
  loadData()
}

// 积分兑换
const pointsMemberId = ref<number | null>(null)
const pointsToRedeem = ref(100)
const pointsMemberOptions = ref<MemberVO[]>([])

async function searchPointsMembers(query: string) {
  if (!query) return
  const res = await getMemberList({ page: 1, size: 10, keyword: query })
  pointsMemberOptions.value = res.records
}

async function handleRedeem() {
  await redeemPoints({ memberId: pointsMemberId.value!, points: pointsToRedeem.value })
  ElMessage.success('积分兑换成功')
  pointsMemberId.value = null; pointsToRedeem.value = 100
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.pagination { margin-top: 12px; display: flex; justify-content: flex-end; }
</style>
