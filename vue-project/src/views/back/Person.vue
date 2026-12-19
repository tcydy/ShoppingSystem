<template>
  <div class="person-page">
    <el-card shadow="never" class="card">
      <template #header>
        <div class="card-header">
          <span>管理员资料</span>
          <el-button text type="primary" @click="router.push('/admin/password')">修改密码</el-button>
        </div>
      </template>

      <div class="profile">
        <div class="avatar-box">
          <AppAvatar :src="form.avatarUrl" :size="88" />
          <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
            <el-button size="small">更换头像</el-button>
          </el-upload>
        </div>

        <el-form :model="form" label-width="90px" class="form">
          <el-form-item label="登录账号">
            <el-input :model-value="form.username" disabled />
          </el-form-item>
          <el-form-item label="角色">
            <el-tag>管理员</el-tag>
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" maxlength="20" show-word-limit placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="save">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request, { getAccount, setAccount } from '@/utils/request'

const router = useRouter()
const saving = ref(false)
const form = reactive({ id: null, username: '', nickname: '', avatarUrl: '' })

async function loadInfo() {
  const res = await request.get('/web/userInfo')
  if (String(res.code) === '200' && res.data) {
    form.id = res.data.id
    form.username = res.data.username || ''
    form.nickname = res.data.nickname || ''
    form.avatarUrl = res.data.avatarUrl || ''
  }
}

async function uploadAvatar(options) {
  const data = new FormData()
  data.append('file', options.file)
  const res = await request.post('/web/upload', data)
  if (typeof res === 'string' && res) {
    form.avatarUrl = res
    ElMessage.success('头像已上传，记得保存')
  } else {
    ElMessage.error('上传失败')
  }
}

async function save() {
  if (!form.nickname) {
    ElMessage.warning('请输入昵称')
    return
  }
  saving.value = true
  try {
    const res = await request.post('/admin', {
      id: form.id,
      nickname: form.nickname,
      avatarUrl: form.avatarUrl,
    })
    if (String(res.code) === '200') {
      ElMessage.success('保存成功')
      const account = getAccount()
      if (account) setAccount({ ...account, nickname: form.nickname, avatarUrl: form.avatarUrl })
    }
  } finally {
    saving.value = false
  }
}

onMounted(loadInfo)
</script>

<style scoped>
.person-page {
  max-width: 760px;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.profile {
  display: flex;
  gap: 40px;
  padding: 6px 0 10px;
}
.avatar-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}
.form {
  flex: 1;
  max-width: 420px;
}
</style>
