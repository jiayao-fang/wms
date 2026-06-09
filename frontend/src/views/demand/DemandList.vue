<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 16px; font-weight: bold">物料需求出库记录</span>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增需求单</el-button>
        </div>
      </template>
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="需求单号">
          <el-input v-model="query.demandNo" placeholder="请输入单号" clearable />
        </el-form-item>
        <el-form-item label="物料号">
          <el-input v-model="query.materialCode" placeholder="请输入物料号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="demandNo" label="需求单号" width="160" />
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="quantity" label="需求数量" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '已处理' : '待处理' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="success" @click="handleProcess(row)" v-if="row.status === 0">处理</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top: 16px; justify-content: flex-end" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑需求单' : '新增需求单'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="需求单号" required><el-input v-model="form.demandNo" /></el-form-item>
        <el-form-item label="物料">
          <el-select v-model="form.materialCode" placeholder="请选择物料" clearable style="width: 100%" @change="onMaterialChange">
            <el-option v-for="m in materialList" :key="m.materialCode" :label="`${m.materialCode} - ${m.materialName}`" :value="m.materialCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="需求数量" required><el-input-number v-model="form.quantity" :min="1" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { demandApi, materialApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const query = reactive({ pageNum: 1, pageSize: 10, demandNo: '', materialCode: '' })
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({})
const materialList = ref([])

const loadData = async () => {
  const res = await demandApi.list(query)
  if (res.data.code === 200) { tableData.value = res.data.data.records; total.value = res.data.data.total }
}
const resetQuery = () => { query.demandNo = ''; query.materialCode = ''; query.pageNum = 1; loadData() }
const onMaterialChange = (val) => { const m = materialList.value.find(x => x.materialCode === val); if (m) form.materialName = m.materialName }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, demandNo: '', materialCode: '', materialName: '', quantity: 1, remark: '' })
  dialogVisible.value = true
}
const handleEdit = (row) => { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除?', '提示', { type: 'warning' }).then(async () => { await demandApi.delete(row.id); ElMessage.success('删除成功'); loadData() })
}
const handleProcess = async (row) => {
  await demandApi.update({ ...row, status: 1 })
  ElMessage.success('已标记为已处理'); loadData()
}
const handleSubmit = async () => {
  if (!form.demandNo) { ElMessage.warning('请填写需求单号'); return }
  if (isEdit.value) { await demandApi.update(form) } else { await demandApi.save(form) }
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功'); dialogVisible.value = false; loadData()
}

onMounted(async () => {
  loadData()
  const mRes = await materialApi.all(); if (mRes.data.code === 200) materialList.value = mRes.data.data
})
</script>
