<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 16px; font-weight: bold">包装/器具信息管理</span>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增包装</el-button>
        </div>
      </template>
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="物料号">
          <el-input v-model="query.materialCode" placeholder="请输入物料号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="packagingModel" label="包装型号" />
        <el-table-column prop="packagingCapacity" label="包装容量" width="100" />
        <el-table-column prop="supplierId" label="供应商ID" width="100" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top: 16px; justify-content: flex-end" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑包装' : '新增包装'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="物料">
          <el-select v-model="form.materialId" placeholder="请选择物料" clearable style="width: 100%" @change="onMaterialChange">
            <el-option v-for="m in materialList" :key="m.id" :label="`${m.materialCode} - ${m.materialName}`" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="包装型号">
          <el-input v-model="form.packagingModel" />
        </el-form-item>
        <el-form-item label="包装容量">
          <el-input-number v-model="form.packagingCapacity" :min="1" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="form.supplierId" placeholder="请选择" clearable style="width: 100%">
            <el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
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
import { packagingApi, materialApi, supplierApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const query = reactive({ pageNum: 1, pageSize: 10, materialCode: '' })
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({})
const materialList = ref([])
const supplierList = ref([])

const loadData = async () => {
  const res = await packagingApi.list(query)
  if (res.data.code === 200) { tableData.value = res.data.data.records; total.value = res.data.data.total }
}
const resetQuery = () => { query.materialCode = ''; query.pageNum = 1; loadData() }
const onMaterialChange = (val) => {
  const m = materialList.value.find(x => x.id === val)
  if (m) form.materialCode = m.materialCode
}
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, materialId: null, materialCode: '', packagingModel: '', packagingCapacity: 1, supplierId: null, remark: '' })
  dialogVisible.value = true
}
const handleEdit = (row) => { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除?', '提示', { type: 'warning' }).then(async () => { await packagingApi.delete(row.id); ElMessage.success('删除成功'); loadData() })
}
const handleSubmit = async () => {
  if (isEdit.value) { await packagingApi.update(form) } else { await packagingApi.save(form) }
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功'); dialogVisible.value = false; loadData()
}
onMounted(async () => {
  loadData()
  const mRes = await materialApi.all(); if (mRes.data.code === 200) materialList.value = mRes.data.data
  const sRes = await supplierApi.all(); if (sRes.data.code === 200) supplierList.value = sRes.data.data
})
</script>
