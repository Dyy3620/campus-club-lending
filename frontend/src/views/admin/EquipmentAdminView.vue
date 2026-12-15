<template>
  <div class="admin-page">
    <div class="admin-page-head">
      <div>
        <span class="eyebrow">EQUIPMENT MANAGEMENT</span>
        <h1>物资管理</h1>
        <p>新增、修改、下架物资，并维护库存总数与可借数量。</p>
      </div>
      <button class="cl-button" type="button" @click="openCreate">
        <el-icon><Plus /></el-icon> 新增物资
      </button>
    </div>

    <div class="filter-bar">
      <el-input v-model="filters.keyword" placeholder="搜索名称或存放地点" clearable class="search-input" @keyup.enter="handleFilter">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="filters.categoryId" placeholder="全部分类" clearable class="select" @change="handleFilter">
        <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
      </el-select>
      <el-select v-model="filters.status" placeholder="全部状态" clearable class="select" @change="handleFilter">
        <el-option label="可借用" value="AVAILABLE" />
        <el-option label="维护中" value="MAINTENANCE" />
        <el-option label="已停用" value="RETIRED" />
      </el-select>
      <button class="cl-button ghost" type="button" @click="reset">重置</button>
    </div>

    <div class="table-card">
      <el-table v-loading="loading" :data="items" empty-text="没有符合条件的物资">
        <el-table-column label="物资" min-width="220">
          <template #default="{ row }">
            <div class="equipment-cell">
              <span class="cell-icon">{{ row.categoryIcon }}</span>
              <div>
                <strong>{{ row.name }}</strong>
                <small>编号 #{{ row.id }}</small>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="分类" width="110">
          <template #default="{ row }">{{ row.categoryName }}</template>
        </el-table-column>

        <el-table-column label="库存（可借 / 总数）" width="170">
          <template #default="{ row }">
            <div class="stock-cell">
              <strong>{{ row.availableStock }} / {{ row.totalStock }}</strong>
              <span>已占用 {{ row.reservedStock }} 件</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="存放地点" min-width="190" show-overflow-tooltip prop="location" />

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-pagination
      v-if="total > 0"
      :current-page="page"
      :page-size="size"
      :total="total"
      layout="prev, pager, next"
      hide-on-single-page
      @current-change="changePage"
    />

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑物资' : '新增物资'" width="590px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="物资名称" prop="name">
            <el-input v-model="form.name" maxlength="80" placeholder="例如：双十五寸有源音响套装" />
          </el-form-item>
          <el-form-item label="物资分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
              <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
            </el-select>
          </el-form-item>
        </div>

        <div class="form-grid">
          <el-form-item label="库存总数" prop="totalStock">
            <el-input-number v-model="form.totalStock" :min="1" :max="9999" style="width: 100%" />
          </el-form-item>
          <el-form-item label="物资状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option label="可借用" value="AVAILABLE" />
              <el-option label="维护中" value="MAINTENANCE" />
              <el-option label="已停用" value="RETIRED" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="存放地点" prop="location">
          <el-input v-model="form.location" maxlength="120" placeholder="例如：大学生活动中心 A103 物资库" />
        </el-form-item>

        <el-form-item label="物资说明" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            maxlength="1000"
            show-word-limit
            placeholder="写清物资包含哪些配件、适合什么活动、使用注意事项。"
          />
        </el-form-item>

        <p v-if="editingId" class="dialog-hint">库存总数不能低于当前已借出和待领用的数量；调整总数时系统会自动重算可借数量。</p>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, categoryApi } from '../../api'

const categories = ref([])
const items = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref()

const filters = reactive({
  keyword: '',
  categoryId: null,
  status: ''
})

const form = reactive({
  name: '',
  categoryId: null,
  description: '',
  location: '',
  totalStock: 1,
  status: 'AVAILABLE'
})

const rules = {
  name: [{ required: true, message: '请输入物资名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择物资分类', trigger: 'change' }],
  totalStock: [{ required: true, message: '请输入库存总数', trigger: 'change' }],
  location: [{ required: true, message: '请输入存放地点', trigger: 'blur' }]
}

function statusType(value) {
  return { AVAILABLE: 'success', MAINTENANCE: 'warning', RETIRED: 'info' }[value] || 'info'
}

async function load() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.categoryId) params.categoryId = filters.categoryId
    if (filters.status) params.status = filters.status
    const data = await adminApi.equipmentList(params)
    items.value = data.items || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function handleFilter() {
  page.value = 1
  load()
}

function reset() {
  filters.keyword = ''
  filters.categoryId = null
  filters.status = ''
  page.value = 1
  load()
}

function changePage(next) {
  page.value = next
  load()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    categoryId: categories.value[0]?.id || null,
    description: '',
    location: '',
    totalStock: 1,
    status: 'AVAILABLE'
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    categoryId: row.categoryId,
    description: row.description || '',
    location: row.location,
    totalStock: row.totalStock,
    status: row.status
  })
  dialogVisible.value = true
}

async function save() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid || saving.value) return
  saving.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await adminApi.updateEquipment(editingId.value, payload)
      ElMessage.success('物资信息已更新')
    } else {
      await adminApi.createEquipment(payload)
      ElMessage.success('新物资已入库')
    }
    dialogVisible.value = false
    if (!editingId.value) {
      page.value = 1
    }
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除物资「${row.name}」吗？已有借用记录的物资不能删除。`, '删除物资', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  await adminApi.deleteEquipment(row.id)
  ElMessage.success('物资已删除')
  if (items.value.length === 1 && page.value > 1) {
    page.value -= 1
  }
  load()
}

onMounted(async () => {
  categories.value = (await categoryApi.list()) || []
  load()
})
</script>

<style scoped>
.admin-page {
  padding-top: 4px;
}

.admin-page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.admin-page-head h1 {
  margin: 9px 0 6px;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 40px;
}

.admin-page-head p {
  margin: 0;
  color: var(--cl-muted);
  font-size: 13px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  padding: 14px;
  border: 1px solid var(--cl-line);
  border-radius: 15px;
  background: rgba(255, 255, 255, 0.75);
}

.search-input {
  flex: 1.5;
}

.select {
  width: 150px;
}

.table-card {
  overflow: hidden;
  border: 1px solid var(--cl-line);
  border-radius: 17px;
  background: rgba(255, 255, 255, 0.8);
  box-shadow: 0 12px 30px rgba(31, 55, 45, 0.05);
}

.equipment-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.cell-icon {
  display: grid;
  width: 38px;
  height: 38px;
  flex: 0 0 auto;
  place-items: center;
  border-radius: 11px;
  background: #f0f5f1;
  font-size: 20px;
}

.equipment-cell strong,
.equipment-cell small,
.stock-cell strong,
.stock-cell span {
  display: block;
}

.equipment-cell strong,
.stock-cell strong {
  font-size: 13px;
}

.equipment-cell small,
.stock-cell span {
  margin-top: 3px;
  color: var(--cl-muted);
  font-size: 11px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.dialog-hint {
  margin: 0;
  padding: 10px 12px;
  border-radius: 9px;
  color: #8c7c60;
  background: #faf5e9;
  font-size: 11px;
  line-height: 1.6;
}

@media (max-width: 820px) {
  .admin-page-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .filter-bar {
    flex-wrap: wrap;
  }

  .search-input {
    flex-basis: 100%;
  }

  .form-grid {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
