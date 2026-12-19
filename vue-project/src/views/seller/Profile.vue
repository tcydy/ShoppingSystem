<template>
  <div class="profile-page">
    <div class="card">
      <h2>店铺设置</h2>
      <p class="tip">店铺昵称与头像会展示在商品详情、店铺主页和订单中</p>

      <div class="avatar-row">
        <AppAvatar :src="form.avatarUrl" :size="80" />
        <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
          <el-button size="small">更换店铺头像</el-button>
        </el-upload>
      </div>

      <el-form :model="form" label-width="90px" style="max-width: 460px; margin-top: 20px">
        <el-form-item label="店铺昵称">
          <el-input v-model="form.nickname" placeholder="请输入店铺昵称" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item label="登录账号">
          <el-input :model-value="account?.username" disabled />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存设置</el-button>
          <el-button @click="router.push('/seller/password')">修改密码</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request, { getAccount, setAccount } from '@/utils/request'

const router = useRouter()
const account = ref(getAccount())
const saving = ref(false)
const form = reactive({ id: null, nickname: '', avatarUrl: '' })

async function loadInfo() {
  const res = await request.get('/web/userInfo')
  if (String(res.code) === '200' && res.data) {
    form.id = res.data.id
    form.nickname = res.data.nickname
    form.avatarUrl = res.data.avatarUrl
    account.value = res.data
  }
}

async function uploadAvatar(options) {
  const data = new FormData()
  data.append('file', options.file)
  const res = await request.post('/web/upload', data)
  if (typeof res === 'string' && res) {
    form.avatarUrl = res
    ElMessage.success('头像已上传，请保存')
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
    const res = await request.post('/seller', { id: form.id, nickname: form.nickname, avatarUrl: form.avatarUrl })
    if (String(res.code) === '200') {
      ElMessage.success('店铺信息已更新')
      setAccount({ ...getAccount(), nickname: form.nickname, avatarUrl: form.avatarUrl })
    }
  } finally {
    saving.value = false
  }
}

onMounted(loadInfo)
</script>

<style scoped>
.profile-page {
  max-width: 760px;
}
.card {
  background: #fff;
  border-radius: 12px;
  padding: 24px 28px;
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
.avatar-row {
  display: flex;
  align-items: center;
  gap: 16px;
}
</style>
