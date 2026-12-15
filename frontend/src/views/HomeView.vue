<template>
  <div class="home">
    <section class="hero">
      <div class="hero-orb orb-one"></div>
      <div class="hero-orb orb-two"></div>
      <div class="page-shell hero-grid">
        <div class="hero-copy rise-in">
          <span class="eyebrow">CAMPUS CLUB EQUIPMENT LENDING</span>
          <h1>让每一件社团物资，<br /><em>都被认真使用。</em></h1>
          <p class="hero-lead">
            音响、相机、折叠桌椅、志愿马甲……把社团里闲置的物资集中起来，
            让下一次活动不再临时借东借西。
          </p>

          <form class="hero-search" @submit.prevent="goSearch">
            <el-input
              v-model="keyword"
              size="large"
              placeholder="搜索音响、相机、折叠桌、麦克风……"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <button class="cl-button gold" type="submit">搜索物资</button>
          </form>

          <div class="hero-actions">
            <router-link to="/equipment" class="cl-button">进入物资大厅</router-link>
            <router-link to="/register" class="hero-text-link">没有账号？注册一个 <span>→</span></router-link>
          </div>

          <div class="hero-proof">
            <span><strong>{{ stats.totalEquipment }}</strong> 件物资在册</span>
            <span><strong>{{ stats.availableStock }}</strong> 件当前可借</span>
            <span><strong>{{ stats.totalRequests }}</strong> 次借用流转</span>
          </div>
        </div>

        <div class="hero-board rise-in" aria-label="物资流动看板">
          <div class="board-top">
            <span>物资流动看板</span>
            <span class="live"><i></i> LIVE</span>
          </div>
          <div class="board-main">
            <span class="board-number">{{ stats.availableStock }}</span>
            <span class="board-label">当前可借件数</span>
          </div>
          <div class="board-grid">
            <div>
              <strong>{{ stats.totalStock }}</strong>
              <span>库存总量</span>
            </div>
            <div>
              <strong>{{ stats.pendingCount }}</strong>
              <span>待审核申请</span>
            </div>
            <div>
              <strong>{{ stats.borrowedCount }}</strong>
              <span>借用中</span>
            </div>
            <div :class="{ alert: stats.overdueCount > 0 }">
              <strong>{{ stats.overdueCount }}</strong>
              <span>逾期未还</span>
            </div>
          </div>
          <div class="board-strip">
            <span>借用流程</span>
            <div class="strip-line">
              <i></i><i></i><i></i><i></i>
            </div>
            <span>申请 → 审核 → 借出 → 归还</span>
          </div>
          <div class="board-note">
            <el-icon><WarningFilled /></el-icon>
            管理员审核通过后才会锁定库存，取用前请留意归还日期。
          </div>
        </div>
      </div>
    </section>

    <section class="page-shell category-section">
      <div class="section-head">
        <div>
          <span class="eyebrow">EXPLORE BY CATEGORY</span>
          <h2>先看看，这次活动需要什么？</h2>
          <p>按场景归类，把物资借给真正需要它的人。</p>
        </div>
        <router-link to="/equipment" class="section-link">全部物资 <span>→</span></router-link>
      </div>
      <div class="category-grid">
        <router-link
          v-for="category in categories"
          :key="category.id"
          :to="{ path: '/equipment', query: { categoryId: category.id } }"
          class="category-card"
        >
          <span class="category-icon">{{ category.icon }}</span>
          <span class="category-name">{{ category.name }}</span>
          <span class="category-go">借用 →</span>
        </router-link>
      </div>
    </section>

    <section class="page-shell latest-section">
      <div class="section-head">
        <div>
          <span class="eyebrow">LATEST IN THE STORE</span>
          <h2>最近可借的物资</h2>
          <p>刚从活动中心整理上架，状态实时更新。</p>
        </div>
        <router-link to="/equipment?availableOnly=true" class="section-link">只看可借 <span>→</span></router-link>
      </div>

      <div v-loading="loading" class="equipment-grid">
        <EquipmentCard v-for="equipment in latest" :key="equipment.id" :equipment="equipment" />
      </div>
      <div v-if="!loading && latest.length === 0" class="empty-block">
        目前没有可借物资，管理员正在补货中。
      </div>
    </section>

    <section class="process-section">
      <div class="page-shell">
        <div class="process-head">
          <span class="eyebrow">HOW IT WORKS</span>
          <h2>一次借用，只需要四步</h2>
          <p>从申请到归还，每一步都有记录，库存和状态同步变化。</p>
        </div>
        <div class="process-grid">
          <div class="process-item">
            <span class="process-index">01</span>
            <h3>浏览物资</h3>
            <p>按分类和关键词找到合适的设备，查看库存与存放地点。</p>
          </div>
          <div class="process-item">
            <span class="process-index">02</span>
            <h3>提交申请</h3>
            <p>填写借用数量、用途和归还日期，等待管理员审核。</p>
          </div>
          <div class="process-item">
            <span class="process-index">03</span>
            <h3>审核与领用</h3>
            <p>审核通过后系统预占库存，按约定到物资库办理借出。</p>
          </div>
          <div class="process-item">
            <span class="process-index">04</span>
            <h3>归还入库</h3>
            <p>管理员确认归还后释放库存，逾期申请会被特别标记。</p>
          </div>
        </div>
      </div>
    </section>

    <section class="page-shell closing-section">
      <div class="closing-card">
        <div>
          <span class="eyebrow">READY FOR YOUR NEXT EVENT?</span>
          <h2>下一次社团活动，从这里开始准备。</h2>
          <p>注册一个账号，就能查看实时库存并提交借用申请。</p>
        </div>
        <router-link to="/equipment" class="cl-button gold">去挑物资 <span>→</span></router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { categoryApi, equipmentApi, statsApi } from '../api'
