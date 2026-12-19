<template>
  <div class="auth-page">
    <div class="auth-card">
      <h2>注册新账号</h2>
      <p class="sub">{{ projectName }} · 支持买家、商家与管理员注册</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="82px">
        <el-form-item label="身份" prop="role">
          <el-radio-group v-model="form.role">
            <el-radio-button value="ROLE_USER">买家</el-radio-button>
            <el-radio-button value="ROLE_SELLER">商家</el-radio-button>
            <el-radio-button value="ROLE_ADMIN">管理员</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="登录账号，注册后不可修改" clearable />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="展示用的名称" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入密码"
            @keyup.enter="submit"
          />
        </el-form-item>
        <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">立即注册</el-button>
      </el-form>

      <div class="auth-links">
        <span>已有账号？</span>
        <router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { LOGIN_BY_ROLE } from '@/router'
import { projectName } from '../../config/config.default.js'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const loading = ref(false)
const initialRole = ['ROLE_USER', 'ROLE_SELLER', 'ROLE_ADMIN'].includes(route.query.role)
  ? route.query.role
  : 'ROLE_USER'
const form = reactive({
  role: initialRole,
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
})

const rules = {
  role: [{ required: true, message: '请选择身份', trigger: 'change' }],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度为 2-20 个字符', trigger: 'blur' },
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 4, max: 32, message: '密码长度为 4-32 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur',
    },
  ],
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await request.post('/web/register', {
        username: form.username,
        nickname: form.nickname,
        password: form.password,
        role: form.role,
      })
      if (String(res.code) !== '200') return
      ElMessage.success('注册成功，请登录')
      router.replace({ path: LOGIN_BY_ROLE[form.role] || '/login', query: { role: form.role } })
    } finally {
      loading.value = false
    }
  })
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
  width: 520px;
  max-width: 100%;
  padding: 36px 40px 28px;
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 18px 50px rgba(15, 23, 42, 0.12);
}
.auth-card h2 {
  margin: 0;
  font-size: 22px;
  color: #111827;
}
.sub {
  margin: 8px 0 26px;
  font-size: 13px;
  color: #9ca3af;
}
.submit-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
}
.auth-links {
  margin-top: 18px;
  font-size: 13px;
  color: #9ca3af;
  text-align: center;
}
.auth-links a {
  color: #6366f1;
  text-decoration: none;
}
</style>
