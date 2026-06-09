<template>
  <div class="page">
    <el-card>
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="搜索姓名/手机号/卡号"
          clearable
          style="width: 280px"
          prefix-icon="Search"
          @keyup.enter="loadData"
        />
        <el-button type="primary" @click="showAddDialog">新增会员</el-button>
      </div>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="cardNo" label="会员卡号" width="160" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="gender" label="性别" width="60" />
        <el-table-column prop="levelName" label="等级" width="100">
          <template #default="{ row }">
            <el-tag :type="levelTagType(row.level)">{{ row.levelName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalSpent" label="累计消费" width="100" />
        <el-table-column prop="points" label="积分" width="80" />
        <el-table-column prop="balance" label="储值余额" width="100" />
        <el-table-column prop="status" label="状态" width="70">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑会员' : '新增会员'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" :disabled="isEdit" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="isEdit" label="状态">
          <el-switch v-model="form.statusBool" active-text="正常" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMemberList, registerMember, updateMember, deleteMember, type MemberVO } from '@/api/member'

const list = ref<MemberVO[]>([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref()
const editId = ref(0)

const form = reactive({
  phone: '',
  name: '',
  password: '',
  gender: '男',
  statusBool: true
})

const rules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function levelTagType(level: number) {
  const map: Record<number, string> = { 0: '', 1: 'warning', 2: 'success', 3: 'danger' }
  return map[level] || ''
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMemberList({ page: page.value, size: size.value, keyword: keyword.value })
    list.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function showAddDialog() {
  isEdit.value = false
  editId.value = 0
  form.phone = ''
  form.name = ''
  form.password = ''
  form.gender = '男'
  form.statusBool = true
  dialogVisible.value = true
}

function showEditDialog(row: MemberVO) {
  isEdit.value = true
  editId.value = row.id
  form.phone = row.phone
  form.name = row.name
  form.password = ''
  form.gender = row.gender
  form.statusBool = row.status === 1
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateMember(editId.value, {
        name: form.name,
        gender: form.gender,
        status: form.statusBool ? 1 : 0
      })
      ElMessage.success('编辑成功')
    } else {
      await registerMember({
        phone: form.phone,
        name: form.name,
        password: form.password,
        gender: form.gender
      })
      ElMessage.success('注册成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row: MemberVO) {
  await ElMessageBox.confirm(`确定删除会员「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteMember(row.id)
  ElMessage.success('删除成功')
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
