<template>
  <div v-loading="loading" class="edit-page">
    <div class="head">
      <h2>{{ isEdit ? '编辑商品' : '发布商品' }}</h2>
      <el-button text @click="router.push('/seller/goods')">返回商品管理</el-button>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-width="92px" class="form">
      <el-form-item label="商品名称" prop="name">
        <el-input v-model="form.name" placeholder="请输入商品名称" maxlength="60" show-word-limit />
      </el-form-item>

      <el-form-item label="商品分类" prop="typeId">
        <el-select v-model="form.typeId" placeholder="请选择分类" style="width: 240px">
          <el-option v-for="item in types" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="商品图片" prop="img">
        <div class="upload-row">
          <AppImage v-if="form.img" :src="form.img" class="preview" />
          <el-upload :show-file-list="false" :http-request="uploadImage" accept="image/*">
            <el-button>上传图片</el-button>
          </el-upload>
        </div>
      </el-form-item>

      <el-form-item label="售价" prop="price">
        <el-input-number v-model="form.price" :min="0" :precision="2" :step="1" />
        <span class="unit">元</span>
      </el-form-item>

      <el-form-item label="原价">
        <el-input-number v-model="form.rePrice" :min="0" :precision="2" :step="1" />
        <span class="unit">元（选填，用于展示划线价）</span>
      </el-form-item>

      <el-form-item label="库存" prop="number">
        <el-input-number v-model="form.number" :min="0" :step="1" />
        <span class="unit">件</span>
      </el-form-item>

      <el-form-item label="发货地">
        <el-input v-model="form.place" placeholder="如：广东广州" style="width: 240px" />
      </el-form-item>

      <el-form-item label="运费方式">
        <el-radio-group v-model="form.shipment">
          <el-radio :value="0">包邮</el-radio>
          <el-radio :value="1">按件计费</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item v-if="Number(form.shipment) === 1" label="每件运费">
        <el-input-number v-model="form.shipPrice" :min="0" :precision="2" />
        <span class="unit">元 / 件</span>
      </el-form-item>

      <el-form-item label="商品简介">
        <el-input
          v-model="form.info"
          type="textarea"
          :rows="2"
          maxlength="120"
          show-word-limit
          placeholder="一句话介绍这件商品"
        />
      </el-form-item>

      <el-form-item label="图文详情">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="8"
          placeholder="支持 HTML 标签，例如 <p>商品描述</p><img src='...' />"
        />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" :loading="saving" @click="save">保存商品</el-button>
        <el-button @click="router.push('/seller/goods')">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const types = ref([])
const loading = ref(false)
const saving = ref(false)
const formRef = ref(null)
const isEdit = ref(Boolean(route.query.id))

const form = reactive({
  id: null,
  name: '',
  typeId: null,
  img: '',
  price: 0,
  rePrice: 0,
  number: 1,
  place: '',
  shipment: 0,
  shipPrice: 0,
  info: '',
  content: '',
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  typeId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  img: [{ required: true, message: '请上传商品图片', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  number: [{ required: true, message: '请输入库存', trigger: 'blur' }],
}

async function loadTypes() {
  const res = await request.get('/type')
  if (String(res.code) === '200') types.value = (res.data || []).filter((item) => item.status !== false)
}

async function loadGoods(id) {
  loading.value = true
  try {
    const res = await request.get(`/goods/${id}`)
    if (String(res.code) === '200' && res.data) {
      Object.assign(form, {
        id: res.data.id,
        name: res.data.name,
        typeId: res.data.typeId,
        img: res.data.img,
        price: Number(res.data.price || 0),
        rePrice: Number(res.data.rePrice || 0),
        number: Number(res.data.number || 0),
        place: res.data.place || '',
        shipment: Number(res.data.shipment || 0),
        shipPrice: Number(res.data.shipPrice || 0),
        info: res.data.info || '',
        content: res.data.content || '',
      })
    }
  } finally {
    loading.value = false
  }
}

async function uploadImage(options) {
  const data = new FormData()
  data.append('file', options.file)
  const res = await request.post('/web/upload', data)
  if (typeof res === 'string' && res) {
    form.img = res
    ElMessage.success('图片已上传')
  } else {
    ElMessage.error('图片上传失败')
  }
}

async function save() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    if (Number(form.price) <= 0) {
      ElMessage.warning('售价必须大于 0')
      return
    }
    saving.value = true
    try {
      const payload = {
        ...form,
        shipment: Number(form.shipment),
        shipPrice: Number(form.shipment) === 1 ? Number(form.shipPrice || 0) : 0,
      }
      const res = await request.post('/goods', payload)
      if (String(res.code) === '200') {
        ElMessage.success(isEdit.value ? '商品已更新' : '商品发布成功')
        router.push('/seller/goods')
      }
    } finally {
      saving.value = false
    }
  })
}

onMounted(async () => {
  await loadTypes()
  if (route.query.id) {
    await loadGoods(Number(route.query.id))
  }
})
</script>

<style scoped>
.edit-page {
  background: #fff;
  border-radius: 12px;
  padding: 18px 24px 26px;
}
.head {
  display: flex;
  align-items: center;
  margin-bottom: 18px;
}
.head h2 {
  margin: 0;
  font-size: 17px;
  color: #111827;
}
.head .el-button {
  margin-left: auto;
}
.form {
  max-width: 720px;
}
.upload-row {
  display: flex;
  align-items: center;
  gap: 14px;
}
.preview {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  background: #f2f3f5;
}
.unit {
  margin-left: 8px;
  font-size: 12px;
  color: #9ca3af;
}
</style>
