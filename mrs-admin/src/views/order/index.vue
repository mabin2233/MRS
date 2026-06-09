<template>
  <div class="page cashier">
    <el-row :gutter="20">
      <!-- 左侧：购物 -->
      <el-col :span="16">
        <el-card header="收银台">
          <!-- 选择会员 -->
          <div class="member-select">
            <span style="margin-right:12px;white-space:nowrap">会员：</span>
            <el-select
              v-model="selectedMemberId"
              filterable
              remote
              :remote-method="searchMembers"
              placeholder="搜索手机号/姓名"
              style="flex:1"
              @change="onMemberChange"
            >
              <el-option v-for="m in memberOptions" :key="m.id"
                :label="`${m.name} - ${m.phone} [${m.levelName}]`" :value="m.id" />
            </el-select>
            <template v-if="currentMember">
              <span style="margin-left:12px;color:#409EFF">积分: {{ currentMember.points }}</span>
              <span style="margin-left:8px;color:#67C23A">余额: ¥{{ currentMember.balance }}</span>
            </template>
          </div>

          <!-- 添加商品/服务 -->
          <div class="add-section">
            <el-tabs v-model="itemTab" style="margin-bottom:0">
              <el-tab-pane label="商品" name="product" />
              <el-tab-pane label="服务" name="service" />
            </el-tabs>
            <el-input v-model="searchKey" placeholder="搜索名称" prefix-icon="Search"
              style="width:200px;margin-right:8px" @keyup.enter="doSearch" />
            <el-button @click="doSearch">搜索</el-button>
          </div>

          <div class="search-results">
            <div v-for="item in searchResults" :key="item.id" class="result-item"
              @click="addToCart(item)">
              <span>{{ item.name }}</span>
              <span style="color:#e6a23c">¥{{ item.price }}</span>
            </div>
            <el-empty v-if="searchResults.length === 0 && searched" description="未找到" :image-size="40" />
          </div>

          <!-- 购物车 -->
          <div class="cart-title">购物车 ({{ cart.length }} 项)</div>
          <el-table :data="cart" size="small" max-height="300">
            <el-table-column prop="itemName" label="名称" />
            <el-table-column prop="price" label="单价" width="80">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column label="数量" width="120">
              <template #default="{ row }">
                <el-input-number v-model="row.quantity" :min="1" :max="99" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="小计" width="100">
              <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="60">
              <template #default="{ $index }">
                <el-button type="danger" link size="small" @click="cart.splice($index, 1)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="cart.length > 0" class="cart-total">
            合计: <span class="total-price">¥{{ totalAmount.toFixed(2) }}</span>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：结算 -->
      <el-col :span="8">
        <el-card header="结算">
          <div class="settle-item">
            <span>商品总额</span>
            <span>¥{{ totalAmount.toFixed(2) }}</span>
          </div>
          <div class="settle-item">
            <span>使用积分</span>
            <el-input-number v-model="pointsToUse" :min="0" :max="currentMember?.points || 0"
              size="small" style="width:120px" />
          </div>
          <div class="settle-item" style="color:#67C23A">
            <span>积分抵扣</span>
            <span>-¥{{ (pointsToUse / 100).toFixed(2) }}</span>
          </div>
          <div class="settle-item settle-total">
            <span>应付金额</span>
            <span class="total-price">¥{{ finalAmount.toFixed(2) }}</span>
          </div>
          <el-divider />
          <div class="settle-item">
            <span>支付方式</span>
            <el-radio-group v-model="payType">
              <el-radio value="CASH">现金</el-radio>
              <el-radio value="SCAN">扫码</el-radio>
              <el-radio value="STORED">储值卡</el-radio>
            </el-radio-group>
          </div>
          <el-button type="primary" size="large" style="width:100%;margin-top:16px"
            :disabled="!selectedMemberId || cart.length === 0" :loading="checkingOut"
            @click="handleCheckout">
            确认收款 ¥{{ finalAmount.toFixed(2) }}
          </el-button>
        </el-card>

        <!-- 历史订单 -->
        <el-card header="最近订单" style="margin-top:16px">
          <div v-for="o in recentOrders" :key="o.id" class="recent-order"
            @click="showOrderDetail(o)">
            <div style="display:flex;justify-content:space-between">
              <span>{{ o.orderNo }}</span>
              <strong>¥{{ o.paidAmount }}</strong>
            </div>
            <div style="font-size:12px;color:#909399">{{ o.memberName }} · {{ o.createTime }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="orderDetailVisible" title="订单详情" width="500px">
      <div v-if="orderDetail">
        <p><strong>订单号：</strong>{{ orderDetail.orderNo }}</p>
        <p><strong>会员：</strong>{{ orderDetail.memberName }}</p>
        <p><strong>支付方式：</strong>{{ orderDetail.payType === 'STORED' ? '储值卡' : orderDetail.payType === 'SCAN' ? '扫码' : '现金' }}</p>
        <el-table :data="orderDetail.details" size="small">
          <el-table-column prop="itemName" label="项目" />
          <el-table-column prop="quantity" label="数量" width="60" />
          <el-table-column prop="price" label="单价" width="80" />
          <el-table-column prop="subtotal" label="小计" width="80" />
        </el-table>
        <div style="text-align:right;margin-top:12px">
          <span>优惠: ¥{{ orderDetail.discountAmount }} </span>
          <strong style="font-size:18px;color:#f56c6c">实付: ¥{{ orderDetail.paidAmount }}</strong>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMemberList, getMemberDetail, type MemberVO } from '@/api/member'
