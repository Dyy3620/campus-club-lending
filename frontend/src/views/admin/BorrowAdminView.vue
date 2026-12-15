<template>
  <div class="admin-page">
    <div class="admin-page-head">
      <div>
        <span class="eyebrow">BORROW REVIEW</span>
        <h1>借用审核</h1>
        <p>审核通过后预占库存，再办理借出与归还；超过归还日期的借用中申请会自动标记逾期。</p>
      </div>
      <div class="head-note">
        <span class="head-note-num">{{ total }}</span>
        <span>条申请符合筛选条件</span>
      </div>
    </div>

    <div class="flow-note">
      <span>待审核</span><i></i><span>待领用</span><i></i><span>借用中</span><i></i><span>已归还</span>
    </div>

    <div class="filter-bar">
      <el-input v-model="filters.keyword" placeholder="搜索物资、申请人姓名或账号" clearable class="search-input" @keyup.enter="handleFilter">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="filters.status" placeholder="全部状态" clearable class="select" @change="handleFilter">
        <el-option v-for="option in statusOptions" :key="option.value" :label="option.label" :value="option.value" />
      </el-select>
      <button class="cl-button ghost" type="button" @click="reset">重置</button>
    </div>

    <div class="table-card">
      <el-table v-loading="loading" :data="items" empty-text="没有符合条件的借用申请">
        <el-table-column label="物资" min-width="190">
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

        <el-table-column label="申请人" width="130">
          <template #default="{ row }">
            <div class="person-cell">
              <strong>{{ row.applicantName }}</strong>
              <small>{{ row.applicantUsername }}</small>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="数量" width="70" align="center">
          <template #default="{ row }">{{ row.quantity }}</template>
        </el-table-column>

        <el-table-column label="归还日期" width="150">
          <template #default="{ row }">
            <div class="due-cell">
              <span>{{ row.dueDate }}</span>
              <el-tag v-if="row.overdue" type="danger" size="small" effect="light">逾期 {{ row.overdueDays }} 天</el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="申请时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>

        <el-table-column label="操作" min-width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button link type="primary" @click="openReview(row, true)">通过</el-button>
              <el-button link type="danger" @click="openReview(row, false)">拒绝</el-button>
            </template>
            <template v-else-if="row.status === 'APPROVED'">
              <el-button link type="primary" :loading="actionId === row.id" @click="pickup(row)">办理借出</el-button>
              <el-button link type="warning" @click="cancelApproved(row)">取消</el-button>
            </template>
            <template v-else-if="row.status === 'BORROWED'">
              <el-button link type="primary" :loading="actionId === row.id" @click="returnItem(row)">办理归还</el-button>
            </template>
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

    <el-dialog v-model="reviewDialog.visible" :title="reviewDialog.approve ? '通过借用申请' : '拒绝借用申请'" width="520px">
      <div class="review-info">
        <div>
          <span>物资</span>
          <strong>{{ reviewDialog.row?.equipmentName }}</strong>
        </div>
        <div>
          <span>申请人</span>
          <strong>{{ reviewDialog.row?.applicantName }}（{{ reviewDialog.row?.applicantUsername }}）</strong>
        </div>
        <div>
          <span>借用数量</span>
          <strong>{{ reviewDialog.row?.quantity }} 件</strong>
        </div>
        <div>
          <span>归还日期</span>
          <strong>{{ reviewDialog.row?.dueDate }}</strong>
        </div>
        <div class="review-purpose">
          <span>借用用途</span>
          <strong>{{ reviewDialog.row?.purpose }}</strong>
        </div>
      </div>

      <el-form label-position="top">
        <el-form-item :label="reviewDialog.approve ? '审核意见（可选）' : '拒绝原因（建议填写）'">
          <el-input
            v-model="reviewDialog.remark"
            type="textarea"
            :rows="3"
            maxlength="300"
            show-word-limit
            :placeholder="reviewDialog.approve ? '例如：请提前一天到物资库领取并试音。' : '例如：该时段物资已被占用，建议改借其他型号。'"
          />
        </el-form-item>
      </el-form>

      <div v-if="reviewDialog.approve" class="review-warning">
        <el-icon><WarningFilled /></el-icon>
        通过后将立即预占 {{ reviewDialog.row?.quantity }} 件库存，请确认库存充足。
      </div>

      <template #footer>
        <el-button @click="reviewDialog.visible = false">取消</el-button>
        <el-button :type="reviewDialog.approve ? 'primary' : 'danger'" :loading="reviewSaving" @click="submitReview">
          {{ reviewDialog.approve ? '确认通过' : '确认拒绝' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, borrowApi } from '../../api'

const statusOptions = [
  { value: 'PENDING', label: '待审核' },
  { value: 'APPROVED', label: '待领用' },
  { value: 'REJECTED', label: '已拒绝' },
  { value: 'BORROWED', label: '借用中' },
  { value: 'RETURNED', label: '已归还' },
  { value: 'CANCELLED', label: '已取消' }
]

const items = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)
const actionId = ref(null)
const reviewSaving = ref(false)
const filters = reactive({ status: '', keyword: '' })

