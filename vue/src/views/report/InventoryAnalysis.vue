<!--库存分析页面 -->
<template>
  <div class="inventory-analysis-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>库存分析</span>
          <div class="action-buttons">
            <el-button type="primary" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出报表
            </el-button>
            <el-button type="warning" @click="handleRefresh">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
          </div>
        </div>
      </template>

      <!-- 库存概览 -->
      <div class="inventory-overview">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background: #409eff;">
                  <el-icon><Box /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ formatNumber(summary.totalStock) }}</div>
                  <div class="stat-label">总库存数量</div>
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background: #67c23a;">
                  <el-icon><Goods /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ summary.totalGoodsTypes }}</div>
                  <div class="stat-label">商品种类数</div>
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background: #e6a23c;">
                  <el-icon><Money /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">¥ {{ formatNumber(summary.totalValue) }}</div>
                  <div class="stat-label">库存总价值</div>
                  <div class="stat-detail">
                    潜在利润: ¥{{ formatNumber(summary.totalProfit) }}
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background: #f56c6c;">
                  <el-icon><Warning /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ summary.warningCount }}</div>
                  <div class="stat-label">预警商品数</div>
                  <div class="stat-detail">
                    零库存: {{ summary.zeroStockCount }}
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 库存预警 -->
      <div class="warning-section">
        <el-card>
          <template #header>
            <div class="warning-header">
              <span>库存预警</span>
              <el-tag type="danger">共{{ warningList.length }}个商品需要关注</el-tag>
            </div>
          </template>
          <el-table :data="warningList" v-loading="warningLoading">
            <el-table-column prop="goodsName" label="商品名称" min-width="150" />

            <el-table-column prop="categoryName" label="分类" width="120" />

            <el-table-column prop="currentStock" label="当前库存" width="100">
              <template #default="{ row }">
                <span :class="getStockClass(row.currentStock, row.safetyStock)">
                  {{ row.currentStock }}
                </span>
              </template>
            </el-table-column>

            <el-table-column prop="safetyStock" label="安全库存" width="100" />

            <el-table-column prop="daysOfSupply" label="可销售天数" width="120">
              <template #default="{ row }">
                <el-tag :type="getDaysTagType(row.daysOfSupply)" size="small">
                  {{ row.daysOfSupply === 999 ? '长期' : row.daysOfSupply + '天' }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="warningLevel" label="预警级别" width="100">
              <template #default="{ row }">
                <el-tag :type="getWarningType(row.warningLevel)" size="small">
                  {{ row.warningLevel }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="avgMonthlySales" label="月均销量" width="100" />

            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleReplenish(row)">
                  补货建议
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>

      <!-- 库存周转分析 -->
      <div class="turnover-section">
        <el-card>
          <template #header>
            <span>库存周转分析</span>
          </template>
          <el-table :data="turnoverList" v-loading="turnoverLoading">
            <el-table-column prop="goodsName" label="商品名称" min-width="150" />

            <el-table-column prop="categoryName" label="分类" width="120" />

            <el-table-column prop="beginningStock" label="期初库存" width="100" />

            <el-table-column prop="endingStock" label="当前库存" width="100" />

            <el-table-column prop="totalSales" label="30天销量" width="100" />

            <el-table-column prop="avgStock" label="平均库存" width="100" />

            <el-table-column prop="turnoverRate" label="周转率" width="100">
              <template #default="{ row }">
                {{ row.turnoverRate?.toFixed(2) }}
              </template>
            </el-table-column>

            <el-table-column prop="turnoverDays" label="周转天数" width="100">
              <template #default="{ row }">
                <el-tag :type="getTurnoverTagType(row.turnoverDays)" size="small">
                  {{ row.turnoverDays === 999 ? '长期' : row.turnoverDays + '天' }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getTurnoverStatus(row.turnoverRate)" size="small">
                  {{ getTurnoverStatusText(row.turnoverRate) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>

      <!-- ABC分析图表 -->
      <div class="abc-section">
        <el-card>
          <template #header>
            <span>库存ABC分析</span>
          </template>
          <div class="abc-chart" ref="abcChart" style="height: 400px;"></div>
          <div class="abc-table">
            <el-table :data="abcData" style="margin-top: 20px;">
              <el-table-column prop="class" label="类别" width="100">
                <template #default="{ row }">
                  <el-tag :type="getABCTagType(row.class)" size="small">
                    {{ row.class }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column prop="count" label="商品数量" width="100" />

              <el-table-column prop="percentage" label="数量占比" width="100">
                <template #default="{ row }">
                  {{ row.percentage }}%
                </template>
              </el-table-column>

              <el-table-column prop="value" label="库存价值" width="120">
                <template #default="{ row }">
                  ¥{{ formatNumber(row.value) }}
                </template>
              </el-table-column>

              <el-table-column prop="valuePercentage" label="价值占比" width="100">
                <template #default="{ row }">
                  {{ row.valuePercentage }}%
                </template>
              </el-table-column>

              <el-table-column label="管理建议">
                <template #default="{ row }">
                  {{ getABCAdvice(row.class) }}
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </div>
    </el-card>

    <!-- 补货建议对话框 -->
    <ReplenishDialog
      v-model="replenishVisible"
      :goods-data="selectedGoods"
      @success="handleReplenishSuccess"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import {
  Box,
  Goods,
  Money,
  Warning,
  Download,
  Refresh
} from '@element-plus/icons-vue'
import ReplenishDialog from './components/ReplenishDialog.vue'
import {
  getInventorySummary,
  getInventoryWarning,
  getInventoryTurnoverAnalysis,
  getInventoryABCAnalysis
} from '@/api/report'

// 数据
const summary = ref({
  totalGoodsTypes: 0,
  totalStock: 0,
  totalValue: 0,
  totalProfit: 0,
  warningCount: 0,
  zeroStockCount: 0,
  turnoverRate: 0
})

const warningList = ref([])
const warningLoading = ref(false)

const turnoverList = ref([])
const turnoverLoading = ref(false)

const abcAnalysis = ref({})
const abcData = ref([])
const abcChart = ref(null)
let abcChartInstance = null

// 对话框
const replenishVisible = ref(false)
const selectedGoods = ref({})

// 获取库存概况
const fetchInventorySummary = async () => {
  try {
    const response = await getInventorySummary()
    summary.value = response.data
  } catch (error) {
    console.error('获取库存概况失败:', error)
  }
}

// 获取库存预警
const fetchInventoryWarning = async () => {
  warningLoading.value = true
  try {
    const response = await getInventoryWarning()
    warningList.value = response.data
  } catch (error) {
    console.error('获取库存预警失败:', error)
  } finally {
    warningLoading.value = false
  }
}

// 获取库存周转分析
const fetchInventoryTurnover = async () => {
  turnoverLoading.value = true
  try {
    const response = await getInventoryTurnoverAnalysis()
    turnoverList.value = response.data
  } catch (error) {
    console.error('获取周转分析失败:', error)
  } finally {
    turnoverLoading.value = false
  }
}

// 获取ABC分析
const fetchABCAnalysis = async () => {
  try {
    const response = await getInventoryABCAnalysis()
    abcAnalysis.value = response.data

    // 准备ABC分析表格数据
    prepareABCData()

    // 渲染ABC分析图表
    renderABCChart()
  } catch (error) {
    console.error('获取ABC分析失败:', error)
  }
}

// 准备ABC分析数据
const prepareABCData = () => {
  const classA = abcAnalysis.value.classA || []
  const classB = abcAnalysis.value.classB || []
  const classC = abcAnalysis.value.classC || []

  const totalCount = classA.length + classB.length + classC.length
  const totalValue = (abcAnalysis.value.classAValue || 0)
    .add(abcAnalysis.value.classBValue || 0)
    .add(abcAnalysis.value.classCValue || 0)

  abcData.value = [
    {
      class: 'A类',
      count: classA.length,
      percentage: totalCount > 0 ? ((classA.length / totalCount) * 100).toFixed(2) : '0.00',
      value: abcAnalysis.value.classAValue || 0,
      valuePercentage: totalValue > 0 ?
        (abcAnalysis.value.classAValue?.divide(totalValue, 4, 1) * 100).toFixed(2) : '0.00'
    },
    {
      class: 'B类',
      count: classB.length,
      percentage: totalCount > 0 ? ((classB.length / totalCount) * 100).toFixed(2) : '0.00',
      value: abcAnalysis.value.classBValue || 0,
      valuePercentage: totalValue > 0 ?
        (abcAnalysis.value.classBValue?.divide(totalValue, 4, 1) * 100).toFixed(2) : '0.00'
    },
    {
      class: 'C类',
      count: classC.length,
      percentage: totalCount > 0 ? ((classC.length / totalCount) * 100).toFixed(2) : '0.00',
      value: abcAnalysis.value.classCValue || 0,
      valuePercentage: totalValue > 0 ?
        (abcAnalysis.value.classCValue?.divide(totalValue, 4, 1) * 100).toFixed(2) : '0.00'
    }
  ]
}

// 渲染ABC分析图表
const renderABCChart = () => {
  if (!abcChart.value) return

  // 销毁旧实例
  if (abcChartInstance) {
    abcChartInstance.dispose()
  }

  // 创建新实例
  abcChartInstance = echarts.init(abcChart.value)

  const data = [
    { name: 'A类', value: abcAnalysis.value.classAValue?.toNumber() || 0 },
    { name: 'B类', value: abcAnalysis.value.classBValue?.toNumber() || 0 },
    { name: 'C类', value: abcAnalysis.value.classCValue?.toNumber() || 0 }
  ]

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: ¥{c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '库存价值',
        type: 'pie',
        radius: '50%',
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }

  abcChartInstance.setOption(option)
}

// 辅助方法
const formatNumber = (num) => {
  if (num == null) return '0.00'
  return Number(num).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const getStockClass = (currentStock, safetyStock) => {
  if (currentStock === 0) return 'zero-stock'
  if (currentStock < safetyStock) return 'low-stock'
  return ''
}

const getDaysTagType = (days) => {
  if (days <= 7) return 'danger'
  if (days <= 30) return 'warning'
  return 'success'
}

const getWarningType = (level) => {
  switch (level) {
    case '缺货': return 'danger'
    case '预警': return 'warning'
    default: return 'success'
  }
}

const getTurnoverTagType = (days) => {
  if (days <= 30) return 'success'
  if (days <= 90) return 'warning'
  return 'danger'
}

const getTurnoverStatus = (rate) => {
  if (rate >= 3) return 'success'
  if (rate >= 1) return 'warning'
  return 'danger'
}

const getTurnoverStatusText = (rate) => {
  if (rate >= 3) return '良好'
  if (rate >= 1) return '正常'
  return '缓慢'
}

const getABCTagType = (className) => {
  switch (className) {
    case 'A类': return 'danger'
    case 'B类': return 'warning'
    case 'C类': return 'success'
    default: return ''
  }
}

const getABCAdvice = (className) => {
  switch (className) {
    case 'A类': return '重点管理，严格控制库存，定期盘点'
    case 'B类': return '常规管理，保持合理库存'
    case 'C类': return '简化管理，适当放宽库存控制'
    default: return ''
  }
}

// 事件处理
const handleExport = () => {
  // 实现导出逻辑
  console.log('导出库存报表')
}

const handleRefresh = () => {
  fetchAllData()
}

const handleReplenish = (goods) => {
  selectedGoods.value = goods
  replenishVisible.value = true
}

const handleReplenishSuccess = () => {
  // 补货成功后刷新数据
  fetchAllData()
}

// 获取所有数据
const fetchAllData = () => {
  fetchInventorySummary()
  fetchInventoryWarning()
  fetchInventoryTurnover()
  fetchABCAnalysis()
}

// 生命周期
onMounted(() => {
  fetchAllData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  if (abcChartInstance) {
    abcChartInstance.dispose()
  }
  window.removeEventListener('resize', handleResize)
})

const handleResize = () => {
  if (abcChartInstance) {
    abcChartInstance.resize()
  }
}
</script>

<style scoped>
.inventory-analysis-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.inventory-overview {
  margin-bottom: 20px;
}

.warning-section,
.turnover-section,
.abc-section {
  margin-top: 20px;
}

.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.zero-stock {
  color: #f56c6c;
  font-weight: bold;
}

.low-stock {
  color: #e6a23c;
  font-weight: bold;
}

.abc-chart {
  margin-bottom: 20px;
}
</style>