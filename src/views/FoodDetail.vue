<template>
  <div class="food-detail-container">
    <!-- 顶部导航栏 -->
    <header class="detail-header">
      <div class="header-left">
        <el-button @click="goBack" icon="ArrowLeft">返回</el-button>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="goToHome">首页</el-button>
      </div>
    </header>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
      <!-- 美食详情内容 -->
    <div v-if="foodDetail" class="detail-content">

    <!-- 管理员审核操作（待审核或已驳回状态） -->
    <div v-if="isAdmin && foodDetail && (foodDetail.status === 'pending' || foodDetail.status === 'rejected')" class="admin-review-section">
      <el-card class="review-card">
        <template #header>
          <div class="review-header">
            <span>{{ foodDetail.status === 'pending' ? '管理员审核' : '审核管理' }}</span>
          </div>
        </template>
        
        <!-- 已驳回状态显示原驳回原因 -->
        <div v-if="foodDetail.status === 'rejected'" class="current-reject-reason">
          <div class="reason-label">当前驳回原因：</div>
          <div class="reason-content">{{ foodDetail.rejectReason }}</div>
        </div>
        
        <!-- 修改驳回原因输入框 -->
        <div class="reject-reason-input">
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            rows="3"
            :placeholder="foodDetail.status === 'pending' ? '请输入驳回原因（选填）' : '请输入新的驳回原因'"
          />
        </div>
        
        <div class="review-actions">
          <el-button type="primary" size="large" @click="handleApprove">
            审核通过
          </el-button>
          <el-button type="danger" size="large" @click="handleReject">
            {{ foodDetail.status === 'pending' ? '驳回' : '更新驳回' }}
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 用户看到的驳回提示（仅非管理员） -->
    <div v-if="!isAdmin && foodDetail && foodDetail.status === 'rejected'" class="reject-card">
      <div class="reject-top">
        <div class="reject-icon">
          <el-icon><WarningFilled /></el-icon>
        </div>
        <div class="reject-content">
          <div class="reject-title">审核未通过</div>
          <div class="reject-reason">驳回原因：{{ foodDetail.rejectReason }}</div>
        </div>
      </div>
      <el-button type="primary" size="default" @click="goToEdit" class="reject-button">编辑修改</el-button>
    </div>

  
      <!-- 左侧美食信息 -->
      <div class="detail-main" :class="{ 'full-width': foodDetail.status === 'rejected' }">
        <!-- 图片展示 -->
        <div class="food-image-section">
          <img :src="foodDetail.imageUrl" :alt="foodDetail.name" class="food-main-image" />
        </div>

        <!-- 基本信息 -->
        <div class="food-info-section">
          <div class="food-title-section">
            <h1 class="food-title">{{ foodDetail.name }}</h1>
            <div v-if="foodDetail.status === 'approved'" class="food-stats">
              <span class="stat-item">
              <el-rate :model-value="foodDetail.rating" disabled show-score />
              </span>
              <span class="stat-item">
                <i class="StarFilled" />
                {{ foodDetail.favoriteCount || 0 }} 人收藏
              </span>
            </div>
          </div>
          <div class="food-meta">
            <el-tag>{{ foodDetail.category }}</el-tag>
            <el-tag v-for="tag in foodDetail.tags" :key="tag" type="info" class="food-tag">
              {{ tag }}
            </el-tag>
          </div>
          <div class="food-description">
            <h3>简介</h3>
            <p>{{ foodDetail.description }}</p>
          </div>
        </div>

        <!-- 食材列表 -->
        <div class="food-ingredients-section">
          <h3>食材准备</h3>
          <div class="ingredients-content">
            {{ foodDetail.ingredients }}
          </div>
        </div>

        <!-- 制作步骤 -->
        <div class="food-steps-section">
          <h3>制作步骤</h3>
              <div class="steps-content">
              <div v-for="(step, index) in foodDetail.steps" :key="index" class="step-item">
              <div class="step-text"> {{ step }}</div>
             </div>
            </div>
        </div>

        <!-- 小贴士 -->
        <div v-if="foodDetail.tips" class="food-tips-section">
          <h3>小贴士</h3>
          <div class="tips-content">
            <p>{{ foodDetail.tips }}</p>
          </div>
        </div>
      </div>

      <!-- 右侧操作和评论 -->
      <aside class="detail-sidebar" v-if="foodDetail.status === 'approved'">
        <!-- 用户操作卡片 -->
        <div class="action-card">
          <div class="action-buttons">
            <div class="action-item">
              <el-button 
                :type="isFavorite ? 'danger' : 'default'" 
                @click="toggleFavorite"
                :icon="isFavorite ? 'HeartFilled' : 'Heart'"
                circle
              />
              <span>{{ isFavorite ? '已收藏' : '收藏' }}</span>
            </div>
            <div class="action-item">
              <el-button 
                :type="isLiked ? 'primary' : 'default'" 
                @click="toggleLike"
                :icon="isLiked ? 'LikeFilled' : 'Like'"
                circle
              />
              <span>{{ isLiked ? '已点赞' : '点赞' }}</span>
            </div>
          </div>
          <div class="rating-section">
            <h4>我的评分</h4>
            <el-rate v-model="userRating" @change="handleRatingChange" />
          </div>
        </div>

        <!-- 评论区域 -->
        <div class="comment-card">
          <h3>评论 ({{ commentList.length }})</h3>
          
          <!-- 发表评论 -->
          <div class="comment-form">
            <el-input
              v-model="commentContent"
              type="textarea"
              :rows="3"
              placeholder="请输入评论内容..."
            />
            <el-button type="primary" @click="submitComment" :loading="commentLoading">
             发表评论
            </el-button>
          </div>

          <!-- 评论列表 -->
          <div class="comment-list">
            <div v-for="comment in commentList" :key="comment.id" class="comment-item">
              <div class="comment-header">
                <img :src="comment.avatar" alt="用户头像" class="comment-avatar" />
                <div class="comment-info">
                  <span class="comment-username">{{ comment.username }}</span>
                  <span class="comment-time">{{ formatTime(comment.createdTime) }}</span>
                </div>
              </div>
              <div class="comment-content">
                {{ comment.content }}
              </div>
            </div>
            <div v-if="commentList.length === 0" class="no-comment">
              暂无评论，快来抢沙发吧！
            </div>
          </div>
        </div>
      </aside>
    </div>

    <!-- 错误状态 -->
    <div v-else class="error-container">
      <el-result
        icon="error"
        title="加载失败"
        sub-title="抱歉，无法获取美食详情"
      >
        <template #extra>
          <el-button type="primary" @click="fetchFoodDetail">重试</el-button>
        </template>
      </el-result>
    </div>

    <!-- 管理员驳回对话框 -->
    <el-dialog
      v-model="rejectDialogVisible"
      title="驳回原因"
      width="500px"
    >
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="驳回原因">
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            rows="4"
            placeholder="请输入驳回原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleReject">
            确认驳回
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { WarningFilled, StarFilled } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const foodDetail = ref(null)
const isFavorite = ref(false)
const isLiked = ref(false)
const userRating = ref(0)
const commentContent = ref('')
const commentLoading = ref(false)
const commentList = ref([])

