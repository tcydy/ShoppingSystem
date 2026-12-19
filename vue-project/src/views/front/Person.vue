<template>
  <div class="person-page">
    <div class="profile-card">
      <div class="avatar-block">
        <AppAvatar :src="form.avatarUrl" :size="88" />
        <el-upload
          :show-file-list="false"
          :http-request="uploadAvatar"
          accept="image/*"
        >
          <el-button size="small" class="upload-btn">更换头像</el-button>
        </el-upload>
      </div>
      <div class="profile-info">
        <h2>{{ userInfo.nickname || userInfo.username }}</h2>
        <p class="role-tag">
          <el-tag size="small">买家</el-tag>
          <span class="username">账号：{{ userInfo.username }}</span>
        </p>
      </div>
    </div>

    <div class="form-card">
      <h3>基本资料</h3>
      <el-form :model="form" label-width="80px" style="max-width: 460px">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input :model-value="userInfo.username" disabled />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存资料</el-button>
          <el-button @click="router.push('/front/password')">修改密码</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="shortcut-card">
      <h3>常用入口</h3>
      <div class="shortcuts">
        <router-link to="/front/user/orders" class="shortcut">
          <el-icon><List /></el-icon>
          <span>我的订单</span>
        </router-link>
        <router-link to="/front/user/address" class="shortcut">
          <el-icon><Location /></el-icon>
          <span>收货地址</span>
        </router-link>
        <router-link to="/front/user/coupons" class="shortcut">
          <el-icon><Ticket /></el-icon>
          <span>我的优惠券</span>
        </router-link>
        <router-link to="/front/user/notices" class="shortcut">
          <el-icon><Bell /></el-icon>
          <span>消息中心</span>
        </router-link>
        <router-link to="/front/cart" class="shortcut">
          <el-icon><ShoppingCart /></el-icon>
          <span>购物车</span>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Bell, List, Location, ShoppingCart, Ticket } from '@element-plus/icons-vue'
import request, { getAccount, setAccount } from '@/utils/request'
import { serverHost } from '../../../config/config.default.js'

const router = useRouter()

const userInfo = ref(getAccount() || {})
const saving = ref(false)
const form = reactive({
  id: null,
  nickname: '',
  avatarUrl: '',
})

async function loadUserInfo() {
  const res = await request.get('/web/userInfo')
  if (String(res.code) === '200' && res.data) {
    userInfo.value = res.data
    form.id = res.data.id
    form.nickname = res.data.nickname
    form.avatarUrl = res.data.avatarUrl
  }
}

async function uploadAvatar(options) {
  const data = new FormData()
  data.append('file', options.file)
  const res = await request.post('/web/upload', data)
  // 上传接口直接返回文件名
  if (typeof res === 'string' && res) {
    form.avatarUrl = res
    ElMessage.success('头像已上传，请保存资料')
  } else {
    ElMessage.error('上传失败')
  }
}

async function save() {
  if (!form.nickname) {
    ElMessage.warning('昵称不能为空')
    return
  }
  saving.value = true
  try {
    const res = await request.post('/user', { id: form.id, nickname: form.nickname, avatarUrl: form.avatarUrl })
    if (String(res.code) === '200') {
      ElMessage.success('资料已更新')
      const account = getAccount()
      setAccount({ ...account, nickname: form.nickname, avatarUrl: form.avatarUrl })
      userInfo.value = { ...userInfo.value, nickname: form.nickname, avatarUrl: form.avatarUrl }
    }
  } finally {
    saving.value = false
  }
}

onMounted(loadUserInfo)
</script>

<style scoped>
.person-page {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.profile-card {
  display: flex;
  align-items: center;
  gap: 24px;
  background: linear-gradient(120deg, #eef2ff, #fff);
  border-radius: 12px;
  padding: 26px 30px;
}
.avatar-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
.upload-btn {
  margin-top: 4px;
}
.profile-info h2 {
  margin: 0 0 10px;
  font-size: 20px;
  color: #111827;
}
.role-tag {
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}
.username {
  font-size: 13px;
  color: #6b7280;
}
.form-card,
.shortcut-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
}
.form-card h3,
.shortcut-card h3 {
  margin: 0 0 16px;
  font-size: 15px;
  color: #111827;
}
.shortcuts {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
}
.shortcut {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 8px;
  border-radius: 10px;
  background: #fafbfc;
  font-size: 13px;
  color: #374151;
  text-decoration: none;
  transition: all 0.2s;
}
.shortcut:hover {
  background: #eef2ff;
  color: #4f46e5;
}
@media (max-width: 800px) {
  .shortcuts {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
