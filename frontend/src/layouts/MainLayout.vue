<template>
  <div class="site">
    <header class="site-header">
      <div class="page-shell header-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark">物</span>
          <span class="brand-copy">
            <strong>社团物资驿站</strong>
            <small>CLUB EQUIPMENT LENDING</small>
          </span>
        </router-link>

        <nav class="main-nav" aria-label="主导航">
          <router-link to="/" :class="{ active: route.path === '/' }">首页</router-link>
          <router-link to="/equipment" :class="{ active: route.path.startsWith('/equipment') }">物资大厅</router-link>
          <router-link to="/my/borrows" :class="{ active: route.path.startsWith('/my') }">我的借用</router-link>
          <router-link v-if="admin" to="/admin" class="admin-link" :class="{ active: route.path.startsWith('/admin') }">
            管理后台 <span class="admin-dot"></span>
          </router-link>
        </nav>

        <div class="header-side">
          <template v-if="authState.user">
            <span v-if="admin" class="role-chip">管理员</span>
            <el-dropdown trigger="click" @command="handleCommand">
              <button class="user-trigger" type="button">
                <span class="avatar">{{ initial }}</span>
                <span class="user-name">{{ authState.user.realName }}</span>
                <el-icon><ArrowDown /></el-icon>
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="my">我的借用</el-dropdown-item>
                  <el-dropdown-item v-if="admin" command="admin">管理后台</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link class="login-link" :to="{ path: '/login', query: { redirect: route.fullPath } }">登录</router-link>
            <router-link class="cl-button small" to="/register">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="site-main">
      <router-view />
    </main>

    <footer class="site-footer">
      <div class="page-shell footer-grid">
        <div>
          <div class="footer-brand">
            <span class="brand-mark tiny">物</span>
            <strong>社团物资驿站</strong>
          </div>
          <p>让社团里每一件闲置的物资，都能在需要它的人手里重新发光。</p>
        </div>
        <div class="footer-links">
          <router-link to="/equipment">浏览物资</router-link>
          <router-link to="/my/borrows">我的借用</router-link>
          <router-link to="/login">账号登录</router-link>
        </div>
        <div class="footer-meta">
          <span>Spring Boot 4 · Vue 3 · MySQL 8</span>
          <span>校园社团物资借用与归还平台</span>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authState, clearAuth, isAdmin } from '../store/auth'

const route = useRoute()
const router = useRouter()
const admin = computed(() => isAdmin())
const initial = computed(() => (authState.user?.realName || authState.user?.username || '物').slice(0, 1))

function handleCommand(command) {
  if (command === 'my') {
    router.push('/my/borrows')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    clearAuth()
    router.push('/')
    ElMessage.success('已安全退出')
  }
}
</script>

<style scoped>
.site {
  display: flex;
  min-height: 100vh;
  flex-direction: column;
}

.site-header {
  position: sticky;
  top: 0;
  z-index: 30;
  border-bottom: 1px solid rgba(228, 222, 207, 0.8);
  background: rgba(247, 244, 236, 0.88);
  backdrop-filter: blur(16px);
}

.header-inner {
  display: flex;
  min-height: 78px;
  align-items: center;
  gap: 30px;
}

.brand {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 12px;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.brand-copy strong {
  font-size: 19px;
  letter-spacing: 0.06em;
}

.brand-copy small {
  color: var(--cl-muted);
  font-size: 9px;
  letter-spacing: 0.15em;
}

.main-nav {
  display: flex;
  flex: 1;
  align-items: center;
  gap: 28px;
  margin-left: 18px;
}

.main-nav a {
  position: relative;
  padding: 8px 0;
  color: var(--cl-ink-soft);
  font-size: 14px;
  font-weight: 600;
  transition: color 0.2s ease;
}

.main-nav a:hover,
.main-nav a.active {
  color: var(--cl-brand);
}

.main-nav a.active::after {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  height: 2px;
  border-radius: 2px;
  background: var(--cl-brand);
  content: "";
}

.main-nav .admin-link {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #8b5e17;
}

.admin-link .admin-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--cl-gold);
}

.header-side {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 14px;
}

.login-link {
  color: var(--cl-ink-soft);
  font-size: 14px;
  font-weight: 600;
}

.login-link:hover {
  color: var(--cl-brand);
}

.cl-button.small {
  height: 36px;
  padding: 0 18px;
  font-size: 13px;
}

.role-chip {
  padding: 5px 10px;
  border-radius: 999px;
  color: #745018;
  background: var(--cl-gold-soft);
  font-size: 11px;
  font-weight: 700;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 4px 8px 4px 4px;
  border: 1px solid transparent;
  border-radius: 999px;
  color: var(--cl-ink);
  background: transparent;
  cursor: pointer;
  transition: 0.2s ease;
}

.user-trigger:hover {
  border-color: var(--cl-line);
  background: rgba(255, 255, 255, 0.7);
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
  max-width: 94px;
  overflow: hidden;
  font-size: 13px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.site-main {
  flex: 1;
}

.site-footer {
  margin-top: 70px;
  color: #e6eee8;
  background: #12352a;
}

.footer-grid {
  display: grid;
  grid-template-columns: 1.4fr 0.8fr 1fr;
  gap: 42px;
  padding-top: 46px;
  padding-bottom: 46px;
}

.footer-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  letter-spacing: 0.06em;
}

.brand-mark.tiny {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  color: var(--cl-ink);
  background: var(--cl-gold);
  font-size: 18px;
}

.footer-grid p {
  max-width: 360px;
  margin: 14px 0 0;
  color: #b8c9c0;
  font-size: 13px;
  line-height: 1.8;
}

.footer-links {
  display: flex;
  flex-direction: column;
  gap: 12px;
  color: #dce8e0;
  font-size: 13px;
}

.footer-links a:hover {
  color: #fff;
}

.footer-meta {
  display: flex;
  flex-direction: column;
  gap: 10px;
  color: #a7bdb2;
  font-size: 12px;
  line-height: 1.6;
}

@media (max-width: 880px) {
  .header-inner {
    flex-wrap: wrap;
    gap: 10px 18px;
    padding-top: 12px;
    padding-bottom: 10px;
  }

  .main-nav {
    order: 3;
    flex-basis: 100%;
    gap: 22px;
    margin-left: 0;
    overflow-x: auto;
  }

  .header-side {
    margin-left: auto;
  }

  .footer-grid {
    grid-template-columns: 1fr;
    gap: 24px;
  }
}

@media (max-width: 560px) {
  .brand-copy small,
  .user-name {
    display: none;
  }

  .role-chip {
    display: none;
  }
}
</style>
