<template>
  <AuthShell
    kicker="JOIN THE STATION"
    headline="注册一个账号，让下一次活动准备得更从容。"
    copy="普通账号即可浏览物资和提交借用申请；审核、借出与归还由物资管理员在后台处理。"
  >
    <div class="form-head">
      <span class="form-kicker">新用户注册</span>
      <h2>加入物资驿站</h2>
      <p>填写基本资料，注册成功后会自动登录。</p>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="submit">
      <div class="form-grid">
        <el-form-item label="登录账号" prop="username">
          <el-input v-model="form.username" size="large" placeholder="3-20 位字母/数字/下划线" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" size="large" placeholder="用于借用登记" />
        </el-form-item>
      </div>

      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" size="large" placeholder="用于活动联系" />
      </el-form-item>

      <div class="form-grid">
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" size="large" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" size="large" type="password" show-password placeholder="再次输入" />
        </el-form-item>
      </div>

      <button class="cl-button submit-btn" type="submit" :disabled="loading">
        {{ loading ? '注册中...' : '注册并登录' }}
      </button>
    </el-form>

    <p class="switch-line">
      已有账号？
      <router-link :to="{ path: '/login', query: route.query.redirect ? { redirect: route.query.redirect } : {} }">
        返回登录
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
const form = reactive({
  username: '',
  realName: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

const rules = {
  username: [
    { required: true, message: '请输入登录账号', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{3,20}$/, message: '账号需为 3-20 位字母、数字或下划线', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid || loading.value) return
  loading.value = true
  try {
    const data = await authApi.register({ ...form })
    setAuth(data.token, data.user)
    ElMessage.success('注册成功，欢迎加入社团物资驿站')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    router.push(redirect || '/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.form-head {
  margin-bottom: 26px;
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
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  margin-top: 4px;
  border: none;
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

@media (max-width: 520px) {
  .form-grid {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
