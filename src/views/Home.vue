<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <header class="home-header">
      <div class="header-left">
        <div class="logo">美食推荐系统</div>
      </div>
      <div class="header-center">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索美食"
          prefix-icon="Search"
          class="search-input"
          @keyup.enter="handleSearch"
        />
      </div>
      <div class="header-right">
        <el-button type="primary" @click="goToPublish">发布</el-button>
        <el-dropdown trigger="click" @command="handleUserMenu">
          <div class="user-avatar">
            <el-avatar :size="40" :src="userInfo.avatar || defaultAvatar">
              {{ userInfo.nickname?.[0] || 'U' }}
            </el-avatar>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <!-- 主内容区 -->
    <div class="home-content">
      <!-- 侧边栏 -->
      <aside class="home-sidebar">
        <!-- 个人信息卡片 -->
        <div class="sidebar-card">
          <h3>个人信息</h3>
          <div class="user-info">
            <el-avatar :size="60" :src="userInfo.avatar || defaultAvatar">
              {{ userInfo.nickname?.[0] || 'U' }}
            </el-avatar>
            <div class="user-info-details">
              <div class="user-info-name">{{ userInfo.nickname || '未设置昵称' }}</div>
              <div class="user-info-desc">@{{ userInfo.username || '用户名' }}</div>
            </div>
          </div>
        </div>

        <!-- 热门推荐 -->
        <div class="sidebar-card">
          <h3>热门推荐</h3>
          <ul class="hot-list">
            <li v-for="(item, index) in hotRecommendations" :key="index" @click="goToDetail(item.id)">
              <span class="hot-rank">{{ index + 1 }}</span>
              <span class="hot-title">{{ item.name }}</span>
            </li>
          </ul>
        </div>
      </aside>

      <!-- 右侧主内容区 -->
      <main class="home-main">
        <!-- 上半部分：为你推荐 -->
        <section class="recommend-section">
          <div class="section-header">
            <h2>为你推荐</h2>
            <el-button type="primary" plain @click="handleRefreshRecommend">
              <i class="Refresh" />换一换
            </el-button>
          </div>
          <div class="recommend-grid">
            <div
              v-for="food in recommendList"
              :key="food.id"
              class="food-card"
              @click="goToDetail(food.id)"
            >
              <div class="food-image">
                <img :src="food.imageUrl" :alt="food.name" />
                <el-button
                  class="favorite-btn"
                  :type="food.isFavorite ? 'danger' : 'default'"
                  @click.stop="toggleRecommendFavorite(food.id)"
                >
                  <i :class="food.isFavorite ? 'HeartFilled' : 'Heart'" />
                </el-button>
              </div>
              <div class="food-info">
                <h3 class="food-name">{{ food.name }}</h3>
                <div class="food-category">{{ food.category }}</div>
                <div class="food-rating">
                  <el-rate :model-value="food.rating" disabled show-score />
                </div>
                <div class="food-favorite">
                  <i class="Heart" />
                  <span>{{ food.favoriteCount || 0 }} 人收藏</span>
                </div>
              </div>
            </div>
          </div>
        </section>

        <!-- 分割线 -->
        <div class="section-divider"></div>

        <!-- 下半部分：美食分类 -->
        <section class="category-section">
          <div class="section-header">
            <h2>美食分类</h2>
          </div>

          <!-- 分类筛选栏 -->
          <div class="filter-bar">
            <div class="category-filter">
              <el-button
                v-for="category in categories"
                :key="category.value"
                :type="selectedCategory === category.value ? 'primary' : 'default'"
                @click="selectCategory(category.value)"
                round
              >
                {{ category.label }}
              </el-button>
            </div>
            <div class="sort-filter">
              <el-select v-model="sortBy" @change="handleSortChange" placeholder="排序方式">
                <el-option label="默认排序" value="default" />
                <el-option label="评分最高" value="rating" />
                <el-option label="收藏最多" value="favorite" />
              </el-select>
            </div>
          </div>

          <div class="food-grid">
            <div
              v-for="food in foodList"
              :key="food.id"
              class="food-card"
              @click="goToDetail(food.id)"
            >
              <div class="food-image">
                <img :src="food.imageUrl" :alt="food.name" />
                <el-button
                  class="favorite-btn"
                  :type="food.isFavorite ? 'danger' : 'default'"
                  @click.stop="toggleFavorite(food.id)"
                >
                  <i :class="food.isFavorite ? 'HeartFilled' : 'Heart'" />
                </el-button>
              </div>
              <div class="food-info">
                <h3 class="food-name">{{ food.name }}</h3>
                <div class="food-category">{{ food.category }}</div>
                <div class="food-rating">
                  <el-rate :model-value="food.rating" disabled show-score />
                </div>
                <div class="food-favorite">
                  <i class="Heart" />
                  <span>{{ food.favoriteCount || 0 }} 人收藏</span>
                </div>
              </div>
            </div>
            <div v-if="foodList.length === 0 && !loading" class="no-results">
              <el-result
                icon="search"
                title="暂无内容"
                sub-title="请尝试其他关键词或分类"
              />
            </div>
          </div>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :total="total"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const selectedCategory = ref('all')
