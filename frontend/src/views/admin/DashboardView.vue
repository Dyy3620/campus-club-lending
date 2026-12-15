<template>
  <div class="dashboard">
    <div class="dash-head">
      <div>
        <span class="eyebrow">OPERATIONS OVERVIEW</span>
        <h1>运营看板</h1>
        <p>物资库存、借用流转和到期风险，一屏掌握。</p>
      </div>
      <button class="cl-button ghost" type="button" :disabled="loading" @click="load">刷新数据</button>
    </div>

    <div v-loading="loading" class="dashboard-body">
      <div class="metric-grid">
        <div class="metric-card">
          <span class="metric-label">物资条目 / 库存总量</span>
          <strong>{{ stats.totalEquipment }} <small>/ {{ stats.totalStock }} 件</small></strong>
          <span class="metric-note">已登记在册的社团物资</span>
        </div>
        <div class="metric-card highlight">
          <span class="metric-label">当前可借库存</span>
          <strong>{{ stats.availableStock }} <small>件</small></strong>
          <span class="metric-note">审核通过后会预占库存</span>
        </div>
        <div class="metric-card">
          <span class="metric-label">待审核申请</span>
          <strong>{{ stats.pendingCount }} <small>条</small></strong>
          <span class="metric-note">待领用 {{ stats.approvedCount }} 条</span>
        </div>
        <div class="metric-card" :class="{ danger: stats.overdueCount > 0 }">
          <span class="metric-label">借用中 / 逾期</span>
          <strong>{{ stats.borrowedCount }} <small>/ {{ stats.overdueCount }} 条</small></strong>
          <span class="metric-note">{{ stats.overdueCount > 0 ? '有申请已超过归还日期' : '当前没有逾期记录' }}</span>
        </div>
      </div>

      <div class="chart-grid">
        <section class="chart-card">
          <div class="chart-head">
            <div>
              <h2>物资分类分布</h2>
              <p>按分类统计在册物资数量</p>
            </div>
            <span class="chart-badge">CATEGORY</span>
          </div>
          <div ref="categoryChartRef" class="chart"></div>
        </section>

        <section class="chart-card">
          <div class="chart-head">
            <div>
              <h2>近 6 个月借用申请</h2>
              <p>申请数量随时间的变化</p>
            </div>
            <span class="chart-badge">TREND</span>
          </div>
          <div ref="monthlyChartRef" class="chart"></div>
        </section>

        <section class="chart-card">
          <div class="chart-head">
            <div>
              <h2>申请状态分布</h2>
              <p>当前所有借用申请的流转状态</p>
            </div>
            <span class="chart-badge">STATUS</span>
          </div>
          <div ref="statusChartRef" class="chart"></div>
        </section>

        <section class="chart-card">
          <div class="chart-head">
            <div>
              <h2>借用热度 TOP 5</h2>
              <p>按累计借用数量排序</p>
            </div>
            <span class="chart-badge">TOP</span>
          </div>
          <div ref="topChartRef" class="chart"></div>
        </section>
      </div>

      <div class="quick-strip">
        <div>
          <span class="quick-kicker">QUICK ACTIONS</span>
          <h3>今天要处理什么？</h3>
        </div>
        <div class="quick-actions">
          <router-link to="/admin/requests" class="quick-card">
            <span class="quick-icon"><el-icon><Tickets /></el-icon></span>
            <div>
              <strong>审核借用申请</strong>
              <small>{{ stats.pendingCount }} 条待审核</small>
            </div>
            <span class="quick-arrow">→</span>
          </router-link>
          <router-link to="/admin/equipment" class="quick-card">
            <span class="quick-icon"><el-icon><Box /></el-icon></span>
            <div>
              <strong>维护物资库存</strong>
              <small>{{ stats.totalEquipment }} 条物资记录</small>
            </div>
            <span class="quick-arrow">→</span>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { statsApi } from '../../api'

const loading = ref(true)
const stats = ref({
  totalEquipment: 0,
  totalStock: 0,
  availableStock: 0,
  totalUsers: 0,
  totalRequests: 0,
  pendingCount: 0,
  approvedCount: 0,
  rejectedCount: 0,
  borrowedCount: 0,
  returnedCount: 0,
  cancelledCount: 0,
  overdueCount: 0,
  categoryStats: [],
  statusStats: [],
  monthlyStats: [],
  topEquipment: []
})

