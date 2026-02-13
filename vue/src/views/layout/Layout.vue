<template>
    <div class="layout-container">
        <!-- 顶部导航栏 -->
        <el-container>
            <el-header class="header">
                <div class="logo">
                    <span>超市管理系统</span>
                </div>
                <div class="user-info">
                    <el-dropdown>
                        <span class="el-dropdown-link">
                            <el-avatar size="small" :src="user.avatar || ''" />
                            <span style="margin-left: 8px">{{ user.username }}</span>
                            <el-icon><arrow-down /></el-icon>
                        </span>
                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item @click="handleProfile">个人信息</el-dropdown-item>
                                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </div>
            </el-header>

            <el-container>
                <!-- 侧边栏 -->
                <el-aside width="200px" class="aside">
                    <el-menu
                        default-active="1"
                        class="el-menu-vertical"
                        @select="handleMenuSelect"
                    >
                        <el-menu-item index="1">
                            <el-icon><House /></el-icon>
                            <span>首页看板</span>
                        </el-menu-item>
                        <el-sub-menu index="2">
                            <template #title>
                                <el-icon><Goods /></el-icon>
                                <span>商品管理</span>
                            </template>
                            <el-menu-item index="2-1">商品列表</el-menu-item>
                            <el-menu-item index="2-2">分类管理</el-menu-item>
                        </el-sub-menu>
                        <el-menu-item index="3">
                            <el-icon><ShoppingCart /></el-icon>
                            <span>销售管理</span>
                        </el-menu-item>
                        <el-menu-item index="4">
                            <el-icon><List /></el-icon>
                            <span>订单管理</span>
                        </el-menu-item>
                        <el-menu-item index="5">
                            <el-icon><Box /></el-icon>
                            <span>库存管理</span>
                        </el-menu-item>
                    </el-menu>
                </el-aside>

                <!-- 主内容区 -->
                <el-main class="main">
                    <router-view />
                </el-main>
            </el-container>
        </el-container>
    </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import {
    House,
    Goods,
    ShoppingCart,
    List,
    Box,
    ArrowDown
} from '@element-plus/icons-vue'

const router = useRouter()

const user = ref({
    username: '管理员',
    avatar: ''
})

const handleMenuSelect = (index) => {
    const routeMap = {
        '1': '/',           // 首页看板
        '2-1': '/goods',    // 商品列表 → 对应子路由 path: 'goods'
        '2-2': '/category', // 分类管理
        '3': '/sale',       // 销售管理 → path: 'sale'
        '4': '/order',      // 订单管理 → path: 'order'（
        '5': '/inventory'   // 库存管理 → path: 'inventory'
    }

    if (routeMap[index]) {
        router.push(routeMap[index])
    }
}

const handleProfile = () => {
    console.log('个人信息')
}

const handleLogout = () => {
    localStorage.removeItem('token')
    router.push('/login')
}
</script>

<style scoped>
.layout-container {
    height: 100vh;
    overflow: hidden;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background-color: #2c3e50;
    color: white;
    padding: 0 20px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.logo {
    font-size: 20px;
    font-weight: bold;
}

.user-info {
    cursor: pointer;
}

.aside {
    background-color: #f8f9fa;
    border-right: 1px solid #e9ecef;
}

.main {
    padding: 20px;
    background-color: #f8f9fa;
}

.el-menu-vertical {
    border-right: none;
}
</style>