const reviewDialog = reactive({
  visible: false,
  approve: true,
  row: null,
  remark: ''
})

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
    if (filters.status) params.status = filters.status
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    const data = await adminApi.borrowList(params)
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
  filters.status = ''
  filters.keyword = ''
  page.value = 1
  load()
}

function changePage(next) {
  page.value = next
  load()
}

function openReview(row, approve) {
  reviewDialog.row = row
  reviewDialog.approve = approve
  reviewDialog.remark = ''
  reviewDialog.visible = true
}

async function submitReview() {
  if (!reviewDialog.row || reviewSaving.value) return
  reviewSaving.value = true
  try {
    await adminApi.review(reviewDialog.row.id, {
      approve: reviewDialog.approve,
      remark: reviewDialog.remark
    })
    ElMessage.success(reviewDialog.approve ? '申请已通过，库存已预占' : '申请已拒绝')
    reviewDialog.visible = false
    load()
  } finally {
    reviewSaving.value = false
  }
}

async function pickup(row) {
  try {
    await ElMessageBox.confirm(
      `确认已向 ${row.applicantName} 借出 ${row.quantity} 件「${row.equipmentName}」吗？`,
      '办理借出',
      { confirmButtonText: '确认借出', cancelButtonText: '取消', type: 'info' }
    )
  } catch (e) {
    return
  }
  actionId.value = row.id
  try {
    await adminApi.pickup(row.id)
    ElMessage.success('已登记借出')
    load()
  } finally {
    actionId.value = null
  }
}

async function returnItem(row) {
  try {
    await ElMessageBox.confirm(
      `确认 ${row.applicantName} 已归还 ${row.quantity} 件「${row.equipmentName}」吗？`,
      '办理归还',
      { confirmButtonText: '确认归还', cancelButtonText: '取消', type: 'success' }
    )
  } catch (e) {
    return
  }
  actionId.value = row.id
  try {
    await adminApi.returnEquipment(row.id)
    ElMessage.success('已登记归还，库存已释放')
    load()
  } finally {
    actionId.value = null
  }
}

async function cancelApproved(row) {
  try {
    await ElMessageBox.confirm(
      `取消后将释放预占的 ${row.quantity} 件库存，确认取消「${row.equipmentName}」的已通过申请吗？`,
      '取消申请',
      { confirmButtonText: '确认取消', cancelButtonText: '再想想', type: 'warning' }
    )
  } catch (e) {
    return
  }
  await borrowApi.cancel(row.id)
  ElMessage.success('申请已取消，库存已释放')
  load()
}

onMounted(load)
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
  margin-bottom: 18px;
}

.admin-page-head h1 {
  margin: 9px 0 6px;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 40px;
}

.admin-page-head p {
  max-width: 650px;
  margin: 0;
  color: var(--cl-muted);
  font-size: 13px;
  line-height: 1.7;
}

.head-note {
  display: flex;
  align-items: baseline;
  gap: 7px;
  color: var(--cl-muted);
  font-size: 12px;
  white-space: nowrap;
}

.head-note-num {
  color: var(--cl-brand);
  font-family: Georgia, serif;
  font-size: 34px;
}

.flow-note {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  padding: 12px 16px;
  border: 1px solid #e4d9c3;
  border-radius: 12px;
  color: #8d7b5c;
  background: #fbf7ed;
  font-size: 11px;
  font-weight: 700;
}

.flow-note i {
  width: 24px;
  height: 1px;
  background: #d8c8ab;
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
  flex: 1.6;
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
.person-cell strong,
.person-cell small {
  display: block;
}

.equipment-cell strong,
.person-cell strong {
  font-size: 13px;
}

.equipment-cell small,
.person-cell small {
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

.review-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 18px;
  padding: 15px;
  border-radius: 12px;
  background: #f8f5ec;
}

.review-info > div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.review-info span {
  color: var(--cl-muted);
  font-size: 11px;
}

.review-info strong {
  font-size: 13px;
  line-height: 1.5;
}

.review-purpose {
  grid-column: 1 / -1;
}

.review-warning {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 12px;
  padding: 12px;
  border-radius: 10px;
  color: #8c6a2e;
  background: #fbf3e4;
  font-size: 11px;
  line-height: 1.6;
}

.review-warning .el-icon {
  flex: 0 0 auto;
  margin-top: 2px;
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

  .review-info {
    grid-template-columns: 1fr;
  }

  .review-purpose {
    grid-column: auto;
  }
}
</style>