// 管理员相关
const isAdmin = ref(false)
const rejectDialogVisible = ref(false)
const rejectForm = ref({ rejectReason: '' })

const foodId = route.params.id

// onMounted 是 Vue 的生命周期钩子，当用户进入美食详情页时，这4个函数会自动执行，一次性把页面需要的数据都加载好。
onMounted(() => {
  // 检查是否为管理员
  const adminInfo = localStorage.getItem('adminInfo')
  isAdmin.value = !!adminInfo
  
  fetchFoodDetail()
  fetchCommentList()
  checkFavoriteStatus()
  checkLikeStatus()
   fetchUserRating()
})

const fetchUserRating = async () => {
  const response = await axios.get(`/rating/my/${foodId}`)
  if (response.data.code === 0) {
    userRating.value = response.data.data || 0  // 显示之前评的分
  }
}

const fetchFoodDetail = async () => {
  loading.value = true
  try {
    const response = await axios.get(`/food/${foodId}`)
    if (response.data.code === 0) {
      const data = response.data.data
      // 处理 steps 字段：从字符串转换为数组
      data.steps = data.steps.match(/\d+\.[^。]+/g) || []
      // 处理 tags 字段：从字符串转换为数组
      data.tags = data.tags ? data.tags.split(',') : []
      foodDetail.value = data
    } else {
      ElMessage.error('获取美食详情失败')
    }
  } catch (error) {
    console.error('获取美食详情失败:', error)
    ElMessage.error('获取美食详情失败')
  } finally {
    loading.value = false
  }
}

