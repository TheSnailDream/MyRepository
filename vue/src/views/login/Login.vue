<template>
    <div class="login-container">
        <div class="login-box">
            <div class="login-header">
                <h2>超市管理系统</h2>
                <p>欢迎登录</p>
            </div>

            <el-form
                ref="loginFormRef"
                :model="loginForm"
                :rules="loginRules"
                class="login-form"
            >
                <el-form-item prop="username">
                    <el-input
                        v-model="loginForm.username"
                        placeholder="请输入用户名"
                        size="large"
                    >
                        <template #prefix>
                            <el-icon><User /></el-icon>
                        </template>
                    </el-input>
                </el-form-item>

                <el-form-item prop="password">
                    <el-input
                        v-model="loginForm.password"
                        type="password"
                        placeholder="请输入密码"
                        size="large"
                        @keyup.enter="handleLogin"
                    >
                        <template #prefix>
                            <el-icon><Lock /></el-icon>
                        </template>
                    </el-input>
                </el-form-item>

                <el-form-item>
                    <el-button
                        type="primary"
                        size="large"
                        :loading="loading"
                        @click="handleLogin"
                        style="width: 100%"
                    >
                        登录
                    </el-button>
                </el-form-item>

                <div class="login-tips">
                    <span>默认账号: admin</span>
                    <span style="margin-left: 20px">默认密码: 12345</span>
                </div>
            </el-form>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
    username: 'admin',
    password: '12345'
})

const loginRules = {
    username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
    ]
}

const handleLogin = async () => {
    if (!loginFormRef.value) return

    try {
        await loginFormRef.value.validate()

        loading.value = true

        // 模拟登录，实际调用后端API
        setTimeout(() => {
            if (loginForm.username === 'admin' && loginForm.password === '12345') {
                localStorage.setItem('token', 'mock-token')
                ElMessage.success('登录成功')
                router.push('/')
            } else {
                ElMessage.error('用户名或密码错误')
            }
            loading.value = false
        }, 1000)

        // 实际API调用
        /*
        const response = await request.post('/auth/login', loginForm)
        if (response.code === 200) {
            localStorage.setItem('token', response.data.token)
            ElMessage.success('登录成功')
            router.push('/')
        }
        */

    } catch (error) {
        console.error('登录失败:', error)
        loading.value = false
    }
}
</script>

<style scoped>
.login-container {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100vh;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
    width: 400px;
    padding: 40px;
    background: white;
    border-radius: 10px;
    box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

.login-header {
    text-align: center;
    margin-bottom: 30px;
}

.login-header h2 {
    margin: 0;
    color: #333;
    font-size: 28px;
}

.login-header p {
    margin: 10px 0 0;
    color: #666;
    font-size: 14px;
}

.login-form {
    margin-top: 20px;
}

.login-tips {
    margin-top: 20px;
    text-align: center;
    color: #999;
    font-size: 14px;
}

:deep(.el-input__wrapper) {
    border-radius: 6px;
}
</style>