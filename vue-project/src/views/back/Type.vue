<template>
  <div class="type-page">
    <div class="toolbar">
      <el-button type="primary" @click="openDialog()">新增分类</el-button>
      <span class="tip">分类会展示在首页分类宫格与商品发布页</span>
    </div>

    <el-table v-loading="loading" :data="list" style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="图标" width="80">
        <template #default="{ row }">
          <AppImage v-if="row.icon" :src="row.icon" class="icon" />
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
      <el-table-column label="分类图" width="90">
        <template #default="{ row }">
          <AppImage v-if="row.img" :src="row.img" class="img" />
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="分类名称" min-width="140" />
      <el-table-column prop="info" label="描述" min-width="180" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === false ? 'info' : 'success'">
            {{ row.status === false ? '停用' : '启用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" description="暂无分类" :image-size="70" />

    <el-dialog v-model="dialog" :title="form.id ? '编辑分类' : '新增分类'" width="500px">
      <el-form :model="form" label-width="84px">
        <el-form-item label="分类名称">
          <el-input v-model="form.name" placeholder="如：数码家电" />
        </el-form-item>
        <el-form-item label="分类描述">
          <el-input v-model="form.info" placeholder="一句话描述该分类" />
        </el-form-item>
        <el-form-item label="分类图标">
          <div class="upload-row">
            <AppImage v-if="form.icon" :src="form.icon" class="icon" />
            <el-upload :show-file-list="false" :http-request="(opt) => upload(opt, 'icon')" accept="image/*">
              <el-button size="small">上传图标</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="分类主图">
          <div class="upload-row">
            <AppImage v-if="form.img" :src="form.img" class="img" />
            <el-upload :show-file-list="false" :http-request="(opt) => upload(opt, 'img')" accept="image/*">
              <el-button size="small">上传主图</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="form.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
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
const dialog = ref(false)
const form = reactive({ id: null, name: '', info: '', icon: '', img: '', status: true })

async function loadList() {
  loading.value = true
  try {
    const res = await request.get('/type')
    if (String(res.code) === '200') list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.id = row?.id ?? null
  form.name = row?.name || ''
  form.info = row?.info || ''
  form.icon = row?.icon || ''
  form.img = row?.img || ''
  form.status = row?.status !== false
  dialog.value = true
}

async function upload(options, field) {
  const data = new FormData()
  data.append('file', options.file)
  const res = await request.post('/web/upload', data)
  if (typeof res === 'string' && res) {
    form[field] = res
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传失败')
  }
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请输入分类名称')
    return
  }
  const res = await request.post('/type', { ...form })
  if (String(res.code) === '200') {
    ElMessage.success('保存成功')
    dialog.value = false
    loadList()
  }
}

function remove(row) {
  ElMessageBox.confirm(`确定删除分类「${row.name}」吗？该分类下的商品会失去分类归属。`, '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.delete(`/type/${row.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        loadList()
      }
    })
    .catch(() => {})
}

onMounted(loadList)
</script>

<style scoped>
.type-page {
  background: #fff;
  border-radius: 12px;
  padding: 18px 22px;
}
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}
.tip {
  font-size: 12px;
  color: #9ca3af;
}
.icon {
  width: 34px;
  height: 34px;
  border-radius: 6px;
  object-fit: cover;
  background: #f2f3f5;
}
.img {
  width: 48px;
  height: 34px;
  border-radius: 6px;
  object-fit: cover;
  background: #f2f3f5;
}
.upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.muted {
  color: #c0c4cc;
  font-size: 12px;
}
</style>