const fetchCommentList = async () => {
  try {
    const response = await axios.get(`/comment/list/${foodId}`)
    if (response.data.code === 0) {
      commentList.value = response.data.data.list || []
    }
  } catch (error) {
    console.error('获取评论列表失败:', error)
  }
}

const checkFavoriteStatus = async () => {
  try {
    const response = await axios.get(`/favorite/check/${foodId}`)
    isFavorite.value = response.data.data
  } catch (error) {
    console.error('检查收藏状态失败:', error)
  }
}

const checkLikeStatus = async () => {
  try {
    const response = await axios.get(`/like/check/${foodId}`)
    isLiked.value = response.data.data
  } catch (error) {
    console.error('检查点赞状态失败:', error)
  }
}

const toggleFavorite = async () => {
  try {
    if (isFavorite.value) {
      await axios.delete(`/favorite/remove/${foodId}`)
      isFavorite.value = false
      ElMessage.success('取消收藏成功')
    } else {
      await axios.post('/favorite/add', { foodId: foodId })
      isFavorite.value = true
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    ElMessage.error(isFavorite.value ? '收藏失败' : '取消收藏失败')
  }
}

const toggleLike = async () => {
  try {
    if (isLiked.value) {
      await axios.delete(`/like/remove/${foodId}`)
      isLiked.value = false
      ElMessage.success('取消点赞成功')
    } else {
      await axios.post('/like/add', { foodId: foodId })
      isLiked.value = true
      ElMessage.success('点赞成功')
    }
  } catch (error) {
    ElMessage.error(isLiked.value ? '点赞失败' : '取消点赞失败')
  }
}

const handleRatingChange = async (value) => {
  try {
    await axios.post('/rating/add', { foodId: foodId, score: value })
    ElMessage.success('评分成功')
  } catch (error) {
    ElMessage.error('评分失败')
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  commentLoading.value = true
  try {
    await axios.post('/comment/add', {
      foodId: foodId,
      content: commentContent.value
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    await fetchCommentList()
  } catch (error) {
    ElMessage.error('评论失败')
  } finally {
    commentLoading.value = false
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString()
}

const goBack = () => {
  router.back()
}

const goToHome = () => {
  router.push('/home')
}

const goToEdit = () => {
  router.push(`/edit-food/${foodId}`)
}

// 管理员审核操作
const handleApprove = async () => {
  try {
    const response = await axios.put(`/food/${foodId}/approve`)
    if (response.data.code === 0) {
      ElMessage.success('审核通过成功')
      // 刷新页面或跳转到审核列表
      fetchFoodDetail()
    } else {
      ElMessage.error('审核通过失败')
    }
  } catch (error) {
    ElMessage.error('审核通过失败')
  }
}

const showRejectDialog = () => {
  rejectForm.value = { rejectReason: '' }
  rejectDialogVisible.value = true
}

const handleReject = async () => {
  if (!rejectForm.value.rejectReason.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }

  try {
    const response = await axios.put(`/food/${foodId}/reject`, { 
      rejectReason: rejectForm.value.rejectReason 
    })
    if (response.data.code === 0) {
      ElMessage.success('审核驳回成功')
      rejectDialogVisible.value = false
      // 刷新页面或跳转到审核列表
      fetchFoodDetail()
    } else {
      ElMessage.error('审核驳回失败')
    }
  } catch (error) {
    ElMessage.error('审核驳回失败')
  }
}
</script>

<style scoped>
.food-detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 2rem;
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.loading-container {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

.reject-card {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  background: linear-gradient(135deg, #fff5f5 0%, #fff0f0 100%);
  border: 1px solid #fbc4c4;
  border-radius: 12px;
  padding: 16px 24px;
  margin-bottom: 20px;
}

.reject-top {
  display: flex;
  align-items: center;
}

.reject-icon {
  font-size: 24px;
  color: #f56c6c;
}

.reject-content {
  flex: 1;
  margin-left: 16px;
}

.reject-title {
  font-size: 16px;
  font-weight: bold;
  color: #f56c6c;
  margin-bottom: 4px;
}

.reject-reason {
  font-size: 14px;
  color: #666;
}

.reject-button {
  margin-top: 12px;
  align-self: flex-end;
}

/* 管理员审核操作 */
.admin-review-section {
  margin: 1.5rem 0;
}

.review-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.current-reject-reason {
  background: #fff5f5;
  border: 1px solid #fbc4c4;
  border-radius: 8px;
  padding: 1rem;
  margin-bottom: 1rem;
}

.reason-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 0.5rem;
}

.reason-content {
  font-size: 16px;
  color: #f56c6c;
  font-weight: 500;
}

.reject-reason-input {
  margin-bottom: 1.5rem;
}

.review-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  padding: 1rem 0 0.5rem;
}

.review-actions .el-button {
  min-width: 120px;
}

.detail-content {
  display: flex;
  gap: 2rem;
  padding: 2rem;
  max-width: 1400px;
  margin: 0 auto;
}

.detail-main {
  flex: 1;
  background-color: white;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.detail-main.full-width {
  width: 100%;
}

.food-image-section {
  margin-bottom: 1.5rem;
}

.food-main-image {
  width: 100%;
  max-height: 400px;
  object-fit: cover;
  border-radius: 12px;
}

.food-info-section {
  margin-bottom: 2rem;
}

.food-title-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
}

.food-stats {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #666;
}

.food-title {
  font-size: 2rem;
  margin-bottom: 1rem;
  color: #333;
}

.food-meta {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
  margin-bottom: 1rem;
}

.food-tag {
  margin-right: 0.5rem;
}

.food-description h3,
.food-ingredients-section h3,
.food-steps-section h3,
.food-tips-section h3 {
  font-size: 1.2rem;
  margin-bottom: 1rem;
  color: #333;
  border-left: 4px solid #ff6b6b;
  padding-left: 0.75rem;
}

.food-description p {
  color: #666;
  line-height: 1.8;
}

.food-ingredients-section {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.ingredients-content {
  color: #666;
  line-height: 1.8;
  white-space: pre-wrap;
}

.food-steps-section {
  margin-bottom: 2rem;
}

.steps-content {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.step-item {
  display: flex;
  gap: 1rem;
  align-items: flex-start;
}

.step-number {
  width: 32px;
  height: 32px;
  background-color: #ff6b6b;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  flex-shrink: 0;
}

.step-text {
  flex: 1;
  color: #666;
  line-height: 1.8;
  padding-top: 4px;
}

.food-tips-section {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background-color: #fff9e6;
  border-radius: 8px;
  border: 1px solid #ffe58f;
}

.tips-content {
  color: #666;
  line-height: 1.8;
}

.detail-sidebar {
  width: 350px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.action-card,
.comment-card {
  background-color: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.action-card h3,
.comment-card h3 {
  font-size: 1.1rem;
  margin-bottom: 1rem;
  color: #333;
}

.action-buttons {
  display: flex;
  gap: 2rem;
  margin-bottom: 1.5rem;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.action-item span {
  font-size: 0.9rem;
  color: #666;
}

.rating-section h4 {
  font-size: 0.9rem;
  margin-bottom: 0.5rem;
  color: #666;
}

.comment-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.comment-item {
  padding: 1rem;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.5rem;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.comment-info {
  display: flex;
  flex-direction: column;
}

.comment-username {
  font-weight: bold;
  font-size: 0.9rem;
  color: #333;
}

.comment-time {
  font-size: 0.8rem;
  color: #999;
}

.comment-content {
  color: #666;
  line-height: 1.6;
  margin-left: 42px;
}

.no-comment {
  text-align: center;
  color: #999;
  padding: 2rem;
}

.error-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}

@media (max-width: 992px) {
  .detail-content {
    flex-direction: column;
  }
  
  .detail-sidebar {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .detail-header {
    padding: 1rem;
  }
  
  .detail-content {
    padding: 1rem;
  }
  
  .detail-main {
    padding: 1rem;
  }
  
  .food-title {
    font-size: 1.5rem;
  }
}
</style>