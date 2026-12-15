import { createRouter, createWebHistory } from 'vue-router'
import { authState, isAdmin } from '../store/auth'
import MainLayout from '../layouts/MainLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'

const routes = [
  {
    path: '/',
    component: MainLayout,
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('../views/HomeView.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'equipment',
        name: 'equipment',
        component: () => import('../views/EquipmentListView.vue'),
        meta: { title: '物资大厅' }
      },
      {
        path: 'equipment/:id',
        name: 'equipment-detail',
        component: () => import('../views/EquipmentDetailView.vue'),
        props: true,
        meta: { title: '物资详情' }
      },
      {
        path: 'my/borrows',
        name: 'my-borrows',
        component: () => import('../views/MyBorrowsView.vue'),
        meta: { title: '我的借用', requiresAuth: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/LoginView.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/RegisterView.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'admin-dashboard',
        component: () => import('../views/admin/DashboardView.vue'),
        meta: { title: '运营看板', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'equipment',
        name: 'admin-equipment',
        component: () => import('../views/admin/EquipmentAdminView.vue'),
        meta: { title: '物资管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'requests',
        name: 'admin-requests',
        component: () => import('../views/admin/BorrowAdminView.vue'),
        meta: { title: '借用审核', requiresAuth: true, requiresAdmin: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('../views/NotFoundView.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  document.title = `${to.meta.title || '社团物资驿站'} · 社团物资驿站`
  if (to.meta.requiresAuth && !authState.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && !isAdmin()) {
    return { path: '/' }
  }
  return true
})

export default router
