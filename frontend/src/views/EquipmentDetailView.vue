<template>
  <div class="detail-page page-shell">
    <div class="breadcrumb">
      <router-link to="/equipment">物资大厅</router-link>
      <span>/</span>
      <span v-if="equipment">{{ equipment.categoryName }}</span>
      <span v-if="equipment">/</span>
      <span v-if="equipment">{{ equipment.name }}</span>
    </div>

    <div v-loading="loading" class="detail-wrap">
      <template v-if="equipment">
        <div class="detail-main">
          <div class="detail-visual">
            <span class="big-icon">{{ equipment.categoryIcon }}</span>
            <span class="visual-name">{{ equipment.categoryName }}</span>
          </div>

          <div class="detail-copy">
            <div class="title-row">
              <span class="eyebrow">EQUIPMENT DETAIL</span>
              <span class="state-tag" :class="stateClass">
                <span class="status-dot"></span>{{ stateText }}
              </span>
            </div>
            <h1>{{ equipment.name }}</h1>
            <p class="detail-desc">{{ equipment.description || '管理员还没有补充这段物资的详细说明。' }}</p>

            <div class="detail-facts">
              <div>
                <el-icon><Location /></el-icon>
                <span>存放地点</span>
                <strong>{{ equipment.location }}</strong>
              </div>
              <div>
                <el-icon><Box /></el-icon>
                <span>物资分类</span>
                <strong>{{ equipment.categoryName }}</strong>
              </div>
              <div>
                <el-icon><Calendar /></el-icon>
                <span>上架时间</span>
                <strong>{{ formatDate(equipment.createdAt) }}</strong>
              </div>
            </div>

            <div class="stock-panel">
              <div class="stock-head">
                <span>库存状态</span>
                <strong>{{ equipment.availableStock }} <small>件可借</small></strong>
              </div>
              <div class="stock-track">
                <span :style="{ width: `${percent}%` }"></span>
              </div>
              <div class="stock-meta">
                <span>库存总量 {{ equipment.totalStock }} 件</span>
                <span>已占用 {{ equipment.reservedStock }} 件</span>
              </div>
            </div>
          </div>
        </div>

        <aside class="borrow-panel">
          <span class="eyebrow">BORROW THIS</span>
          <h2>借用这件物资？</h2>
          <p>填写用途和归还日期，管理员审核通过后，库存会为你预占。</p>

          <div class="borrow-steps">
            <div><span>01</span>提交申请</div>
            <div><span>02</span>管理员审核</div>
            <div><span>03</span>到库领取</div>
            <div><span>04</span>按期归还</div>
          </div>

          <button
            class="cl-button borrow-btn"
            type="button"
            :disabled="!equipment.available"
            @click="openBorrow"
          >
            {{ borrowButtonText }}
          </button>
          <router-link v-if="authState.token" to="/my/borrows" class="my-link">查看我的借用记录 →</router-link>
          <router-link v-else :to="{ path: '/login', query: { redirect: route.fullPath } }" class="my-link">
            登录后查看借用记录 →
          </router-link>

          <div class="borrow-tip">
            <el-icon><InfoFilled /></el-icon>
            <span>请按实际活动需要填写数量；领用后请勿转借，归还前检查配件是否齐全。</span>
          </div>
        </aside>
      </template>

      <div v-else-if="!loading" class="empty-block">
        这件物资不存在，可能已被下架。
        <router-link to="/equipment" class="back-link">返回物资大厅</router-link>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="提交借用申请" width="520px" destroy-on-close>
      <div class="dialog-equipment">
        <span class="dialog-icon">{{ equipment?.categoryIcon }}</span>
        <div>
          <strong>{{ equipment?.name }}</strong>
          <span>当前可借 {{ equipment?.availableStock }} 件 · 归还日期不可早于今天</span>
        </div>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="借用数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" :max="equipment?.availableStock || 1" />
        </el-form-item>
        <el-form-item label="预计归还日期" prop="dueDate">
          <el-date-picker
            v-model="form.dueDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择归还日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="借用用途" prop="purpose">
          <el-input
            v-model="form.purpose"
            type="textarea"
            :rows="3"
            maxlength="300"
            show-word-limit
            placeholder="例如：用于 2026 年迎新晚会主舞台扩声，借用 2 只音箱。"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitBorrow">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { borrowApi, equipmentApi } from '../api'
