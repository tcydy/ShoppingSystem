<template>
  <div class="address-page">
    <div class="head">
      <h2>收货地址</h2>
      <el-button type="primary" @click="openDialog()">新增地址</el-button>
    </div>

    <div v-loading="loading" class="address-list">
      <div v-for="item in list" :key="item.id" class="address-card">
        <div class="card-top">
          <span class="name">{{ item.name }}</span>
          <span class="phone">{{ item.phone }}</span>
          <el-tag v-if="item.id === defaultAddressId" size="small" type="success">默认</el-tag>
        </div>
        <p class="detail">{{ item.address }} {{ item.info }}</p>
        <div class="card-actions">
          <el-button v-if="item.id !== defaultAddressId" text type="primary" size="small" @click="setDefault(item)">
            设为默认
          </el-button>
          <el-button text size="small" @click="openDialog(item)">编辑</el-button>
          <el-button text type="danger" size="small" @click="remove(item)">删除</el-button>
        </div>
      </div>
      <el-empty v-if="!loading && !list.length" description="还没有收货地址">
        <el-button type="primary" @click="openDialog()">新增地址</el-button>
      </el-empty>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑地址' : '新增地址'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="收货人" prop="name">
          <el-input v-model="form.name" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="所在地区" prop="address">
          <el-input v-model="form.address" placeholder="如：广东省 广州市 天河区" />
        </el-form-item>
        <el-form-item label="详细地址" prop="info">
          <el-input v-model="form.info" type="textarea" :rows="2" placeholder="街道、门牌号等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const defaultAddressId = ref(Number(localStorage.getItem('defaultAddressId') || 0))
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  phone: '',
  address: '',
  info: '',
})

const rules = {
  name: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
  address: [{ required: true, message: '请输入所在地区', trigger: 'blur' }],
  info: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
}

async function loadList() {
  loading.value = true
  try {
    const res = await request.get('/address')
    if (String(res.code) === '200') {
      list.value = res.data || []
      if (!list.value.length) {
        defaultAddressId.value = 0
        localStorage.removeItem('defaultAddressId')
      }
    }
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.id = row?.id ?? null
  form.name = row?.name || ''
  form.phone = row?.phone || ''
  form.address = row?.address || ''
  form.info = row?.info || ''
  dialogVisible.value = true
}

async function save() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    const res = await request.post('/address', { ...form })
    if (String(res.code) === '200') {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadList()
    }
  })
}

function setDefault(row) {
  defaultAddressId.value = row.id
  localStorage.setItem('defaultAddressId', String(row.id))
  ElMessage.success('已设为默认地址')
}

function remove(row) {
  ElMessageBox.confirm('确定删除该地址吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.delete(`/address/${row.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        if (defaultAddressId.value === row.id) {
          defaultAddressId.value = 0
          localStorage.removeItem('defaultAddressId')
        }
        loadList()
      }
    })
    .catch(() => {})
}

onMounted(loadList)
</script>

<style scoped>
.address-page {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
}
.head {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}
.head h2 {
  margin: 0;
  font-size: 18px;
  color: #111827;
}
.head .el-button {
  margin-left: auto;
}
.address-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
  min-height: 100px;
}
.address-card {
  border: 1px solid #eef0f3;
  border-radius: 10px;
  padding: 14px 16px;
  transition: all 0.2s;
}
.address-card:hover {
  border-color: #c7d2fe;
  box-shadow: 0 4px 14px rgba(79, 70, 229, 0.08);
}
.card-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}
.name {
  font-size: 14px;
  font-weight: 600;
  color: #111827;
}
.phone {
  font-size: 13px;
  color: #6b7280;
}
.detail {
  margin: 0 0 10px;
  font-size: 13px;
  color: #4b5563;
  line-height: 1.6;
  min-height: 42px;
}
.card-actions {
  display: flex;
  gap: 4px;
  justify-content: flex-end;
}
@media (max-width: 800px) {
  .address-list {
    grid-template-columns: 1fr;
  }
}
</style>
