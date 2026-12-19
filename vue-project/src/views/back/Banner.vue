<template>
  <div class="banner-page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索轮播名称" clearable style="width: 220px" @keyup.enter="search" />
      <el-button @click="search">查询</el-button>
      <div class="toolbar-right">
        <el-button type="primary" @click="openDialog()">新增轮播</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="图片" width="200">
        <template #default="{ row }">
          <AppImage :src="row.img" class="banner-img" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" description="暂无轮播图" :image-size="70" />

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

    <el-dialog v-model="dialog" :title="form.id ? '编辑轮播' : '新增轮播'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="轮播名称" />
        </el-form-item>
        <el-form-item label="图片">
          <div class="upload-row">
            <AppImage v-if="form.img" :src="form.img" class="banner-img" />
            <el-upload :show-file-list="false" :http-request="upload" accept="image/*">
              <el-button size="small">上传图片</el-button>
            </el-upload>
          </div>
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
import { pickRows, pickTotal } from '@/utils/page'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const keyword = ref('')
const loading = ref(false)
const dialog = ref(false)
const form = reactive({ id: null, name: '', img: '' })

async function loadList() {
  loading.value = true
  try {
    const res = await request.get('/banner/page', {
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
  form.name = row?.name || ''
  form.img = row?.img || ''
  dialog.value = true
}

async function upload(options) {
  const data = new FormData()
  data.append('file', options.file)
  const res = await request.post('/web/upload', data)
  if (typeof res === 'string' && res) {
    form.img = res
    ElMessage.success('图片已上传')
  } else {
    ElMessage.error('上传失败')
  }
}

async function save() {
  if (!form.name || !form.img) {
    ElMessage.warning('请填写名称并上传图片')
    return
  }
  const res = await request.post('/banner', { ...form })
  if (String(res.code) === '200') {
    ElMessage.success('保存成功')
    dialog.value = false
    loadList()
  }
}

function remove(row) {
  ElMessageBox.confirm('确定删除该轮播图吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.delete(`/banner/${row.id}`)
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
.banner-page {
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
}
.banner-img {
  width: 160px;
  height: 70px;
  border-radius: 8px;
  object-fit: cover;
  background: #f2f3f5;
}
.upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
