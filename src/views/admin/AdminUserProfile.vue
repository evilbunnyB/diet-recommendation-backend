<template>
  <div class="admin-user-profile">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <el-button @click="goBack" icon="ArrowLeft">返回</el-button>
          <h2>用户个人信息</h2>
          <div></div>
        </div>
      </template>

      <!-- 用户基本信息 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="10" animated />
      </div>
      <div v-else-if="userInfo" class="profile-content">
        <!-- 用户信息卡片 -->
        <div class="user-info-section">
          <div class="user-avatar">
            <el-avatar :size="120" :src="userInfo.avatar || defaultAvatar">
              {{ userInfo.nickname?.[0] || userInfo.username?.[0] || 'U' }}
            </el-avatar>
          </div>
          <div class="user-details">
            <h3 class="user-name">{{ userInfo.nickname || userInfo.username }}</h3>
            <p class="user-username">@{{ userInfo.username }}</p>
            <div class="user-stats">
              <div class="stat-item">
                <span class="stat-value">{{ uploadList.length }}</span>
                <span class="stat-label">上传</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ ratingList.length }}</span>
                <span class="stat-label">评分</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ favoriteList.length }}</span>
                <span class="stat-label">收藏</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ userInfo.rejectedCount || 0 }}</span>
                <span class="stat-label">被驳回</span>
              </div>
            </div>
            <div class="user-meta">
              <p><strong>手机号：</strong>{{ userInfo.phone || '未设置' }}</p>
              <p><strong>注册时间：</strong>{{ formatDate(userInfo.createdTime) }}</p>
              <p><strong>状态：</strong>
                <el-tag :type="userInfo.status === 'active' ? 'success' : 'info'">
                  {{ userInfo.status === 'active' ? '正常' : '禁用' }}
                </el-tag>
              </p>
            </div>
          </div>
        </div>

        <!-- Tab 切换 -->
        <el-tabs v-model="activeTab" class="profile-tabs">
          <!-- 我的上传 -->
          <el-tab-pane label="我的上传" name="uploads">
            <div v-if="uploadLoading" class="loading-container">
              <el-skeleton :rows="6" animated />
            </div>
            <div v-else-if="uploadList.length > 0" class="uploads-grid">
              <div v-for="food in uploadList" :key="food.id" class="food-card">
                <img :src="food.imageUrl" :alt="food.name" class="food-image" />
                <div class="food-info">
                  <h4 class="food-name">{{ food.name }}</h4>
                  <el-tag size="small">{{ food.category }}</el-tag>
                  <div class="food-status">
                    <el-tag :type="getStatusTagType(food.status)" size="small">
                      {{ getStatusText(food.status) }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="empty-container">
              <el-empty description="暂无上传" />
            </div>
          </el-tab-pane>

          <!-- 我的评分 -->
          <el-tab-pane label="我的评分" name="ratings">
            <div v-if="ratingsLoading" class="loading-container">
              <el-skeleton :rows="6" animated />
            </div>
            <div v-else-if="ratingList.length > 0" class="ratings-grid">
              <div v-for="rating in ratingList" :key="rating.id" class="rating-card">
                <img :src="rating.foodImage" :alt="rating.foodName" class="rating-image" />
                <div class="rating-info">
                  <h4 class="rating-food-name">{{ rating.foodName }}</h4>
                  <el-tag size="small">{{ rating.category }}</el-tag>
                  <div class="rating-score">
                    <el-rate :model-value="rating.score" disabled show-score />
                  </div>
                  <div class="rating-time">{{ formatDate(rating.createdAt) }}</div>
                </div>
              </div>
            </div>
            <div v-else class="empty-container">
              <el-empty description="暂无评分" />
            </div>
          </el-tab-pane>

          <!-- 我的收藏 -->
          <el-tab-pane label="我的收藏" name="favorites">
            <div v-if="favoritesLoading" class="loading-container">
              <el-skeleton :rows="6" animated />
            </div>
            <div v-else-if="favoriteList.length > 0" class="favorites-grid">
              <div v-for="food in favoriteList" :key="food.id" class="food-card">
                <img :src="food.imageUrl" :alt="food.name" class="food-image" />
                <div class="food-info">
                  <h4 class="food-name">{{ food.name }}</h4>
                  <el-tag size="small">{{ food.category }}</el-tag>
                  <div class="food-rating">
                    <el-rate :model-value="food.rating" disabled show-score />
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="empty-container">
              <el-empty description="暂无收藏" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const userId = route.params.userId
const loading = ref(false)
const userInfo = ref(null)
const activeTab = ref('uploads')

// 列表数据
const uploadList = ref([])
const ratingList = ref([])
const favoriteList = ref([])

// 加载状态
const uploadLoading = ref(false)
const ratingsLoading = ref(false)
const favoritesLoading = ref(false)

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

onMounted(() => {
  fetchUserInfo()
})

// 获取用户信息
const fetchUserInfo = async () => {
  loading.value = true
  try {
    const response = await axios.get(`/admin/users/${userId}`)
    if (response.data.code === 0) {
      userInfo.value = response.data.data
      // 获取用户的上传、评分、收藏数据
      await fetchUserUploads()
      await fetchUserRatings()
      await fetchUserFavorites()
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  } finally {
    loading.value = false
  }
}

// 获取用户上传
const fetchUserUploads = async () => {
  uploadLoading.value = true
  try {
    const response = await axios.get(`/food/user/${userId}`)
    if (response.data.code === 0) {
      uploadList.value = response.data.data.list || []
    }
  } catch (error) {
    console.error('获取用户上传失败:', error)
  } finally {
    uploadLoading.value = false
  }
}

// 获取用户评分
const fetchUserRatings = async () => {
  ratingsLoading.value = true
  try {
    const response = await axios.get(`/rating/user/${userId}`)
    if (response.data.code === 0) {
      ratingList.value = response.data.data.list || []
    }
  } catch (error) {
    console.error('获取用户评分失败:', error)
  } finally {
    ratingsLoading.value = false
  }
}

// 获取用户收藏
const fetchUserFavorites = async () => {
  favoritesLoading.value = true
  try {
    const response = await axios.get(`/favorite/user/${userId}`)
    if (response.data.code === 0) {
      favoriteList.value = response.data.data.list || []
    }
  } catch (error) {
    console.error('获取用户收藏失败:', error)
  } finally {
    favoritesLoading.value = false
  }
}

// 返回
const goBack = () => {
  router.push('/admin/users')
}

// 格式化日期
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

// 获取状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 'approved': return 'success'
    case 'rejected': return 'danger'
    case 'pending': return 'info'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 'approved': return '已通过'
    case 'rejected': return '已驳回'
    case 'pending': return '待审核'
    default: return status
  }
}
</script>