import EquipmentCard from '../components/EquipmentCard.vue'

const router = useRouter()
const keyword = ref('')
const loading = ref(true)
const categories = ref([])
const latest = ref([])
const stats = ref({
  totalEquipment: 0,
  totalStock: 0,
  availableStock: 0,
  totalRequests: 0,
  pendingCount: 0,
  borrowedCount: 0,
  overdueCount: 0
})

function goSearch() {
  router.push({
    path: '/equipment',
    query: keyword.value.trim() ? { keyword: keyword.value.trim() } : {}
  })
}

onMounted(async () => {
  try {
    const [categoryData, latestData, statsData] = await Promise.all([
      categoryApi.list(),
      equipmentApi.latest(),
      statsApi.overview()
    ])
    categories.value = categoryData || []
    latest.value = latestData || []
    stats.value = { ...stats.value, ...(statsData || {}) }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.home {
  overflow: hidden;
}

.hero {
  position: relative;
  overflow: hidden;
  padding: 66px 0 78px;
  color: #f6f0e2;
  background:
    linear-gradient(115deg, #0c392c 0%, #104737 48%, #1d5542 100%);
}

.hero::after {
  position: absolute;
  inset: 0;
  opacity: 0.22;
  background-image: radial-gradient(#f2dfb0 0.7px, transparent 0.7px);
  background-size: 18px 18px;
  content: "";
  pointer-events: none;
}

.hero-orb {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
  filter: blur(4px);
}

.orb-one {
  top: -170px;
  right: 8%;
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(223, 166, 79, 0.28), transparent 66%);
}

.orb-two {
  bottom: -240px;
  left: -150px;
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(128, 187, 164, 0.22), transparent 68%);
}

.hero-grid {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(0, 1.18fr) minmax(360px, 0.82fr);
  align-items: center;
  gap: 64px;
}

.hero-copy h1 {
  margin: 20px 0 18px;
  font-family: "STKaiti", "KaiTi", "FangSong", serif;
  font-size: clamp(42px, 4.7vw, 64px);
  font-weight: 700;
  line-height: 1.22;
  letter-spacing: 0.01em;
}

.hero-copy h1 em {
  color: var(--cl-gold);
  font-style: normal;
}

.hero-lead {
  max-width: 560px;
  margin: 0;
  color: #cadbd2;
  font-size: 15px;
  line-height: 1.9;
}

.hero-search {
  display: flex;
  max-width: 610px;
  gap: 10px;
  margin-top: 30px;
  padding: 7px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(8px);
}

.hero-search .el-input {
  flex: 1;
}

.hero-search :deep(.el-input__wrapper) {
  border: none;
  background: rgba(255, 253, 246, 0.96);
  box-shadow: none;
}

.hero-search .cl-button {
  height: 42px;
  flex: 0 0 auto;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-top: 22px;
}

.hero-text-link {
  color: #e8d8b1;
  font-size: 13px;
  font-weight: 600;
}

.hero-text-link span {
  margin-left: 4px;
}

.hero-proof {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 26px;
  margin-top: 34px;
  color: #a9c2b7;
  font-size: 12px;
}

.hero-proof strong {
  margin-right: 3px;
  color: #fff4d9;
  font-size: 17px;
}

.hero-board {
  padding: 26px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 22px;
  color: var(--cl-ink);
  background: linear-gradient(145deg, #fffdf7, #f1eadb);
  box-shadow: 0 26px 70px rgba(0, 0, 0, 0.24);
  transform: rotate(1.1deg);
}

.board-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #786d58;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.06em;
}

.live {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #237a60;
  font-size: 10px;
  letter-spacing: 0.1em;
}

.live i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #30a77d;
  box-shadow: 0 0 0 4px rgba(48, 167, 125, 0.15);
}

.board-main {
  display: flex;
  align-items: baseline;
  gap: 12px;
  padding: 22px 0 14px;
}

.board-number {
  color: #0f5c47;
  font-family: Georgia, serif;
  font-size: 70px;
  line-height: 1;
}

.board-label {
  color: #7c7462;
  font-size: 12px;
}

.board-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.board-grid > div {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 15px;
  border: 1px solid #e8dfcb;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.58);
}

.board-grid strong {
  color: #2c493d;
  font-family: Georgia, serif;
  font-size: 28px;
  line-height: 1;
}

.board-grid span {
  color: #807663;
  font-size: 11px;
}

.board-grid .alert strong {
  color: #b15d3f;
}

.board-strip {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 18px;
  color: #81745c;
  font-size: 10px;
}

.strip-line {
  display: flex;
  flex: 1;
  gap: 4px;
}

.strip-line i {
  height: 3px;
  flex: 1;
  border-radius: 99px;
  background: #d6c7a8;
}

.board-note {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px dashed #dfd3ba;
  color: #8a7c64;
  font-size: 11px;
  line-height: 1.6;
}

.board-note .el-icon {
  margin-top: 2px;
  color: #c08c37;
}

.category-section,
.latest-section,
.closing-section {
  padding-top: 64px;
}

.section-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--cl-brand);
  font-size: 13px;
  font-weight: 700;
  white-space: nowrap;
}