const sortBy = ref('default')
const foodList = ref([])
const recommendList = ref([])
const hotRecommendations = ref([])
const loading = ref(false)

// 用户信息
const userInfo = ref({})
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const fetchUserInfo = async () => {
  try {
    const response = await axios.get('/user/me')
    if (response.data.code === 0) {
      userInfo.value = response.data.data
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

// 分类列表
const categories = ref([
  { label: '全部', value: 'all' },
  { label: '川菜', value: '川菜' },
  { label: '粤菜', value: '粤菜' },
  { label: '湘菜', value: '湘菜' },
  { label: '鲁菜', value: '鲁菜' },
  { label: '西餐', value: '西餐' },
  { label: '日料', value: '日料' },
  { label: '烧烤', value: '烧烤' },
  { label: '甜品', value: '甜品' }
])

// 请求拦截器，自动添加 token
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 页面加载时获取数据
onMounted(() => {
  fetchUserInfo()
  fetchRecommendList()
  fetchFoodList()
  fetchHotRecommendations()
})

// 获取推荐列表（8个）
const fetchRecommendList = async () => {
  try {
    const response = await axios.get(`/recommend?page=1&size=8`)
    recommendList.value = response.data.data.list || []
  } catch (error) {
    ElMessage.error('获取推荐列表失败')
  }
}

// 刷新推荐列表（换一换）
const handleRefreshRecommend = () => {
  fetchRecommendList()
  ElMessage.success('已换一换')
}

// 获取美食列表（支持分类、排序、搜索）
const fetchFoodList = async () => {
  loading.value = true
  try {
    let url = `/food/list?page=${currentPage.value}&size=${pageSize.value}`

    if (selectedCategory.value !== 'all') {
      url += `&category=${selectedCategory.value}`
    }

    if (sortBy.value !== 'default') {
      url += `&sort=${sortBy.value}`
    }

    if (searchKeyword.value) {
      url += `&keyword=${searchKeyword.value}`
    }

    const response = await axios.get(url)
    foodList.value = response.data.data.list || []
    total.value = response.data.data.total || 0
  } catch (error) {
    ElMessage.error('获取美食列表失败')
  } finally {
    loading.value = false
  }
}

// 获取热门推荐
const fetchHotRecommendations = async () => {
  try {
    const response = await axios.get('/food/list?sort=favorite&page=1&size=5')
    const list = response.data.data.list || []
    hotRecommendations.value = list.map(item => ({
      id: item.id,
      name: item.name
    }))
  } catch (error) {
    console.error('获取热门推荐失败:', error)
  }
}

// 搜索功能
const handleSearch = async () => {
  currentPage.value = 1
  await fetchFoodList()
}

// 选择分类
const selectCategory = async (category) => {
  selectedCategory.value = category
  currentPage.value = 1
  await fetchFoodList()
}

// 处理排序变化
const handleSortChange = async () => {
  currentPage.value = 1
  await fetchFoodList()
}

// 切换推荐列表收藏状态
const toggleRecommendFavorite = async (id) => {
  const food = recommendList.value.find(item => item.id === id)
  if (!food) return

  try {
    if (food.isFavorite) {
      await axios.delete(`/favorite/remove/${id}`)
      food.isFavorite = false
      if (food.favoriteCount) {
        food.favoriteCount--
      }
      ElMessage.success('取消收藏成功')
    } else {
      await axios.post('/favorite/add', { foodId: id })
      food.isFavorite = true
      if (food.favoriteCount === undefined) {
        food.favoriteCount = 0
      }
      food.favoriteCount++
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    ElMessage.error(food.isFavorite ? '取消收藏失败' : '收藏失败')
  }
}

// 切换收藏状态
const toggleFavorite = async (id) => {
  const food = foodList.value.find(item => item.id === id)
  if (!food) return

  try {
    if (food.isFavorite) {
      await axios.delete(`/favorite/remove/${id}`)
      food.isFavorite = false
      if (food.favoriteCount) {
        food.favoriteCount--
      }
      ElMessage.success('取消收藏成功')
    } else {
      await axios.post('/favorite/add', { foodId: id })
      food.isFavorite = true
      if (food.favoriteCount === undefined) {
        food.favoriteCount = 0
      }
      food.favoriteCount++
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    ElMessage.error(food.isFavorite ? '取消收藏失败' : '收藏失败')
  }
}

// 跳转到详情页
const goToDetail = (id) => {
  router.push(`/food/${id}`)
}

// 跳转到发布页面
const goToPublish = () => {
  router.push('/publish')
}

// 处理用户菜单
const handleUserMenu = (command) => {
  if (command === 'logout') {
    // 退出登录时，同时清除 token 和 adminInfo
    localStorage.removeItem('token')
    localStorage.removeItem('adminInfo')
    router.push('/login')
    ElMessage.success('退出登录成功')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

// 分页处理
const handleSizeChange = async (size) => {
  pageSize.value = size
  await fetchFoodList()
}

const handleCurrentChange = async (current) => {
  currentPage.value = current
  await fetchFoodList()
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 顶部导航栏 */
.home-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 2rem;
  height: 60px;
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.logo {
  font-size: 1.5rem;
  font-weight: bold;
  color: #ff6b6b;
}

.search-input {
  width: 400px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  margin-left: 1rem;
}

/* 主内容区 */
.home-content {
  display: flex;
  padding: 2rem;
  gap: 2rem;
  max-width: 1600px;
  margin: 0 auto;
}

/* 侧边栏 */
.home-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.sidebar-card {
  background-color: white;
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.sidebar-card h3 {
  font-size: 1.1rem;
  margin-bottom: 1rem;
  color: #333;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.user-info-name {
  font-weight: bold;
  margin-bottom: 0.25rem;
  color: #333;
}

.user-info-desc {
  font-size: 0.9rem;
  color: #666;
}

.hot-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.hot-list li {
  display: flex;
  align-items: center;
  padding: 0.5rem 0;
  cursor: pointer;
  transition: all 0.3s;
}

.hot-list li:hover {
  color: #ff6b6b;
}

.hot-rank {
  width: 24px;
  height: 24px;
  background-color: #f5f5f5;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 0.75rem;
  font-size: 0.9rem;
  font-weight: bold;
}

.hot-list li:nth-child(1) .hot-rank,
.hot-list li:nth-child(2) .hot-rank,
.hot-list li:nth-child(3) .hot-rank {
  background-color: #ff6b6b;
  color: white;
}

/* 右侧主内容区 */
.home-main {
  flex: 1;
}

/* 区域通用样式 */
.recommend-section,
.category-section {
  background-color: white;
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.section-header h2 {
  font-size: 1.5rem;
  color: #333;
  margin: 0;
}

/* 分割线 */
.section-divider {
  height: 1.5rem;
}

/* 推荐网格 - 一行4个 */
.recommend-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
}

/* 美食网格 */
.food-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

/* 美食卡片 */
.food-card {
  background-color: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 182, 193, 0.5);
  transition: all 0.3s;
  cursor: pointer;
}

.food-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.15);
}

.food-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.food-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.food-card:hover .food-image img {
  transform: scale(1.05);
}

.favorite-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.food-info {
  padding: 1rem;
}

.food-name {
  font-size: 1.1rem;
  font-weight: bold;
  margin-bottom: 0.5rem;
  color: #333;
}

.food-category {
  font-size: 0.9rem;
  color: #666;
  margin-bottom: 0.75rem;
}

.food-rating {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
}

.food-favorite {
  display: flex;
  align-items: center;
  font-size: 0.9rem;
  color: #666;
}

.food-favorite i {
  margin-right: 0.25rem;
  color: #ff6b6b;
}

/* 无结果提示 */
.no-results {
  grid-column: 1 / -1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 4rem 0;
  background-color: #fafafa;
  border-radius: 8px;
  margin-top: 1rem;
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding: 1rem;
  background-color: #fafafa;
  border-radius: 8px;
}

.category-filter {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.sort-filter {
  min-width: 150px;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 2rem;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .recommend-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .food-grid {
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  }
}

@media (max-width: 992px) {
  .home-content {
    flex-direction: column;
  }

  .home-sidebar {
    width: 100%;
    display: flex;
    gap: 1.5rem;
  }

  .sidebar-card {
    flex: 1;
    margin-bottom: 0;
  }

  .recommend-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .filter-bar {
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }
}

@media (max-width: 768px) {
  .home-header {
    padding: 0 1rem;
  }

  .search-input {
    width: 200px;
  }

  .home-content {
    padding: 1rem;
  }

  .home-sidebar {
    flex-direction: column;
  }

  .recommend-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 1rem;
  }

  .food-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 1rem;
  }

  .food-image {
    height: 140px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
}

@media (max-width: 480px) {
  .recommend-grid {
    grid-template-columns: 1fr;
  }
}
</style>