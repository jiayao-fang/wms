<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 16px; font-weight: bold">物料信息管理</span>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增物料</el-button>
        </div>
      </template>
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="物料号">
          <el-input v-model="query.materialCode" placeholder="请输入物料号" clearable />
        </el-form-item>
        <el-form-item label="物料名称">
          <el-input v-model="query.materialName" placeholder="请输入物料名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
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
      <el-pagination
        style="margin-top: 16px; justify-content: flex-end"
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑物料' : '新增物料'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="物料号" required>
          <el-input v-model="form.materialCode" />
        </el-form-item>
        <el-form-item label="物料名称" required>
          <el-input v-model="form.materialName" />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="form.category" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="form.unit" />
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
import { materialApi, supplierApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const query = reactive({ pageNum: 1, pageSize: 10, materialCode: '', materialName: '' })
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({})
const supplierList = ref([])

const loadData = async () => {
  const res = await materialApi.list(query)
  if (res.data.code === 200) {
    tableData.value = res.data.data.records
    total.value = res.data.data.total
  }
}

const loadSuppliers = async () => {
  const res = await supplierApi.all()
  if (res.data.code === 200) {
    supplierList.value = res.data.data
  }
}

const resetQuery = () => {
  query.materialCode = ''
  query.materialName = ''
  query.pageNum = 1
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, materialCode: '', materialName: '', category: '', unit: '', supplierId: null, remark: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该物料?', '提示', { type: 'warning' }).then(async () => {
    await materialApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  })
}

const handleSubmit = async () => {
  if (!form.materialCode || !form.materialName) {
    ElMessage.warning('请填写必填项')
    return
  }
  if (isEdit.value) {
    await materialApi.update(form)
  } else {
    await materialApi.save(form)
  }
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
  dialogVisible.value = false
  loadData()
}

onMounted(() => {
  loadData()
  loadSuppliers()
})
</script>