.section-link span {
  font-size: 16px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 13px;
}

.category-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 14px;
  border: 1px solid var(--cl-line);
  border-radius: 15px;
  background: rgba(255, 255, 255, 0.72);
  transition: 0.22s ease;
}

.category-card:hover {
  border-color: rgba(15, 107, 84, 0.3);
  background: #fff;
  box-shadow: 0 12px 28px rgba(32, 53, 43, 0.08);
  transform: translateY(-2px);
}

.category-icon {
  font-size: 24px;
}

.category-name {
  flex: 1;
  font-size: 13px;
  font-weight: 700;
  white-space: nowrap;
}

.category-go {
  display: none;
  color: var(--cl-brand);
  font-size: 10px;
}

.category-card:hover .category-go {
  display: inline;
}

.equipment-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
  min-height: 180px;
}

.process-section {
  margin-top: 76px;
  padding: 64px 0 70px;
  color: #f4eedf;
  background:
    linear-gradient(105deg, #143d30, #1c4b3c 68%, #1d4538);
}

.process-head {
  max-width: 580px;
}

.process-head h2 {
  margin: 14px 0 0;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 38px;
  letter-spacing: 0.02em;
}

.process-head p {
  margin: 12px 0 0;
  color: #b4c9bf;
  font-size: 13px;
  line-height: 1.8;
}

.process-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 26px;
  margin-top: 40px;
}

.process-item {
  padding-top: 18px;
  border-top: 1px solid rgba(242, 232, 208, 0.28);
}

.process-index {
  color: var(--cl-gold);
  font-family: Georgia, serif;
  font-size: 20px;
}

.process-item h3 {
  margin: 14px 0 8px;
  font-size: 17px;
}

.process-item p {
  margin: 0;
  color: #afc4b9;
  font-size: 12px;
  line-height: 1.8;
}

.closing-section {
  padding-bottom: 20px;
}

.closing-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 28px;
  padding: 38px 44px;
  border: 1px solid #e4d8bd;
  border-radius: 22px;
  background:
    radial-gradient(circle at 92% 20%, rgba(223, 166, 79, 0.2), transparent 24%),
    #fffdf6;
}

.closing-card h2 {
  margin: 12px 0 8px;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 32px;
  letter-spacing: 0.01em;
}

.closing-card p {
  margin: 0;
  color: var(--cl-muted);
  font-size: 13px;
}

.closing-card .cl-button {
  flex: 0 0 auto;
}

@media (max-width: 1020px) {
  .hero-grid {
    grid-template-columns: 1fr;
    gap: 42px;
  }

  .hero-board {
    max-width: 560px;
    transform: none;
  }

  .category-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .equipment-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .process-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .hero {
    padding: 44px 0 54px;
  }

  .hero-search {
    flex-direction: column;
  }

  .hero-search .cl-button {
    width: 100%;
  }

  .hero-actions {
    align-items: flex-start;
    flex-direction: column;
    gap: 14px;
  }

  .hero-board {
    padding: 20px;
  }

  .category-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .equipment-grid {
    grid-template-columns: 1fr;
  }

  .process-grid {
    grid-template-columns: 1fr;
  }

  .closing-card {
    align-items: flex-start;
    flex-direction: column;
    padding: 28px;
  }
}
</style>
