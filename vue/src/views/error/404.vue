<template>
    <div class="error-container">
        <div class="error-content">
            <div class="error-code">404</div>
            <div class="error-message">页面不存在</div>
            <p class="error-description">
                抱歉，您访问的页面不存在或已被删除
            </p>
            <el-button type="primary" @click="goHome">
                返回首页
            </el-button>
        </div>
    </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
    router.push('/')
}
</script>

<style scoped>
.error-container {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100vh;
    background: #f8f9fa;
}

.error-content {
    text-align: center;
}

.error-code {
    font-size: 120px;
    font-weight: bold;
    color: #409eff;
    line-height: 1;
}

.error-message {
    font-size: 24px;
    margin: 20px 0;
    color: #333;
}

.error-description {
    color: #666;
    margin-bottom: 30px;
}
</style>