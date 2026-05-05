<template>
  <div class="admin-food-management">
    <el-card class="food-management-card">
      <template #header>
        <div class="card-header">
          <h2>美食管理</h2>
          <el-button type="primary" @click="goToAddFood">
            <el-icon><Plus /></el-icon>
            增加美食
          </el-button>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索美食名称"
              clearable
              @keyup.enter="fetchFoodList"
            >
              <template #append>
                <el-button @click="fetchFoodList">
                  <el-icon><Search /></el-icon>
                </el-button>
              </template>
            </el-input>
          </el-col>
          <el-col :span="4">
            <el-select v-model="filterCategory" placeholder="选择分类" clearable @change="fetchFoodList">
              <el-option
                v-for="category in categories"
                :key="category.value"
                :label="category.label"
                :value="category.value"
              />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="filterTag" placeholder="选择标签" clearable @change="fetchFoodList">
              <el-option
                v-for="tag in tagOptions"
                :key="tag.value"
                :label="tag.label"
                :value="tag.value"
              />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="filterStatus" placeholder="选择状态" clearable @change="fetchFoodList">
              <el-option label="待审核" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="已驳回" value="rejected" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-button type="default" @click="resetFilters">
              重置筛选
            </el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 美食列表 -->
      <div class="foods-list">
        <el-table :data="tableData" style="width: 100%" v-loading="loading">
          <el-table-column prop="id" label="美食ID" width="100" />
          <el-table-column prop="name" label="美食名称" min-width="150">
            <template #default="scope">
              <div class="food-name">{{ scope.row.name }}</div>
            </template>
          </el-table-column>
          <el-table-column prop="category" label="分类" width="120" />
          <el-table-column label="标签" min-width="150">
            <template #default="scope">
              <el-tag v-for="tag in scope.row.tags.split(',')" :key="tag" size="small" type="info" class="food-tag">
                {{ tag }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="rating" label="平均评分" width="100">
            <template #default="scope">
              {{ scope.row.rating || 0 }}
            </template>
          </el-table-column>
          <el-table-column prop="favoriteCount" label="收藏数" width="100">
            <template #default="scope">
              {{ scope.row.favoriteCount || 0 }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusTagType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="scope">
              <el-button
                type="primary"
                size="small"
                @click="goToEditFood(scope.row.id)"
              >
                修改
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="confirmDeleteFood(scope.row.id)"
              >
                删除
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
import { Plus, Search } from '@element-plus/icons-vue'

const router = useRouter()

// 搜索和筛选
const searchKeyword = ref('')
const filterCategory = ref('')
const filterTag = ref('')
const filterStatus = ref('')

// 数据列表
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 分类和标签列表
const categories = [
  { label: '川菜', value: '川菜' },
  { label: '粤菜', value: '粤菜' },
  { label: '湘菜', value: '湘菜' },
  { label: '鲁菜', value: '鲁菜' },
  { label: '西餐', value: '西餐' },
  { label: '日料', value: '日料' },
  { label: '烧烤', value: '烧烤' },
  { label: '甜品', value: '甜品' }
]
const tagOptions = [
  { label: '辣', value: '辣' },
  { label: '甜', value: '甜' },
  { label: '酸', value: '酸' },
  { label: '清淡', value: '清淡' },
  { label: '肉类', value: '肉类' },
  { label: '素食', value: '素食' },
  { label: '海鲜', value: '海鲜' }
]

onMounted(() => {
  fetchFoodList()
})

// 获取美食列表
const fetchFoodList = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    
    // 添加搜索和筛选参数
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    if (filterCategory.value) {
      params.category = filterCategory.value
    }
    if (filterTag.value) {
      params.tag = filterTag.value
    }
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    
    const response = await axios.get('/food/list', { params })
    if (response.data.code === 0) {
      tableData.value = response.data.data.list || []
      total.value = response.data.data.total || 0
    }
  } catch (error) {
    ElMessage.error('获取美食列表失败')
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 重置筛选
const resetFilters = () => {
  searchKeyword.value = ''
  filterCategory.value = ''
  filterTag.value = ''
  filterStatus.value = ''
  currentPage.value = 1
  fetchFoodList()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchFoodList()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  fetchFoodList()
}

// 跳转到增加美食页面
const goToAddFood = () => {
  router.push('/admin/foods/add')
}

// 跳转到修改美食页面
const goToEditFood = (foodId) => {
  router.push(`/admin/foods/edit/${foodId}`)
}

// 确认删除美食
const confirmDeleteFood = (foodId) => {
  ElMessageBox.confirm('确定要删除这个美食吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`/food/${foodId}`)
      if (response.data.code === 0) {
        ElMessage.success('删除美食成功')
        fetchFoodList()
      } else {
        ElMessage.error('删除美食失败')
      }
    } catch (error) {
      ElMessage.error('删除美食失败')
    }
  }).catch(() => {
    // 取消删除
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
.admin-food-management {
  min-height: 80vh;
}

.food-management-card {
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

.search-filter {
  margin: 1.5rem 0;
}

.foods-list {
  margin-top: 1rem;
}

.food-name {
  font-weight: 500;
  color: #333;
}

.food-tag {
  margin-right: 4px;
  margin-bottom: 4px;
}

.pagination {
  margin-top: 2rem;
  display: flex;
  justify-content: flex-end;
}
</style>