const categoryChartRef = ref(null)
const monthlyChartRef = ref(null)
const statusChartRef = ref(null)
const topChartRef = ref(null)

const palette = ['#0f6b54', '#d8a24c', '#6a9f88', '#c97b5c', '#89b6a5', '#dbc38b', '#486b5c', '#b8a06c']
const charts = []

function truncate(text, length = 8) {
  if (!text) return ''
  return text.length > length ? `${text.slice(0, length)}…` : text
}

function initChart(refValue, option) {
  if (!refValue.value) return
  const chart = echarts.init(refValue.value)
  chart.setOption(option)
  charts.push(chart)
}

function baseTooltip() {
  return {
    backgroundColor: 'rgba(24, 50, 40, 0.92)',
    borderWidth: 0,
    textStyle: { color: '#fff8e8', fontSize: 12 }
  }
}

function renderCharts() {
  const data = stats.value

  initChart(categoryChartRef, {
    color: palette,
    tooltip: { ...baseTooltip(), trigger: 'item' },
    legend: {
      bottom: 0,
      left: 'center',
      itemWidth: 9,
      itemHeight: 9,
      textStyle: { color: '#758179', fontSize: 11 }
    },
    series: [
      {
        type: 'pie',
        radius: ['46%', '70%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: { borderColor: '#fffdf7', borderWidth: 3, borderRadius: 5 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 13, fontWeight: 700, color: '#183228' } },
        data: (data.categoryStats || []).map((item) => ({ name: item.name, value: item.value }))
      }
    ]
  })

  initChart(monthlyChartRef, {
    color: ['#0f6b54'],
    tooltip: { ...baseTooltip(), trigger: 'axis' },
    grid: { top: 18, left: 38, right: 18, bottom: 30 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: (data.monthlyStats || []).map((item) => item.month),
      axisLine: { lineStyle: { color: '#dcd5c5' } },
      axisTick: { show: false },
      axisLabel: { color: '#8a938c', fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: '#eee9dc', type: 'dashed' } },
      axisLabel: { color: '#8a938c', fontSize: 10 }
    },
    series: [
      {
        name: '申请数',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 7,
        lineStyle: { width: 3 },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(15, 107, 84, 0.26)' },
              { offset: 1, color: 'rgba(15, 107, 84, 0.01)' }
            ]
          }
        },
        data: (data.monthlyStats || []).map((item) => item.count)
      }
    ]
  })

  initChart(statusChartRef, {
    color: ['#d8a24c', '#6a9f88', '#c97b5c', '#0f6b54', '#b8a06c', '#89b6a5'],
    tooltip: { ...baseTooltip(), trigger: 'item' },
    legend: {
      bottom: 0,
      left: 'center',
      itemWidth: 9,
      itemHeight: 9,
      textStyle: { color: '#758179', fontSize: 11 }
    },
    series: [
      {
        type: 'pie',
        radius: ['48%', '72%'],
        center: ['50%', '44%'],
        itemStyle: { borderColor: '#fffdf7', borderWidth: 3, borderRadius: 5 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 13, fontWeight: 700, color: '#183228' } },
        data: (data.statusStats || []).map((item) => ({ name: item.name, value: item.value }))
      }
    ]
  })

  initChart(topChartRef, {
    color: ['#0f6b54'],
    tooltip: { ...baseTooltip(), trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { top: 8, left: 94, right: 30, bottom: 18 },
    xAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: '#eee9dc', type: 'dashed' } },
      axisLabel: { color: '#8a938c', fontSize: 10 }
    },
    yAxis: {
      type: 'category',
      inverse: true,
      data: (data.topEquipment || []).map((item) => truncate(item.name, 8)),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#55675d', fontSize: 11 }
    },
    series: [
      {
        type: 'bar',
        barWidth: 12,
        showBackground: true,
        backgroundStyle: { color: '#f0ebdf', borderRadius: 8 },
        itemStyle: { borderRadius: 8 },
        label: { show: true, position: 'right', color: '#3e5a4f', fontSize: 11 },
        data: (data.topEquipment || []).map((item) => item.value)
      }
    ]
  })
}

