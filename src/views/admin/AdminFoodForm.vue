<template>
  <div class="admin-food-form">
    <el-card class="food-form-card">
      <template #header>
        <div class="card-header">
          <h2>{{ isEdit ? '修改美食' : '增加美食' }}</h2>
        </div>
      </template>

      <el-form :model="foodForm" label-width="120px" :rules="rules" ref="formRef">
        <!-- 基本信息 -->
        <el-form-item label="美食名称" prop="name">
          <el-input v-model="foodForm.name" placeholder="请输入美食名称" />
        </el-form-item>

        <el-form-item label="美食分类" prop="category">
          <el-select v-model="foodForm.category" placeholder="请选择美食分类">
            <el-option
              v-for="category in categories"
              :key="category.value"
              :label="category.label"
              :value="category.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="美食标签" prop="tags">
          <el-select
            v-model="foodForm.tags"
            multiple
            placeholder="请选择美食标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in tagOptions"
              :key="tag.value"
              :label="tag.label"
              :value="tag.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="美食图片">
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
              <div class="el-upload__tip">请上传封面图片（支持 jpg/png/gif，小于 2MB）</div>
            </template>
          </el-upload>
          <el-image v-if="foodForm.imageUrl" :src="foodForm.imageUrl" style="width: 200px; height: 150px; margin-top: 10px" />
        </el-form-item>

        <el-form-item label="美食简介" prop="description">
          <el-input
            v-model="foodForm.description"
            type="textarea"
            rows="3"
            placeholder="请输入美食简介"
          />
        </el-form-item>

        <el-form-item label="食材准备" prop="ingredients">
          <el-input
            v-model="foodForm.ingredients"
            type="textarea"
            rows="4"
            placeholder="请输入食材准备"
          />
        </el-form-item>

        <el-form-item label="制作步骤" prop="steps">
          <el-input
            v-model="foodForm.steps"
            type="textarea"
            rows="6"
            placeholder="请输入制作步骤，每步换行"
          />
        </el-form-item>

        <el-form-item label="小贴士" prop="tips">
          <el-input
            v-model="foodForm.tips"
            type="textarea"
            rows="3"
            placeholder="请输入烹饪技巧"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="loading">
            {{ isEdit ? '保存修改' : '提交' }}
          </el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const loading = ref(false)

// 判断是增加还是修改
const isEdit = computed(() => route.path.includes('/edit/'))
const foodId = computed(() => route.params.id)

// 表单数据
const foodForm = ref({
  name: '',
  category: '',
  tags: [],
  imageUrl: '',
  description: '',
  ingredients: '',
  steps: '',
  tips: ''
})

// 上传相关
const imageFileList = ref([])
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

// 分类和标签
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

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入美食名称', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择美食分类', trigger: 'change' }
  ],
  tags: [
    { required: true, message: '请选择美食标签', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入美食简介', trigger: 'blur' }
  ],
  ingredients: [
    { required: true, message: '请输入食材准备', trigger: 'blur' }
  ],
  steps: [
    { required: true, message: '请输入制作步骤', trigger: 'blur' }
  ]
}

onMounted(() => {
  if (isEdit.value) {
    fetchFoodDetail()
  }
})

// 获取美食详情（修改时使用）
const fetchFoodDetail = async () => {
  try {
    const response = await axios.get(`/food/${foodId.value}`)
    if (response.data.code === 0) {
      const data = response.data.data
      if (data.tags) {
        data.tags = data.tags.split(',')
      } else {
        data.tags = []
      }
      foodForm.value = data
    }
  } catch (error) {
    ElMessage.error('获取美食详情失败')
  }
}

// 图片上传前校验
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

// 图片上传成功
const handleImageUpload = (response) => {
  if (response.code === 0) {
    foodForm.value.imageUrl = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.msg || '图片上传失败')
  }
}

// 图片上传失败
const handleImageUploadError = () => {
  ElMessage.error('图片上传失败，请重试')
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const submitData = {
          ...foodForm.value,
          tags: foodForm.value.tags.join(',')
        }
        let response
        if (isEdit.value) {
          response = await axios.put(`/food/${foodId.value}`, submitData)
        } else {
          response = await axios.post('/food', submitData)
        }
        
        if (response.data.code === 0) {
          ElMessage.success(isEdit.value ? '修改美食成功' : '增加美食成功')
          goBack()
        } else {
          ElMessage.error(isEdit.value ? '修改美食失败' : '增加美食失败')
        }
      } catch (error) {
        ElMessage.error(isEdit.value ? '修改美食失败' : '增加美食失败')
      } finally {
        loading.value = false
      }
    }
  })
}

// 返回
const goBack = () => {
  router.push('/admin/food-management')
}
</script>

<style scoped>
.admin-food-form {
  min-height: 80vh;
}

.food-form-card {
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

.el-form {
  margin-top: 1.5rem;
}

.el-form-item {
  margin-bottom: 1.5rem;
}

.el-upload {
  margin-bottom: 1rem;
}
</style>