<template>
  <div class="my-page page-shell">
    <div class="my-head">
      <div>
        <span class="eyebrow">MY BORROW RECORDS</span>
        <h1>我的借用</h1>
        <p>查看申请进度、领用提醒和归还日期，进行中的申请可以在这里取消。</p>
      </div>
      <router-link to="/equipment" class="cl-button">继续浏览物资</router-link>
    </div>

    <div class="my-toolbar">
      <el-select v-model="status" placeholder="全部状态" clearable class="status-select" @change="handleFilter">
        <el-option v-for="option in statusOptions" :key="option.value" :label="option.label" :value="option.value" />
      </el-select>
      <span class="toolbar-note">共 {{ total }} 条申请记录</span>
    </div>

    <div class="table-card">
      <el-table v-loading="loading" :data="items" empty-text="还没有借用记录，去物资大厅挑一件吧">
        <el-table-column label="物资" min-width="240">
          <template #default="{ row }">
            <div class="equipment-cell">
              <span class="cell-icon">{{ row.categoryIcon }}</span>
              <div>
                <strong>{{ row.equipmentName }}</strong>
                <small>{{ row.categoryName }}</small>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="数量" width="80" align="center">
          <template #default="{ row }">{{ row.quantity }} 件</template>
        </el-table-column>

        <el-table-column label="归还日期" width="150">
          <template #default="{ row }">
            <div class="due-cell">
              <span>{{ row.dueDate }}</span>
              <el-tag v-if="row.overdue" type="danger" size="small" effect="light">逾期 {{ row.overdueDays }} 天</el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="申请时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING' || row.status === 'APPROVED'"
              link
              type="primary"
              :loading="cancellingId === row.id"
              @click="cancel(row)"
            >
              取消申请
            </el-button>
            <span v-else class="muted">—</span>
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

    <div class="my-note">
      <el-icon><InfoFilled /></el-icon>
      <span>待审核申请可随时取消；已通过但还未领用的申请取消后会立即释放预占库存。借用中的物资请由管理员办理归还。</span>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { borrowApi } from '../api'

const statusOptions = [
  { value: 'PENDING', label: '待审核' },
  { value: 'APPROVED', label: '待领用' },
  { value: 'BORROWED', label: '借用中' },
  { value: 'RETURNED', label: '已归还' },
  { value: 'REJECTED', label: '已拒绝' },
  { value: 'CANCELLED', label: '已取消' }
]

const status = ref('')
const page = ref(1)
const size = 8
const total = ref(0)
const items = ref([])
const loading = ref(false)
const cancellingId = ref(null)

function statusType(value) {
  return {
    PENDING: 'warning',
    APPROVED: 'primary',
    BORROWED: 'success',
    RETURNED: 'info',
    REJECTED: 'danger',
    CANCELLED: 'info'
  }[value] || 'info'
}

function formatDateTime(value) {
  if (!value) return '-'
  return new Date(value).toLocaleString('zh-CN', { hour12: false })
}

async function load() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (status.value) params.status = status.value
    const data = await borrowApi.my(params)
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

function changePage(next) {
  page.value = next
  load()
}

async function cancel(row) {
  try {
    await ElMessageBox.confirm(
      row.status === 'APPROVED'
        ? `取消后将释放预占的 ${row.quantity} 件库存，确认取消「${row.equipmentName}」的申请吗？`
        : `确认取消「${row.equipmentName}」的借用申请吗？`,
      '取消申请',
      { confirmButtonText: '确认取消', cancelButtonText: '再想想', type: 'warning' }
    )
  } catch (e) {
    return
  }
  cancellingId.value = row.id
  try {
    await borrowApi.cancel(row.id)
    ElMessage.success('申请已取消')
    load()
  } finally {
    cancellingId.value = null
  }
}

onMounted(load)
</script>

<style scoped>
.my-page {
  padding-top: 46px;
}

.my-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
}

.my-head h1 {
  margin: 12px 0 10px;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 46px;
}

.my-head p {
  margin: 0;
  color: var(--cl-muted);
  font-size: 13px;
  line-height: 1.7;
}

.my-toolbar {
  display: flex;
  align-items: center;
  gap: 14px;
  margin: 26px 0 14px;
}

.status-select {
  width: 170px;
}

.toolbar-note {
  margin-left: auto;
  color: var(--cl-muted);
  font-size: 12px;
}

.table-card {
  overflow: hidden;
  border: 1px solid var(--cl-line);
  border-radius: 17px;
  background: rgba(255, 255, 255, 0.78);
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
.equipment-cell small {
  display: block;
}

.equipment-cell strong {
  font-size: 13px;
}

.equipment-cell small {
  margin-top: 3px;
  color: var(--cl-muted);
  font-size: 11px;
}

.due-cell {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  font-size: 12px;
}

.my-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 22px;
  padding: 14px 16px;
  border: 1px dashed #ddd3bf;
  border-radius: 12px;
  color: #8d856f;
  background: #fbf8ef;
  font-size: 12px;
  line-height: 1.7;
}

.my-note .el-icon {
  flex: 0 0 auto;
  margin-top: 2px;
  color: var(--cl-gold);
}

@media (max-width: 720px) {
  .my-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .my-head h1 {
    font-size: 38px;
  }

  .my-toolbar {
    align-items: stretch;
    flex-direction: column;
  }

  .status-select {
    width: 100%;
  }

  .toolbar-note {
    margin-left: 0;
  }
}
</style>