<style scoped>
.admin-user-profile {
  min-height: 80vh;
}

.profile-card {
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

.loading-container {
  padding: 2rem 0;
}

.profile-content {
  padding: 1rem 0;
}

.user-info-section {
  display: flex;
  gap: 2rem;
  padding: 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  margin-bottom: 2rem;
}

.user-avatar {
  flex-shrink: 0;
}

.user-details {
  flex: 1;
}

.user-name {
  font-size: 2rem;
  font-weight: bold;
  margin: 0 0 0.5rem 0;
}

.user-username {
  font-size: 1.2rem;
  opacity: 0.9;
  margin: 0 0 1.5rem 0;
}

.user-stats {
  display: flex;
  gap: 2rem;
  margin-bottom: 1.5rem;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 1.5rem;
  font-weight: bold;
}

.stat-label {
  font-size: 0.9rem;
  opacity: 0.9;
}

.user-meta {
  font-size: 0.95rem;
  opacity: 0.95;
}

.user-meta p {
  margin: 0.5rem 0;
}

.profile-tabs {
  margin-top: 1rem;
}

.uploads-grid,
.ratings-grid,
.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
  padding: 1rem 0;
}

.food-card,
.rating-card {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  background: white;
  border: 1px solid rgba(255, 182, 193, 0.5);
  transition: transform 0.3s;
}

.food-card:hover,
.rating-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.food-image,
.rating-image {
  width: 100%;
  height: 180px;
  object-fit: cover;
}

.food-info,
.rating-info {
  padding: 1rem;
}

.food-name,
.rating-food-name {
  font-size: 1.1rem;
  font-weight: bold;
  color: #333;
  margin: 0 0 0.5rem 0;
}

.food-status,
.food-rating {
  margin-top: 0.5rem;
}

.rating-score {
  margin: 0.5rem 0;
}

.rating-time {
  font-size: 0.85rem;
  color: #999;
  margin-top: auto;
}

.empty-container {
  padding: 3rem 0;
  text-align: center;
}

@media (max-width: 768px) {
  .user-info-section {
    flex-direction: column;
    text-align: center;
  }

  .user-stats {
    justify-content: center;
  }

  .uploads-grid,
  .ratings-grid,
  .favorites-grid {
    grid-template-columns: 1fr;
  }
}
</style>