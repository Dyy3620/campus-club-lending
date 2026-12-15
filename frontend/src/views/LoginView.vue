<template>
  <AuthShell kicker="WELCOME BACK" headline="让物资流动起来。">
    <div class="form-head">
      <span class="form-kicker">账号登录</span>
      <h2>欢迎回来</h2>
      <p>登录后提交借用申请，查看审核与归还进度。</p>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="submit">
      <el-form-item label="账号" prop="username">
        <el-input v-model="form.username" size="large" placeholder="请输入登录账号" autocomplete="username">
          <template #prefix><el-icon><User /></el-icon></template>
        </el-input>
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          size="large"
          type="password"
          show-password
          placeholder="请输入密码"
          autocomplete="current-password"
          @keyup.enter="submit"
        >
          <template #prefix><el-icon><Lock /></el-icon></template>
        </el-input>
      </el-form-item>

      <button class="cl-button submit-btn" type="submit" :disabled="loading">
        {{ loading ? '登录中...' : '登录' }}
      </button>
    </el-form>

    <div class="demo-box">
      <span class="demo-title">演示账号（点击填充）</span>
      <button type="button" @click="fill('tl')">tl / 123456 <em>管理员</em></button>
      <button type="button" @click="fill('zhangsan')">zhangsan / 123456 <em>普通用户</em></button>
    </div>

    <p class="switch-line">
      还没有账号？
      <router-link :to="{ path: '/register', query: route.query.redirect ? { redirect: route.query.redirect } : {} }">
        立即注册
      </router-link>
    </p>
  </AuthShell>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { setAuth } from '../store/auth'
import AuthShell from '../components/AuthShell.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(account) {
  form.username = account
  form.password = '123456'
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid || loading.value) return
  loading.value = true
  try {
    const data = await authApi.login({ ...form })
    setAuth(data.token, data.user)
    ElMessage.success(`欢迎回来，${data.user.realName}`)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    router.push(redirect || (data.user.role === 'ADMIN' ? '/admin' : '/'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.form-head {
  margin-bottom: 30px;
}

.form-kicker {
  color: var(--cl-brand);
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.16em;
}

.form-head h2 {
  margin: 10px 0 8px;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 40px;
}

.form-head p {
  margin: 0;
  color: var(--cl-muted);
  font-size: 13px;
  line-height: 1.7;
}

.submit-btn {
  width: 100%;
  height: 46px;
  margin-top: 4px;
  border: none;
}

.demo-box {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 26px;
  padding: 14px;
  border: 1px dashed #dcd2bf;
  border-radius: 12px;
  background: #faf7ee;
}

.demo-title {
  width: 100%;
  margin-bottom: 2px;
  color: #9b927f;
  font-size: 11px;
}

.demo-box button {
  padding: 5px 8px;
  border: 1px solid #e1d8c4;
  border-radius: 7px;
  color: #58695f;
  background: #fffdf8;
  font-size: 11px;
  cursor: pointer;
}

.demo-box button:hover {
  border-color: var(--cl-brand);
  color: var(--cl-brand);
}

.demo-box em {
  margin-left: 3px;
  color: #a78a55;
  font-style: normal;
}

.switch-line {
  margin-top: 24px;
  color: var(--cl-muted);
  font-size: 12px;
  text-align: center;
}

.switch-line a {
  color: var(--cl-brand);
  font-weight: 700;
}
</style>
