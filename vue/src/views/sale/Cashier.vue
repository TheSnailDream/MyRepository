<!-- 收银台页面 -->
<template>
  <div class="cashier-container">
    <el-row :gutter="20">
      <!-- 商品选择区域 -->
      <el-col :span="16">
        <el-card class="goods-selection">
          <template #header>
            <div class="header">
              <span>商品选择</span>
              <div class="search-box">
                <el-input
                  v-model="searchKeyword"
                  placeholder="输入商品名称/条形码"
                  clearable
                  @keyup.enter="handleSearch"
                  style="width: 300px; margin-right: 10px;"
                >
                  <template #append>
                    <el-button @click="handleSearch">
                      <el-icon><Search /></el-icon>
                    </el-button>
                  </template>
                </el-input>
                <el-button type="primary" @click="showScanner = true">
                  <el-icon><Camera /></el-icon>
                  扫码
                </el-button>
              </div>
            </div>
          </template>

          <!-- 商品分类 -->
          <div class="category-tabs">
            <el-tabs v-model="activeCategory" @tab-click="handleCategoryChange">
              <el-tab-pane label="全部" name="0"></el-tab-pane>
              <el-tab-pane
                v-for="category in categoryList"
                :key="category.id"
                :label="category.name"
                :name="category.id.toString()"
              ></el-tab-pane>
            </el-tabs>
          </div>

          <!-- 商品列表 -->
          <div class="goods-list">
            <el-row :gutter="10">
              <el-col
                v-for="goods in filteredGoods"
                :key="goods.id"
                :span="6"
              >
                <el-card
                  class="goods-card"
                  :class="{ 'out-of-stock': goods.stock === 0 }"
                  @click="handleAddGoods(goods)"
                >
                  <div class="goods-card-content">
                    <div class="goods-image">
                      <el-image
                        v-if="goods.image"
                        :src="goods.image"
                        fit="cover"
                      >
                        <template #error>
                          <div class="image-error">
                            <el-icon><Picture /></el-icon>
                          </div>
                        </template>
                      </el-image>
                      <div v-else class="image-placeholder">
                        <el-icon><Goods /></el-icon>
                      </div>
                    </div>
                    <div class="goods-info">
                      <div class="goods-name">{{ goods.name }}</div>
                      <div class="goods-price">¥{{ goods.sellingPrice?.toFixed(2) }}</div>
                      <div class="goods-stock">
                        库存: {{ goods.stock }}
                        <el-tag
                          v-if="goods.stock < goods.safetyStock"
                          size="small"
                          type="warning"
                        >
                          预警
                        </el-tag>
                      </div>
                      <div class="goods-barcode">{{ goods.barcode }}</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <!-- 分页 -->
            <div class="pagination" v-if="goodsTotal > pageSize">
              <el-pagination
                v-model:current-page="goodsPage"
                v-model:page-size="pageSize"
                :total="goodsTotal"
                :page-sizes="[12, 24, 48, 96]"
                layout="total, sizes, prev, pager, next"
                @size-change="handleGoodsSizeChange"
                @current-change="handleGoodsPageChange"
              />
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 购物车区域 -->
      <el-col :span="8">
        <el-card class="shopping-cart">
          <template #header>
            <div class="cart-header">
              <span>购物车</span>
              <el-button type="danger" plain @click="handleClearCart">
                <el-icon><Delete /></el-icon>
                清空
              </el-button>
            </div>
          </template>

          <!-- 购物车列表 -->
          <div class="cart-items" v-if="cartItems.length > 0">
            <div
              v-for="(item, index) in cartItems"
              :key="index"
              class="cart-item"
            >
              <div class="item-info">
                <div class="item-name">{{ item.goodsName }}</div>
                <div class="item-price">¥{{ item.price?.toFixed(2) }}</div>
              </div>
              <div class="item-actions">
                <el-input-number
                  v-model="item.quantity"
                  :min="1"
                  :max="item.stock + item.quantity"
                  size="small"
                  @change="handleQuantityChange(item)"
                />
                <el-button
                  type="danger"
                  link
                  @click="handleRemoveItem(index)"
                >
                  <el-icon><Close /></el-icon>
                </el-button>
              </div>
              <div class="item-total">
                小计: ¥{{ (item.price * item.quantity).toFixed(2) }}
              </div>
            </div>
          </div>

          <div v-else class="empty-cart">
            <el-empty description="购物车为空" />
          </div>

          <!-- 结算区域 -->
          <div class="checkout-section">
            <div class="summary">
              <div class="summary-row">
                <span>商品数量:</span>
                <span>{{ totalQuantity }} 件</span>
              </div>
              <div class="summary-row">
                <span>商品总额:</span>
                <span class="amount">¥{{ totalAmount.toFixed(2) }}</span>
              </div>
              <div class="summary-row discount">
                <span>优惠金额:</span>
                <el-input-number
                  v-model="discountAmount"
                  :min="0"
                  :max="totalAmount"
                  :precision="2"
                  size="small"
                  controls-position="right"
                  style="width: 120px;"
                />
              </div>
              <div class="summary-row total">
                <span>实付金额:</span>
                <span class="amount total-amount">¥{{ payAmount.toFixed(2) }}</span>
              </div>
            </div>

            <!-- 支付方式 -->
            <div class="payment-methods">
              <div class="payment-title">支付方式</div>
              <el-radio-group v-model="payMethod">
                <el-radio-button label="cash">现金</el-radio-button>
                <el-radio-button label="wechat">微信</el-radio-button>
                <el-radio-button label="alipay">支付宝</el-radio-button>
                <el-radio-button label="card">银行卡</el-radio-button>
              </el-radio-group>
            </div>

            <!-- 客户信息 -->
            <div class="customer-info">
              <div class="customer-title">客户信息</div>
              <el-form :model="customerInfo" size="small">
                <el-form-item label="客户姓名">
                  <el-input v-model="customerInfo.name" placeholder="请输入客户姓名" />
                </el-form-item>
                <el-form-item label="联系电话">
                  <el-input v-model="customerInfo.phone" placeholder="请输入联系电话" />
                </el-form-item>
                <el-form-item label="备注">
                  <el-input
                    v-model="customerInfo.remark"
                    type="textarea"
                    :rows="2"
                    placeholder="请输入备注信息"
                  />
                </el-form-item>
              </el-form>
            </div>

            <!-- 操作按钮 -->
            <div class="action-buttons">
              <el-button
                type="success"
                size="large"
                :disabled="cartItems.length === 0"
                @click="handleCheckout"
                style="width: 100%;"
              >
                <el-icon><Money /></el-icon>
                确认收款 ¥{{ payAmount.toFixed(2) }}
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 扫码弹窗 -->
    <el-dialog
      v-model="showScanner"
      title="扫码添加商品"
      width="500px"
    >
      <div class="scanner-container">
        <div class="scanner-placeholder">
          <el-icon size="100"><Camera /></el-icon>
          <p>请扫描商品条形码</p>
        </div>
        <el-input
          v-model="barcodeInput"
          placeholder="或手动输入条形码"
          clearable
          @keyup.enter="handleBarcodeSearch"
        />
      </div>
      <template #footer>
        <el-button @click="showScanner = false">取消</el-button>
        <el-button type="primary" @click="handleBarcodeSearch">确定</el-button>
      </template>
    </el-dialog>

    <!-- 支付成功弹窗 -->
    <el-dialog
      v-model="showSuccessDialog"
      title="支付成功"
      width="400px"
      :show-close="false"
      :close-on-click-modal="false"
    >
      <div class="success-dialog">
        <el-result
          icon="success"
          title="支付成功"
          :sub-title="successMessage"
        >
          <template #extra>
            <el-button type="primary" @click="handlePrintReceipt">
              <el-icon><Printer /></el-icon>
              打印小票
            </el-button>
            <el-button @click="handleNewSale">继续收银</el-button>
          </template>
        </el-result>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Camera,
  Picture,
  Goods,
  Delete,
  Close,
  Money,
  Printer
} from '@element-plus/icons-vue'
import { getGoodsPage } from '@/api/goods'
import { getCategoryTree } from '@/api/category'
import { createSale } from '@/api/sale'

