<template>
  <div class="admin-users">
    <el-card class="users-card">
      <template #header>
        <div class="card-header">
          <h2>用户管理</h2>
        </div>
      </template>

      <!-- 搜索和操作区 -->
      <div class="users-toolbar">
        <el-input
          v-model="searchKeyword"
          placeholder="按用户名或昵称搜索"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>

      <!-- 用户列表 -->
      <div class="users-list">
        <el-table :data="userList" style="width: 100%">
          <el-table-column label="头像" width="80">
            <template #default="scope">
              <el-avatar 
                :size="40" 
                :src="scope.row.avatar || defaultAvatar"
                style="cursor: pointer"
                @click="goToUserProfile(scope.row.id)"
              >
                {{ scope.row.nickname?.[0] || scope.row.username?.[0] || 'U' }}
              </el-avatar>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="用户名" min-width="150" />
          <el-table-column prop="nickname" label="昵称" min-width="150" />
          <el-table-column prop="phone" label="手机号" width="150" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusTagType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="注册时间" width="180">
            <template #default="scope">
              {{ formatDate(scope.row.createdTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button
                :type="scope.row.status === 'active' ? 'danger' : 'success'"
                size="small"
                @click="handleStatusChange(scope.row)"
                :loading="loading"
              >
                {{ scope.row.status === 'active' ? '禁用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()

const searchKeyword = ref('')
const userList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

onMounted(() => {
  fetchUserList()
})

const fetchUserList = async () => {
  loading.value = true
  try {
    const response = await axios.get('/admin/users', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    userList.value = response.data.data.list || []
    total.value = response.data.data.total || 0
  } catch (error) {
    ElMessage.error('获取用户列表失败')
    userList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchUserList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchUserList()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  fetchUserList()
}

const handleStatusChange = async (user) => {
  const newStatus = user.status === 'active' ? 'disabled' : 'active'
  const actionText = newStatus === 'active' ? '启用' : '禁用'
  
  try {
    await ElMessageBox.confirm(
      `确定要${actionText}用户 ${user.username} 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    loading.value = true
    await axios.put(`/admin/users/${user.id}/status`, {
      status: newStatus
    })
    ElMessage.success(`${actionText}成功`)
    fetchUserList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`${actionText}失败`)
    }
  } finally {
    loading.value = false
  }
}

// 跳转到用户个人信息页面
const goToUserProfile = (userId) => {
  router.push(`/admin/users/${userId}/profile`)
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getStatusTagType = (status) => {
  return status === 'active' ? 'success' : 'info'
}

const getStatusText = (status) => {
  return status === 'active' ? '正常' : '禁用'
}
</script>

<style scoped>
.admin-users {
  min-height: 80vh;
}

.users-card {
  width: 100%;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  font-size: 1.5rem;
  font-weight: bold;
  color: #333;
  margin: 0;
}

.users-toolbar {
  margin-bottom: 1rem;
  display: flex;
  justify-content: flex-end;
}

.users-toolbar .el-input {
  width: 300px;
}

.users-list {
  margin-top: 1rem;
}

.pagination {
  margin-top: 2rem;
  display: flex;
  justify-content: flex-end;
}
</style>