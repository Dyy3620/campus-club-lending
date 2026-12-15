<template>
  <router-link :to="`/equipment/${equipment.id}`" class="equip-card" :class="{ unavailable: !equipment.available }">
    <div class="equip-top">
      <span class="equip-icon">{{ equipment.categoryIcon || '📦' }}</span>
      <span class="equip-state" :class="stateClass">
        <span class="status-dot"></span>{{ stateText }}
      </span>
    </div>

    <div class="equip-body">
      <div class="equip-category">{{ equipment.categoryName }}</div>
      <h3>{{ equipment.name }}</h3>
      <p class="equip-location">
        <el-icon><Location /></el-icon>
        {{ equipment.location }}
      </p>
    </div>

    <div class="stock-wrap">
      <div class="stock-label">
        <span>可借库存</span>
        <strong>{{ equipment.availableStock }}<small> / {{ equipment.totalStock }} 件</small></strong>
      </div>
      <div class="stock-track">
        <span :style="{ width: `${percent}%` }"></span>
      </div>
    </div>

    <div class="equip-footer">
      <span class="equip-link">查看详情与借用</span>
      <span class="equip-arrow">↗</span>
    </div>
  </router-link>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  equipment: {
    type: Object,
    required: true
  }
})

const percent = computed(() => {
  const total = Number(props.equipment.totalStock || 0)
  if (!total) return 0
  return Math.max(0, Math.min(100, Math.round((Number(props.equipment.availableStock || 0) / total) * 100)))
})

const stateText = computed(() => {
  if (props.equipment.status !== 'AVAILABLE') return props.equipment.statusLabel || '暂不可借'
  if (props.equipment.availableStock <= 0) return '已借完'
  return '可借用'
})

const stateClass = computed(() => {
  if (props.equipment.status !== 'AVAILABLE') return 'is-muted'
  if (props.equipment.availableStock <= 0) return 'is-empty'
  return 'is-ok'
})
</script>

<style scoped>
.equip-card {
  display: flex;
  min-height: 315px;
  flex-direction: column;
  padding: 20px;
  border: 1px solid var(--cl-line);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.8);
  box-shadow: 0 12px 30px rgba(31, 55, 45, 0.05);
  transition: 0.25s ease;
}

.equip-card:hover {
  border-color: rgba(15, 107, 84, 0.28);
  box-shadow: 0 18px 38px rgba(31, 55, 45, 0.11);
  transform: translateY(-4px);
}

.equip-card.unavailable {
  background: rgba(250, 248, 242, 0.75);
}

.equip-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.equip-icon {
  display: grid;
  width: 50px;
  height: 50px;
  place-items: center;
  border-radius: 15px;
  background: linear-gradient(145deg, #e9f3ed, #f7eedb);
  font-size: 25px;
}

.equip-state {
  display: inline-flex;
  align-items: center;
  padding: 5px 9px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
}

.equip-state.is-ok {
  color: #0b684f;
  background: #e4f3ec;
}

.equip-state.is-muted {
  color: #7d6a4d;
  background: #f6edda;
}

.equip-state.is-empty {
  color: #98634c;
  background: #f8e8df;
}

.equip-body {
  flex: 1;
  padding-top: 17px;
}

.equip-category {
  color: var(--cl-muted);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.equip-body h3 {
  margin: 6px 0 8px;
  font-size: 18px;
  line-height: 1.4;
  letter-spacing: -0.01em;
}

.equip-location {
  display: flex;
  align-items: flex-start;
  gap: 4px;
  margin: 0;
  color: var(--cl-muted);
  font-size: 12px;
  line-height: 1.5;
}

.equip-location .el-icon {
  margin-top: 2px;
  flex: 0 0 auto;
}

.stock-wrap {
  margin-top: 18px;
}

.stock-label {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  color: var(--cl-muted);
  font-size: 11px;
}

.stock-label strong {
  color: var(--cl-brand);
  font-size: 17px;
}

.stock-label small {
  color: var(--cl-muted);
  font-size: 11px;
  font-weight: 500;
}

.stock-track {
  height: 6px;
  margin-top: 8px;
  overflow: hidden;
  border-radius: 99px;
  background: #ece7da;
}

.stock-track span {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #0f6b54, #61ad95);
  transition: width 0.4s ease;
}

.equip-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18px;
  padding-top: 14px;
  border-top: 1px dashed #e5dfd1;
  color: var(--cl-brand);
  font-size: 12px;
  font-weight: 700;
}

.equip-arrow {
  display: inline-grid;
  width: 25px;
  height: 25px;
  place-items: center;
  border-radius: 50%;
  color: #fff8e8;
  background: var(--cl-brand);
  font-size: 14px;
}
</style>
