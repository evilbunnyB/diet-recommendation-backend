<template>
  <div class="auth-wrapper">
    <div class="auth-container">
      <!-- 左侧背景区域 -->
      <div class="auth-left">
        <div class="auth-left-content">
          <h1>美食推荐系统</h1>
          <p>发现 · 品味 · 分享</p>
          <p class="auth-left-desc">探索美食世界，享受味蕾盛宴</p>
          <div class="auth-left-images">
            <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=delicious%20chinese%20food%20dish%20close%20up&image_size=square" alt="美食图片" class="auth-food-image">
            <img src="../assets/30.jpg" alt="美食图片" class="auth-food-image">
            <img src="../assets/36.jpg" alt="美食图片" class="auth-food-image">
          </div>
        </div>
      </div>

      <!-- 右侧登录/注册卡片 -->
      <div class="auth-right">
        <div class="auth-card">
          <!-- 管理员登录模式：独立显示管理员登录表单 -->
          <div v-if="isAdminMode" class="auth-form">
            <h2>管理员登录</h2>
            <el-form :model="adminLoginForm" label-width="0">
              <el-form-item>
                <el-input
                  v-model="adminLoginForm.username"
                  placeholder="管理员用户名"
                  prefix-icon="User"
                />
              </el-form-item>
              <el-form-item>
                <el-input
                  v-model="adminLoginForm.password"
                  type="password"
                  placeholder="密码"
                  prefix-icon="Lock"
                  :show-password="showPassword"
                />
              </el-form-item>
              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  class="auth-button"
                  @click="handleAdminLogin"
                  :loading="loading"
                >
                  登录
                </el-button>
              </el-form-item>
            </el-form>
            <div class="auth-links">
              <a href="#" @click.prevent="isAdminMode = false">用户端入口</a>
            </div>
          </div>

          <!-- 普通用户模式：显示登录/注册 Tab -->
          <el-tabs v-else v-model="activeTab" class="auth-tabs">
            <el-tab-pane label="登录" name="login">
              <div class="auth-form">
                <h2>用户登录</h2>
                <el-form :model="loginForm" label-width="0">
                  <el-form-item>
                    <el-input
                      v-model="loginForm.username"
                      placeholder="QQ邮箱 / 用户名"
                      prefix-icon="User"
                    />
                  </el-form-item>
                  <el-form-item>
                    <el-input
                      v-model="loginForm.password"
                      type="password"
                      placeholder="密码"
                      prefix-icon="Lock"
                      :show-password="showPassword"
                    />
                  </el-form-item>
                  <el-form-item>
                    <el-button
                      type="primary"
                      size="large"
                      class="auth-button"
                      @click="handleLogin"
                      :loading="loading"
                    >
                      登录
                    </el-button>
                  </el-form-item>
                </el-form>
                <div class="auth-links">
                  <a href="#" @click.prevent="activeTab = 'register'">注册账号</a>
                  <span>|</span>
                  <a href="#">找回密码</a>
                  <span>|</span>
                  <a href="#" @click.prevent="isAdminMode = true">管理员入口</a>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="注册" name="register">
              <div class="auth-form">
                <h2>用户注册</h2>
                <el-form :model="registerForm" label-width="0">
                  <el-form-item>
                    <el-input
                      v-model="registerForm.username"
                      placeholder="用户名"
                      prefix-icon="User"
                    />
                  </el-form-item>
                  <el-form-item>
                    <el-input
                      v-model="registerForm.password"
                      type="password"
                      placeholder="密码"
                      prefix-icon="Lock"
                      :show-password="showPassword"
                    />
                  </el-form-item>
                  <el-form-item>
                    <el-input
                      v-model="registerForm.nickname"
                      placeholder="昵称"
                      prefix-icon="Avatar"
                    />
                  </el-form-item>
                  <el-form-item>
                    <div class="auth-tags-title">兴趣标签</div>
                    <el-checkbox-group v-model="registerForm.tags">
                       <el-checkbox label="辣">辣</el-checkbox>
                        <el-checkbox label="甜">甜</el-checkbox>
                        <el-checkbox label="酸">酸</el-checkbox>
                        <el-checkbox label="清淡">清淡</el-checkbox>
                        <el-checkbox label="肉类">肉类</el-checkbox>
                        <el-checkbox label="素食">素食</el-checkbox>
                        <el-checkbox label="海鲜">海鲜</el-checkbox>
                        <el-checkbox label="咸香">咸香</el-checkbox>
                    </el-checkbox-group>
                  </el-form-item>
                  <el-form-item>
                    <el-button
                      type="primary"
                      size="large"
                      class="auth-button"
                      @click="handleRegister"
                      :loading="loading"
                    >
                      注册
                    </el-button>
                  </el-form-item>
                </el-form>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const activeTab = ref('login')
const showPassword = ref(false)
const loading = ref(false)
const isAdminMode = ref(false)

// 登录表单
const loginForm = ref({
  username: '',
  password: ''
})

// 管理员登录表单
const adminLoginForm = ref({
  username: '',
  password: ''
})

// 注册表单
const registerForm = ref({
  username: '',
  password: '',
  nickname: '',
  tags: []
})