// 数据
const searchKeyword = ref('')
const activeCategory = ref('0')
const categoryList = ref([])
const goodsList = ref([])
const filteredGoods = ref([])
const goodsPage = ref(1)
const pageSize = ref(12)
const goodsTotal = ref(0)

// 购物车
const cartItems = ref([])
const discountAmount = ref(0)
const payMethod = ref('cash')
const customerInfo = ref({
  name: '',
  phone: '',
  remark: ''
})

// 弹窗
const showScanner = ref(false)
const barcodeInput = ref('')
const showSuccessDialog = ref(false)
const successMessage = ref('')

// 计算属性
const totalQuantity = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.quantity, 0)
})

const totalAmount = computed(() => {
  return cartItems.value.reduce((sum, item) => {
    return sum + (item.price * item.quantity)
  }, 0)
})

const payAmount = computed(() => {
  return Math.max(totalAmount.value - discountAmount.value, 0)
})

// 获取分类数据
const fetchCategoryList = async () => {
  try {
    const response = await getCategoryTree()
    categoryList.value = response.data
  } catch (error) {
    console.error('获取分类列表失败:', error)
  }
}

// 获取商品数据
const fetchGoodsList = async () => {
  try {
    const params = {
      pageNum: goodsPage.value,
      pageSize: pageSize.value,
      name: searchKeyword.value,
      categoryId: activeCategory.value !== '0' ? parseInt(activeCategory.value) : null,
      status: 1 // 只显示上架商品
    }

    const response = await getGoodsPage(params)
    goodsList.value = response.data.records
    goodsTotal.value = response.data.total

    // 过滤有库存的商品
    filteredGoods.value = goodsList.value.filter(goods => goods.stock > 0)
  } catch (error) {
    console.error('获取商品列表失败:', error)
    ElMessage.error('获取商品列表失败')
  }
}

