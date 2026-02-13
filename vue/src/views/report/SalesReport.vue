<!-- 前端统计报表页面 -->
<template>
  <div class="sales-report-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>销售报表</span>
          <div class="date-picker">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              @change="handleDateChange"
            />
            <el-select v-model="statType" @change="handleTypeChange">
              <el-option label="日报" value="day" />
              <el-option label="周报" value="week" />
              <el-option label="月报" value="month" />
              <el-option label="年报" value="year" />
            </el-select>
          </div>
        </div>
      </template>

      <!-- 销售概览 -->
      <div class="sales-overview">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background: #409eff;">
                  <el-icon><Money /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">¥ {{ formatNumber(overview.totalAmount) }}</div>
                  <div class="stat-label">销售总额</div>
                  <div class="stat-growth" :class="getGrowthClass(overview.amountGrowth)">
                    {{ overview.amountGrowth > 0 ? '↑' : '↓' }}
                    {{ Math.abs(overview.amountGrowth) }}%
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background: #67c23a;">
                  <el-icon><ShoppingCart /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ overview.orderCount }}</div>
                  <div class="stat-label">订单总数</div>
                  <div class="stat-growth" :class="getGrowthClass(overview.orderGrowth)">
                    {{ overview.orderGrowth > 0 ? '↑' : '↓' }}
                    {{ Math.abs(overview.orderGrowth) }}%
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background: #e6a23c;">
                  <el-icon><Goods /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ overview.totalGoodsCount }}</div>
                  <div class="stat-label">商品销量</div>
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon" style="background: #f56c6c;">
                  <el-icon><TrendCharts /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">¥ {{ formatNumber(overview.totalProfit) }}</div>
                  <div class="stat-label">总利润</div>
                  <div class="stat-detail">
                    利润率: {{ overview.profitRate }}%
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 销售趋势图 -->
      <div class="chart-section">
        <el-card>
          <template #header>
            <span>销售趋势</span>
          </template>
          <div ref="salesChart" style="height: 400px;"></div>
        </el-card>
      </div>

      <!-- 商品销售排行 -->
      <div class="rank-section">
        <el-card>
          <template #header>
            <span>商品销售排行</span>
          </template>
          <el-table :data="salesRank" v-loading="rankLoading">
            <el-table-column prop="rank" label="排名" width="80">
              <template #default="{ row }">
                <el-tag :type="getRankType(row.rank)" size="small">
                  {{ row.rank }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="goodsName" label="商品名称" min-width="150" />

            <el-table-column prop="categoryName" label="分类" width="120" />

            <el-table-column prop="salesCount" label="销量" width="100" />

            <el-table-column prop="salesAmount" label="销售额" width="120">
              <template #default="{ row }">
                ¥{{ formatNumber(row.salesAmount) }}
              </template>
            </el-table-column>

            <el-table-column prop="profit" label="利润" width="120">
              <template #default="{ row }">
                ¥{{ formatNumber(row.profit) }}
              </template>
            </el-table-column>

            <el-table-column prop="profitRate" label="利润率" width="100">
              <template #default="{ row }">
                {{ row.profitRate?.toFixed(2) }}%
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="rankPage.pageNum"
              v-model:page-size="rankPage.pageSize"
              :total="rankPage.total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleRankSizeChange"
              @current-change="handleRankPageChange"
            />
          </div>
        </el-card>
      </div>

      <!-- 分类销售占比 -->
      <div class="category-section">
        <el-card>
          <template #header>
            <span>分类销售占比</span>
          </template>
          <div class="category-chart">
            <div ref="categoryChart" style="height: 300px;"></div>
          </div>
          <el-table :data="categoryStat" style="margin-top: 20px;">
            <el-table-column prop="categoryName" label="分类名称" />
            <el-table-column prop="salesAmount" label="销售额" width="120">
              <template #default="{ row }">
                ¥{{ formatNumber(row.salesAmount) }}
              </template>
            </el-table-column>
            <el-table-column prop="proportion" label="占比" width="100">
              <template #default="{ row }">
                {{ row.proportion?.toFixed(2) }}%
              </template>
            </el-table-column>
            <el-table-column label="趋势" width="80">
              <template #default>
                <el-tag type="success" size="small">↑</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  Money,
  ShoppingCart,
  Goods,
  TrendCharts
} from '@element-plus/icons-vue'
import { getSalesOverview, getSalesTrend, getGoodsSalesRank, getCategorySalesStat } from '@/api/report'

// 数据
const dateRange = ref([])
const statType = ref('day')
const overview = ref({
  totalAmount: 0,
  orderCount: 0,
  totalGoodsCount: 0,
  totalProfit: 0,
  profitRate: 0,
  amountGrowth: 0,
  orderGrowth: 0
})

const salesTrend = ref([])
const salesChart = ref(null)
let salesChartInstance = null

const salesRank = ref([])
const rankLoading = ref(false)
const rankPage = ref({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const categoryStat = ref([])
const categoryChart = ref(null)
let categoryChartInstance = null

// 初始化日期范围（最近30天）
const initDateRange = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 30)

  dateRange.value = [
    start.toISOString().split('T')[0],
    end.toISOString().split('T')[0]
  ]
}

// 获取销售概览
const fetchSalesOverview = async () => {
  try {
    const params = {
      startDate: dateRange.value[0],
      endDate: dateRange.value[1]
    }
    const response = await getSalesOverview(params)
    overview.value = response.data
  } catch (error) {
    console.error('获取销售概览失败:', error)
  }
}

// 获取销售趋势
const fetchSalesTrend = async () => {
  try {
    const params = {
      startDate: dateRange.value[0],
      endDate: dateRange.value[1],
      statType: statType.value
    }
    const response = await getSalesTrend(params)
    salesTrend.value = response.data

    // 渲染图表
    renderSalesChart()
  } catch (error) {
    console.error('获取销售趋势失败:', error)
  }
}

