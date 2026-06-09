<template>
  <div>
    <el-card style="margin-bottom: 16px">
      <template #header>
        <span style="font-size: 16px; font-weight: bold">高低储预警看板</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-statistic title="库存总数" :value="stats.total" />
        </el-col>
        <el-col :span="8">
          <el-statistic title="低储预警" :value="stats.lowCount" style="color: #F56C6C" />
        </el-col>
        <el-col :span="8">
          <el-statistic title="高储预警" :value="stats.highCount" style="color: #E6A23C" />
        </el-col>
      </el-row>
    </el-card>

    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 16px; font-weight: bold">高低储维护与库存报表</span>
          <el-radio-group v-model="activeTab" size="small">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="low">低储预警</el-radio-button>
            <el-radio-button label="high">高储预警</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <el-table :data="filteredData" border stripe style="width: 100%">
        <el-table-column prop="materialCode" label="物料号" width="120" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="quantity" label="当前库存" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.quantity <= row.lowStorageQty ? '#F56C6C' : row.quantity >= row.highStorageQty ? '#E6A23C' : '#67C23A', fontWeight: 'bold' }">
              {{ row.quantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="低储" width="100">
          <template #default="{ row }">
            <el-input-number v-model="row.lowStorageQty" :min="0" size="small" @change="handleUpdate(row)" />
          </template>
        </el-table-column>
        <el-table-column label="高储" width="100">
          <template #default="{ row }">
            <el-input-number v-model="row.highStorageQty" :min="0" size="small" @change="handleUpdate(row)" />
          </template>
        </el-table-column>
        <el-table-column label="低储天数" width="110">
          <template #default="{ row }">
            <el-input-number v-model="row.lowStorageDays" :min="0" size="small" @change="handleUpdate(row)" />
          </template>
        </el-table-column>
        <el-table-column label="高储天数" width="110">
          <template #default="{ row }">
            <el-input-number v-model="row.highStorageDays" :min="0" size="small" @change="handleUpdate(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="location" label="库位" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.quantity <= row.lowStorageQty" type="danger" size="small">低储预警</el-tag>
            <el-tag v-else-if="row.quantity >= row.highStorageQty" type="warning" size="small">高储预警</el-tag>
            <el-tag v-else type="success" size="small">正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="库存占比" width="140">
          <template #default="{ row }">
            <el-progress :percentage="Math.min(100, Math.round((row.quantity / row.highStorageQty) * 100))" :color="row.quantity <= row.lowStorageQty ? '#F56C6C' : row.quantity >= row.highStorageQty ? '#E6A23C' : '#67C23A'" />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { inventoryApi } from '../../api'
import { ElMessage } from 'element-plus'

const allData = ref([])
const activeTab = ref('all')
const stats = reactive({ total: 0, lowCount: 0, highCount: 0 })

const filteredData = computed(() => {
  if (activeTab.value === 'low') return allData.value.filter(d => d.quantity <= d.lowStorageQty)
  if (activeTab.value === 'high') return allData.value.filter(d => d.quantity >= d.highStorageQty)
  return allData.value
})

const loadData = async () => {
  const res = await inventoryApi.list({ pageNum: 1, pageSize: 999 })
  if (res.data.code === 200) {
    allData.value = res.data.data.records
    stats.total = allData.value.length
    stats.lowCount = allData.value.filter(d => d.quantity <= d.lowStorageQty).length
    stats.highCount = allData.value.filter(d => d.quantity >= d.highStorageQty).length
  }
}

const handleUpdate = async (row) => {
  await inventoryApi.update(row)
  ElMessage.success('更新成功')
  loadData()
}

onMounted(() => loadData())
</script>
