<template>
  <div class="account-page">
    <div class="toolbar">
      <el-input
        v-model="keyword"
        :placeholder="`搜索${roleLabel}昵称`"
        clearable
        style="width: 220px"
        @keyup.enter="search"
      />
      <el-button @click="search">查询</el-button>
      <div class="toolbar-right">
        <el-button type="primary" @click="openDialog()">新增{{ roleLabel }}</el-button>
        <el-button type="danger" plain :disabled="!selection.length" @click="removeBatch">批量删除</el-button>
      </div>
    </div>

    <el-table
      v-loading="loading"
      :data="list"
      style="width: 100%"
      @selection-change="(rows) => (selection = rows)"
    >
      <el-table-column type="selection" width="46" />
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="头像" width="76">
        <template #default="{ row }">
          <AppAvatar :src="row.avatarUrl" :size="34" />
        </template>
      </el-table-column>
      <el-table-column prop="username" label="登录账号" min-width="140" />
      <el-table-column prop="nickname" label="昵称" min-width="140" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-button text type="danger" size="small" :disabled="row.id === currentId" @click="removeOne(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" :description="`暂无${roleLabel}`" :image-size="70" />

    <div class="pager">
      <el-pagination
        v-if="total > pageSize"
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        @current-change="changePage"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? `编辑${roleLabel}` : `新增${roleLabel}`" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="84px">
        <el-form-item label="登录账号" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" placeholder="登录账号" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="展示昵称" />
        </el-form-item>
        <el-form-item :label="form.id ? '重置密码' : '密码'" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            :placeholder="form.id ? '留空则不修改密码' : '请输入初始密码'"
          />
        </el-form-item>
        <el-form-item label="头像">
          <div class="avatar-row">
            <AppAvatar :src="form.avatarUrl" :size="44" />
            <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
              <el-button size="small">上传头像</el-button>
            </el-upload>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request, { getAccount } from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'

const props = defineProps({
  api: { type: String, required: true },
  roleLabel: { type: String, default: '用户' },
})

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const keyword = ref('')
const loading = ref(false)
const selection = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref(null)
const currentId = getAccount()?.id

const form = reactive({ id: null, username: '', nickname: '', password: '', avatarUrl: '' })

const rules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
}

async function loadList() {
  loading.value = true
  try {
    const res = await request.get(`${props.api}/page`, {
      params: { pageNum: pageNum.value, pageSize, keyword: keyword.value },
    })
    if (String(res.code) === '200') {
      list.value = pickRows(res)
      total.value = pickTotal(res)
    }
  } finally {
    loading.value = false
  }
}

function search() {
  pageNum.value = 1
  loadList()
}

function changePage(page) {
  pageNum.value = page
  loadList()
}

function openDialog(row) {
  form.id = row?.id ?? null
  form.username = row?.username || ''
  form.nickname = row?.nickname || ''
  form.password = ''
  form.avatarUrl = row?.avatarUrl || ''
  dialogVisible.value = true
}

async function uploadAvatar(options) {
  const data = new FormData()
  data.append('file', options.file)
  const res = await request.post('/web/upload', data)
  if (typeof res === 'string' && res) {
    form.avatarUrl = res
    ElMessage.success('头像已上传')
  } else {
    ElMessage.error('上传失败')
  }
}

async function save() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    if (!form.id && !form.password) {
      ElMessage.warning('新增账号必须设置密码')
      return
    }
    saving.value = true
    try {
      const payload = { id: form.id, username: form.username, nickname: form.nickname, avatarUrl: form.avatarUrl }
      if (form.password) payload.password = form.password
      const res = await request.post(props.api, payload)
      if (String(res.code) === '200') {
        ElMessage.success('保存成功')
        dialogVisible.value = false
        loadList()
      }
    } finally {
      saving.value = false
    }
  })
}

function removeOne(row) {
  ElMessageBox.confirm(`确定删除「${row.nickname}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.delete(`${props.api}/${row.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        loadList()
      }
    })
    .catch(() => {})
}

function removeBatch() {
  ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 个账号吗？`, '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.post(`${props.api}/del/batch`, selection.value.map((item) => item.id))
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        selection.value = []
        loadList()
      }
    })
    .catch(() => {})
}

onMounted(loadList)
</script>

<style scoped>
.account-page {
  background: #fff;
  border-radius: 12px;
  padding: 18px 22px;
}
.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
}
.toolbar-right {
  margin-left: auto;
  display: flex;
  gap: 10px;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.avatar-row {
  display: flex;
  align-items: center;
  gap: 14px;
}
</style>