import { authState } from '../store/auth'

const props = defineProps({
  id: { type: String, required: true }
})

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const equipment = ref(null)
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()

const form = reactive({
  quantity: 1,
  dueDate: '',
  purpose: ''
})

const rules = {
  quantity: [{ required: true, message: '请输入借用数量', trigger: 'change' }],
  dueDate: [{ required: true, message: '请选择归还日期', trigger: 'change' }],
  purpose: [
    { required: true, message: '请填写借用用途', trigger: 'blur' },
    { min: 4, message: '请把用途写得更具体一些', trigger: 'blur' }
  ]
}

const percent = computed(() => {
  if (!equipment.value) return 0
  const total = Number(equipment.value.totalStock || 0)
  if (!total) return 0
  return Math.max(0, Math.min(100, Math.round((Number(equipment.value.availableStock) / total) * 100)))
})

const stateText = computed(() => {
  if (!equipment.value) return ''
  if (equipment.value.status !== 'AVAILABLE') return equipment.value.statusLabel
  if (equipment.value.availableStock <= 0) return '已借完'
  return '当前可借'
})

const stateClass = computed(() => {
  if (!equipment.value) return ''
  if (equipment.value.status !== 'AVAILABLE') return 'is-warn'
  if (equipment.value.availableStock <= 0) return 'is-empty'
  return 'is-ok'
})

const borrowButtonText = computed(() => {
  if (!equipment.value) return '申请借用'
  if (equipment.value.status !== 'AVAILABLE') return `当前${equipment.value.statusLabel}，暂不可借`
  if (equipment.value.availableStock <= 0) return '库存已借完'
  return '申请借用'
})

function formatDate(value) {
  if (!value) return '-'
  return new Date(value).toLocaleDateString('zh-CN')
}

function dateString(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function disabledDate(date) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date.getTime() < today.getTime()
}

async function load() {
  loading.value = true
  try {
    equipment.value = await equipmentApi.detail(props.id)
  } finally {
    loading.value = false
  }
}

function openBorrow() {
  if (!authState.token) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (!equipment.value?.available) {
    ElMessage.warning('这件物资当前不可借用')
    return
  }
  form.quantity = 1
  const tomorrow = new Date()
  tomorrow.setDate(tomorrow.getDate() + 1)
  form.dueDate = dateString(tomorrow)
  form.purpose = ''
  dialogVisible.value = true
}

async function submitBorrow() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await borrowApi.create({
      equipmentId: equipment.value.id,
      quantity: form.quantity,
      dueDate: form.dueDate,
      purpose: form.purpose
    })
    dialogVisible.value = false
    ElMessage.success('借用申请已提交，请等待管理员审核')
    router.push('/my/borrows')
  } finally {
    submitting.value = false
  }
}

watch(() => props.id, load, { immediate: true })
</script>

<style scoped>
.detail-page {
  padding-top: 28px;
}

.breadcrumb {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 22px;
  color: #9a9587;
  font-size: 12px;
}

.breadcrumb a {
  color: var(--cl-brand);
  font-weight: 600;
}

.detail-wrap {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  align-items: start;
  gap: 22px;
  min-height: 300px;
}

.detail-main {
  display: grid;
  grid-template-columns: minmax(220px, 0.74fr) minmax(0, 1.26fr);
  gap: 30px;
  padding: 28px;
  border: 1px solid var(--cl-line);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.84);
  box-shadow: var(--cl-shadow);
}

.detail-visual {
  display: flex;
  min-height: 360px;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 16px;
  border-radius: 17px;
  background:
    radial-gradient(circle at 30% 20%, rgba(255, 255, 255, 0.8), transparent 30%),
    linear-gradient(145deg, #e7f1eb, #f5ead3);
}

.big-icon {
  font-size: 112px;
  line-height: 1;
  filter: drop-shadow(0 14px 20px rgba(40, 70, 55, 0.14));
}

.visual-name {
  color: #628072;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.15em;
}

.detail-copy {
  min-width: 0;
}

.title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
}

.state-tag {
  display: inline-flex;
  align-items: center;
  padding: 6px 11px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
}

.state-tag.is-ok {
  color: #0b684f;
  background: #e4f3ec;
}