// 搜索商品
const handleSearch = () => {
  goodsPage.value = 1
  fetchGoodsList()
}

// 分类切换
const handleCategoryChange = () => {
  goodsPage.value = 1
  fetchGoodsList()
}

// 分页大小改变
const handleGoodsSizeChange = (size) => {
  pageSize.value = size
  goodsPage.value = 1
  fetchGoodsList()
}

// 页码改变
const handleGoodsPageChange = (page) => {
  goodsPage.value = page
  fetchGoodsList()
}

// 添加商品到购物车
const handleAddGoods = (goods) => {
  if (goods.stock === 0) {
    ElMessage.warning('该商品已售罄')
    return
  }

  // 检查是否已在购物车中
  const existingItem = cartItems.value.find(item => item.goodsId === goods.id)

  if (existingItem) {
    // 如果已存在，增加数量
    if (existingItem.quantity < goods.stock) {
      existingItem.quantity += 1
      ElMessage.success(`已增加 ${goods.name} 数量`)
    } else {
      ElMessage.warning('库存不足')
    }
  } else {
    // 如果不存在，添加到购物车
    cartItems.value.push({
      goodsId: goods.id,
      goodsName: goods.name,
      price: goods.sellingPrice,
      quantity: 1,
      stock: goods.stock
    })
    ElMessage.success(`已添加 ${goods.name} 到购物车`)
  }
}

// 移除购物车商品
const handleRemoveItem = (index) => {
  cartItems.value.splice(index, 1)
}

// 清空购物车
const handleClearCart = () => {
  if (cartItems.value.length === 0) return

  ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    cartItems.value = []
    discountAmount.value = 0
    customerInfo.value = { name: '', phone: '', remark: '' }
    ElMessage.success('购物车已清空')
  })
}

// 数量改变
const handleQuantityChange = (item) => {
  // 确保数量不超过库存
  if (item.quantity > item.stock) {
    item.quantity = item.stock
    ElMessage.warning('数量不能超过库存')
  }
}