function resizeCharts() {
  charts.forEach((chart) => chart.resize())
}

async function load() {
  loading.value = true
  try {
    const data = await statsApi.overview()
    stats.value = { ...stats.value, ...(data || {}) }
    await nextTick()
    charts.splice(0).forEach((chart) => chart.dispose())
    renderCharts()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  load()
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  charts.forEach((chart) => chart.dispose())
})
</script>

<style scoped>
.dashboard {
  padding-top: 4px;
}

.dash-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 22px;
}

.dash-head h1 {
  margin: 9px 0 6px;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 40px;
}

.dash-head p {
  margin: 0;
  color: var(--cl-muted);
  font-size: 13px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.metric-card {
  padding: 20px;
  border: 1px solid var(--cl-line);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.8);
  box-shadow: 0 12px 28px rgba(31, 55, 45, 0.04);
}

.metric-card.highlight {
  color: #f8f2e4;
  border-color: transparent;
  background:
    radial-gradient(circle at 90% 0%, rgba(223, 166, 79, 0.35), transparent 35%),
    #124838;
}

.metric-card.danger {
  border-color: #efc8ba;
  background: #fff7f3;
}

.metric-label {
  display: block;
  color: var(--cl-muted);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.metric-card.highlight .metric-label,
.metric-card.highlight .metric-note {
  color: #bcd4c8;
}

.metric-card strong {
  display: block;
  margin: 12px 0 8px;
  color: var(--cl-brand);
  font-family: Georgia, serif;
  font-size: 34px;
  line-height: 1;
}

.metric-card.highlight strong {
  color: #fff4da;
}

.metric-card.danger strong {
  color: #b35c41;
}

.metric-card small {
  color: var(--cl-muted);
  font-family: inherit;
  font-size: 12px;
  font-weight: 500;
}

.metric-card.highlight small {
  color: #d4e3da;
}

.metric-note {
  display: block;
  color: #9a9485;
  font-size: 11px;
  line-height: 1.5;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 18px;
}

.chart-card {
  padding: 20px 20px 12px;
  border: 1px solid var(--cl-line);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.8);
  box-shadow: 0 12px 28px rgba(31, 55, 45, 0.04);
}

.chart-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.chart-head h2 {
  margin: 0;
  font-size: 16px;
}

.chart-head p {
  margin: 5px 0 0;
  color: var(--cl-muted);
  font-size: 11px;
}

.chart-badge {
  color: #b1a58d;
  font-size: 9px;
  font-weight: 800;
  letter-spacing: 0.12em;
}

.chart {
  width: 100%;
  height: 245px;
  margin-top: 8px;
}

.quick-strip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-top: 18px;
  padding: 20px 22px;
  border: 1px solid var(--cl-line);
  border-radius: 16px;
  background: #fbf8ef;
}

.quick-kicker {
  color: var(--cl-gold);
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 0.13em;
}

.quick-strip h3 {
  margin: 6px 0 0;
  font-size: 18px;
}

.quick-actions {
  display: flex;
  gap: 12px;
}

.quick-card {
  display: flex;
  min-width: 230px;
  align-items: center;
  gap: 11px;
  padding: 12px 14px;
  border: 1px solid #e8e0d0;
  border-radius: 12px;
  background: #fffdf7;
  transition: 0.2s ease;
}

.quick-card:hover {
  border-color: rgba(15, 107, 84, 0.3);
  transform: translateY(-1px);
}

.quick-icon {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 10px;
  color: var(--cl-brand);
  background: var(--cl-brand-soft);
}

.quick-card strong,
.quick-card small {
  display: block;
}

.quick-card strong {
  font-size: 12px;
}

.quick-card small {
  margin-top: 3px;
  color: var(--cl-muted);
  font-size: 10px;
}

.quick-arrow {
  margin-left: auto;
  color: var(--cl-brand);
}

@media (max-width: 1180px) {
  .metric-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 820px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }

  .quick-strip {
    align-items: flex-start;
    flex-direction: column;
  }

  .quick-actions {
    width: 100%;
    flex-direction: column;
  }

  .quick-card {
    min-width: 0;
  }

  .dash-head {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
