<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 16px; font-weight: bold">出库单管理</span>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新建出库单</el-button>
        </div>
      </template>
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="出库单号">
          <el-input v-model="query.orderNo" placeholder="请输入单号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部">
            <el-option label="未完成" :value="0" />
            <el-option label="部分完成" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="orderNo" label="出库单号" width="180" />
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : row.status === 1 ? 'warning' : 'info'">
              {{ row.status === 2 ? '已完成' : row.status === 1 ? '部分完成' : '未完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="操作员" width="100" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetail(row)">明细</el-button>
            <el-button size="small" type="success" @click="handleConfirm(row)" :disabled="row.status === 2">出库</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top: 16px; justify-content: flex-end" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>

    <el-dialog v-model="addDialogVisible" title="新建出库单" width="800px">
      <el-form :model="orderForm" label-width="90px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商" required>
              <el-select v-model="orderForm.supplierId" placeholder="请选择供应商" style="width: 100%" @change="onSupplierChange">
                <el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作员"><el-input v-model="orderForm.operator" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注"><el-input v-model="orderForm.remark" type="textarea" /></el-form-item>
      </el-form>
      <div style="margin: 16px 0 8px; font-weight: bold">出库明细</div>
      <el-table :data="detailList" border size="small">
        <el-table-column label="物料" width="260">
          <template #default="{ row }">
            <el-select v-model="row.materialCode" placeholder="选择物料" size="small" style="width: 100%" @change="(v) => onMaterialChange(row, v)">
              <el-option v-for="m in materialList" :key="m.materialCode" :label="`${m.materialCode} - ${m.materialName}`" :value="m.materialCode" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="materialName" label="物料名称" width="120" />
        <el-table-column label="包装号" width="120">
          <template #default="{ row }"><el-input v-model="row.packagingCode" size="small" /></template>
        </el-table-column>
        <el-table-column label="计划数量" width="100">
          <template #default="{ row }"><el-input-number v-model="row.plannedQty" :min="1" size="small" /></template>
        </el-table-column>
        <el-table-column label="操作" width="60">
          <template #default="{ $index }"><el-button size="small" type="danger" link @click="detailList.splice($index, 1)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-button style="margin-top: 8px" type="primary" link @click="addDetailRow"><el-icon><Plus /></el-icon>添加明细</el-button>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存出库单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="出库单明细" width="700px">
      <el-table :data="currentDetails" border size="small">
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="packagingCode" label="包装号" width="100" />
        <el-table-column prop="plannedQty" label="计划数量" width="90" />
        <el-table-column prop="actualQty" label="实际数量" width="90" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '已完成' : '未完成' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="confirmDialogVisible" title="确认出库" width="500px">
      <el-table :data="confirmDetails" border size="small">
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="plannedQty" label="计划数量" width="90" />
        <el-table-column label="实际出库" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.actualQty" :min="0" :max="row.plannedQty" size="small" />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="confirmDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitConfirm">确认出库</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { outboundApi, supplierApi, materialApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const query = reactive({ pageNum: 1, pageSize: 10, orderNo: '', status: null })
const tableData = ref([])
const total = ref(0)
const addDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const confirmDialogVisible = ref(false)
const orderForm = reactive({ supplierId: null, supplierName: '', operator: '', remark: '' })
const detailList = ref([])
const currentDetails = ref([])
const confirmDetails = ref([])
const supplierList = ref([])
const materialList = ref([])

const loadData = async () => {
  const res = await outboundApi.list(query)
  if (res.data.code === 200) { tableData.value = res.data.data.records; total.value = res.data.data.total }
}
const resetQuery = () => { query.orderNo = ''; query.status = null; query.pageNum = 1; loadData() }
const onSupplierChange = (val) => { const s = supplierList.value.find(x => x.id === val); if (s) orderForm.supplierName = s.supplierName }
const onMaterialChange = (row, val) => { const m = materialList.value.find(x => x.materialCode === val); if (m) row.materialName = m.materialName }
const addDetailRow = () => { detailList.value.push({ materialCode: '', materialName: '', packagingCode: '', plannedQty: 1 }) }

const handleAdd = () => {
  Object.assign(orderForm, { supplierId: null, supplierName: '', operator: '', remark: '' })
  detailList.value = [{ materialCode: '', materialName: '', packagingCode: '', plannedQty: 1 }]
  addDialogVisible.value = true
}
const handleSave = async () => {
  if (!orderForm.supplierId) { ElMessage.warning('请选择供应商'); return }
  if (detailList.value.length === 0 || !detailList.value[0].materialCode) { ElMessage.warning('请添加明细'); return }
  await outboundApi.save({ order: orderForm, details: detailList.value })
  ElMessage.success('出库单创建成功'); addDialogVisible.value = false; loadData()
}
const viewDetail = async (row) => {
  const res = await outboundApi.getDetails(row.id)
  if (res.data.code === 200) { currentDetails.value = res.data.data; detailDialogVisible.value = true }
}
const handleConfirm = async (row) => {
  const res = await outboundApi.getDetails(row.id)
  if (res.data.code === 200) {
    confirmDetails.value = res.data.data.filter(d => d.status === 0).map(d => ({ ...d, actualQty: d.plannedQty }))
    if (confirmDetails.value.length === 0) { ElMessage.warning('所有明细已完成'); return }
    confirmDialogVisible.value = true
  }
}
const submitConfirm = async () => {
  for (const d of confirmDetails.value) {
    if (d.actualQty > 0) {
      try { await outboundApi.confirm({ detailId: d.id, actualQty: d.actualQty }) }
      catch (e) { ElMessage.error(e.response?.data?.message || '出库失败'); return }
    }
  }
  ElMessage.success('出库确认成功'); confirmDialogVisible.value = false; loadData()
}
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该出库单?', '提示', { type: 'warning' }).then(async () => {
    await outboundApi.delete(row.id); ElMessage.success('删除成功'); loadData()
  })
}
onMounted(async () => {
  loadData()
  const sRes = await supplierApi.all(); if (sRes.data.code === 200) supplierList.value = sRes.data.data
  const mRes = await materialApi.all(); if (mRes.data.code === 200) materialList.value = mRes.data.data
})
</script>