import { searchProducts, getServiceList, type Product, type ServiceItem } from '@/api/product'
import { createOrder, getOrderList, type OrderVO } from '@/api/order'

const selectedMemberId = ref<number | null>(null)
const currentMember = ref<MemberVO | null>(null)
const memberOptions = ref<MemberVO[]>([])

async function searchMembers(query: string) {
  if (!query || query.length < 1) return
  const res = await getMemberList({ page: 1, size: 20, keyword: query })
  memberOptions.value = res.records
}
async function onMemberChange(id: number) {
  currentMember.value = await getMemberDetail(id)
}

// 搜索商品/服务
const itemTab = ref('product')
const searchKey = ref('')
const searched = ref(false)
const searchResults = ref<(Product | ServiceItem)[]>([])

async function doSearch() {
  searched.value = true
  if (itemTab.value === 'product') {
    searchResults.value = await searchProducts(searchKey.value || '')
  } else {
    const services = await getServiceList()
    if (searchKey.value) {
      searchResults.value = services.filter(s => s.name.includes(searchKey.value))
    } else {
      searchResults.value = services
    }
  }
}

// 购物车
interface CartItem {
  itemType: string; itemId: number; itemName: string; quantity: number; price: number
}
const cart = ref<CartItem[]>([])

function addToCart(item: any) {
  const existing = cart.value.find(c => c.itemId === item.id && c.itemType === (itemTab.value === 'product' ? 'PRODUCT' : 'SERVICE'))
  if (existing) {
    existing.quantity++
  } else {
    cart.value.push({
      itemType: itemTab.value === 'product' ? 'PRODUCT' : 'SERVICE',
      itemId: item.id,
      itemName: item.name,
      quantity: 1,
      price: item.price
    })
  }
}

const totalAmount = computed(() => {
  return cart.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
})

// 结算
const pointsToUse = ref(0)
const payType = ref('CASH')

const finalAmount = computed(() => {
  const discount = pointsToUse.value / 100
  return Math.max(0, totalAmount.value - discount)
})

const checkingOut = ref(false)

async function handleCheckout() {
  if (cart.value.length === 0) return
  checkingOut.value = true
  try {
    const order = await createOrder({
      memberId: selectedMemberId.value!,
      items: cart.value.map(c => ({
        itemType: c.itemType,
        itemId: c.itemId,
        itemName: c.itemName,
        quantity: c.quantity,
        price: c.price
      })),
      payType: payType.value,
      pointsUsed: pointsToUse.value,
      cashAmount: finalAmount.value
    })
    ElMessage.success(`收款成功！订单号: ${order.orderNo}`)
    cart.value = []
    pointsToUse.value = 0
    // 刷新会员信息
    if (selectedMemberId.value) {
      currentMember.value = await getMemberDetail(selectedMemberId.value)
    }
    loadRecentOrders()
  } finally {
    checkingOut.value = false
  }
}

// 最近订单
const recentOrders = ref<OrderVO[]>([])
const orderDetailVisible = ref(false)
const orderDetail = ref<OrderVO | null>(null)

async function loadRecentOrders() {
  const res = await getOrderList({ page: 1, size: 5 })
  recentOrders.value = res.records
}

function showOrderDetail(o: OrderVO) {
  orderDetail.value = o
  orderDetailVisible.value = true
}

onMounted(loadRecentOrders)
</script>

<style scoped>
.cashier :deep(.el-card__header) { padding: 12px 16px; font-weight: bold; }
.member-select { display: flex; align-items: center; margin-bottom: 16px; }
.add-section { display: flex; align-items: center; margin-bottom: 8px; }
.search-results {
  display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 16px;
  max-height: 150px; overflow-y: auto;
}
.result-item {
  display: flex; justify-content: space-between; gap: 16px;
  padding: 6px 12px; border: 1px solid #dcdfe6; border-radius: 4px;
  cursor: pointer; font-size: 13px;
}
.result-item:hover { border-color: #409EFF; background: #ecf5ff; }
.cart-title { font-weight: bold; margin: 16px 0 8px; }
.cart-total { text-align: right; margin-top: 12px; }
.total-price { font-size: 22px; font-weight: bold; color: #f56c6c; }
.settle-item { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.settle-total { font-size: 16px; font-weight: bold; margin-top: 8px; }
.recent-order {
  padding: 8px 0; border-bottom: 1px solid #f0f0f0; cursor: pointer;
}
.recent-order:last-child { border-bottom: none; }
.recent-order:hover { background: #f5f7fa; }
</style>
