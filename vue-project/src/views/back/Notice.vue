<template>
  <div class="notice-page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索公告名称" clearable style="width: 220px" @keyup.enter="search" />
      <el-button @click="search">查询</el-button>
      <div class="toolbar-right">
        <el-button type="primary" @click="openDialog()">发布公告</el-button>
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
      <el-table-column prop="name" label="公告标题" min-width="180" />
      <el-table-column prop="info" label="公告内容" min-width="300" show-overflow-tooltip />
      <el-table-column prop="time" label="发布时间" width="165" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" description="暂无公告" :image-size="70" />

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

    <el-dialog v-model="dialog" :title="form.id ? '编辑公告' : '发布公告'" width="560px">
      <el-form :model="form" label-width="84px">
        <el-form-item label="公告标题">
          <el-input v-model="form.name" placeholder="公告标题" />
        </el-form-item>
        <el-form-item label="公告内容">
          <el-input v-model="form.info" type="textarea" :rows="5" placeholder="公告内容" />
        </el-form-item>
        <el-form-item label="发布时间">
          <el-date-picker
            v-model="form.time"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择发布时间"
          />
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

function nowText() {
  const d = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(
    d.getMinutes(),
  )}:${pad(d.getSeconds())}`
}

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const keyword = ref('')
const loading = ref(false)
const selection = ref([])
const dialog = ref(false)
const form = reactive({ id: null, name: '', info: '', time: '' })

async function loadList() {
  loading.value = true
  try {
    const res = await request.get('/notice/page', {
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
  form.info = row?.info || ''
  form.time = row?.time || nowText()
  dialog.value = true
}

async function save() {
  if (!form.name || !form.info) {
    ElMessage.warning('请填写公告标题与内容')
    return
  }
  const res = await request.post('/notice', { ...form })
  if (String(res.code) === '200') {
    ElMessage.success('保存成功')
    dialog.value = false
    loadList()
  }
}

function remove(row) {
  ElMessageBox.confirm('确定删除该公告吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.delete(`/notice/${row.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        loadList()
      }
    })
    .catch(() => {})
}

function removeBatch() {
  ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 条公告吗？`, '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.post('/notice/del/batch', selection.value.map((item) => item.id))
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
.notice-page {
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
</style>
