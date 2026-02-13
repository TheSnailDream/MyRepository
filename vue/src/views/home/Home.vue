<template>
    <div class="home-container">
        <div class="welcome-card">
            <h1>欢迎使用超市管理系统</h1>
            <p>今天是 {{ currentDate }}</p>
        </div>

        <div class="dashboard-cards">
            <el-row :gutter="20">
                <el-col :span="6">
                    <el-card class="stat-card">
                        <div class="stat-content">
                            <div class="stat-icon" style="background: #409eff;">
                                <el-icon><Money /></el-icon>
                            </div>
                            <div class="stat-info">
                                <div class="stat-value">¥ 12,580</div>
                                <div class="stat-label">今日销售额</div>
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
                                <div class="stat-value">156</div>
                                <div class="stat-label">今日订单数</div>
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
                                <div class="stat-value">2,340</div>
                                <div class="stat-label">商品种类</div>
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
                                <div class="stat-value">23</div>
                                <div class="stat-label">低库存预警</div>
                            </div>
                        </div>
                    </el-card>
                </el-col>
            </el-row>
        </div>

        <div class="chart-section">
            <el-row :gutter="20">
                <el-col :span="16">
                    <el-card>
                        <template #header>
                            <span>销售趋势</span>
                        </template>
                        <div id="sales-chart" style="height: 300px;"></div>
                    </el-card>
                </el-col>
                <el-col :span="8">
                    <el-card>
                        <template #header>
                            <span>热销商品TOP5</span>
                        </template>
                        <el-table :data="hotGoods" style="width: 100%">
                            <el-table-column prop="name" label="商品名称" />
                            <el-table-column prop="sales" label="销量" width="80" />
                            <el-table-column prop="amount" label="销售额" width="100" />
                        </el-table>
                    </el-card>
                </el-col>
            </el-row>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Money, ShoppingCart, Goods, Warning } from '@element-plus/icons-vue'

const currentDate = ref('')

// 模拟数据
const hotGoods = ref([
    { name: '可口可乐', sales: 156, amount: '¥ 780' },
    { name: '康师傅方便面', sales: 123, amount: '¥ 615' },
    { name: '伊利纯牛奶', sales: 98, amount: '¥ 490' },
    { name: '奥利奥饼干', sales: 87, amount: '¥ 435' },
    { name: '金龙鱼食用油', sales: 65, amount: '¥ 1,300' }
])

onMounted(() => {
    const now = new Date()
    currentDate.value = now.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'int',
        day: 'numeric',
        weekday: 'int'
    })
})
</script>

<style scoped>
.home-container {
    padding: 20px;
}

.welcome-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    padding: 30px;
    border-radius: 10px;
    margin-bottom: 20px;
}

.welcome-card h1 {
    margin: 0 0 10px;
    font-size: 28px;
}

.welcome-card p {
    margin: 0;
    font-size: 16px;
    opacity: 0.9;
}

.dashboard-cards {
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
}

.chart-section {
    margin-top: 20px;
}

:deep(.el-card__header) {
    border-bottom: 1px solid #f0f0f0;
    font-weight: bold;
}
</style>