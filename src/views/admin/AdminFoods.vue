<template>
  <div class="admin-foods">
    <el-card class="foods-card">
      <template #header>
        <div class="card-header">
          <h2>美食审核</h2>
        </div>
      </template>

      <!-- Tab 切换 -->
      <el-tabs @tab-click="handleTabChange">
        <el-tab-pane label="待审核" name="pending"></el-tab-pane>
        <el-tab-pane label="已通过" name="approved"></el-tab-pane>
        <el-tab-pane label="已驳回" name="rejected"></el-tab-pane>
      </el-tabs>

      <!-- 美食列表 -->
      <div class="foods-list">
        <el-table :data="tableData" style="width: 100%">
          <el-table-column label="图片" width="100">
            <template #default="scope">
              <el-image
                :src="scope.row.imageUrl"
                :alt="scope.row.name"
                fit="cover"
                class="food-image"
              />
            </template>
          </el-table-column>
          <el-table-column prop="name" label="菜名" min-width="150" />
          <el-table-column prop="category" label="分类" width="120" />
          <el-table-column prop="uploader" label="上传者" width="120" />
          <el-table-column prop="createdAt" label="上传时间" width="180">
            <template #default="scope">
              {{ formatDate(scope.row.createdTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button
                type="primary"
                size="small"
                @click="goToFoodDetail(scope.row.id)"
              >
                查看详情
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

    <!-- 驳回对话框 -->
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
          <el-button type="primary" @click="handleReject" :loading="loading">
            确认驳回
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()

const currentStatus = ref('pending')
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

const rejectDialogVisible = ref(false)
const rejectForm = ref({ rejectReason: '' })
const currentFood = ref(null)

onMounted(() => {
  fetchFoodList('pending')
})

const fetchFoodList = async (status) => {
  loading.value = true
  try {
    const response = await axios.get(`/food/list?status=${status}&page=${currentPage.value}&size=${pageSize.value}`)
    tableData.value = response.data.data.list || []
    total.value = response.data.data.total || 0
  } catch (error) {
    ElMessage.error('获取美食列表失败')
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleTabChange = (tab) => {
  currentStatus.value = tab.props.name
  currentPage.value = 1
  fetchFoodList(currentStatus.value)
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchFoodList(currentStatus.value)
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  fetchFoodList(currentStatus.value)
}

const handleApprove = async (id) => {
  loading.value = true
  try {
    await axios.put(`/food/${id}/approve`)
    ElMessage.success('审核通过成功')
    fetchFoodList(currentStatus.value)
  } catch (error) {
    ElMessage.error('审核通过失败')
  } finally {
    loading.value = false
  }
}

const showRejectDialog = (food) => {
  currentFood.value = food
  rejectForm.value = { rejectReason: '' }
  rejectDialogVisible.value = true
}

const handleReject = async () => {
  if (!rejectForm.value.rejectReason.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }

  loading.value = true
  try {
    await axios.put(`/food/${currentFood.value.id}/reject`, { rejectReason: rejectForm.value.rejectReason })
    ElMessage.success('审核驳回成功')
    rejectDialogVisible.value = false
    fetchFoodList(currentStatus.value)
  } catch (error) {
    ElMessage.error('审核驳回失败')
  } finally {
    loading.value = false
  }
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
  switch (status) {
    case 'approved': return 'success'
    case 'rejected': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'approved': return '已通过'
    case 'rejected': return '已驳回'
    case 'pending': return '待审核'
    default: return status
  }
}

// 跳转到美食详情页
const goToFoodDetail = (foodId) => {
  router.push(`/food/${foodId}`)
}
</script>

<style scoped>
.admin-foods {
  min-height: 80vh;
}

.foods-card {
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

.foods-list {
  margin-top: 1rem;
}

.food-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
}

.pagination {
  margin-top: 2rem;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
}
</style>