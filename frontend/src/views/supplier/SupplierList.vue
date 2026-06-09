<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 16px; font-weight: bold">供应商信息管理</span>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增供应商</el-button>
        </div>
      </template>
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="供应商代码">
          <el-input v-model="query.supplierCode" placeholder="请输入代码" clearable />
        </el-form-item>
        <el-form-item label="供应商名称">
          <el-input v-model="query.supplierName" placeholder="请输入名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="supplierCode" label="供应商代码" width="130" />
        <el-table-column prop="supplierName" label="供应商名称" />
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top: 16px; justify-content: flex-end" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑供应商' : '新增供应商'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="供应商代码" required><el-input v-model="form.supplierCode" /></el-form-item>
        <el-form-item label="供应商名称" required><el-input v-model="form.supplierName" /></el-form-item>
        <el-form-item label="联系人"><el-input v-model="form.contactPerson" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.contactPhone" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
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
import { supplierApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const query = reactive({ pageNum: 1, pageSize: 10, supplierCode: '', supplierName: '' })
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({})

const loadData = async () => {
  const res = await supplierApi.list(query)
  if (res.data.code === 200) { tableData.value = res.data.data.records; total.value = res.data.data.total }
}
const resetQuery = () => { query.supplierCode = ''; query.supplierName = ''; query.pageNum = 1; loadData() }
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, supplierCode: '', supplierName: '', contactPerson: '', contactPhone: '', address: '', remark: '' })
  dialogVisible.value = true
}
const handleEdit = (row) => { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除?', '提示', { type: 'warning' }).then(async () => { await supplierApi.delete(row.id); ElMessage.success('删除成功'); loadData() })
}
const handleSubmit = async () => {
  if (!form.supplierCode || !form.supplierName) { ElMessage.warning('请填写必填项'); return }
  if (isEdit.value) { await supplierApi.update(form) } else { await supplierApi.save(form) }
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功'); dialogVisible.value = false; loadData()
}
onMounted(() => loadData())
</script>
