<template>
  <div class="admin-layout">
    <!-- 顶部栏 -->
    <header class="admin-header">
      <div class="header-left">
        <h1>美食推荐系统后台</h1>
      </div>
      <div class="header-right">
        <span class="admin-name">{{ adminName }}</span>
        <el-button type="danger" @click="handleLogout" plain>
          退出
        </el-button>
      </div>
    </header>

    <!-- 主内容区 -->
    <div class="admin-content">
      <!-- 左侧菜单 -->
      <aside class="admin-sidebar">
        <el-menu
          :default-active="activeMenu"
          class="admin-menu"
          router
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><Monitor /></el-icon>
            <span>数据看板</span>
          </el-menu-item>
          <el-menu-item index="/admin/foods">
            <el-icon><Goods /></el-icon>
            <span>美食审核</span>
          </el-menu-item>
          <el-menu-item index="/admin/food-management">
            <el-icon><Menu /></el-icon>
            <span>美食管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
        </el-menu>
      </aside>

      <!-- 右侧内容 -->
      <main class="admin-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Monitor, Goods, User, ArrowRight, Menu } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

// 从 localStorage 读取管理员信息
const adminInfo = ref(JSON.parse(localStorage.getItem('adminInfo') || '{}'))
const adminName = computed(() => adminInfo.value.username || '管理员')

// 计算当前激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('adminInfo')
  ElMessage.success('退出登录成功')
  router.push('/login')
}

// 页面加载时检查管理员信息
onMounted(() => {
  if (!adminInfo.value.username) {
    ElMessage.warning('请先登录')
    router.push('/login')
  }
})
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
  background: rgba(173, 216, 230, 0.2);
  display: flex;
  flex-direction: column;
}

/* 顶部栏 */
.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
  height: 60px;
  background: linear-gradient(135deg, #64b5f6 0%, #90caf9 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.admin-header h1 {
  font-size: 1.25rem;
  font-weight: bold;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.admin-name {
  font-size: 1rem;
  font-weight: 500;
}

/* 主内容区 */
.admin-content {
  flex: 1;
  display: flex;
  height: calc(100vh - 60px);
}

/* 左侧菜单 */
.admin-sidebar {
  width: 200px;
  background-color: white;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.08);
  flex-shrink: 0;
}

.admin-menu {
  height: 100%;
  border-right: none;
}

.admin-menu .el-menu-item {
  height: 56px;
  line-height: 56px;
  font-size: 1rem;
}

.admin-menu .el-menu-item.is-active {
  background-color: #e3f2fd;
  color: #1976d2;
}

/* 右侧内容 */
.admin-main {
  flex: 1;
  padding: 2rem;
  overflow-y: auto;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-content {
    flex-direction: column;
  }

  .admin-sidebar {
    width: 100%;
    height: auto;
  }

  .admin-menu {
    display: flex;
    flex-wrap: nowrap;
    overflow-x: auto;
  }

  .admin-menu .el-menu-item {
    white-space: nowrap;
    flex-shrink: 0;
  }

  .admin-main {
    padding: 1rem;
  }
}
</style>