// 处理扫码
const handleBarcodeSearch = async () => {
  if (!barcodeInput.value) {
    ElMessage.warning('请输入条形码')
    return
  }

  try {
    // 这里应该调用根据条形码查询商品的API
    // 暂时使用本地搜索
    const goods = goodsList.value.find(item => item.barcode === barcodeInput.value)

    if (goods) {
      handleAddGoods(goods)
      barcodeInput.value = ''
      showScanner.value = false
    } else {
      ElMessage.warning('未找到该商品')
    }
  } catch (error) {
    console.error('扫码失败:', error)
    ElMessage.error('扫码失败')
  }
}

// 结账
const handleCheckout = async () => {
  if (cartItems.value.length === 0) {
    ElMessage.warning('请先添加商品')
    return
  }

  try {
    // 构建销售数据
    const saleData = {
      items: cartItems.value.map(item => ({
        goodsId: item.goodsId,
        quantity: item.quantity,
        price: item.price
      })),
      customerName: customerInfo.value.name,
      customerPhone: customerInfo.value.phone,
      payMethod: payMethod.value,
      discountAmount: discountAmount.value,
      remark: customerInfo.value.remark
    }

    // 调用API创建销售订单
    const response = await createSale(saleData)

    if (response.code === 200) {
      successMessage.value = `订单号: ${response.data.orderNo}`
      showSuccessDialog.value = true
    } else {
      ElMessage.error(response.message || '支付失败')
    }
  } catch (error) {
    console.error('支付失败:', error)
    ElMessage.error('支付失败: ' + error.message)
  }
}

// 打印小票
const handlePrintReceipt = () => {
  // 这里实现打印小票的逻辑
  ElMessage.success('小票打印功能开发中...')
}

// 继续收银
const handleNewSale = () => {
  // 清空购物车和表单
  cartItems.value = []
  discountAmount.value = 0
  customerInfo.value = { name: '', phone: '', remark: '' }
  showSuccessDialog.value = false

  // 刷新商品列表
  fetchGoodsList()

  ElMessage.success('已准备下一笔交易')
}

// 初始化
onMounted(() => {
  fetchCategoryList()
  fetchGoodsList()
})
</script>

<style scoped>
.cashier-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-box {
  display: flex;
  align-items: center;
}

.category-tabs {
  margin-bottom: 20px;
}

.goods-list {
  min-height: 400px;
}

.goods-card {
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.goods-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.goods-card.out-of-stock {
  opacity: 0.5;
  cursor: not-allowed;
}

.goods-card-content {
  text-align: center;
}

.goods-image {
  width: 100%;
  height: 120px;
  margin-bottom: 10px;
  border-radius: 4px;
  overflow: hidden;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-error, .image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.goods-name {
  font-weight: bold;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-price {
  color: #e6a23c;
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 5px;
}

.goods-stock {
  font-size: 12px;
  color: #666;
  margin-bottom: 5px;
}

.goods-barcode {
  font-size: 11px;
  color: #999;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-items {
  max-height: 300px;
  overflow-y: auto;
}

.cart-item {
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.cart-item:last-child {
  border-bottom: none;
}

.item-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.item-name {
  font-weight: bold;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-price {
  color: #e6a23c;
  font-weight: bold;
  margin-left: 10px;
}

.item-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 5px;
}

.item-total {
  text-align: right;
  font-weight: bold;
  color: #333;
}

.empty-cart {
  text-align: center;
  padding: 40px 0;
}

.checkout-section {
  margin-top: 20px;
}

.summary {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.summary-row:last-child {
  margin-bottom: 0;
}

.summary-row .amount {
  font-weight: bold;
}

.summary-row.total .amount {
  color: #e6a23c;
  font-size: 18px;
}

.summary-row.discount {
  align-items: center;
}

.payment-methods, .customer-info {
  margin-bottom: 20px;
}

.payment-title, .customer-title {
  font-weight: bold;
  margin-bottom: 10px;
}

.action-buttons {
  margin-top: 20px;
}

.scanner-container {
  text-align: center;
  padding: 20px 0;
}

.scanner-placeholder {
  background: #f5f7fa;
  border-radius: 4px;
  padding: 40px;
  margin-bottom: 20px;
  color: #909399;
}

.success-dialog {
  text-align: center;
}
</style>