// 配置 axios 默认请求头
axios.defaults.baseURL = '/api'

// 请求拦截器，自动添加 token
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 用户登录处理
const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }

  loading.value = true
  try {
    const response = await axios.post('user/login', {
      username: loginForm.value.username,
      password: loginForm.value.password
    })

    if (response.data.code === 0) {
      // 清除管理员信息，确保切换账号时不会混淆
      localStorage.removeItem('adminInfo')
      localStorage.setItem('token', response.data.data)
      ElMessage.success('登录成功')
      router.push('/home')
    } else {
      ElMessage.error('登录失败，请检查账号密码')
    }
  } catch (error) {
    ElMessage.error('登录失败，服务器错误')
  } finally {
    loading.value = false
  }
}

// 管理员登录处理
const handleAdminLogin = async () => {
  if (!adminLoginForm.value.username || !adminLoginForm.value.password) {
    ElMessage.warning('请输入管理员账号和密码')
    return
  }

  loading.value = true
  try {
    const response = await axios.post('admin/login', {
      username: adminLoginForm.value.username,
      password: adminLoginForm.value.password
    })

    if (response.data.code === 0) {
      // 清除普通用户 token，确保切换账号时不会混淆
      localStorage.removeItem('token')
      localStorage.setItem('token', response.data.data)
      localStorage.setItem('adminInfo', JSON.stringify({
        username: adminLoginForm.value.username,
        role: 'admin'
      }))
      ElMessage.success('管理员登录成功')
      router.push('/admin/dashboard')
    } else {
      ElMessage.error('登录失败，请检查管理员账号密码')
    }
  } catch (error) {
    ElMessage.error('登录失败，服务器错误')
  } finally {
    loading.value = false
  }
}

// 注册处理
const handleRegister = async () => {
  if (!registerForm.value.username || !registerForm.value.password || !registerForm.value.nickname) {
    ElMessage.warning('请填写完整注册信息')
    return
  }

  loading.value = true
  try {
    // 先调用注册接口
    const registerResponse = await axios.post('user/register', {
      username: registerForm.value.username,
      password: registerForm.value.password,
      nickname: registerForm.value.nickname
    })

    if (registerResponse.data.code === 0) {
      const token = registerResponse.data.data
      localStorage.setItem('token', token)

      // 循环调用标签接口
      for (const tag of registerForm.value.tags) {
        await axios.post('/tag/add', {
          tagName: tag,
          tagType: 'taste'
        }, {
          headers: { Authorization: `Bearer ${token}` }
        })
      }

      ElMessage.success('注册成功')
      // 切换到登录 Tab 并清空表单
      activeTab.value = 'login'
      registerForm.value = {
        username: '',
        password: '',
        nickname: '',
        tags: []
      }
    } else {
      ElMessage.error('注册失败')
    }
  } catch (error) {
    ElMessage.error('注册失败，服务器错误')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-wrapper {
  min-height: 100vh;
  background: rgba(255, 182, 193, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

.auth-container {
  display: flex;
  width: 1000px;
  max-width: 100%;
  height: 650px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  background-color: white;
}

.auth-left {
  flex: 1;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff9a9e 50%, #fad0c4 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.auth-left-content {
  text-align: center;
  color: white;
  z-index: 1;
  padding: 2rem;
}

.auth-left h1 {
  font-size: 2.5rem;
  margin-bottom: 1rem;
  font-weight: bold;
}

.auth-left p {
  font-size: 1.1rem;
  margin-bottom: 0.5rem;
}

.auth-left-desc {
  opacity: 0.8;
  margin-bottom: 2rem;
}

.auth-left-images {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.auth-food-image {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  animation: float 3s ease-in-out infinite;
}

.auth-food-image:nth-child(2) {
  animation-delay: 1s;
}

.auth-food-image:nth-child(3) {
  animation-delay: 2s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.auth-right {
  width: 380px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

.auth-card {
  width: 100%;
  border-radius: 12px;
}

.auth-tabs {
  width: 100%;
}

.auth-form h2 {
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
  text-align: center;
  color: #333;
}

.auth-button {
  width: 100%;
  margin-top: 1rem;
  background-color: #ff6b6b !important;
  border-color: #ff6b6b !important;
}

.auth-button:hover {
  background-color: #ff5252 !important;
  border-color: #ff5252 !important;
}

.auth-links {
  display: flex;
  justify-content: center;
  gap: 1rem;
  margin-top: 1rem;
  font-size: 0.9rem;
}

.auth-links a {
  color: #ff6b6b;
  text-decoration: none;
}

.auth-links a:hover {
  text-decoration: underline;
}

.auth-links span {
  color: #999;
}

.auth-tags-title {
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #333;
}

.el-checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.el-checkbox {
  margin-right: 0.5rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .auth-wrapper {
    padding: 1rem;
  }

  .auth-container {
    flex-direction: column;
    height: auto;
  }

  .auth-left {
    height: 200px;
  }

  .auth-right {
    width: 100%;
    padding: 1.5rem;
  }

  .auth-left h1 {
    font-size: 2rem;
  }

  .auth-food-image {
    width: 50px;
    height: 50px;
  }
}
</style>