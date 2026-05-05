<template>
  <div class="profile-container">
    <!-- 顶部导航栏 -->
    <header class="profile-header">
      <div class="header-left">
        <el-button @click="goBack" icon="ArrowLeft">返回</el-button>
      </div>
      <div class="header-title">个人中心</div>
      <div class="header-right">
        <el-button type="primary" @click="goToHome">首页</el-button>
      </div>
    </header>

    <!-- 个人中心内容 -->
    <div class="profile-content">
      <!-- 左侧用户信息 -->
      <aside class="profile-sidebar">
        <div class="user-info-card">
          <div class="user-avatar" style="position: relative;">
            <el-avatar :size="100" :src="userInfo.avatar || defaultAvatar">
              {{ userInfo.nickname?.[0] || 'U' }}
            </el-avatar>
            <div class="avatar-mask" @click="handleAvatarUpload">
              <span>更换头像</span>
            </div>
          </div>
          <input type="file" ref="avatarInput" style="display: none" accept="image/jpeg,image/png,image/gif" @change="uploadAvatar" />
          <div class="user-details">
            <h3 class="user-nickname">{{ userInfo.nickname || '未设置昵称' }}</h3>
            <p class="user-username">@{{ userInfo.username || '用户名' }}</p>
          </div>
        </div>
      </aside>

      <!-- 右侧内容区域 -->
      <main class="profile-main">
        <el-tabs v-model="activeTab" class="profile-tabs">
          <!-- 个人信息 Tab -->
          <el-tab-pane label="个人信息" name="info">
            <el-card class="info-card">
              <template #header>
                <div class="card-header">
                  <span>基本信息</span>
                  <el-button type="primary" @click="toggleEdit" size="small">
                    {{ isEditing ? '取消' : '编辑' }}
                  </el-button>
                </div>
              </template>

              <!-- 非编辑状态：文本展示 -->
              <div v-if="!isEditing" class="info-display">
                <div class="info-item">
                  <span class="info-label">昵称:</span>
                  <span class="info-value">{{ userForm.nickname || '未设置' }}</span>
                </div>
                <div class="info-divider"></div>
                <div class="info-item">
                  <span class="info-label">用户名:</span>
                  <span class="info-value">{{ userForm.username || '未设置' }}</span>
                </div>
                <div class="info-divider"></div>
                <div class="info-item">
                  <span class="info-label">手机号:</span>
                  <span class="info-value">{{ userForm.phone || '未设置' }}</span>
                </div>
                <div class="info-divider"></div>
                <div class="info-item">
                  <span class="info-label">性别:</span>
                  <span class="info-value">{{ getGenderText(userForm.gender) }}</span>
                </div>
                <div class="info-divider"></div>
                <div class="info-item">
                  <span class="info-label">生日:</span>
                  <span class="info-value">{{ userForm.birthday ? formatDate(userForm.birthday) : '未设置' }}</span>
                </div>
              </div>

              <!-- 编辑状态：表单展示 -->
              <el-form v-else :model="userForm" :rules="infoRules" ref="infoFormRef" label-width="100px">
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="userForm.nickname" />
                </el-form-item>
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="userForm.username" disabled />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="userForm.phone" />
                </el-form-item>
                <el-form-item label="性别" prop="gender">
                  <el-select v-model="userForm.gender" placeholder="请选择性别">
                    <el-option label="男" value="male" />
                    <el-option label="女" value="female" />
                    <el-option label="保密" value="secret" />
                  </el-select>
                </el-form-item>
                <el-form-item label="生日" prop="birthday">
                  <el-date-picker
                    v-model="userForm.birthday"
                    type="date"
                    placeholder="请选择生日"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="saveUserInfo" :loading="infoLoading">
                    保存
                  </el-button>
                </el-form-item>
              </el-form>
            </el-card>

            <!-- 兴趣标签管理 -->
            <el-card class="tags-card" style="margin-top: 1.5rem;">
              <template #header>
                <div class="card-header">
                  <span>兴趣标签</span>
                </div>
              </template>

              <div class="tags-content">
                <div class="current-tags">
                  <el-tag
                    v-for="tag in userTags"
                    :key="tag.id"
                    closable
                    @close="removeTag(tag.id)"
                  >
                    {{ tag.tagName }}
                  </el-tag>
                  <div v-if="userTags.length === 0" class="no-tags">
                    暂无标签，点击下方添加
                  </div>
                </div>

                <div class="add-tag-section">
                  <el-select v-model="newTag" placeholder="选择标签">
                    <el-option
                      v-for="tag in availableTags"
                      :key="tag.value"
                      :label="tag.label"
                      :value="tag.value"
                    />
                  </el-select>
                  <el-button type="primary" @click="addTag" :loading="tagLoading">
                    添加
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-tab-pane>

          <!-- 我的收藏 Tab -->
          <el-tab-pane label="我的收藏" name="favorites">
            <el-card class="favorites-card">
              <template #header>
                <div class="card-header">
                  <span>收藏的美食</span>
                </div>
              </template>

              <div v-if="favoritesLoading" class="loading-container">
                <el-skeleton :rows="6" animated />
              </div>
              <div v-else-if="favoriteList.length > 0" class="favorites-grid">
                <div v-for="food in favoriteList" :key="food.id" class="food-card">
                  <el-card :body-style="{ padding: '0' }" @click="goToFoodDetail(food.id)">
                    <img :src="food.imageUrl" :alt="food.name" class="food-image" />
                    <div class="food-info">
                      <h4 class="food-name">{{ food.name }}</h4>
                      <el-tag size="small">{{ food.category }}</el-tag>
                    </div>
                  </el-card>
                  <el-button
                    type="danger"
                    size="small"
                    @click.stop="removeFavorite(food.id)"
                  >
                    取消收藏
                  </el-button>
                </div>
              </div>
              <div v-else class="empty-container">
                <el-result
                  icon="warning"
                  title="暂无收藏"
                  sub-title="您还没有收藏任何美食"
                >
                  <template #extra>
                    <el-button type="primary" @click="goToHome">去浏览</el-button>
                  </template>
                </el-result>
              </div>

              <!-- 分页 -->
              <div v-if="favoriteList.length > 0" class="pagination">
                <el-pagination
                  v-model:current-page="favoritePage"
                  v-model:page-size="favoriteSize"
                  :page-sizes="[9, 18, 27]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="favoriteTotal"
                  @size-change="handleFavoriteSizeChange"
                  @current-change="handleFavoritePageChange"
                />
              </div>
            </el-card>
          </el-tab-pane>

          <!-- 我的上传 Tab -->
          <el-tab-pane label="我的上传" name="uploads">
            <el-card class="uploads-card">
              <template #header>
                <div class="card-header">
                  <span>上传的美食</span>
                </div>
              </template>

              <!-- 状态筛选 Tab -->
              <el-tabs v-model="uploadStatus" @tab-change="handleUploadStatusChange" style="margin-bottom: 1rem;">
                <el-tab-pane label="待审核" name="pending" />
                <el-tab-pane label="已通过" name="approved" />
                <el-tab-pane label="已驳回" name="rejected" />
              </el-tabs>

              <div v-if="uploadsLoading" class="loading-container">
                <el-skeleton :rows="6" animated />
              </div>
              <div v-else-if="uploadList.length > 0" class="uploads-grid">
                <div v-for="food in uploadList" :key="food.id" class="food-card">
                  <el-card :body-style="{ padding: '0' }" @click="goToFoodDetail(food.id)">
                    <div class="status-badge" :class="`status-${food.status}`">
                      {{ getStatusText(food.status) }}
                    </div>
                    <img :src="food.imageUrl" :alt="food.name" class="food-image" />
                    <div class="food-info">
                      <h4 class="food-name">{{ food.name }}</h4>
                      <el-tag size="small">{{ food.category }}</el-tag>
                    </div>
                  </el-card>
                </div>
              </div>
              <div v-else class="empty-container">
                <el-result
                  icon="warning"
                  title="暂无上传"
                  sub-title="您还没有上传任何美食"
                >
                  <template #extra>
                    <el-button type="primary" @click="goToPublish">去发布</el-button>
                  </template>
                </el-result>
              </div>

              <!-- 分页 -->
              <div v-if="uploadList.length > 0" class="pagination">
                <el-pagination
                  v-model:current-page="uploadPage"
                  v-model:page-size="uploadSize"
                  :page-sizes="[9, 18, 27]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="uploadTotal"
                  @size-change="handleUploadSizeChange"
                  @current-change="handleUploadPageChange"
                />
              </div>
            </el-card>
          </el-tab-pane>

          <!-- 我的评分 Tab -->
          <el-tab-pane label="我的评分" name="ratings">
            <el-card class="ratings-card">
              <template #header>
                <div class="card-header">
                  <span>我的评分</span>
                </div>
              </template>

              <div v-if="ratingsLoading" class="loading-container">
                <el-skeleton :rows="6" animated />
              </div>
              <div v-else-if="ratingList.length > 0" class="ratings-grid">
                <div v-for="rating in ratingList" :key="rating.id" class="rating-card">
                  <el-card :body-style="{ padding: '1rem' }">
                    <div class="rating-content">
                      <div class="rating-image" @click="goToFoodDetail(rating.foodId)">
                        <img :src="rating.foodImage" :alt="rating.foodName" />
                      </div>
                      <div class="rating-info">
                        <h4 class="rating-food-name" @click="goToFoodDetail(rating.foodId)">{{ rating.foodName }}</h4>
                        <el-tag size="small">{{ rating.category }}</el-tag>
                        <div class="rating-score">
                          <el-rate :model-value="rating.score" disabled show-score />
                        </div>
                        <div class="rating-time">{{ formatDate(rating.createdAt) }}</div>
                      </div>
                    </div>
                    <div class="rating-actions">
                      <el-button type="primary" size="small" @click="goToFoodDetail(rating.foodId)">
                        修改评分
                      </el-button>
                      <el-button type="danger" size="small" @click="confirmDeleteRating(rating.ratingId)">
                        删除
                      </el-button>
                    </div>
                  </el-card>
                </div>
              </div>
              <div v-else class="empty-container">
                <el-result
                  icon="warning"
                  title="暂无评分"
                  sub-title="您还没有对任何美食进行评分"
                >
                  <template #extra>
                    <el-button type="primary" @click="goToHome">去逛逛</el-button>
                  </template>
                </el-result>
              </div>

              <!-- 分页 -->
              <div v-if="ratingList.length > 0" class="pagination">
                <el-pagination
                  v-model:current-page="ratingPage"
                  v-model:page-size="ratingSize"
                  :page-sizes="[6, 12, 18]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="ratingTotal"
                  @size-change="handleRatingSizeChange"
                  @current-change="handleRatingPageChange"
                />
              </div>
            </el-card>
          </el-tab-pane>

          <!-- 我的评论 Tab -->
          <el-tab-pane label="我的评论" name="comments">
            <el-card class="comments-card">
              <template #header>
                <div class="card-header">
                  <span>我的评论</span>
                </div>
              </template>

              <div v-if="commentsLoading" class="loading-container">
                <el-skeleton :rows="6" animated />
              </div>
              <div v-else-if="commentList.length > 0" class="comments-list">
                <el-table :data="commentList" style="width: 100%">
                  <el-table-column label="美食" min-width="300">
                    <template #default="scope">
                      <div class="comment-food" @click="goToFoodDetail(scope.row.foodId)">
                        <img :src="scope.row.foodImage" :alt="scope.row.foodName" class="comment-food-image" />
                        <span class="comment-food-name">{{ scope.row.foodName }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column label="评论内容" min-width="400">
                    <template #default="scope">
                      <div class="comment-content">{{ scope.row.content }}</div>
                    </template>
                  </el-table-column>
                  <el-table-column label="评论时间" width="180">
                    <template #default="scope">
                      {{ formatDate(scope.row.createdTime) }}
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120">
                    <template #default="scope">
                      <el-button type="danger" size="small" @click="confirmDeleteComment(scope.row.commentId)">
                        删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
              <div v-else class="empty-container">
                <el-result
                  icon="warning"
                  title="暂无评论"
                  sub-title="您还没有对任何美食进行评论"
                >
                  <template #extra>
                    <el-button type="primary" @click="goToHome">去逛逛</el-button>
                  </template>
                </el-result>
              </div>

              <!-- 分页 -->
              <div v-if="commentList.length > 0" class="pagination">
                <el-pagination
                  v-model:current-page="commentPage"
                  v-model:page-size="commentSize"
                  :page-sizes="[10, 20, 30]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="commentTotal"
                  @size-change="handleCommentSizeChange"
                  @current-change="handleCommentPageChange"
                />
              </div>
            </el-card>
          </el-tab-pane>
        </el-tabs>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const activeTab = ref('info')

// 头像相关
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const avatarInput = ref(null)
const avatarUploading = ref(false)

// 用户信息
const userInfo = ref({})
const userForm = reactive({
  nickname: '',
  username: '',
  phone: '',
  gender: '',
  birthday: ''
})
const isEditing = ref(false)
const infoLoading = ref(false)
const infoFormRef = ref(null)

// 标签管理
const userTags = ref([])
const availableTags = [
  { label: '川菜', value: '川菜' },
  { label: '粤菜', value: '粤菜' },
  { label: '湘菜', value: '湘菜' },
  { label: '鲁菜', value: '鲁菜' },
  { label: '西餐', value: '西餐' },
  { label: '日料', value: '日料' },
  { label: '烧烤', value: '烧烤' },
  { label: '甜品', value: '甜品' },
  { label: '辣', value: '辣' },
  { label: '甜', value: '甜' },
  { label: '酸', value: '酸' },
  { label: '清淡', value: '清淡' },
  { label: '咸香', value: '咸香' },
  { label: '肉类', value: '肉类' },
  { label: '素食', value: '素食' },
  { label: '海鲜', value: '海鲜' }
]
const newTag = ref('')
const tagLoading = ref(false)

// 收藏列表
const favoriteList = ref([])
const favoriteLoading = ref(false)
const favoritePage = ref(1)
const favoriteSize = ref(9)
const favoriteTotal = ref(0)

// 上传列表
const uploadList = ref([])
const uploadsLoading = ref(false)
const uploadPage = ref(1)
const uploadSize = ref(9)
const uploadTotal = ref(0)
const uploadStatus = ref('pending')

// 评分列表
const ratingList = ref([])
const ratingsLoading = ref(false)
const ratingPage = ref(1)
const ratingSize = ref(6)
const ratingTotal = ref(0)

// 评论列表
const commentList = ref([])
const commentsLoading = ref(false)
const commentPage = ref(1)
const commentSize = ref(10)
const commentTotal = ref(0)

// 表单验证规则
const infoRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度应在 2-20 个字符之间', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

onMounted(() => {
  fetchUserInfo()
  fetchUserTags()
  fetchFavorites()
  fetchUploads()
})

// 切换 Tab 时加载对应数据
watch(activeTab, (newTab) => {
  if (newTab === 'favorites' && favoriteList.value.length === 0) {
    fetchFavorites()
  } else if (newTab === 'uploads' && uploadList.value.length === 0) {
    fetchUploads()
  } else if (newTab === 'ratings' && ratingList.value.length === 0) {
    fetchRatings()
  } else if (newTab === 'comments' && commentList.value.length === 0) {
    fetchComments()
  }
})

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const response = await axios.get('/user/me')
    if (response.data.code === 0) {
      userInfo.value = response.data.data
      // 填充表单
      userForm.nickname = userInfo.value.nickname || ''
      userForm.username = userInfo.value.username || ''
      userForm.phone = userInfo.value.phone || ''
      userForm.gender = userInfo.value.gender || ''
      userForm.birthday = userInfo.value.birthday ? new Date(userInfo.value.birthday) : ''
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

// 保存用户信息
const saveUserInfo = async () => {
  if (!infoFormRef.value) return
  
  await infoFormRef.value.validate(async (valid) => {
    if (valid) {
      infoLoading.value = true
      try {
        const response = await axios.put('/user/profile', userForm)
        if (response.data.code === 0) {
          ElMessage.success('保存成功')
          isEditing.value = false
          await fetchUserInfo()
        } else {
          ElMessage.error('保存失败')
        }
      } catch (error) {
        console.error('保存用户信息失败:', error)
        ElMessage.error('保存失败')
      } finally {
        infoLoading.value = false
      }
    }
  })
}

// 切换编辑状态
const toggleEdit = () => {
  isEditing.value = !isEditing.value
  if (!isEditing.value) {
    // 取消编辑，恢复原数据
    userForm.nickname = userInfo.value.nickname || ''
    userForm.phone = userInfo.value.phone || ''
    userForm.gender = userInfo.value.gender || ''
    userForm.birthday = userInfo.value.birthday ? new Date(userInfo.value.birthday) : ''
  }
}

// 获取用户标签
const fetchUserTags = async () => {
  try {
    const response = await axios.get('/tag/list')
    if (response.data.code === 0) {
      userTags.value = response.data.data || []
    }
  } catch (error) {
    console.error('获取标签失败:', error)
  }
}

// 添加标签
const addTag = async () => {
  if (!newTag.value) {
    ElMessage.warning('请选择标签')
    return
  }
  
  // 根据标签内容判断 tagType
  let tagType = 'taste'
  const cuisineTags = ['川菜', '粤菜', '湘菜', '鲁菜','西餐', '日料', '烧烤', '甜品']
  if (cuisineTags.includes(newTag.value)) {
    tagType = 'cuisine'
  }
  
  tagLoading.value = true
  try {
    const response = await axios.post('/tag/add', {
      tagName: newTag.value,
      tagType: tagType
    })
    if (response.data.code === 0) {
      ElMessage.success('添加标签成功')
      newTag.value = ''
      await fetchUserTags()
    } else {
      ElMessage.error('添加标签失败')
    }
  } catch (error) {
    console.error('添加标签失败:', error)
    ElMessage.error('添加标签失败')
  } finally {
    tagLoading.value = false
  }
}

// 删除标签
const removeTag = async (tagId) => {
  try {
    const response = await axios.delete(`/tag/${tagId}`)
    if (response.data.code === 0) {
      ElMessage.success('删除标签成功')
      await fetchUserTags()
    } else {
      ElMessage.error('删除标签失败')
    }
  } catch (error) {
    console.error('删除标签失败:', error)
    ElMessage.error('删除标签失败')
  }
}

// 获取收藏列表
const fetchFavorites = async () => {
  favoriteLoading.value = true
  try {
    const response = await axios.get(`/favorite/list?page=${favoritePage.value}&size=${favoriteSize.value}`)
    if (response.data.code === 0) {
      favoriteList.value = response.data.data.list || []
      favoriteTotal.value = response.data.data.total || 0
    }
  } catch (error) {
    console.error('获取收藏列表失败:', error)
  } finally {
    favoriteLoading.value = false
  }
}

// 取消收藏
const removeFavorite = async (foodId) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await axios.delete(`/favorite/remove/${foodId}`)
    if (response.data.code === 0) {
      ElMessage.success('取消收藏成功')
      await fetchFavorites()
    } else {
      ElMessage.error('取消收藏失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消收藏失败:', error)
      ElMessage.error('取消收藏失败')
    }
  }
}

