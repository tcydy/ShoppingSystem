<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-brand">
        <div class="brand-logo">商</div>
        <h1>{{ projectName }}</h1>
        <p class="brand-desc">一站式购物系统 · 买家 / 商家 / 管理员统一入口</p>
        <ul class="brand-points">
          <li>商品浏览、购物车、下单支付、评价全链路</li>
          <li>商家发货、订单与评价管理</li>
          <li>管理员看板、订单操作流水与撤销</li>
        </ul>
      </div>

      <div class="auth-form">
        <h2>账号登录</h2>
        <p class="sub">请选择身份后登录</p>

        <el-radio-group v-model="form.role" :disabled="!!fixedRole" class="role-group">
          <el-radio-button v-for="item in roleOptions" :key="item.value" :value="item.value">
            {{ item.label }}
          </el-radio-button>
        </el-radio-group>

        <el-form :model="form" label-position="top" @submit.prevent>
          <el-form-item label="用户名">
            <el-input v-model="form.username" placeholder="请输入用户名" clearable @keyup.enter="login" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
              @keyup.enter="login"
            />
          </el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="login">登录</el-button>
        </el-form>

        <div class="auth-links">
          <router-link :to="{ path: '/register', query: { role: form.role } }">没有账号？去注册</router-link>
          <router-link v-if="form.role !== 'ROLE_USER'" to="/login">切换买家登录</router-link>
          <router-link v-if="form.role !== 'ROLE_SELLER'" to="/seller/login">商家入口</router-link>
          <router-link v-if="form.role !== 'ROLE_ADMIN'" to="/admin/login">管理员入口</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request, { setAccount } from '@/utils/request'
import { HOME_BY_ROLE } from '@/router/index.js'
import { projectName } from '../../config/config.default.js'

const route = useRoute()
const router = useRouter()

// /seller/login 、/admin/login 由路由 meta 固定身份；同一组件被不同登录路由复用时需响应式跟随
const fixedRole = computed(() => route.meta.role || '')
const roleOptions = [
  { label: '买家', value: 'ROLE_USER' },
  { label: '商家', value: 'ROLE_SELLER' },
  { label: '管理员', value: 'ROLE_ADMIN' },
]

const form = reactive({
  username: '',
  password: '',
  role: fixedRole.value || 'ROLE_USER',
})
const loading = ref(false)

watch(fixedRole, (role) => {
  form.role = role || 'ROLE_USER'
})

async function login() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await request.post('/web/login', {
      username: form.username,
      password: form.password,
      role: form.role,
    })
    if (String(res.code) !== '200' || !res.data) return
    const data = res.data
    if (!data.token) {
      ElMessage.error('登录失败，请稍后重试')
      return
    }
    setAccount({
      id: data.id,
      username: data.username,
      nickname: data.nickname,
      avatarUrl: data.avatarUrl,
      role: data.role || form.role,
      token: data.token,
    })
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    if (typeof redirect === 'string' && redirect.startsWith('/')) {
      router.replace(redirect)
    } else {
      router.replace(HOME_BY_ROLE[form.role])
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eef2ff 0%, #f8fafc 45%, #ecfeff 100%);
  padding: 24px;
}
.auth-card {
  width: 960px;
  max-width: 100%;
  min-height: 520px;
  display: flex;
  background: #fff;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 18px 50px rgba(15, 23, 42, 0.12);
}
.auth-brand {
  width: 46%;
  padding: 48px 40px;
  color: #fff;
  background: linear-gradient(160deg, #4f46e5 0%, #6366f1 55%, #22d3ee 130%);
  display: flex;
  flex-direction: column;
}
.brand-logo {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 22px;
}
.auth-brand h1 {
  margin: 0 0 10px;
  font-size: 26px;
  letter-spacing: 1px;
}
.brand-desc {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.85);
}
.brand-points {
  margin: 28px 0 0;
  padding-left: 18px;
  font-size: 13px;
  line-height: 2;
  color: rgba(255, 255, 255, 0.88);
}
.auth-form {
  flex: 1;
  padding: 52px 48px 36px;
}
.auth-form h2 {
  margin: 0;
  font-size: 22px;
  color: #111827;
}
.sub {
  margin: 8px 0 22px;
  font-size: 13px;
  color: #9ca3af;
}
.role-group {
  margin-bottom: 22px;
  width: 100%;
}
.role-group :deep(.el-radio-button) {
  flex: 1;
}
.role-group :deep(.el-radio-button__inner) {
  width: 100%;
}
.submit-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  margin-top: 6px;
}
.auth-links {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 18px;
  margin-top: 20px;
  font-size: 13px;
}
.auth-links a {
  color: #6366f1;
  text-decoration: none;
}
.auth-links a:hover {
  text-decoration: underline;
}
@media (max-width: 768px) {
  .auth-card {
    flex-direction: column;
  }
  .auth-brand {
    width: 100%;
    padding: 28px;
  }
  .brand-points {
    display: none;
  }
  .auth-form {
    padding: 28px;
  }
}
</style>
