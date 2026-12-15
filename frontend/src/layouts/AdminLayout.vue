<template>
  <div class="admin-root">
    <header class="admin-header">
      <div class="admin-header-inner">
        <div class="admin-brand-group">
          <router-link to="/admin" class="brand">
            <span class="brand-mark">物</span>
            <span class="brand-copy">
              <strong>社团物资驿站</strong>
              <small>运营工作台</small>
            </span>
          </router-link>
          <span class="admin-badge">ADMIN</span>
        </div>
        <div class="admin-actions">
          <router-link to="/" class="back-link"><el-icon><Back /></el-icon> 返回前台</router-link>
          <el-dropdown trigger="click" @command="handleCommand">
            <button class="user-trigger" type="button">
              <span class="avatar">{{ initial }}</span>
              <span class="user-name">{{ authState.user?.realName || '管理员' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="site">返回站点首页</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <div class="admin-body">
      <aside class="admin-side">
        <div class="side-title">工作台导航</div>
        <nav class="side-nav">
          <router-link to="/admin" :class="{ active: route.path === '/admin' }">
            <el-icon><DataAnalysis /></el-icon>
            <span>运营看板</span>
          </router-link>
          <router-link to="/admin/equipment" :class="{ active: route.path.startsWith('/admin/equipment') }">
            <el-icon><Box /></el-icon>
            <span>物资管理</span>
          </router-link>
          <router-link to="/admin/requests" :class="{ active: route.path.startsWith('/admin/requests') }">
            <el-icon><Tickets /></el-icon>
            <span>借用审核</span>
          </router-link>
        </nav>
        <div class="side-note">
          <span class="side-note-title">流程提示</span>
          <p>申请通过后才会预占库存；借出和归还都要由管理员登记。</p>
        </div>
      </aside>

      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authState, clearAuth } from '../store/auth'

const route = useRoute()
const router = useRouter()
const initial = computed(() => (authState.user?.realName || authState.user?.username || '管').slice(0, 1))

function handleCommand(command) {
  if (command === 'site') {
    router.push('/')
  } else if (command === 'logout') {
    clearAuth()
    router.push('/login')
    ElMessage.success('已安全退出')
  }
}
</script>

<style scoped>
.admin-root {
  min-height: 100vh;
  background:
    radial-gradient(circle at 92% 2%, rgba(223, 166, 79, 0.14), transparent 26%),
    var(--cl-cream);
}

.admin-header {
  position: sticky;
  top: 0;
  z-index: 20;
  border-bottom: 1px solid var(--cl-line);
  background: rgba(255, 253, 248, 0.92);
  backdrop-filter: blur(16px);
}

.admin-header-inner {
  display: flex;
  min-height: 72px;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 0 34px;
}

.admin-brand-group,
.admin-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.brand-copy strong {
  font-size: 17px;
  letter-spacing: 0.06em;
}

.brand-copy small {
  color: var(--cl-muted);
  font-size: 10px;
  letter-spacing: 0.12em;
}

.admin-badge {
  padding: 5px 9px;
  border-radius: 7px;
  color: #6c4b16;
  background: var(--cl-gold-soft);
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 0.12em;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--cl-muted);
  font-size: 13px;
  font-weight: 600;
}

.back-link:hover {
  color: var(--cl-brand);
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px 4px 4px;
  border: 1px solid transparent;
  border-radius: 999px;
  background: transparent;
  cursor: pointer;
}

.user-trigger:hover {
  border-color: var(--cl-line);
  background: #fff;
}

.avatar {
  display: grid;
  width: 32px;
  height: 32px;
  place-items: center;
  border-radius: 50%;
  color: #fff8e8;
  background: var(--cl-brand);
  font-size: 13px;
  font-weight: 700;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
}

.admin-body {
  display: grid;
  grid-template-columns: 226px minmax(0, 1fr);
  gap: 30px;
  width: min(1380px, calc(100% - 56px));
  margin: 0 auto;
  padding: 30px 0 60px;
}

.admin-side {
  align-self: start;
  position: sticky;
  top: 98px;
}

.side-title {
  margin-bottom: 12px;
  color: #98a49c;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.side-nav {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.side-nav a {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 12px 14px;
  border: 1px solid transparent;
  border-radius: 12px;
  color: var(--cl-ink-soft);
  font-size: 14px;
  font-weight: 600;
  transition: 0.2s ease;
}

.side-nav a:hover {
  background: rgba(255, 255, 255, 0.72);
}

.side-nav a.active {
  border-color: rgba(15, 107, 84, 0.12);
  color: var(--cl-brand);
  background: var(--cl-brand-soft);
}

.side-note {
  margin-top: 26px;
  padding: 16px;
  border: 1px solid var(--cl-line);
  border-radius: 14px;
  background: rgba(255, 253, 247, 0.8);
}

.side-note-title {
  color: var(--cl-gold);
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.12em;
}

.side-note p {
  margin: 8px 0 0;
  color: var(--cl-muted);
  font-size: 12px;
  line-height: 1.7;
}

.admin-content {
  min-width: 0;
}

@media (max-width: 880px) {
  .admin-header-inner {
    padding: 0 18px;
  }

  .admin-body {
    grid-template-columns: 1fr;
    width: min(100% - 28px, 1380px);
    gap: 18px;
  }

  .admin-side {
    position: static;
  }

  .side-nav {
    flex-direction: row;
    overflow-x: auto;
  }

  .side-note,
  .back-link {
    display: none;
  }

  .user-name {
    display: none;
  }
}
</style>
