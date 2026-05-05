<template>
  <div class="publish-container">
    <!-- 顶部导航栏 -->
    <header class="publish-header">
      <div class="header-left">
        <el-button @click="goBack" icon="ArrowLeft">返回</el-button>
      </div>
      <div class="header-title">编辑美食</div>
      <div class="header-right">
        <el-button type="primary" @click="goToHome">首页</el-button>
      </div>
    </header>

    <!-- 编辑表单 -->
    <div class="publish-content">
      <el-card class="publish-card">
        <template #header>
          <div class="card-header">
            <span>美食信息</span>
          </div>
        </template>

        <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
          <!-- 菜名 -->
          <el-form-item label="菜名" prop="name">
            <el-input v-model="form.name" placeholder="请输入菜名" />
          </el-form-item>

          <!-- 分类 -->
          <el-form-item label="分类" prop="category">
            <el-select v-model="form.category" placeholder="请选择分类">
              <el-option v-for="category in categories" :key="category.value" :label="category.label" :value="category.value" />
            </el-select>
          </el-form-item>

          <!-- 标签 -->
          <el-form-item label="标签" prop="tags">
            <el-checkbox-group v-model="form.tags">
              <el-checkbox v-for="tag in tagOptions" :key="tag.value" :label="tag.value">{{ tag.label }}</el-checkbox>
            </el-checkbox-group>
          </el-form-item>

          <!-- 封面图片 -->
          <el-form-item label="封面图片">
            <el-upload
              class="upload-demo"
              action="/api/upload"
              :headers="uploadHeaders"
              :on-success="handleImageUpload"
              :on-error="handleImageUploadError"
              :before-upload="beforeUpload"
              :limit="1"
              :file-list="imageFileList"
              accept="image/jpeg,image/png,image/gif"
            >
              <el-button type="primary">选择图片</el-button>
              <template #tip>
                <div class="el-upload__tip">请上传封面图片（可选，支持 jpg/png/gif，小于 2MB）</div>
              </template>
            </el-upload>
            <el-image v-if="form.imageUrl" :src="form.imageUrl" style="width: 200px; height: 150px; margin-top: 10px" />
          </el-form-item>

          <!-- 简介 -->
          <el-form-item label="简介" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              placeholder="请输入美食简介"
            />
          </el-form-item>

          <!-- 食材 -->
          <el-form-item label="食材" prop="ingredients">
            <el-input
              v-model="form.ingredients"
              type="textarea"
              :rows="4"
              placeholder="请输入食材清单，支持多行"
            />
          </el-form-item>

          <!-- 步骤 -->
          <el-form-item label="步骤" prop="steps">
            <el-input
              v-model="form.steps"
              type="textarea"
              :rows="6"
              placeholder="请输入制作步骤，支持多行（例如：1. 切鸡肉\n2. 炒\n3. 出锅）"
            />
          </el-form-item>

          <!-- 小贴士 -->
          <el-form-item label="小贴士" prop="tips">
            <el-input
              v-model="form.tips"
              type="textarea"
              :rows="3"
              placeholder="请输入制作小贴士（可选）"
            />
          </el-form-item>

          <!-- 提交按钮 -->
          <el-form-item>
            <div class="form-actions">
              <el-button @click="resetForm">重置</el-button>
              <el-button type="primary" @click="submitForm" :loading="loading">
                保存修改
              </el-button>
            </div>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)
const imageFileList = ref([])

// 获取美食 ID
const foodId = route.params.id

// 上传请求头（带 token）
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

// 上传前校验
const beforeUpload = (file) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/gif'
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG/GIF 格式的图片')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

// 表单数据
const form = reactive({
  name: '',
  category: '',
  tags: [],
  imageUrl: '',
  description: '',
  ingredients: '',
  steps: '',
  tips: ''
})

// 分类选项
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

// 标签选项
const tagOptions = [
  { label: '辣', value: '辣' },
  { label: '甜', value: '甜' },
  { label: '酸', value: '酸' },
  { label: '清淡', value: '清淡' },
  { label: '肉类', value: '肉类' },
  { label: '素食', value: '素食' },
  { label: '海鲜', value: '海鲜' },
  { label: '咸香', value: '咸香' }
]

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入菜名', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入简介', trigger: 'blur' }
  ],
  ingredients: [
    { required: true, message: '请输入食材', trigger: 'blur' }
  ],
  steps: [
    { required: true, message: '请输入步骤', trigger: 'blur' }
  ]
}

// 返回
const goBack = () => {
  router.push('/profile?tab=uploads')
}

// 跳转到首页
const goToHome = () => {
  router.push('/home')
}

// 图片上传成功处理
const handleImageUpload = (response) => {
  if (response.code === 0) {
    form.imageUrl = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败')
  }
}

// 图片上传失败处理
const handleImageUploadError = () => {
  ElMessage.error('图片上传失败')
}

// 重置表单
const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }

    loading.value = true
    try {
      // 处理标签：数组转字符串
      const submitData = {
        ...form,
        tags: form.tags.join(',')
      }

      const response = await axios.put(`/food/${foodId}`, submitData, {
        headers: {
          Authorization: `Bearer ${localStorage.getItem('token')}`
        }
      })

      if (response.data.code === 0) {
        ElMessage.success('修改成功')
        router.push('/profile?tab=uploads')
      } else {
        ElMessage.error('修改失败')
      }
    } catch (error) {
      ElMessage.error('修改失败，服务器错误')
    } finally {
      loading.value = false
    }
  })
}

// 获取美食详情
const fetchFoodDetail = async () => {
  try {
    const response = await axios.get(`/food/${foodId}`, {
      headers: {
        Authorization: `Bearer ${localStorage.getItem('token')}`
      }
    })

    if (response.data.code === 0) {
      const data = response.data.data
      form.name = data.name || ''
      form.category = data.category || ''
      form.imageUrl = data.imageUrl || ''
      form.description = data.description || ''
      form.ingredients = data.ingredients || ''
      form.steps = data.steps || ''
      form.tips = data.tips || ''
      
      // 处理标签：字符串转数组
      if (data.tags) {
        form.tags = data.tags.split(',')
      } else {
        form.tags = []
      }
    } else {
      ElMessage.error('获取美食详情失败')
    }
  } catch (error) {
    ElMessage.error('获取美食详情失败，服务器错误')
  }
}

// 页面加载时获取美食详情
onMounted(() => {
  fetchFoodDetail()
})
</script>

<style scoped>
.publish-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.publish-header {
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

.header-title {
  font-size: 1.4rem;
  font-weight: bold;
  color: #333;
}

.publish-content {
  padding: 2rem;
  max-width: 800px;
  margin: 0 auto;
}

.publish-card {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.card-header {
  font-size: 1.3rem;
  font-weight: bold;
  color: #333;
  margin-bottom: 1rem;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1.5rem;
}

/* 表单元素样式 */
:deep(.el-form-item) {
  margin-bottom: 1.5rem;
}

:deep(.el-form-item__label) {
  font-size: 1rem;
  font-weight: 500;
}

:deep(.el-input__inner),
:deep(.el-select__input),
:deep(.el-textarea__inner) {
  font-size: 1rem;
}

:deep(.el-checkbox__label) {
  font-size: 1rem;
}

:deep(.el-button) {
  font-size: 1rem;
}

@media (max-width: 768px) {
  .publish-header {
    padding: 1rem;
  }
  
  .publish-content {
    padding: 1rem;
  }
}
</style>