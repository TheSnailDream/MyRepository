import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    {
        path: '/',
        name: 'Layout',
        component: () => import('@/views/layout/Layout.vue'),
        children: [
            {
                path: '',
                name: 'Home',
                component: () => import('@/views/home/Home.vue'),
                meta: { title: '首页' }
            },

            // ---------- 商品管理模块 ----------
            {
                path: 'goods',
                name: 'Goods',
                component: () => import('@/views/goods/Goods.vue'),   // 根据实际文件路径修改
                meta: { title: '商品管理' }
            },
            // ---------- 分类管理模块 ----------
            {
                path: 'Category',
                name: 'category',
                component: () => import('@/views/category/Category.vue'),   // 根据实际文件路径修改
                meta: { title: '分类管理' }
            },
            // ---------- 销售管理模块 ----------
            {
                path: 'sale',
                name: 'Sale',
                component: () => import('@/views/sale/Sale.vue'),     // 根据实际文件路径修改
                meta: { title: '销售管理' }
            },
            // ---------- 订单管理模块 ----------
            {
                path: 'order',
                name: 'Order',
                component: () => import('@/views/order/Order.vue'),   // 根据实际文件路径修改
                meta: { title: '订单管理' }
            },
            // ---------- 库存管理模块 ----------
            {
                path: 'inventory',
                name: 'Inventory',
                component: () => import('@/views/inventory/Inventory.vue'), // 根据实际文件路径修改
                meta: { title: '库存管理' }
            },
            // 后续其他子路由（如设置、个人中心等）继续添加在此处
        ]
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/login/Login.vue'),
        meta: { title: '登录' }
    },
    {
        path: '/:pathMatch(.*)*',
        name: 'NotFound',
        component: () => import('@/views/error/404.vue'),
        meta: { title: '页面不存在' }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
    // 设置页面标题
    if (to.meta.title) {
        document.title = to.meta.title + ' - 超市管理系统'
    }

    // 检查是否需要登录（所有非登录页面都需要登录）
    if (to.path !== '/login') {
        const token = localStorage.getItem('token')
        if (!token) {
            next('/login')
            return
        }
    }

    next()
})

export default router