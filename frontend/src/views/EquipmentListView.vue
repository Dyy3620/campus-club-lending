<template>
  <div class="hall page-shell">
    <div class="hall-head">
      <div>
        <span class="eyebrow">EQUIPMENT HALL</span>
        <h1>物资大厅</h1>
        <p>按关键词、分类和可借状态筛选，找到最适合这次活动的设备。</p>
      </div>
      <div class="hall-count">
        <strong>{{ total }}</strong>
        <span>件物资符合条件</span>
      </div>
    </div>

    <div class="filter-panel">
      <el-input
        v-model="filters.keyword"
        class="filter-keyword"
        placeholder="搜索物资名称、存放地点或说明"
        clearable
        @keyup.enter="applyFilters"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-select v-model="filters.categoryId" placeholder="全部分类" clearable class="filter-select" @change="applyFilters">
        <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id">
          <span class="select-icon">{{ category.icon }}</span>{{ category.name }}
        </el-option>
      </el-select>

      <label class="filter-switch">
        <el-switch v-model="filters.availableOnly" @change="applyFilters" />
        <span>只看当前可借</span>
      </label>

      <button class="cl-button" type="button" @click="applyFilters">搜索</button>
      <button class="cl-button ghost" type="button" @click="reset">重置</button>
    </div>

    <div v-loading="loading" class="cards-wrap">
      <div v-if="items.length" class="equipment-grid">
        <EquipmentCard v-for="equipment in items" :key="equipment.id" :equipment="equipment" />
      </div>
      <div v-else-if="!loading" class="empty-block">
        <div class="empty-icon">🧺</div>
        <h3>没有找到符合条件的物资</h3>
        <p>换一个关键词，或取消“只看当前可借”再试试。</p>
        <button class="cl-button ghost" type="button" @click="reset">清空筛选</button>
      </div>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { categoryApi, equipmentApi } from '../api'
import EquipmentCard from '../components/EquipmentCard.vue'

const route = useRoute()
const router = useRouter()
const categories = ref([])
const items = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref(1)
const size = 8

const filters = reactive({
  keyword: '',
  categoryId: null,
  availableOnly: false
})

function buildQuery() {
  const query = {}
  if (filters.keyword.trim()) query.keyword = filters.keyword.trim()
  if (filters.categoryId) query.categoryId = filters.categoryId
  if (filters.availableOnly) query.availableOnly = 'true'
  if (page.value > 1) query.page = page.value
  return query
}

function applyFilters() {
  page.value = 1
  router.push({ path: '/equipment', query: buildQuery() })
}

function reset() {
  filters.keyword = ''
  filters.categoryId = null
  filters.availableOnly = false
  page.value = 1
  router.push('/equipment')
}

function changePage(next) {
  page.value = next
  router.push({ path: '/equipment', query: buildQuery() })
}

async function load() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.categoryId) params.categoryId = filters.categoryId
    if (filters.availableOnly) params.availableOnly = true
    const data = await equipmentApi.list(params)
    items.value = data.items || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

watch(
  () => route.query,
  (query) => {
    filters.keyword = typeof query.keyword === 'string' ? query.keyword : ''
    filters.categoryId = query.categoryId ? Number(query.categoryId) : null
    filters.availableOnly = query.availableOnly === 'true'
    page.value = query.page ? Math.max(1, Number(query.page)) : 1
    load()
  },
  { immediate: true }
)

onMounted(async () => {
  categories.value = (await categoryApi.list()) || []
})
</script>

<style scoped>
.hall {
  padding-top: 50px;
  padding-bottom: 20px;
}

.hall-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 30px;
}

.hall-head h1 {
  margin: 12px 0 10px;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 46px;
  letter-spacing: 0.01em;
}

.hall-head p {
  margin: 0;
  color: var(--cl-muted);
  font-size: 14px;
  line-height: 1.7;
}

.hall-count {
  display: flex;
  align-items: baseline;
  gap: 8px;
  padding-bottom: 5px;
  color: var(--cl-muted);
  font-size: 12px;
  white-space: nowrap;
}

.hall-count strong {
  color: var(--cl-brand);
  font-family: Georgia, serif;
  font-size: 38px;
  line-height: 1;
}

.filter-panel {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 28px 0 26px;
  padding: 16px;
  border: 1px solid var(--cl-line);
  border-radius: 17px;
  background: rgba(255, 255, 255, 0.7);
  box-shadow: 0 10px 26px rgba(31, 55, 45, 0.04);
}

.filter-keyword {
  flex: 1.35;
}

.filter-select {
  width: 180px;
}

.select-icon {
  margin-right: 6px;
}

.filter-switch {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--cl-ink-soft);
  font-size: 12px;
  white-space: nowrap;
}

.cards-wrap {
  min-height: 280px;
}

.equipment-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.empty-block h3 {
  margin: 12px 0 6px;
  font-size: 18px;
}

.empty-block p {
  margin: 0 0 18px;
  font-size: 13px;
}

.empty-icon {
  font-size: 44px;
}

@media (max-width: 1020px) {
  .equipment-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .filter-panel {
    flex-wrap: wrap;
  }

  .filter-keyword {
    flex-basis: 100%;
  }
}

@media (max-width: 640px) {
  .hall-head {
    align-items: flex-start;
    flex-direction: column;
    gap: 10px;
  }

  .hall-head h1 {
    font-size: 38px;
  }

  .filter-select {
    width: 100%;
  }

  .filter-panel {
    align-items: stretch;
    flex-direction: column;
  }

  .equipment-grid {
    grid-template-columns: 1fr;
  }
}
</style>