// 处理收藏分页
const handleFavoriteSizeChange = (size) => {
  favoriteSize.value = size
  favoritePage.value = 1
  fetchFavorites()
}

const handleFavoritePageChange = (page) => {
  favoritePage.value = page
  fetchFavorites()
}

// 获取上传列表
const fetchUploads = async () => {
  uploadsLoading.value = true
  try {
    const params = {
      page: uploadPage.value,
      pageSize: uploadSize.value,
      status: uploadStatus.value
    }
    const response = await axios.get('/food/user', { params })
    if (response.data.code === 0) {
      uploadList.value = response.data.data.list || []
      uploadTotal.value = response.data.data.total || 0
    }
  } catch (error) {
    console.error('获取上传列表失败:', error)
  } finally {
    uploadsLoading.value = false
  }
}

// 处理上传状态切换
const handleUploadStatusChange = () => {
  uploadPage.value = 1
  fetchUploads()
}

// 删除美食
const deleteFood = async (foodId) => {
  try {
    const response = await axios.delete(`/food/${foodId}`)
    if (response.data.code === 0) {
      ElMessage.success('删除成功')
      await fetchUploads()
    } else {
      ElMessage.error('删除失败')
    }
  } catch (error) {
    console.error('删除美食失败:', error)
    ElMessage.error('删除失败')
  }
}

