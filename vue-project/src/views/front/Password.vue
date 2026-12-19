<template>
  <div class="password-page">
    <div class="card">
      <h2>修改密码</h2>
      <p class="tip">修改成功后需要重新登录</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px" style="max-width: 460px">
        <el-form-item label="原密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password placeholder="4-32 位字符" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">确认修改</el-button>
          <el-button @click="router.back()">返回</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request, { clearAccount } from '@/utils/request'
import { LOGIN_BY_ROLE } from '@/router/index.js'
import { getAccount } from '@/utils/request'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const form = reactive({ password: '', newPassword: '', confirmPassword: '' })

const rules = {
  password: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 4, max: 32, message: '密码长度为 4-32 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) callback(new Error('两次输入的新密码不一致'))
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
    submitting.value = true
    try {
      const res = await request.post('/web/password', {
        password: form.password,
        newPassword: form.newPassword,
      })
      if (String(res.code) !== '200') return
      ElMessage.success('密码修改成功，请重新登录')
      const account = getAccount()
      clearAccount()
      router.replace(LOGIN_BY_ROLE[account?.role] || '/login')
    } finally {
      submitting.value = false
    }
  })
}
</script>

<style scoped>
.password-page {
  max-width: 720px;
}
.card {
  background: #fff;
  border-radius: 12px;
  padding: 26px 30px;
}
.card h2 {
  margin: 0 0 6px;
  font-size: 18px;
  color: #111827;
}
.tip {
  margin: 0 0 22px;
  font-size: 12px;
  color: #9ca3af;
}
</style>
