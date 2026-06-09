<template>
  <div class="page">
    <el-card>
      <!-- 选择会员 -->
      <div class="toolbar">
        <div style="display:flex;align-items:center;gap:12px">
          <span>选择会员：</span>
          <el-select
            v-model="selectedMemberId"
            filterable
            remote
            :remote-method="searchMembers"
            placeholder="搜索手机号/姓名"
            style="width:280px"
            @change="onMemberChange"
          >
            <el-option
              v-for="m in memberOptions"
              :key="m.id"
              :label="`${m.name} - ${m.phone}`"
              :value="m.id"
            />
          </el-select>
        </div>
        <el-button
          type="primary"
          :disabled="!selectedMemberId"
          @click="showPetDialog = true"
        >
          添加宠物
        </el-button>
      </div>

      <!-- 宠物卡片列表 -->
      <div v-if="pets.length" class="pet-grid">
        <el-card
          v-for="pet in pets"
          :key="pet.id"
          shadow="hover"
          class="pet-card"
        >
          <div class="pet-info">
            <el-avatar :size="60" :src="pet.photo">
              <el-icon :size="30"><Picture /></el-icon>
            </el-avatar>
            <div class="pet-detail">
              <div class="pet-name">{{ pet.name }}</div>
              <div>{{ pet.breed || '未知品种' }}</div>
              <div class="pet-meta">
                <el-tag size="small">{{ pet.gender }}</el-tag>
                <el-tag v-if="pet.neutered" size="small" type="warning">已绝育</el-tag>
                <span v-if="pet.weight"> {{ pet.weight }}kg</span>
              </div>
              <div v-if="pet.birthDate" class="pet-date">出生: {{ pet.birthDate }}</div>
              <div v-if="pet.note" class="pet-note">备注: {{ pet.note }}</div>
            </div>
          </div>
          <div class="pet-actions">
            <el-button size="small" @click="showHealthDialog(pet)">健康记录</el-button>
            <el-button size="small" type="primary" @click="editPet(pet)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDeletePet(pet)">删除</el-button>
          </div>
        </el-card>
      </div>
      <el-empty v-else description="请选择会员查看宠物" />
    </el-card>

    <!-- 宠物弹窗 -->
    <el-dialog
      v-model="showPetDialog"
      :title="editingPet ? '编辑宠物' : '添加宠物'"
      width="500px"
    >
      <el-form ref="petFormRef" :model="petForm" label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="petForm.name" placeholder="宠物名称" />
        </el-form-item>
        <el-form-item label="品种">
          <el-input v-model="petForm.breed" placeholder="如: 金毛、英短" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="petForm.gender">
            <el-radio value="公">公</el-radio>
            <el-radio value="母">母</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="petForm.birthDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="毛色">
          <el-input v-model="petForm.color" placeholder="毛色" />
        </el-form-item>
        <el-form-item label="体重(kg)">
          <el-input-number v-model="petForm.weight" :precision="1" :step="0.5" :min="0" />
        </el-form-item>
        <el-form-item label="绝育">
          <el-switch v-model="petForm.neuteredBool" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="petForm.note" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPetDialog = false">取消</el-button>
        <el-button type="primary" @click="handlePetSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 健康记录弹窗 -->
    <el-dialog v-model="showHealthDialogVisible" title="健康记录" width="600px">
      <div style="margin-bottom:12px">
        <el-button type="primary" size="small" @click="showAddHealth = true">添加记录</el-button>
      </div>
      <el-table :data="healthRecords" size="small" max-height="300">
        <el-table-column prop="recordType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="healthTypeColor(row.recordType)">{{ row.recordType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="recordDate" label="日期" width="120" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="操作" width="70">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleDeleteHealth(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="showAddHealth" style="margin-top:16px;padding:12px;background:#f5f7fa;border-radius:4px">
        <el-form inline size="small">
          <el-form-item label="类型">
            <el-select v-model="healthForm.recordType" style="width:100px">
              <el-option v-for="t in healthTypes" :key="t.value" :label="t.label" :value="t.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="日期">
            <el-date-picker
              v-model="healthForm.recordDate"
              type="date"
              value-format="YYYY-MM-DD"
              style="width:140px"
            />
          </el-form-item>
          <el-form-item label="描述">
            <el-input v-model="healthForm.description" placeholder="描述" style="width:200px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleAddHealth">保存</el-button>
            <el-button @click="showAddHealth = false">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMemberList, type MemberVO } from '@/api/member'