// 处理上传分页
const handleUploadSizeChange = (size) => {
  uploadSize.value = size
  uploadPage.value = 1
  fetchUploads()
}

const handleUploadPageChange = (page) => {
  uploadPage.value = page
  fetchUploads()
}

// 获取评分列表
const fetchRatings = async () => {
  ratingsLoading.value = true
  try {
    const response = await axios.get(`/rating/user?page=${ratingPage.value}&size=${ratingSize.value}`)
    if (response.data.code === 0) {
      console.log('评分列表数据:', response.data.data.list)  // ← 加这行
      ratingList.value = response.data.data.list || []
      ratingTotal.value = response.data.data.total || 0
    }
  } catch (error) {
    console.error('获取评分列表失败:', error)
  } finally {
    ratingsLoading.value = false
  }
}

// 确认删除评分
const confirmDeleteRating = (ratingId) => {
  ElMessageBox.confirm('确定要删除这个评分吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`/rating/${ratingId}`)
      if (response.data.code === 0) {
        ElMessage.success('删除评分成功')
        await fetchRatings()
      } else {
        ElMessage.error('删除评分失败')
      }
    } catch (error) {
      console.error('删除评分失败:', error)
      ElMessage.error('删除评分失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 处理评分分页
const handleRatingSizeChange = (size) => {
  ratingSize.value = size
  ratingPage.value = 1
  fetchRatings()
}

const handleRatingPageChange = (page) => {
  ratingPage.value = page
  fetchRatings()
}

// 获取评论列表
const fetchComments = async () => {
  commentsLoading.value = true
  try {
    const response = await axios.get(`/comment/user?page=${commentPage.value}&size=${commentSize.value}`)
    if (response.data.code === 0) {
  
      commentList.value = response.data.data.list || []
      commentTotal.value = response.data.data.total || 0
    }
  } catch (error) {
    console.error('获取评论列表失败:', error)
  } finally {
    commentsLoading.value = false
  }
}

// 确认删除评论
const confirmDeleteComment = (commentId) => {
  ElMessageBox.confirm('确定要删除这个评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`/comment/${commentId}`)
      if (response.data.code === 0) {
        ElMessage.success('删除评论成功')
        await fetchComments()
      } else {
        ElMessage.error('删除评论失败')
      }
    } catch (error) {
      console.error('删除评论失败:', error)
      ElMessage.error('删除评论失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 处理评论分页
const handleCommentSizeChange = (size) => {
  commentSize.value = size
  commentPage.value = 1
  fetchComments()
}

const handleCommentPageChange = (page) => {
  commentPage.value = page
  fetchComments()
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已驳回'
  }
  return statusMap[status] || status
}

// 跳转到美食详情
const goToFoodDetail = (foodId) => {
  router.push(`/food/${foodId}`)
}

// 跳转到首页
const goToHome = () => {
  router.push('/home')
}

// 跳转到发布页
const goToPublish = () => {
  router.push('/publish')
}

// 返回
const goBack = () => {
  router.back()
}

// 辅助方法
const getGenderText = (gender) => {
  const genderMap = {
    male: '男',
    female: '女',
    secret: '保密'
  }
  return genderMap[gender] || '未设置'
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toISOString().split('T')[0]
}

// 头像上传相关
const handleAvatarUpload = () => {
  avatarInput.value.click()
}

const uploadAvatar = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  const formData = new FormData()
  formData.append('file', file)
  
  avatarUploading.value = true
  try {
    const response = await axios.post('/user/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (response.data.code === 0) {
      userInfo.value.avatar = response.data.data
      ElMessage.success('头像更新成功')
    } else {
      ElMessage.error(response.data.msg || '上传失败')
    }
  } catch (error) {
    ElMessage.error('上传失败')
  } finally {
    avatarUploading.value = false
    avatarInput.value.value = ''
  }
}
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.profile-header {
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

.header-left {
  flex: 1;
  text-align: left;
}

.header-title {
  font-size: 1.2rem;
  font-weight: bold;
  color: #333;
  flex: 1;
  text-align: center;
}

.header-right {
  flex: 1;
  text-align: right;
}

.profile-content {
  display: flex;
  padding: 2rem;
  gap: 2rem;
}

.profile-sidebar {
  flex: 0 0 250px;
}

.profile-main {
  flex: 1;
  min-width: 0;
}

.user-info-card {
  background-color: #fff;
  border-radius: 12px;
  padding: 2rem;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.user-avatar {
  position: relative;
  margin-bottom: 1rem;
}

.avatar-mask {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  background-color: rgba(0, 0, 0, 0.6);
  color: #fff;
  padding: 0.25rem 1rem;
  border-radius: 12px;
  font-size: 0.875rem;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.3s;
}

.user-avatar:hover .avatar-mask {
  opacity: 1;
}

.user-nickname {
  font-size: 1.25rem;
  font-weight: bold;
  color: #333;
  margin: 0 0 0.5rem 0;
}

.user-username {
  font-size: 0.875rem;
  color: #666;
  margin: 0;
}

.profile-tabs {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.info-card,
.tags-card,
.favorites-card,
.uploads-card {
  margin-bottom: 1.5rem;
  border-radius: 12px;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem 0;
}

.card-header span {
  font-size: 1.125rem;
  font-weight: bold;
  color: #333;
}

.info-display {
  padding: 1rem 0;
}

.info-item {
  display: flex;
  align-items: center;
  padding: 0.75rem 0;
}

.info-label {
  width: 80px;
  font-weight: 500;
  color: #666;
}

.info-value {
  flex: 1;
  color: #333;
}

.info-divider {
  height: 1px;
  background-color: #f0f0f0;
  margin: 0.5rem 0;
}

.tags-content {
  padding: 1rem 0;
}

.current-tags {
  margin-bottom: 1rem;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.no-tags {
  color: #999;
  font-style: italic;
}

.add-tag-section {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.add-tag-section .el-select {
  flex: 1;
  max-width: 200px;
}

.favorites-grid,
.uploads-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
  padding: 1rem 0;
}

.food-card {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  border: 1px solid rgba(255, 182, 193, 0.5);
}

.food-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 8px 8px 0 0;
}

.food-info {
  padding: 1rem;
}

.food-name {
  font-size: 1rem;
  font-weight: bold;
  color: #333;
  margin: 0 0 0.5rem 0;
}

.status-badge {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 500;
  color: #fff;
  z-index: 1;
}

.status-pending {
  background-color: #e6a23c;
}

.status-approved {
  background-color: #67c23a;
}

.status-rejected {
  background-color: #f56c6c;
}

/* 评分相关样式 */
.ratings-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(500px, 1fr));
  gap: 1.5rem;
  padding: 1rem 0;
}

.rating-card {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.rating-content {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
}

.rating-image {
  flex: 0 0 120px;
  cursor: pointer;
}

.rating-image img {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
}

.rating-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.rating-info .el-tag {
  width: fit-content;
}

.rating-food-name {
  font-size: 1rem;
  font-weight: bold;
  color: #333;
  margin: 0;
  cursor: pointer;
  transition: color 0.3s;
}

.rating-food-name:hover {
  color: #409eff;
}

.rating-score {
  margin: 0.5rem 0;
}

.rating-time {
  font-size: 0.875rem;
  color: #999;
  margin-top: auto;
}

.rating-actions {
  display: flex;
  gap: 0.5rem;
  justify-content: flex-end;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #f0f0f0;
}

/* 评论相关样式 */
.comments-list {
  padding: 1rem 0;
}

.comment-food {
  display: flex;
  align-items: center;
  gap: 1rem;
  cursor: pointer;
  transition: color 0.3s;
}

.comment-food:hover .comment-food-name {
  color: #409eff;
}

.comment-food-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 8px;
}

.comment-food-name {
  font-weight: 500;
  color: #333;
  transition: color 0.3s;
}

.comment-content {
  line-height: 1.5;
  color: #666;
}

.loading-container {
  padding: 2rem 0;
}

.empty-container {
  padding: 3rem 0;
}

.pagination {
  margin-top: 1.5rem;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .profile-content {
    flex-direction: column;
    padding: 1rem;
  }
  
  .profile-sidebar {
    flex: 1;
  }
  
  .favorites-grid,
  .uploads-grid {
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  }
  
  .ratings-grid {
    grid-template-columns: 1fr;
  }
  
  .rating-content {
    flex-direction: column;
  }
  
  .rating-image {
    flex: 1;
  }
  
  .rating-image img {
    height: 200px;
  }
}
</style>