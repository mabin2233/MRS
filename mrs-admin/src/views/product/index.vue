<template>
  <div class="page">
    <el-row :gutter="20">
      <!-- 分类管理 -->
      <el-col :span="5">
        <el-card header="商品分类">
          <div v-for="cat in categories" :key="cat.id"
            class="cat-item"
            :class="{ active: selectedCategoryId === cat.id }"
            @click="selectedCategoryId = cat.id; loadData()"
          >
            <span>{{ cat.name }}</span>
            <el-button type="danger" link size="small" @click.stop="handleDeleteCat(cat)">×</el-button>
          </div>
          <div style="margin-top:12px;display:flex;gap:8px">
            <el-input v-model="newCatName" size="small" placeholder="新分类名" />
            <el-button size="small" type="primary" @click="addCategory">添加</el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 商品列表 -->
      <el-col :span="19">
        <el-card>
          <div class="toolbar">
            <el-input v-model="keyword" placeholder="搜索商品名称/条码" clearable style="width:220px"
              prefix-icon="Search" @keyup.enter="loadData" />
            <el-button type="primary" @click="showProdDialog(null)">新增商品</el-button>
          </div>

          <el-table :data="list" v-loading="loading" stripe>
            <el-table-column prop="name" label="名称" width="160" />
            <el-table-column prop="barcode" label="条码" width="130" />
            <el-table-column prop="price" label="售价" width="80">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column prop="costPrice" label="成本价" width="80" />
            <el-table-column prop="stock" label="库存" width="60" />
            <el-table-column prop="unit" label="单位" width="60" />
            <el-table-column prop="status" label="状态" width="70">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '上架' : '下架' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="showProdDialog(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDeleteProd(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination v-model:current-page="page" v-model:page-size="size"
              :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next"
              @change="loadData" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 商品弹窗 -->
    <el-dialog v-model="prodVisible" :title="editingProd ? '编辑商品' : '新增商品'" width="500px">
      <el-form ref="prodFormRef" :model="prodForm" label-width="80px">
        <el-form-item label="分类" required>
          <el-select v-model="prodForm.categoryId" style="width:100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称" required>
          <el-input v-model="prodForm.name" />
        </el-form-item>
        <el-form-item label="条码">
          <el-input v-model="prodForm.barcode" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="售价">
              <el-input-number v-model="prodForm.price" :precision="2" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="成本价">
              <el-input-number v-model="prodForm.costPrice" :precision="2" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存">
              <el-input-number v-model="prodForm.stock" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="单位">
          <el-input v-model="prodForm.unit" placeholder="个/包/瓶" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="prodForm.statusBool" active-text="上架" inactive-text="下架" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="prodVisible = false">取消</el-button>
        <el-button type="primary" @click="handleProdSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getCategoryList, addCategory as apiAddCategory, deleteCategory,
  getProductList, addProduct, updateProduct, deleteProduct,
  type ProductCategory, type Product
} from '@/api/product'

const categories = ref<ProductCategory[]>([])
const selectedCategoryId = ref<number | null>(null)
const newCatName = ref('')

async function loadCategories() {
  categories.value = await getCategoryList()
}
async function addCategory() {
  if (!newCatName.value) return
  await apiAddCategory({ name: newCatName.value, sort: 0 })
  ElMessage.success('添加成功')
  newCatName.value = ''
  loadCategories()
}
async function handleDeleteCat(cat: ProductCategory) {
  await ElMessageBox.confirm(`确定删除分类「${cat.name}」吗？`, '提示', { type: 'warning' })
  await deleteCategory(cat.id)
  if (selectedCategoryId.value === cat.id) selectedCategoryId.value = null
  loadCategories()
  loadData()
}

// 商品列表
const list = ref<Product[]>([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')

async function loadData() {
  loading.value = true
  try {
    const res = await getProductList({
      page: page.value, size: size.value,
      categoryId: selectedCategoryId.value || undefined,
      keyword: keyword.value || undefined
    })
    list.value = res.records
    total.value = res.total
  } finally { loading.value = false }
}

const prodVisible = ref(false)
const editingProd = ref<Product | null>(null)
const prodForm = reactive({
  categoryId: null as number | null,
  name: '', barcode: '', price: 0, costPrice: null as number | null,
  stock: 0, unit: '个', statusBool: true
})

function showProdDialog(row: Product | null) {
  if (row) {
    editingProd.value = row
    prodForm.categoryId = row.categoryId
    prodForm.name = row.name
    prodForm.barcode = row.barcode || ''
    prodForm.price = row.price
    prodForm.costPrice = row.costPrice
    prodForm.stock = row.stock
    prodForm.unit = row.unit
    prodForm.statusBool = row.status === 1
  } else {
    editingProd.value = null
    prodForm.categoryId = categories.value[0]?.id || null
    prodForm.name = ''; prodForm.barcode = ''; prodForm.price = 0
    prodForm.costPrice = null; prodForm.stock = 0; prodForm.unit = '个'; prodForm.statusBool = true
  }
  prodVisible.value = true
}

async function handleProdSubmit() {
  const data = {
    categoryId: prodForm.categoryId,
    name: prodForm.name,
    barcode: prodForm.barcode,
    price: prodForm.price,
    costPrice: prodForm.costPrice,
    stock: prodForm.stock,
    unit: prodForm.unit,
    status: prodForm.statusBool ? 1 : 0
  }
  if (editingProd.value) {
    await updateProduct(editingProd.value.id, data)
  } else {
    await addProduct(data)
  }
  ElMessage.success(editingProd.value ? '编辑成功' : '新增成功')
  prodVisible.value = false
  editingProd.value = null
  loadData()
}

async function handleDeleteProd(row: Product) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteProduct(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => { loadCategories(); loadData() })
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
.cat-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 12px; cursor: pointer; border-radius: 4px; margin-bottom: 4px;
}
.cat-item:hover { background: #f0f2f5; }
.cat-item.active { background: #ecf5ff; color: #409EFF; }
</style>
