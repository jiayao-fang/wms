<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 16px; font-weight: bold">入库单管理</span>
          <div style="display: flex; gap: 8px">
            <el-button type="success" @click="openScanDialog"><el-icon><Monitor /></el-icon>扫码入库</el-button>
            <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新建入库单</el-button>
          </div>
        </div>
      </template>
      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="入库单号">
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
          <el-button type="warning" @click="openPrintSelect">打印入库单</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="orderNo" label="入库单号" width="180" />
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
        <el-table-column label="操作" width="340" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetail(row)">明细</el-button>
            <el-button size="small" type="success" @click="viewKanban(row)">看板</el-button>
            <el-button size="small" type="warning" @click="handleEdit(row)" :disabled="row.status === 2">编辑</el-button>
            <el-button size="small" type="success" @click="handleConfirm(row)" :disabled="row.status === 2">入库</el-button>
            <el-dropdown trigger="click" style="margin-left: 8px" @command="(cmd) => handleCommand(cmd, row)">
              <el-button size="small">更多<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="trace"><el-icon><Search /></el-icon>库存追溯</el-dropdown-item>
                  <el-dropdown-item command="delete" divided><el-icon><Delete /></el-icon><span style="color: #f56c6c">删除</span></el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top: 16px; justify-content: flex-end" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>

    <!-- 新建/编辑入库单对话框 -->
    <el-dialog v-model="addDialogVisible" :title="isEdit ? '编辑入库单' : '新建入库单'" width="800px">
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
            <el-form-item label="操作员">
              <el-input v-model="orderForm.operator" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="orderForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <div style="margin: 16px 0 8px; font-weight: bold">入库明细</div>
      <el-table :data="detailList" border size="small">
        <el-table-column label="物料" width="260">
          <template #default="{ row }">
            <el-select v-model="row.materialCode" placeholder="选择物料" size="small" style="width: 100%" @change="(v) => onMaterialChange(row, v)">
              <el-option v-for="m in materialList" :key="m.materialCode" :label="`${m.materialCode} - ${m.materialName}`" :value="m.materialCode" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="materialName" label="物料名称" width="120" />
        <el-table-column label="包装容量" width="100">
          <template #default="{ row }"><el-input-number v-model="row.packagingCapacity" :min="1" size="small" /></template>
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
        <el-button type="primary" @click="handleSave">{{ isEdit ? '保存修改' : '保存入库单' }}</el-button>
      </template>
    </el-dialog>

    <!-- 明细对话框 -->
    <el-dialog v-model="detailDialogVisible" title="入库单明细" width="800px">
      <el-table :data="currentDetails" border size="small">
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="packagingCapacity" label="包装容量" width="90" />
        <el-table-column prop="plannedQty" label="计划数量" width="90" />
        <el-table-column label="包裹数" width="80" align="center">
          <template #default="{ row }">
            <el-tag type="primary" size="small">{{ row.packagingCapacity > 0 ? Math.ceil(row.plannedQty / row.packagingCapacity) : 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="actualQty" label="实际数量" width="90" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '已完成' : '未完成' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 看板对话框 -->
    <el-dialog v-model="kanbanDialogVisible" title="入库单关联看板（包裹）" width="1050px" top="30px">
      <!-- 状态汇总 -->
      <div v-if="kanbanList.length > 0" style="margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center">
        <div style="color: #409eff; font-size: 13px">
          入库单：<b>{{ currentKanbanOrderNo }}</b> |
          共 <b>{{ kanbanList.length }}</b> 个包裹 |
          <el-tag type="success" size="small">已入库 {{ kanbanInboundedCount }}/{{ kanbanList.length }}</el-tag>
          <el-tag type="primary" size="small" style="margin-left: 4px">已打印 {{ kanbanPrintedCount }}/{{ kanbanList.length }}</el-tag>
        </div>
        <div style="display: flex; gap: 8px">
          <el-button size="small" type="success" @click="confirmAllKanban" :disabled="kanbanInboundedCount >= kanbanList.length">全部入库</el-button>
        </div>
      </div>
      <el-table ref="kanbanTableRef" :data="kanbanList" border size="small" max-height="480" @selection-change="onKanbanSelectionChange">
        <el-table-column type="selection" width="45" />
        <el-table-column type="index" label="#" width="40" align="center" />
        <el-table-column prop="kanbanNo" label="看板编号" width="180" />
        <el-table-column label="包裹" width="90" align="center">
          <template #default="{ row }">
            <span>{{ row.packageNo }}/{{ row.totalPackages }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="materialCode" label="物料号" width="110" />
        <el-table-column prop="materialName" label="物料名称" min-width="100" />
        <el-table-column prop="quantity" label="本包裹数量" width="90" align="center" />
        <el-table-column prop="packagingCapacity" label="包装容量" width="80" align="center" />
        <el-table-column prop="barcode" label="条码" width="180" />
        <el-table-column label="看板状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 3 ? 'success' : row.status === 1 ? 'warning' : 'info'" size="small">
              {{ {0:'空闲',1:'已发运',2:'已收货',3:'已入库'}[row.status] ?? '空闲' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="打印" width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.printStatus === 1 ? 'success' : 'info'" size="small">{{ row.printStatus === 1 ? '已打印' : '未打印' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status !== 3" size="small" type="success" link @click="confirmSingleKanban(row)">入库</el-button>
            <el-tag v-else type="success" size="small">已入库</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="kanbanDialogVisible = false">关闭</el-button>
        <el-button type="warning" @click="printSelectedKanban" :disabled="selectedKanbanItems.length === 0">
          打印选中{{ selectedKanbanItems.length > 0 ? ` (${selectedKanbanItems.length})` : '' }}
        </el-button>
        <el-button type="primary" @click="printKanbanFromInbound" :disabled="kanbanList.length === 0">打印全部看板</el-button>
      </template>
    </el-dialog>

    <!-- 确认入库对话框 -->
    <el-dialog v-model="confirmDialogVisible" title="确认入库" width="500px">
      <el-table :data="confirmDetails" border size="small">
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="plannedQty" label="计划数量" width="90" />
        <el-table-column label="实际入库" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.actualQty" :min="0" :max="row.plannedQty" size="small" />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="confirmDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitConfirm">确认入库</el-button>
      </template>
    </el-dialog>

    <!-- 扫码入库对话框 -->
    <el-dialog v-model="scanDialogVisible" title="看板扫码入库" width="460px" @closed="resetScanForm">
      <el-form :model="scanForm" label-width="80px">
        <el-form-item label="看板条码" required>
          <el-input v-model="scanForm.barcode" placeholder="请扫描或输入看板条码" ref="scanInputRef" clearable @keyup.enter="handleScanInbound" />
        </el-form-item>
        <el-form-item label="操作员">
          <el-input v-model="scanForm.operator" placeholder="操作员姓名" />
        </el-form-item>
      </el-form>
      <div style="margin-top: 8px; padding: 10px; background: #f0f9eb; border-radius: 4px; font-size: 13px; color: #67c23a">
        <el-icon style="vertical-align: middle"><InfoFilled /></el-icon>
        说明：扫描看板条码后，系统将自动创建入库单并确认入库，同时更新看板状态。
      </div>
      <template #footer>
        <el-button @click="scanDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleScanInbound" :disabled="!scanForm.barcode">确认入库</el-button>
      </template>
    </el-dialog>

    <!-- 选择入库单打印对话框 -->
    <el-dialog v-model="printSelectDialogVisible" title="选择入库单进行打印" width="780px">
      <div style="margin-bottom: 8px; color: #909399; font-size: 13px">请勾选需要打印的入库单，支持多选</div>
      <el-table ref="printTableRef" :data="tableData" border size="small" @selection-change="onPrintSelectionChange" style="width: 100%">
        <el-table-column type="selection" width="45" />
        <el-table-column prop="orderNo" label="入库单号" width="180" />
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : row.status === 1 ? 'warning' : 'info'" size="small">
              {{ row.status === 2 ? '已完成' : row.status === 1 ? '部分完成' : '未完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="操作员" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
      </el-table>
      <template #footer>
        <el-button @click="printSelectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPrintSelect" :disabled="selectedPrintOrders.length === 0">
          确认打印{{ selectedPrintOrders.length > 0 ? ` (${selectedPrintOrders.length})` : '' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 打印预览对话框 -->
    <el-dialog v-model="printDialogVisible" title="入库单打印" width="900px" top="30px" class="print-preview-dialog">
      <!-- 左右切换浮窗 -->
      <div v-if="printPages.length > 1" class="page-nav-left" @click="switchPrintPage(-1)">
        <el-icon :size="20"><ArrowLeft /></el-icon>
      </div>
      <div v-if="printPages.length > 1" class="page-nav-right" @click="switchPrintPage(1)">
        <el-icon :size="20"><ArrowRight /></el-icon>
      </div>
      <!-- 页码指示器 -->
      <div v-if="printPages.length > 1" class="page-indicator">
        <span>第 {{ currentPageIndex + 1 }} / {{ printPages.length }} 单</span>
      </div>
      <div id="print-area" ref="printAreaRef">
        <div style="text-align: center; margin-bottom: 20px">
          <h2 style="margin: 0; font-size: 22px">汽车仓库管理系统 - 入库单</h2>
        </div>
        <table class="print-info-table">
          <tbody>
            <tr>
              <td class="label">入库单号：</td>
              <td style="width: 25%">{{ printData.order?.orderNo }}</td>
              <td class="label">供应商：</td>
              <td style="width: 25%">{{ printData.order?.supplierName }}</td>
            </tr>
            <tr>
              <td class="label">操作员：</td>
              <td>{{ printData.order?.operator }}</td>
              <td class="label">状态：</td>
              <td>{{ printData.order?.status === 2 ? '已完成' : printData.order?.status === 1 ? '部分完成' : '未完成' }}</td>
            </tr>
            <tr>
              <td class="label">创建时间：</td>
              <td>{{ printData.order?.createTime }}</td>
              <td class="label">备注：</td>
              <td>{{ printData.order?.remark || '-' }}</td>
            </tr>
          </tbody>
        </table>
        <table class="print-detail-table">
          <thead>
            <tr>
              <th style="width: 40px">序号</th>
              <th>物料号</th>
              <th>物料名称</th>
              <th style="width: 80px">包装容量</th>
              <th style="width: 80px">计划数量</th>
              <th style="width: 80px">实际数量</th>
              <th style="width: 70px">状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(d, i) in printData.details" :key="i">
              <td style="text-align: center">{{ i + 1 }}</td>
              <td>{{ d.materialCode }}</td>
              <td>{{ d.materialName }}</td>
              <td style="text-align: center">{{ d.packagingCapacity }}</td>
              <td style="text-align: center">{{ d.plannedQty }}</td>
              <td style="text-align: center">{{ d.actualQty }}</td>
              <td style="text-align: center">{{ d.status === 1 ? '已完成' : '未完成' }}</td>
            </tr>
          </tbody>
          <tfoot>
            <tr>
              <td colspan="3" style="text-align: right; font-weight: bold">合计</td>
              <td></td>
              <td style="text-align: center; font-weight: bold">{{ printData.totalPlanned }}</td>
              <td style="text-align: center; font-weight: bold">{{ printData.totalActual }}</td>
              <td></td>
            </tr>
          </tfoot>
        </table>
        <div class="print-footer">
          <div class="sign-area">
            <span>制单人：___________</span>
            <span>收货人：___________</span>
            <span>供应商确认：___________</span>
          </div>
          <div style="text-align: right; margin-top: 10px; color: #999; font-size: 12px">
            打印时间：{{ printTime }}
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="printDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="doPrintCurrent">打印当前页</el-button>
        <el-button type="success" @click="doPrintAll" v-if="printPages.length > 1">打印全部 ({{ printPages.length }})</el-button>
      </template>
    </el-dialog>

    <!-- 库存追溯对话框 -->
    <el-dialog v-model="traceDialogVisible" title="库存追溯" width="900px" top="40px">
      <div v-if="traceData.materialCode">
        <el-descriptions :column="3" border size="small" style="margin-bottom: 16px">
          <el-descriptions-item label="物料号">{{ traceData.materialCode }}</el-descriptions-item>
          <el-descriptions-item label="当前库存">
            <el-tag type="primary">{{ traceData.inventory?.quantity ?? 0 }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="库位">{{ traceData.inventory?.location || '-' }}</el-descriptions-item>
          <el-descriptions-item label="累计入库">
            <el-tag type="success">{{ traceData.totalInbound }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="累计出库">
            <el-tag type="warning">{{ traceData.totalOutbound }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="库存差额">
            <el-tag :type="(traceData.totalInbound - traceData.totalOutbound) >= 0 ? 'success' : 'danger'">
              {{ traceData.totalInbound - traceData.totalOutbound }}
            </el-tag>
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
      <el-empty v-else description="请选择物料进行追溯" />

      <!-- 物料选择 -->
      <div style="margin-top: 16px; border-top: 1px solid #eee; padding-top: 12px">
        <el-form :inline="true">
          <el-form-item label="切换物料">
            <el-select v-model="traceMaterialCode" placeholder="选择物料" filterable style="width: 300px" @change="loadTrace">
              <el-option v-for="m in materialList" :key="m.materialCode" :label="`${m.materialCode} - ${m.materialName}`" :value="m.materialCode" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { inboundApi, kanbanApi, supplierApi, materialApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, ArrowLeft, ArrowRight, Search, Delete, Monitor, InfoFilled } from '@element-plus/icons-vue'

const query = reactive({ pageNum: 1, pageSize: 10, orderNo: '', status: null })
const tableData = ref([])
const total = ref(0)
const addDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const confirmDialogVisible = ref(false)
const printSelectDialogVisible = ref(false)
const selectedPrintOrders = ref([])
const printTableRef = ref(null)
const printDialogVisible = ref(false)
const traceDialogVisible = ref(false)
const scanDialogVisible = ref(false)
const kanbanDialogVisible = ref(false)
const kanbanList = ref([])
const currentKanbanOrderNo = ref('')
const kanbanTableRef = ref(null)
const selectedKanbanItems = ref([])
let currentKanbanOrderId = null

// 看板状态统计
const kanbanInboundedCount = computed(() => kanbanList.value.filter(k => k.status === 3).length)
const kanbanPrintedCount = computed(() => kanbanList.value.filter(k => k.printStatus === 1).length)
const isEdit = ref(false)
const orderForm = reactive({ id: null, supplierId: null, supplierName: '', operator: '', remark: '' })
const detailList = ref([])
const currentDetails = ref([])
const confirmDetails = ref([])
const supplierList = ref([])
const materialList = ref([])
const printData = reactive({ order: null, details: [], totalPlanned: 0, totalActual: 0 })
const printTime = ref('')
const printPages = ref([])
const currentPageIndex = ref(0)
const traceData = reactive({})
const traceMaterialCode = ref('')
const printAreaRef = ref(null)
const scanInputRef = ref(null)
const scanForm = reactive({ barcode: '', operator: '' })
let currentOrderId = null

const loadData = async () => {
  const res = await inboundApi.list(query)
  if (res.data.code === 200) { tableData.value = res.data.data.records; total.value = res.data.data.total }
}
const resetQuery = () => { query.orderNo = ''; query.status = null; query.pageNum = 1; loadData() }
const onSupplierChange = (val) => { const s = supplierList.value.find(x => x.id === val); if (s) orderForm.supplierName = s.supplierName }
const onMaterialChange = (row, val) => { const m = materialList.value.find(x => x.materialCode === val); if (m) row.materialName = m.materialName }
const addDetailRow = () => { detailList.value.push({ materialCode: '', materialName: '', packagingCapacity: 1, plannedQty: 1 }) }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(orderForm, { id: null, supplierId: null, supplierName: '', operator: '', remark: '' })
  detailList.value = [{ materialCode: '', materialName: '', packagingCapacity: 1, plannedQty: 1 }]
  addDialogVisible.value = true
}

const handleSave = async () => {
  if (!orderForm.supplierId) { ElMessage.warning('请选择供应商'); return }
  if (detailList.value.length === 0 || !detailList.value[0].materialCode) { ElMessage.warning('请添加明细'); return }
  if (isEdit.value) {
    await inboundApi.update({ order: orderForm, details: detailList.value })
    ElMessage.success('入库单修改成功')
  } else {
    await inboundApi.save({ order: orderForm, details: detailList.value })
    ElMessage.success('入库单创建成功')
  }
  addDialogVisible.value = false; loadData()
}

// 编辑入库单
const handleEdit = async (row) => {
  isEdit.value = true
  const orderRes = await inboundApi.getById(row.id)
  if (orderRes.data.code !== 200) return
  const order = orderRes.data.data
  Object.assign(orderForm, {
    id: order.id, supplierId: order.supplierId, supplierName: order.supplierName,
    operator: order.operator, remark: order.remark
  })
  const detRes = await inboundApi.getDetails(row.id)
  if (detRes.data.code === 200) {
    detailList.value = detRes.data.data.map(d => ({
      materialCode: d.materialCode, materialName: d.materialName,
      packagingCapacity: d.packagingCapacity, plannedQty: d.plannedQty
    }))
  }
  addDialogVisible.value = true
}

const viewDetail = async (row) => {
  const res = await inboundApi.getDetails(row.id)
  if (res.data.code === 200) { currentDetails.value = res.data.data; detailDialogVisible.value = true }
}

const viewKanban = async (row) => {
  currentKanbanOrderNo.value = row.orderNo
  currentKanbanOrderId = row.id
  selectedKanbanItems.value = []
  const res = await inboundApi.getKanbans(row.id)
  if (res.data.code === 200) {
    kanbanList.value = res.data.data
    kanbanDialogVisible.value = true
  } else {
    ElMessage.error('获取看板数据失败')
  }
}

const onKanbanSelectionChange = (rows) => {
  selectedKanbanItems.value = rows
}

// 单个看板包裹确认入库
const confirmSingleKanban = async (row) => {
  try {
    const res = await kanbanApi.confirmInbound(row.id, '看板包裹入库')
    if (res.data.code === 200) {
      ElMessage.success(`看板 ${row.kanbanNo} (包裹 ${row.packageNo}/${row.totalPackages}) 入库成功`)
      await refreshKanbanList()
    } else {
      ElMessage.error(res.data.message || '入库失败')
    }
  } catch (e) {
    ElMessage.error('入库失败')
  }
}

// 全部入库（按顺序确认所有未入库看板）
const confirmAllKanban = async () => {
  const pending = kanbanList.value.filter(k => k.status !== 3)
  if (pending.length === 0) { ElMessage.warning('所有看板已入库'); return }
  ElMessageBox.confirm(`确认将 ${pending.length} 个未入库看板全部入库？`, '全部入库', { type: 'warning' }).then(async () => {
    let successCount = 0
    for (const k of pending) {
      try {
        const res = await kanbanApi.confirmInbound(k.id, '批量入库')
        if (res.data.code === 200) successCount++
      } catch (e) { /* continue */ }
    }
    ElMessage.success(`成功入库 ${successCount}/${pending.length} 个看板`)
    await refreshKanbanList()
    loadData()
  })
}

// 打印选中的看板
const printSelectedKanban = async () => {
  if (selectedKanbanItems.value.length === 0) return
  const printWindow = window.open('', '_blank')
  const styles = getKanbanPrintStyles()
  let bodyHtml = ''
  selectedKanbanItems.value.forEach((item, i) => {
    bodyHtml += buildKanbanCardHtml(item, i === selectedKanbanItems.value.length - 1)
  })
  printWindow.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>看板打印</title>${styles}</head><body>${bodyHtml}</body></html>`)
  printWindow.document.close()
  setTimeout(() => { printWindow.print() }, 500)
  // 标记选中看板为已打印
  const ids = selectedKanbanItems.value.map(k => k.id)
  await kanbanApi.markPrintedBatch(ids)
  await refreshKanbanList()
}

// 刷新看板列表
const refreshKanbanList = async () => {
  if (!currentKanbanOrderId) return
  const res = await inboundApi.getKanbans(currentKanbanOrderId)
  if (res.data.code === 200) {
    kanbanList.value = res.data.data
  }
  loadData() // 同步更新入库单列表状态
}

const printKanbanFromInbound = async () => {
  if (kanbanList.value.length === 0) return
  const printWindow = window.open('', '_blank')
  const styles = getKanbanPrintStyles()
  let bodyHtml = ''
  kanbanList.value.forEach((item, i) => {
    bodyHtml += buildKanbanCardHtml(item, i === kanbanList.value.length - 1)
  })
  printWindow.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>看板打印</title>${styles}</head><body>${bodyHtml}</body></html>`)
  printWindow.document.close()
  setTimeout(() => { printWindow.print() }, 500)
  // 标记全部看板为已打印
  const ids = kanbanList.value.map(k => k.id)
  await kanbanApi.markPrintedBatch(ids)
  await refreshKanbanList()
}

const getKanbanPrintStyles = () => `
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

const simpleHash = (str) => {
  let hash = 0
  for (let i = 0; i < str.length; i++) { hash = ((hash << 5) - hash) + str.charCodeAt(i); hash |= 0 }
  return Math.abs(hash)
}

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
          <div class="info-row"><span class="lbl">日期：</span><span class="val">${new Date().toLocaleString()}</span></div>
          <div class="info-row"><span class="lbl">数量：</span><span class="val qty">${item.quantity ?? 0}</span></div>
          <div class="info-row"><span class="lbl">包裹：</span><span class="val">${item.packageNo}/${item.totalPackages}</span></div>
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

const handleConfirm = async (row) => {
  currentOrderId = row.id
  const res = await inboundApi.getDetails(row.id)
  if (res.data.code === 200) {
    confirmDetails.value = res.data.data.filter(d => d.status === 0).map(d => ({ ...d, actualQty: d.plannedQty }))
    if (confirmDetails.value.length === 0) { ElMessage.warning('所有明细已完成'); return }
    confirmDialogVisible.value = true
  }
}

const submitConfirm = async () => {
  for (const d of confirmDetails.value) {
    if (d.actualQty > 0) {
      await inboundApi.confirm({ detailId: d.id, actualQty: d.actualQty })
    }
  }
  ElMessage.success('入库确认成功'); confirmDialogVisible.value = false; loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该入库单?', '提示', { type: 'warning' }).then(async () => {
    await inboundApi.delete(row.id); ElMessage.success('删除成功'); loadData()
  })
}

// 操作列下拉菜单命令
const handleCommand = (cmd, row) => {
  if (cmd === 'trace') handleTrace(row)
  else if (cmd === 'delete') handleDelete(row)
}

// 扫码入库
const openScanDialog = () => {
  scanDialogVisible.value = true
  nextTick(() => { if (scanInputRef.value) scanInputRef.value.focus() })
}
const resetScanForm = () => { scanForm.barcode = ''; scanForm.operator = '' }
const handleScanInbound = async () => {
  if (!scanForm.barcode) { ElMessage.warning('请输入看板条码'); return }
  const res = await kanbanApi.scan(scanForm)
  if (res.data.code === 200) {
    ElMessage.success('扫码入库成功，已自动创建入库单并确认入库')
    scanForm.barcode = ''; scanDialogVisible.value = false; loadData()
  } else {
    ElMessage.error(res.data.message || '扫码入库失败')
  }
}

// 打印入库单 - 打开选择对话框
const openPrintSelect = () => {
  selectedPrintOrders.value = []
  printSelectDialogVisible.value = true
  nextTick(() => {
    if (printTableRef.value) printTableRef.value.clearSelection()
  })
}

const onPrintSelectionChange = (rows) => {
  selectedPrintOrders.value = rows
}

const confirmPrintSelect = async () => {
  if (selectedPrintOrders.value.length === 0) return
  printSelectDialogVisible.value = false
  // 加载所有选中单据的打印数据
  const pages = []
  for (const order of selectedPrintOrders.value) {
    const res = await inboundApi.getPrintData(order.id)
    if (res.data.code === 200) {
      pages.push(res.data.data)
    }
  }
  if (pages.length === 0) { ElMessage.error('无法获取打印数据'); return }
  printPages.value = pages
  currentPageIndex.value = 0
  applyPrintPage(0)
  printTime.value = new Date().toLocaleString()
  printDialogVisible.value = true
}

const applyPrintPage = (index) => {
  const page = printPages.value[index]
  if (!page) return
  printData.order = page.order
  printData.details = page.details
  printData.totalPlanned = page.totalPlanned
  printData.totalActual = page.totalActual
}

const switchPrintPage = (direction) => {
  let newIndex = currentPageIndex.value + direction
  if (newIndex < 0) newIndex = printPages.value.length - 1
  if (newIndex >= printPages.value.length) newIndex = 0
  currentPageIndex.value = newIndex
  applyPrintPage(newIndex)
}

const doPrintCurrent = () => {
  const content = document.getElementById('print-area')
  if (!content) return
  openPrintWindow(content.innerHTML)
}

const doPrintAll = () => {
  // 依次渲染每个页面并打印
  const allContents = []
  // 使用当前渲染的数据先打印当前页
  allContents.push(document.getElementById('print-area').innerHTML)
  // 对于其余页面，通过临时修改数据获取
  const remaining = []
  for (let i = 0; i < printPages.value.length; i++) {
    if (i !== currentPageIndex.value) remaining.push(i)
  }
  // 简单方案：打开多页打印窗口
  const printWindow = window.open('', '_blank')
  const styles = getPrintStyles()
  let bodyHtml = ''
  for (let i = 0; i < printPages.value.length; i++) {
    const p = printPages.value[i]
    bodyHtml += buildPrintHtml(p, i === printPages.value.length - 1)
  }
  printWindow.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>入库单打印</title>${styles}</head><body>${bodyHtml}</body></html>`)
  printWindow.document.close()
  setTimeout(() => { printWindow.print() }, 500)
}

const openPrintWindow = (htmlContent) => {
  const printWindow = window.open('', '_blank')
  printWindow.document.write(`
    <!DOCTYPE html>
    <html><head><meta charset="utf-8"><title>入库单打印</title>
    ${getPrintStyles()}
    </head><body>${htmlContent}</body></html>
  `)
  printWindow.document.close()
  setTimeout(() => { printWindow.print() }, 300)
}

const getPrintStyles = () => `
  <style>
    * { margin: 0; padding: 0; box-sizing: border-box; }
    body { font-family: 'Microsoft YaHei', SimSun, sans-serif; padding: 30px; font-size: 14px; color: #333; }
    h2 { text-align: center; margin-bottom: 20px; font-size: 22px; }
    .print-info-table { width: 100%; border-collapse: collapse; margin-bottom: 16px; }
    .print-info-table td { border: 1px solid #333; padding: 8px 12px; }
    .print-info-table .label { background: #f5f5f5; font-weight: bold; width: 12%; }
    .print-detail-table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }
    .print-detail-table th, .print-detail-table td { border: 1px solid #333; padding: 6px 10px; font-size: 13px; }
    .print-detail-table thead th { background: #f0f0f0; font-weight: bold; }
    .print-detail-table tfoot td { background: #fafafa; }
    .print-footer { margin-top: 30px; }
    .sign-area { display: flex; justify-content: space-between; font-size: 14px; }
    .page-break { page-break-after: always; }
    @media print {
      body { padding: 15px; }
      @page { size: A4; margin: 15mm; }
    }
  </style>
`

const buildPrintHtml = (pageData, isLast) => {
  const statusText = pageData.order?.status === 2 ? '已完成' : pageData.order?.status === 1 ? '部分完成' : '未完成'
  const detailRows = pageData.details.map((d, i) =>
    `<tr><td style="text-align:center">${i + 1}</td><td>${d.materialCode}</td><td>${d.materialName}</td><td style="text-align:center">${d.packagingCapacity}</td><td style="text-align:center">${d.plannedQty}</td><td style="text-align:center">${d.actualQty}</td><td style="text-align:center">${d.status === 1 ? '已完成' : '未完成'}</td></tr>`
  ).join('')
  return `
    <div class="${isLast ? '' : 'page-break'}">
      <h2>汽车仓库管理系统 - 入库单</h2>
      <table class="print-info-table"><tbody>
        <tr><td class="label">入库单号：</td><td style="width:25%">${pageData.order?.orderNo}</td><td class="label">供应商：</td><td style="width:25%">${pageData.order?.supplierName}</td></tr>
        <tr><td class="label">操作员：</td><td>${pageData.order?.operator}</td><td class="label">状态：</td><td>${statusText}</td></tr>
        <tr><td class="label">创建时间：</td><td>${pageData.order?.createTime}</td><td class="label">备注：</td><td>${pageData.order?.remark || '-'}</td></tr>
      </tbody></table>
      <table class="print-detail-table"><thead><tr><th style="width:40px">序号</th><th>物料号</th><th>物料名称</th><th style="width:80px">包装容量</th><th style="width:80px">计划数量</th><th style="width:80px">实际数量</th><th style="width:70px">状态</th></tr></thead><tbody>${detailRows}</tbody>
      <tfoot><tr><td colspan="3" style="text-align:right;font-weight:bold">合计</td><td></td><td style="text-align:center;font-weight:bold">${pageData.totalPlanned}</td><td style="text-align:center;font-weight:bold">${pageData.totalActual}</td><td></td></tr></tfoot></table>
      <div class="print-footer"><div class="sign-area"><span>制单人：___________</span><span>收货人：___________</span><span>供应商确认：___________</span></div>
      <div style="text-align:right;margin-top:10px;color:#999;font-size:12px">打印时间：${printTime.value}</div></div>
    </div>
  `
}

// 库存追溯
const handleTrace = async (row) => {
  // 获取该入库单的第一个物料号作为默认追溯物料
  const res = await inboundApi.getDetails(row.id)
  if (res.data.code === 200 && res.data.data.length > 0) {
    traceMaterialCode.value = res.data.data[0].materialCode
    await loadTrace(traceMaterialCode.value)
    traceDialogVisible.value = true
  } else {
    ElMessage.warning('该入库单无明细数据')
  }
}

const loadTrace = async (materialCode) => {
  if (!materialCode) return
  traceMaterialCode.value = materialCode
  const res = await inboundApi.trace(materialCode)
  if (res.data.code === 200) {
    Object.assign(traceData, res.data.data)
  }
}

onMounted(async () => {
  loadData()
  const sRes = await supplierApi.all(); if (sRes.data.code === 200) supplierList.value = sRes.data.data
  const mRes = await materialApi.all(); if (mRes.data.code === 200) materialList.value = mRes.data.data
})
</script>

<style scoped>
.print-info-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 16px;
}
.print-info-table td {
  border: 1px solid #ddd;
  padding: 8px 12px;
  font-size: 14px;
}
.print-info-table .label {
  background: #f5f7fa;
  font-weight: bold;
  width: 12%;
}
.print-detail-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 20px;
}
.print-detail-table th,
.print-detail-table td {
  border: 1px solid #ddd;
  padding: 6px 10px;
  font-size: 13px;
}
.print-detail-table thead th {
  background: #f5f7fa;
  font-weight: bold;
}
.print-detail-table tfoot td {
  background: #fafafa;
}
.print-footer {
  margin-top: 30px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}
.print-footer .sign-area {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #333;
}
/* 打印预览左右切换浮窗 */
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
.page-nav-left {
  left: 8px;
}
.page-nav-right {
  right: 8px;
}
.page-indicator {
  text-align: center;
  margin-bottom: 10px;
  font-size: 14px;
  color: #409eff;
  font-weight: bold;
}
</style>
