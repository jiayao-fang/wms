<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 16px; font-weight: bold">看板浏览</span>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新建看板</el-button>
        </div>
      </template>

      <!-- 筛选区 -->
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="看板码号">
          <el-input v-model="query.kanbanNo" placeholder="看板码号" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="托盘条码号">
          <el-input v-model="query.barcode" placeholder="托盘条码号" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="看板类型">
          <el-input v-model="query.kanbanType" placeholder="看板类型" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item label="打印状态">
          <el-select v-model="query.printStatus" clearable placeholder="全部" style="width: 100px">
            <el-option label="未打印" :value="0" />
            <el-option label="已打印" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="入库日期">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 240px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="warning" @click="openPrintSelect">打印看板</el-button>
        </el-form-item>
      </el-form>

      <!-- 工具栏 -->
      <div style="display: flex; gap: 8px; margin-bottom: 12px">
        <el-button @click="loadData"><el-icon><Refresh /></el-icon>刷新</el-button>
        <el-button @click="handleExport"><el-icon><Download /></el-icon>导出</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; justify-content: center; gap: 8px">
              <el-button size="small" type="primary" link @click="handleEdit(row)">编辑</el-button>
              <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, row)">
                <el-button size="small" type="info" link>跟踪<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="trace"><el-icon><Search /></el-icon>看板追溯</el-dropdown-item>
                    <el-dropdown-item command="reset"><el-icon><RefreshRight /></el-icon>重置状态</el-dropdown-item>
                    <el-dropdown-item command="delete" divided><el-icon><Delete /></el-icon><span style="color: #f56c6c">删除</span></el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="kanbanNo" label="看板编号" width="180" />
        <el-table-column label="关联入库单" width="160">
          <template #default="{ row }">
            <el-tag v-if="row.inboundOrderId" type="success" size="small">入库单#{{ row.inboundOrderId }}</el-tag>
            <span v-else style="color: #999">未关联</span>
          </template>
        </el-table-column>
        <el-table-column label="包裹" width="80" align="center">
          <template #default="{ row }">
            <span v-if="row.packageNo">{{ row.packageNo }}/{{ row.totalPackages }}</span>
            <span v-else style="color: #999">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="printTime" label="看板打印时间" width="170" />
        <el-table-column prop="inboundDate" label="入库日期" width="110" />
        <el-table-column prop="inboundTime" label="入库时间" width="100" />
        <el-table-column prop="printStatus" label="打印状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.printStatus === 1 ? 'success' : 'info'" size="small">
              {{ row.printStatus === 1 ? '已打印' : '未打印' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="看板状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="estimatedArrival" label="预计到" width="110">
          <template #default="{ row }">
            <span>{{ row.estimatedArrival || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="materialName" label="物料名称" min-width="120" />
        <el-table-column prop="supplierName" label="供应商" width="130" />
        <el-table-column prop="quantity" label="数量" width="70" align="center" />
        <el-table-column prop="location" label="库位" width="90" />
        <el-table-column prop="barcode" label="条码" width="180" />
      </el-table>
      <el-pagination style="margin-top: 16px; justify-content: flex-end" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>

    <!-- 新建/编辑看板对话框 -->
    <el-dialog v-model="addDialogVisible" :title="isEdit ? '编辑看板' : '新建看板'" width="720px">
      <el-form :model="form" label-width="90px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="物料" required>
              <el-select v-model="form.materialCode" placeholder="选择物料" filterable style="width: 100%" @change="onMaterialChange">
                <el-option v-for="m in materialList" :key="m.materialCode" :label="`${m.materialCode} - ${m.materialName}`" :value="m.materialCode" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商">
              <el-select v-model="form.supplierId" placeholder="选择供应商" filterable style="width: 100%" @change="onSupplierChange">
                <el-option v-for="s in supplierList" :key="s.id" :label="s.supplierName" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商代码">
              <el-input v-model="form.supplierCode" placeholder="供应商代码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="看板类型">
              <el-input v-model="form.kanbanType" placeholder="如：周转看板/发货看板" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="数量">
              <el-input-number v-model="form.quantity" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="包装容量">
              <el-input-number v-model="form.packagingCapacity" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="器具型号">
              <el-input v-model="form.packagingModel" placeholder="器具型号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库区">
              <el-input v-model="form.warehouseArea" placeholder="库区" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="库位">
              <el-input v-model="form.location" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="条码">
              <el-input v-model="form.barcode" placeholder="留空则自动生成" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预计到">
              <el-input v-model="form.estimatedArrival" placeholder="如：2025-10-17" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="看板状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="空闲" :value="0" />
                <el-option label="已发运" :value="1" />
                <el-option label="已收货" :value="2" />
                <el-option label="已入库" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">{{ isEdit ? '保存修改' : '保存' }}</el-button>
      </template>
    </el-dialog>

    <!-- 选择看板打印对话框 -->
    <el-dialog v-model="printSelectDialogVisible" title="选择看板进行打印" width="900px">
      <div style="margin-bottom: 8px; color: #909399; font-size: 13px">请勾选需要打印的看板，支持多选</div>
      <el-table ref="printTableRef" :data="tableData" border size="small" @selection-change="onPrintSelectionChange" style="width: 100%">
        <el-table-column type="selection" width="45" />
        <el-table-column prop="kanbanNo" label="看板编号" width="180" />
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="supplierName" label="供应商" width="120" />
        <el-table-column prop="quantity" label="数量" width="70" />
        <el-table-column prop="status" label="看板状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="printStatus" label="打印状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.printStatus === 1 ? 'success' : 'info'" size="small">{{ row.printStatus === 1 ? '已打印' : '未打印' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="printSelectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPrintSelect" :disabled="selectedPrintItems.length === 0">
          确认打印{{ selectedPrintItems.length > 0 ? ` (${selectedPrintItems.length})` : '' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 看板打印预览对话框 -->
    <el-dialog v-model="printDialogVisible" title="看板打印预览" width="800px" top="30px" class="print-preview-dialog">
      <div v-if="printPages.length > 1" class="page-nav-left" @click="switchPrintPage(-1)">
        <el-icon :size="20"><ArrowLeft /></el-icon>
      </div>
      <div v-if="printPages.length > 1" class="page-nav-right" @click="switchPrintPage(1)">
        <el-icon :size="20"><ArrowRight /></el-icon>
      </div>
      <div v-if="printPages.length > 1" class="page-indicator">
        <span>第 {{ currentPageIndex + 1 }} / {{ printPages.length }} 张</span>
      </div>
      <div id="kanban-print-area" class="kanban-print-card">
        <div class="card-top">
          <div class="card-info-grid">
            <div class="info-row"><span class="lbl">零件号：</span><span class="val part-no">{{ currentPrintItem?.materialCode || '-' }}</span></div>
            <div class="info-row"><span class="lbl">供应商代码：</span><span class="val">{{ currentPrintItem?.supplierCode || '-' }}</span></div>
            <div class="info-row"><span class="lbl">器具型号：</span><span class="val">{{ currentPrintItem?.packagingModel || '-' }}</span></div>
            <div class="info-row"><span class="lbl">库区：</span><span class="val">{{ currentPrintItem?.warehouseArea || '-' }}</span></div>
            <div class="info-row"><span class="lbl">日期：</span><span class="val">{{ printTime }}</span></div>
            <div class="info-row"><span class="lbl">数量：</span><span class="val qty">{{ currentPrintItem?.quantity ?? 0 }}</span></div>
            <div class="info-row"><span class="lbl">转包状态：</span><span class="val">{{ currentPrintItem?.transferStatus || '否' }}</span></div>
            <div class="info-row"><span class="lbl">看板号：</span><span class="val">{{ currentPrintItem?.kanbanNo || '-' }}</span></div>
          </div>
          <div class="card-qr">
            <div class="qr-placeholder">
              <div class="qr-grid">
                <span v-for="i in 49" :key="i" :style="{ background: getQrCell(i) }"></span>
              </div>
            </div>
            <div class="qr-label">扫码入库</div>
          </div>
        </div>
        <div class="card-bottom-no">
          {{ currentPrintItem?.kanbanNo || '-' }}
        </div>
      </div>
      <template #footer>
        <el-button @click="printDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="doPrintCurrent">打印当前</el-button>
        <el-button type="success" @click="doPrintAll" v-if="printPages.length > 1">打印全部 ({{ printPages.length }})</el-button>
      </template>
    </el-dialog>

    <!-- 看板追溯对话框 -->
    <el-dialog v-model="traceDialogVisible" title="看板追溯" width="900px" top="40px">
      <div v-if="traceData.kanban">
        <el-descriptions :column="3" border size="small" style="margin-bottom: 16px">
          <el-descriptions-item label="看板编号">{{ traceData.kanban?.kanbanNo }}</el-descriptions-item>
          <el-descriptions-item label="物料号">{{ traceData.kanban?.materialCode }}</el-descriptions-item>
          <el-descriptions-item label="物料名称">{{ traceData.kanban?.materialName }}</el-descriptions-item>
          <el-descriptions-item label="供应商">{{ traceData.kanban?.supplierName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="看板数量">{{ traceData.kanban?.quantity }}</el-descriptions-item>
          <el-descriptions-item label="库位">{{ traceData.kanban?.location || '-' }}</el-descriptions-item>
          <el-descriptions-item label="当前库存">
            <el-tag type="primary">{{ traceData.inventory?.quantity ?? 0 }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="累计入库">
            <el-tag type="success">{{ traceData.totalInbound }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="累计出库">
            <el-tag type="warning">{{ traceData.totalOutbound }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-tabs>
          <el-tab-pane :label="`入库记录 (${traceData.inboundRecords?.length || 0})`">
            <el-table :data="traceData.inboundRecords" border size="small" max-height="300">
              <el-table-column prop="orderNo" label="入库单号" width="180" />
              <el-table-column prop="materialName" label="物料名称" />
              <el-table-column prop="plannedQty" label="计划数量" width="90" />
              <el-table-column prop="actualQty" label="实际数量" width="90" />
              <el-table-column prop="status" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '已完成' : '未完成' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="时间" width="170" />
            </el-table>
          </el-tab-pane>
          <el-tab-pane :label="`出库记录 (${traceData.outboundRecords?.length || 0})`">
            <el-table :data="traceData.outboundRecords" border size="small" max-height="300">
              <el-table-column prop="orderNo" label="出库单号" width="180" />
              <el-table-column prop="materialName" label="物料名称" />
              <el-table-column prop="plannedQty" label="计划数量" width="90" />
              <el-table-column prop="actualQty" label="实际数量" width="90" />
              <el-table-column prop="status" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '已完成' : '未完成' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="时间" width="170" />
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
      <el-empty v-else description="请选择看板进行追溯" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { kanbanApi, supplierApi, materialApi, inboundApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, ArrowLeft, ArrowRight, Delete, RefreshRight, Search, Refresh, Download } from '@element-plus/icons-vue'

const query = reactive({ pageNum: 1, pageSize: 10, kanbanNo: '', materialCode: '', barcode: '', status: null, printStatus: null, kanbanType: '', startDate: '', endDate: '' })
const dateRange = ref(null)
const tableData = ref([])
const total = ref(0)
const addDialogVisible = ref(false)
const printSelectDialogVisible = ref(false)
const printDialogVisible = ref(false)
const traceDialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({
  id: null, materialCode: '', materialName: '', supplierId: null, supplierName: '',
  supplierCode: '', quantity: 1, packagingCapacity: 1, packagingModel: '',
  location: '', warehouseArea: '', barcode: '', kanbanType: '',
  status: 0, estimatedArrival: '', transferStatus: '', remark: ''
})
const materialList = ref([])
const supplierList = ref([])
const printTableRef = ref(null)
const selectedPrintItems = ref([])
const printPages = ref([])
const currentPageIndex = ref(0)
const currentPrintItem = ref(null)
const printTime = ref('')
const traceData = reactive({})

const getStatusText = (status) => {
  const map = { 0: '空闲', 1: '已发运', 2: '已收货', 3: '已入库' }
  return map[status] ?? '空闲'
}
const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: '', 3: 'success' }
  return map[status] ?? 'info'
}

const loadData = async () => {
  if (dateRange.value && dateRange.value.length === 2) {
    query.startDate = dateRange.value[0]
    query.endDate = dateRange.value[1]
  } else {
    query.startDate = ''
    query.endDate = ''
  }
  const res = await kanbanApi.list(query)
  if (res.data.code === 200) { tableData.value = res.data.data.records; total.value = res.data.data.total }
}
const resetQuery = () => {
  Object.assign(query, { kanbanNo: '', materialCode: '', barcode: '', status: null, printStatus: null, kanbanType: '', startDate: '', endDate: '', pageNum: 1 })
  dateRange.value = null
  loadData()
}
const onMaterialChange = (val) => { const m = materialList.value.find(x => x.materialCode === val); if (m) form.materialName = m.materialName }
const onSupplierChange = (val) => { const s = supplierList.value.find(x => x.id === val); if (s) form.supplierName = s.supplierName }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null, materialCode: '', materialName: '', supplierId: null, supplierName: '',
    supplierCode: '', quantity: 1, packagingCapacity: 1, packagingModel: '',
    location: '', warehouseArea: '', barcode: '', kanbanType: '',
    status: 0, estimatedArrival: '', transferStatus: '', remark: ''
  })
  addDialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  const res = await kanbanApi.getById(row.id)
  if (res.data.code !== 200) return
  const d = res.data.data
  Object.assign(form, {
    id: d.id, materialCode: d.materialCode, materialName: d.materialName,
    supplierId: d.supplierId, supplierName: d.supplierName, supplierCode: d.supplierCode || '',
    quantity: d.quantity, packagingCapacity: d.packagingCapacity, packagingModel: d.packagingModel || '',
    location: d.location || '', warehouseArea: d.warehouseArea || '', barcode: d.barcode || '',
    kanbanType: d.kanbanType || '', status: d.status ?? 0,
    estimatedArrival: d.estimatedArrival || '', transferStatus: d.transferStatus || '', remark: d.remark || ''
  })
  addDialogVisible.value = true
}

const handleSave = async () => {
  if (!form.materialCode) { ElMessage.warning('请选择物料'); return }
  if (isEdit.value) {
    await kanbanApi.update(form)
    ElMessage.success('看板修改成功')
  } else {
    await kanbanApi.save(form)
    ElMessage.success('看板创建成功')
  }
  addDialogVisible.value = false; loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该看板?', '提示', { type: 'warning' }).then(async () => {
    await kanbanApi.delete(row.id); ElMessage.success('删除成功'); loadData()
  })
}

const handleReset = async (row) => {
  await kanbanApi.reset(row.id); ElMessage.success('看板状态已重置'); loadData()
}

const handleCommand = (cmd, row) => {
  if (cmd === 'trace') handleTrace(row)
  else if (cmd === 'reset') handleReset(row)
  else if (cmd === 'delete') handleDelete(row)
}

// 导出CSV
const handleExport = () => {
  if (tableData.value.length === 0) { ElMessage.warning('暂无数据可导出'); return }
  const headers = ['看板编号', '物料号', '物料名称', '供应商', '数量', '库位', '条码', '看板状态', '打印状态', '预计到', '入库日期', '入库时间']
  const rows = tableData.value.map(r => [
    r.kanbanNo, r.materialCode, r.materialName, r.supplierName, r.quantity,
    r.location, r.barcode, getStatusText(r.status), r.printStatus === 1 ? '已打印' : '未打印',
    r.estimatedArrival, r.inboundDate, r.inboundTime
  ])
  const csv = '\uFEFF' + [headers.join(','), ...rows.map(r => r.join(','))].join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `看板数据_${new Date().toLocaleDateString()}.csv`
  a.click(); URL.revokeObjectURL(url)
}

// 打印选择
const openPrintSelect = () => {
  selectedPrintItems.value = []
  printSelectDialogVisible.value = true
  nextTick(() => { if (printTableRef.value) printTableRef.value.clearSelection() })
}
const onPrintSelectionChange = (rows) => { selectedPrintItems.value = rows }

const confirmPrintSelect = async () => {
  if (selectedPrintItems.value.length === 0) return
  printSelectDialogVisible.value = false
  printPages.value = selectedPrintItems.value
  currentPageIndex.value = 0
  currentPrintItem.value = printPages.value[0]
  printTime.value = new Date().toLocaleString()
  printDialogVisible.value = true
  // 标记为已打印
  for (const item of selectedPrintItems.value) {
    if (item.printStatus !== 1) {
      await kanbanApi.markPrinted(item.id)
    }
  }
  loadData()
}

const switchPrintPage = (direction) => {
  let newIndex = currentPageIndex.value + direction
  if (newIndex < 0) newIndex = printPages.value.length - 1
  if (newIndex >= printPages.value.length) newIndex = 0
  currentPageIndex.value = newIndex
  currentPrintItem.value = printPages.value[newIndex]
}

const doPrintCurrent = () => {
  const content = document.getElementById('kanban-print-area')
  if (!content) return
  openPrintWindow(content.innerHTML)
}

const doPrintAll = () => {
  const printWindow = window.open('', '_blank')
  const styles = getPrintStyles()
  let bodyHtml = ''
  for (let i = 0; i < printPages.value.length; i++) {
    bodyHtml += buildKanbanCardHtml(printPages.value[i], i === printPages.value.length - 1)
  }
  printWindow.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>看板打印</title>${styles}</head><body>${bodyHtml}</body></html>`)
  printWindow.document.close()
  setTimeout(() => { printWindow.print() }, 500)
}

const openPrintWindow = (htmlContent) => {
  const printWindow = window.open('', '_blank')
  printWindow.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>看板打印</title>${getPrintStyles()}</head><body>${htmlContent}</body></html>`)
  printWindow.document.close()
  setTimeout(() => { printWindow.print() }, 300)
}

const getPrintStyles = () => `
  <style>
    * { margin: 0; padding: 0; box-sizing: border-box; }
    body { font-family: 'Microsoft YaHei', SimSun, sans-serif; padding: 20px; font-size: 13px; color: #333; background: #e8eef5; }
    .kanban-print-card { border: 1px solid #999; padding: 18px; max-width: 460px; margin: 0 auto; background: #f0f6ff; border-radius: 6px; }
    .card-top { display: flex; gap: 14px; align-items: flex-start; }
    .card-info-grid { flex: 1; }
    .info-row { display: flex; padding: 4px 0; font-size: 13px; }
    .info-row .lbl { color: #555; min-width: 80px; flex-shrink: 0; }
    .info-row .val { font-weight: bold; color: #222; }
    .info-row .part-no { font-size: 16px; color: #000; letter-spacing: 1px; }
    .info-row .qty { font-size: 18px; color: #e6a23c; }
    .card-qr { width: 90px; flex-shrink: 0; text-align: center; }
    .qr-placeholder { width: 80px; height: 80px; border: 1px solid #999; background: #fff; padding: 4px; margin: 0 auto; }
    .qr-grid { display: grid; grid-template-columns: repeat(7, 1fr); grid-template-rows: repeat(7, 1fr); width: 100%; height: 100%; gap: 1px; }
    .qr-grid span { display: block; }
    .qr-label { font-size: 11px; color: #666; margin-top: 3px; text-align: center; }
    .card-bottom-no { text-align: center; margin-top: 12px; padding-top: 10px; border-top: 1px dashed #999; font-size: 14px; font-weight: bold; letter-spacing: 2px; color: #333; }
    .page-break { page-break-after: always; }
    @media print { body { padding: 10px; background: #fff; } @page { size: A6; margin: 8mm; } }
  </style>
`

const buildKanbanCardHtml = (item, isLast) => {
  const qrCells = Array.from({ length: 49 }, (_, i) => {
    const hash = simpleHash((item.barcode || item.kanbanNo || '') + i)
    return `<span style="background:${hash % 2 === 0 ? '#333' : '#fff'}"></span>`
  }).join('')
  return `
    <div class="kanban-print-card ${isLast ? '' : 'page-break'}">
      <div class="card-top">
        <div class="card-info-grid">
          <div class="info-row"><span class="lbl">零件号：</span><span class="val part-no">${item.materialCode || '-'}</span></div>
          <div class="info-row"><span class="lbl">供应商代码：</span><span class="val">${item.supplierCode || '-'}</span></div>
          <div class="info-row"><span class="lbl">器具型号：</span><span class="val">${item.packagingModel || '-'}</span></div>
          <div class="info-row"><span class="lbl">库区：</span><span class="val">${item.warehouseArea || '-'}</span></div>
          <div class="info-row"><span class="lbl">日期：</span><span class="val">${printTime.value}</span></div>
          <div class="info-row"><span class="lbl">数量：</span><span class="val qty">${item.quantity ?? 0}</span></div>
          <div class="info-row"><span class="lbl">转包状态：</span><span class="val">${item.transferStatus || '否'}</span></div>
          <div class="info-row"><span class="lbl">看板号：</span><span class="val">${item.kanbanNo || '-'}</span></div>
        </div>
        <div class="card-qr">
          <div class="qr-placeholder"><div class="qr-grid">${qrCells}</div></div>
          <div class="qr-label">扫码入库</div>
        </div>
      </div>
      <div class="card-bottom-no">${item.kanbanNo || '-'}</div>
    </div>
  `
}

const simpleHash = (str) => {
  let hash = 0
  for (let i = 0; i < str.length; i++) { hash = ((hash << 5) - hash) + str.charCodeAt(i); hash |= 0 }
  return Math.abs(hash)
}
const getQrCell = (index) => {
  const key = (currentPrintItem.value?.barcode || currentPrintItem.value?.kanbanNo || '') + index
  return simpleHash(key) % 2 === 0 ? '#333' : '#fff'
}

// 看板追溯
const handleTrace = async (row) => {
  const res = await kanbanApi.trace(row.kanbanNo)
  if (res.data.code === 200) {
    Object.assign(traceData, res.data.data)
    traceDialogVisible.value = true
  } else {
    ElMessage.error(res.data.message || '追溯查询失败')
  }
}

onMounted(async () => {
  loadData()
  const sRes = await supplierApi.all(); if (sRes.data.code === 200) supplierList.value = sRes.data.data
  const mRes = await materialApi.all(); if (mRes.data.code === 200) materialList.value = mRes.data.data
})
</script>

<style scoped>
.kanban-print-card {
  border: 1px solid #999;
  padding: 18px;
  max-width: 460px;
  margin: 0 auto;
  background: linear-gradient(135deg, #e8f4fd, #f0f6ff);
  border-radius: 6px;
}
.card-top {
  display: flex;
  gap: 14px;
  align-items: flex-start;
}
.card-info-grid {
  flex: 1;
}
.info-row {
  display: flex;
  padding: 4px 0;
  font-size: 13px;
}
.info-row .lbl {
  color: #555;
  min-width: 80px;
  flex-shrink: 0;
}
.info-row .val {
  font-weight: bold;
  color: #222;
}
.info-row .part-no {
  font-size: 16px;
  color: #000;
  letter-spacing: 1px;
}
.info-row .qty {
  font-size: 18px;
  color: #e6a23c;
}
.card-qr {
  width: 90px;
  flex-shrink: 0;
  text-align: center;
}
.qr-placeholder {
  width: 80px;
  height: 80px;
  border: 1px solid #999;
  background: #fff;
  padding: 4px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
}
.qr-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  grid-template-rows: repeat(7, 1fr);
  width: 100%;
  height: 100%;
  gap: 1px;
}
.qr-grid span {
  display: block;
}
.qr-label {
  font-size: 11px;
  color: #666;
  margin-top: 3px;
  text-align: center;
}
.card-bottom-no {
  text-align: center;
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px dashed #999;
  font-size: 14px;
  font-weight: bold;
  letter-spacing: 2px;
  color: #333;
}
.page-nav-left,
.page-nav-right {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 36px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.08);
  border-radius: 6px;
  cursor: pointer;
  z-index: 10;
  transition: background 0.2s;
  color: #606266;
}
.page-nav-left:hover,
.page-nav-right:hover {
  background: rgba(0, 0, 0, 0.18);
  color: #fff;
}
.page-nav-left { left: 8px; }
.page-nav-right { right: 8px; }
.page-indicator {
  text-align: center;
  margin-bottom: 10px;
  font-size: 14px;
  color: #409eff;
  font-weight: bold;
}
</style>