import {
  getPetList, addPet, updatePet, deletePet,
  getHealthRecords, addHealthRecord, deleteHealthRecord,
  type Pet, type PetHealth
} from '@/api/pet'

const selectedMemberId = ref<number | null>(null)
const memberOptions = ref<MemberVO[]>([])
const pets = ref<Pet[]>([])
const currentPet = ref<Pet | null>(null)

const healthTypes = [
  { label: '疫苗', value: 'vaccine' },
  { label: '驱虫', value: 'deworm' },
  { label: '体检', value: 'exam' },
  { label: '其他', value: 'other' }
]

function healthTypeColor(type: string) {
  const map: Record<string, string> = { vaccine: 'success', deworm: 'warning', exam: 'info', other: '' }
  return map[type] || ''
}

async function searchMembers(query: string) {
  if (!query || query.length < 1) return
  const res = await getMemberList({ page: 1, size: 20, keyword: query })
  memberOptions.value = res.records
}

async function onMemberChange() {
  if (!selectedMemberId.value) return
  pets.value = await getPetList(selectedMemberId.value)
}

// 宠物弹窗
const showPetDialog = ref(false)
const editingPet = ref<Pet | null>(null)
const petForm = reactive({
  name: '',
  breed: '',
  gender: '公',
  birthDate: '',
  color: '',
  weight: null as number | null,
  neuteredBool: false,
  note: ''
})

function editPet(pet: Pet) {
  editingPet.value = pet
  petForm.name = pet.name
  petForm.breed = pet.breed || ''
  petForm.gender = pet.gender || '公'
  petForm.birthDate = pet.birthDate || ''
  petForm.color = pet.color || ''
  petForm.weight = pet.weight
  petForm.neuteredBool = pet.neutered === 1
  petForm.note = pet.note || ''
  showPetDialog.value = true
}

async function handlePetSubmit() {
  if (!petForm.name) {
    ElMessage.warning('请输入宠物名称')
    return
  }
  const data = {
    memberId: selectedMemberId.value!,
    name: petForm.name,
    breed: petForm.breed,
    gender: petForm.gender,
    birthDate: petForm.birthDate || null,
    color: petForm.color,
    weight: petForm.weight,
    neutered: petForm.neuteredBool ? 1 : 0,
    note: petForm.note
  }
  if (editingPet.value) {
    await updatePet(editingPet.value.id, data)
    ElMessage.success('编辑成功')
  } else {
    await addPet(data)
    ElMessage.success('添加成功')
  }
  showPetDialog.value = false
  editingPet.value = null
  onMemberChange()
}

async function handleDeletePet(pet: Pet) {
  await ElMessageBox.confirm(`确定删除宠物「${pet.name}」吗？`, '提示', { type: 'warning' })
  await deletePet(pet.id)
  ElMessage.success('删除成功')
  onMemberChange()
}

// 健康记录
const showHealthDialogVisible = ref(false)
const healthRecords = ref<PetHealth[]>([])
const showAddHealth = ref(false)
const healthForm = reactive({
  recordType: 'vaccine',
  recordDate: new Date().toISOString().slice(0, 10),
  description: ''
})

async function showHealthDialog(pet: Pet) {
  currentPet.value = pet
  healthRecords.value = await getHealthRecords(pet.id)
  showHealthDialogVisible.value = true
  showAddHealth.value = false
}

async function handleAddHealth() {
  await addHealthRecord({
    petId: currentPet.value!.id,
    recordType: healthForm.recordType,
    recordDate: healthForm.recordDate,
    description: healthForm.description
  })
  ElMessage.success('添加成功')
  healthRecords.value = await getHealthRecords(currentPet.value!.id)
  showAddHealth.value = false
  healthForm.description = ''
}

async function handleDeleteHealth(id: number) {
  await deleteHealthRecord(id)
  ElMessage.success('删除成功')
  healthRecords.value = await getHealthRecords(currentPet.value!.id)
}
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.pet-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 16px;
}
.pet-card {
  border: 1px solid #ebeef5;
}
.pet-info {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}
.pet-detail {
  flex: 1;
}
.pet-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 4px;
}
.pet-meta {
  display: flex;
  gap: 6px;
  align-items: center;
  margin-top: 6px;
}
.pet-date, .pet-note {
  color: #909399;
  font-size: 12px;
  margin-top: 4px;
}
.pet-actions {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
