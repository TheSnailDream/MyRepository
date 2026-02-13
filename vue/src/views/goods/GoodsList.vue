<!-- 商品列表.vue -->
<template>
  <div class="goods-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>商品管理</span>
          <div>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              添加商品
            </el-button>
            <el-button type="warning" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :model="queryParams" inline>
        <el-form-item label="商品名称">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入商品名称"
            clearable
          />
        </el-form-item>

        <el-form-item label="分类">
          <el-cascader
            v-model="selectedCategory"
            :options="categoryTree"
            :props="categoryProps"
            clearable
            placeholder="请选择分类"
            @change="handleCategoryChange"
          />
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="全部" value="" />
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button type="success" :disabled="!selectedRows.length" @click="handleBatchUpdateStatus(1)">
          批量上架
        </el-button>
        <el-button type="warning" :disabled="!selectedRows.length" @click="handleBatchUpdateStatus(0)">
          批量下架
        </el-button>
        <el-button type="danger" :disabled="!selectedRows.length" @click="handleBatchDelete">
          批量删除
        </el-button>
      </div>

      <!-- 商品表格 -->
      <el-table
        :data="tableData"
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />

        <el-table-column prop="id" label="ID" width="80" />

        <el-table-column prop="name" label="商品名称" min-width="150">
          <template #default="{ row }">
            <div class="goods-name">
              <el-image
                v-if="row.image"
                :src="row.image"
                fit="cover"
                class="goods-image"
              />
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="barcode" label="条形码" width="150" />

        <el-table-column prop="categoryName" label="分类" width="120" />

        <el-table-column prop="purchasePrice" label="进价" width="100">
          <template #default="{ row }">
            ¥{{ row.purchasePrice?.toFixed(2) }}
          </template>
        </el-table-column>

        <el-table-column prop="sellingPrice" label="售价" width="100">
          <template #default="{ row }">
            ¥{{ row.sellingPrice?.toFixed(2) }}
          </template>
        </el-table-column>

        <el-table-column prop="stock" label="库存" width="100">
          <template #default="{ row }">
            <span :class="{ 'warning-text': row.needWarning }">
              {{ row.stock }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="statusDesc" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.statusDesc }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">
              编辑
            </el-button>
            <el-dropdown>
              <el-button type="primary" link>
                更多
                <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleView(row)">
                    查看详情
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleUpdateStatus(row)">
                    {{ row.status === 1 ? '下架' : '上架' }}
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleDelete(row)" divided>
                    删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <GoodsForm
      v-model="formVisible"
      :form-data="formData"
      :is-edit="isEdit"
      @success="handleFormSuccess"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download, Search, Refresh, ArrowDown } from '@element-plus/icons-vue'
import GoodsForm from './components/GoodsForm.vue'
import { getGoodsPage, deleteGoods, batchDeleteGoods, updateGoodsStatus } from '@/api/goods'
import { getCategoryTree } from '@/api/category'
import { formatTime } from '@/utils/date'

const router = useRouter()

// 数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const categoryTree = ref([])
const selectedRows = ref([])

// 查询参数
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  name: '',
  categoryId: null,
  status: ''
})

const selectedCategory = ref([])

// 表单相关
const formVisible = ref(false)
const formData = ref({})
const isEdit = ref(false)

// 分类配置
const categoryProps = {
  value: 'id',
  label: 'name',
  children: 'children',
  checkStrictly: true
}

// 计算属性
const selectedIds = computed(() => {
  return selectedRows.value.map(row => row.id)
})

// 获取商品列表
const fetchGoodsList = async () => {
  loading.value = true
  try {
    const response = await getGoodsPage(queryParams.value)
    tableData.value = response.data.records
    total.value = response.data.total
  } catch (error) {
    console.error('获取商品列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 获取分类树
const fetchCategoryTree = async () => {
  try {
    const response = await getCategoryTree()
    categoryTree.value = response.data
  } catch (error) {
    console.error('获取分类树失败:', error)
  }
}

// 分类选择变化
const handleCategoryChange = (value) => {
  if (value && value.length > 0) {
    queryParams.value.categoryId = value[value.length - 1]
  } else {
    queryParams.value.categoryId = null
  }
}

// 搜索
const handleSearch = () => {
  queryParams.value.pageNum = 1
  fetchGoodsList()
}

// 重置
const handleReset = () => {
  queryParams.value = {
    pageNum: 1,
    pageSize: 10,
    name: '',
    categoryId: null,
    status: ''
  }
  selectedCategory.value = []
  fetchGoodsList()
}

// 分页大小改变
const handleSizeChange = (size) => {
  queryParams.value.pageSize = size
  queryParams.value.pageNum = 1
  fetchGoodsList()
}

// 页码改变
const handleCurrentChange = (page) => {
  queryParams.value.pageNum = page
  fetchGoodsList()
}

// 行选择变化
const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

// 添加商品
const handleAdd = () => {
  formData.value = {
    status: 1,
    stock: 0,
    safetyStock: 10
  }
  isEdit.value = false
  formVisible.value = true
}

// 编辑商品
const handleEdit = (row) => {
  formData.value = { ...row }
  isEdit.value = true
  formVisible.value = true
}

// 查看详情
const handleView = (row) => {
  router.push(`/goods/detail/${row.id}`)
}

// 删除商品
const handleDelete = (row) => {
  ElMessageBox.confirm(`确认删除商品 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteGoods(row.id)
      ElMessage.success('删除成功')
      fetchGoodsList()
    } catch (error) {
      console.error('删除失败:', error)
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) return

  ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 个商品吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await batchDeleteGoods(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedRows.value = []
      fetchGoodsList()
    } catch (error) {
      console.error('批量删除失败:', error)
    }
  })
}

// 修改状态
const handleUpdateStatus = (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '上架' : '下架'

  ElMessageBox.confirm(`确认${action}商品 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await updateGoodsStatus(row.id, newStatus)
      ElMessage.success(`${action}成功`)
      fetchGoodsList()
    } catch (error) {
      console.error(`${action}失败:`, error)
    }
  })
}

// 批量修改状态
const handleBatchUpdateStatus = (status) => {
  if (selectedIds.value.length === 0) return

  const action = status === 1 ? '上架' : '下架'
  ElMessageBox.confirm(`确认${action}选中的 ${selectedIds.value.length} 个商品吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 这里需要调用批量修改状态的接口
      // await batchUpdateGoodsStatus(selectedIds.value, status)
      ElMessage.success(`批量${action}成功`)
      selectedRows.value = []
      fetchGoodsList()
    } catch (error) {
      console.error(`批量${action}失败:`, error)
    }
  })
}

// 导出
const handleExport = () => {
  // 实现导出逻辑
  ElMessage.info('导出功能开发中...')
}

// 表单提交成功
const handleFormSuccess = () => {
  fetchGoodsList()
}

// 初始化
onMounted(() => {
  fetchGoodsList()
  fetchCategoryTree()
})
</script>

<style scoped>
.goods-list-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.goods-name {
  display: flex;
  align-items: center;
}

.goods-image {
  width: 40px;
  height: 40px;
  margin-right: 10px;
  border-radius: 4px;
}

.action-buttons {
  margin-bottom: 15px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.warning-text {
  color: #e6a23c;
  font-weight: bold;
}
</style>