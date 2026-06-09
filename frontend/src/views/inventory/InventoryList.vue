<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 16px; font-weight: bold">库存管理</span>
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
        <el-table-column prop="quantity" label="当前库存" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.quantity <= row.lowStorageQty ? '#F56C6C' : row.quantity >= row.highStorageQty ? '#E6A23C' : '#67C23A', fontWeight: 'bold' }">
              {{ row.quantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="lowStorageQty" label="低储数量" width="100" />
        <el-table-column prop="highStorageQty" label="高储数量" width="100" />
        <el-table-column prop="lowStorageDays" label="低储天数" width="90" />
        <el-table-column prop="highStorageDays" label="高储天数" width="90" />
        <el-table-column prop="location" label="库位" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.quantity <= row.lowStorageQty" type="danger" size="small">低储预警</el-tag>
            <el-tag v-else-if="row.quantity >= row.highStorageQty" type="warning" size="small">高储预警</el-tag>
            <el-tag v-else type="success" size="small">正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180" />
      </el-table>
      <el-pagination style="margin-top: 16px; justify-content: flex-end" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { inventoryApi } from '../../api'

const query = reactive({ pageNum: 1, pageSize: 10, materialCode: '', materialName: '' })
const tableData = ref([])
const total = ref(0)

const loadData = async () => {
  const res = await inventoryApi.list(query)
  if (res.data.code === 200) { tableData.value = res.data.data.records; total.value = res.data.data.total }
}
const resetQuery = () => { query.materialCode = ''; query.materialName = ''; query.pageNum = 1; loadData() }

onMounted(() => loadData())
</script>