// 获取商品销售排行
const fetchSalesRank = async () => {
  rankLoading.value = true
  try {
    const params = {
      pageNum: rankPage.value.pageNum,
      pageSize: rankPage.value.pageSize,
      startDate: dateRange.value[0],
      endDate: dateRange.value[1]
    }
    const response = await getGoodsSalesRank(params)
    salesRank.value = response.data.records
    rankPage.value.total = response.data.total
  } catch (error) {
    console.error('获取销售排行失败:', error)
  } finally {
    rankLoading.value = false
  }
}

// 获取分类销售统计
const fetchCategoryStat = async () => {
  try {
    const params = {
      startDate: dateRange.value[0],
      endDate: dateRange.value[1]
    }
    const response = await getCategorySalesStat(params)
    categoryStat.value = response.data

    // 渲染饼图
    renderCategoryChart()
  } catch (error) {
    console.error('获取分类统计失败:', error)
  }
}

// 渲染销售趋势图
const renderSalesChart = () => {
  if (!salesChart.value) return

  // 销毁旧实例
  if (salesChartInstance) {
    salesChartInstance.dispose()
  }

  // 创建新实例
  salesChartInstance = echarts.init(salesChart.value)

  const timePeriods = salesTrend.value.map(item => item.timePeriod)
  const amounts = salesTrend.value.map(item => item.totalAmount?.toNumber() || 0)
  const profits = salesTrend.value.map(item => item.totalProfit?.toNumber() || 0)
  const orders = salesTrend.value.map(item => item.orderCount || 0)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    legend: {
      data: ['销售额', '利润', '订单数']
    },
    xAxis: {
      type: 'category',
      data: timePeriods
    },
    yAxis: [
      {
        type: 'value',
        name: '金额(元)',
        axisLabel: {
          formatter: '¥{value}'
        }
      },
      {
        type: 'value',
        name: '订单数',
        position: 'right'
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'line',
        data: amounts,
        itemStyle: {
          color: '#5470c6'
        },
        smooth: true
      },
      {
        name: '利润',
        type: 'line',
        data: profits,
        itemStyle: {
          color: '#91cc75'
        },
        smooth: true
      },
      {
        name: '订单数',
        type: 'bar',
        yAxisIndex: 1,
        data: orders,
        itemStyle: {
          color: '#fac858'
        }
      }
    ]
  }

  salesChartInstance.setOption(option)
}

// 渲染分类销售饼图
const renderCategoryChart = () => {
  if (!categoryChart.value || categoryStat.value.length === 0) return

  // 销毁旧实例
  if (categoryChartInstance) {
    categoryChartInstance.dispose()
  }

  // 创建新实例
  categoryChartInstance = echarts.init(categoryChart.value)

  // 取前10个分类
  const topCategories = categoryStat.value.slice(0, 10)
  const chartData = topCategories.map(item => ({
    name: item.categoryName,
    value: item.salesAmount?.toNumber() || 0
  }))

  // 计算其他分类总和
  if (categoryStat.value.length > 10) {
    const otherAmount = categoryStat.value.slice(10).reduce((sum, item) => {
      return sum + (item.salesAmount?.toNumber() || 0)
    }, 0)

    if (otherAmount > 0) {
      chartData.push({
        name: '其他',
        value: otherAmount
      })
    }
  }

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: ¥{c} ({d}%)'
    },
    legend: {
      type: 'scroll',
      orient: 'vertical',
      right: 10,
      top: 20,
      bottom: 20
    },
    series: [
      {
        name: '销售额',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '20',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: chartData
      }
    ]
  }

  categoryChartInstance.setOption(option)
}

// 事件处理
const handleDateChange = () => {
  fetchAllData()
}

const handleTypeChange = () => {
  fetchSalesTrend()
}

const handleRankSizeChange = (size) => {
  rankPage.value.pageSize = size
  rankPage.value.pageNum = 1
  fetchSalesRank()
}

const handleRankPageChange = (page) => {
  rankPage.value.pageNum = page
  fetchSalesRank()
}

// 辅助方法
const formatNumber = (num) => {
  if (num == null) return '0.00'
  return Number(num).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const getGrowthClass = (growth) => {
  if (growth > 0) return 'positive'
  if (growth < 0) return 'negative'
  return ''
}

const getRankType = (rank) => {
  if (rank <= 3) return 'danger'
  if (rank <= 10) return 'warning'
  return ''
}

// 获取所有数据
const fetchAllData = () => {
  fetchSalesOverview()
  fetchSalesTrend()
  fetchSalesRank()
  fetchCategoryStat()
}

// 生命周期
onMounted(() => {
  initDateRange()
  fetchAllData()

  // 监听窗口大小变化，重新渲染图表
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  if (salesChartInstance) {
    salesChartInstance.dispose()
  }
  if (categoryChartInstance) {
    categoryChartInstance.dispose()
  }
  window.removeEventListener('resize', handleResize)
})

const handleResize = () => {
  if (salesChartInstance) {
    salesChartInstance.resize()
  }
  if (categoryChartInstance) {
    categoryChartInstance.resize()
  }
}
</script>

<style scoped>
.sales-report-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.date-picker {
  display: flex;
  gap: 10px;
}

.sales-overview {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.stat-icon .el-icon {
  font-size: 28px;
  color: white;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.stat-growth {
  font-size: 12px;
  font-weight: bold;
}

.stat-growth.positive {
  color: #67c23a;
}

.stat-growth.negative {
  color: #f56c6c;
}

.stat-detail {
  font-size: 12px;
  color: #999;
}

.chart-section,
.rank-section,
.category-section {
  margin-top: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>