.state-tag.is-warn {
  color: #8a621b;
  background: #f7ecd4;
}

.state-tag.is-empty {
  color: #9d5a40;
  background: #f9e7de;
}

.detail-copy h1 {
  margin: 16px 0 12px;
  font-size: clamp(28px, 3vw, 38px);
  line-height: 1.25;
  letter-spacing: -0.02em;
}

.detail-desc {
  margin: 0;
  color: var(--cl-muted);
  font-size: 14px;
  line-height: 1.9;
}

.detail-facts {
  display: grid;
  gap: 13px;
  margin: 26px 0;
  padding: 18px 0;
  border-top: 1px solid #eee8dc;
  border-bottom: 1px solid #eee8dc;
}

.detail-facts > div {
  display: grid;
  grid-template-columns: 22px 74px 1fr;
  align-items: center;
  gap: 7px;
  font-size: 13px;
}

.detail-facts .el-icon {
  color: var(--cl-gold);
  font-size: 16px;
}

.detail-facts span {
  color: var(--cl-muted);
}

.detail-facts strong {
  color: var(--cl-ink-soft);
  font-weight: 600;
}

.stock-panel .stock-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  color: var(--cl-muted);
  font-size: 12px;
}

.stock-head strong {
  color: var(--cl-brand);
  font-family: Georgia, serif;
  font-size: 30px;
}

.stock-head small {
  color: var(--cl-muted);
  font-family: inherit;
  font-size: 11px;
  font-weight: 500;
}

.stock-track {
  height: 8px;
  margin-top: 8px;
  overflow: hidden;
  border-radius: 99px;
  background: #ece7da;
}

.stock-track span {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #0f6b54, #6fb59e);
}

.stock-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  color: var(--cl-muted);
  font-size: 11px;
}

.borrow-panel {
  padding: 26px;
  border-radius: 21px;
  color: #f7f1e1;
  background:
    radial-gradient(circle at 90% 8%, rgba(223, 166, 79, 0.28), transparent 27%),
    #123f32;
  box-shadow: 0 22px 48px rgba(22, 57, 44, 0.22);
}

.borrow-panel h2 {
  margin: 14px 0 10px;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 29px;
}

.borrow-panel > p {
  margin: 0;
  color: #b8cbc1;
  font-size: 12px;
  line-height: 1.8;
}

.borrow-steps {
  display: grid;
  gap: 11px;
  margin: 22px 0;
  padding: 16px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 13px;
  background: rgba(255, 255, 255, 0.05);
}

.borrow-steps div {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #d6e0d9;
  font-size: 12px;
}

.borrow-steps span {
  color: var(--cl-gold);
  font-family: Georgia, serif;
  font-size: 14px;
}

.borrow-btn {
  width: 100%;
  height: 46px;
  background: var(--cl-gold);
  color: #3d2b0e;
}

.borrow-btn:hover {
  background: #efb257;
}

.borrow-btn:disabled {
  color: #8b806c;
  background: #d7cfbf;
}

.my-link {
  display: block;
  margin-top: 14px;
  color: #e4d6b4;
  font-size: 12px;
  text-align: center;
}

.borrow-tip {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  margin-top: 22px;
  padding-top: 15px;
  border-top: 1px dashed rgba(255, 255, 255, 0.17);
  color: #a8beb4;
  font-size: 11px;
  line-height: 1.65;
}

.borrow-tip .el-icon {
  flex: 0 0 auto;
  margin-top: 2px;
  color: var(--cl-gold);
}

.back-link {
  display: inline-block;
  margin-left: 10px;
  color: var(--cl-brand);
  font-weight: 600;
}

.dialog-equipment {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
  padding: 12px;
  border-radius: 12px;
  background: #f7f4ec;
}

.dialog-icon {
  font-size: 28px;
}

.dialog-equipment div {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.dialog-equipment span:not(.dialog-icon) {
  color: var(--cl-muted);
  font-size: 11px;
}

@media (max-width: 1020px) {
  .detail-wrap {
    grid-template-columns: 1fr;
  }

  .borrow-panel {
    position: static;
  }
}

@media (max-width: 760px) {
  .detail-main {
    grid-template-columns: 1fr;
    padding: 20px;
  }

  .detail-visual {
    min-height: 220px;
  }

  .big-icon {
    font-size: 82px;
  }
}
</style>
