<template>
  <div class="uav-add-page">
    <div class="form-card">
      <!-- 页面标题 -->
      <div class="form-header">
        <h3 class="form-title">
          <el-icon><Plus /></el-icon>
          新增无人机设备
        </h3>
        <p class="form-desc">填写设备基本信息，或使用 AI 智能生成</p>
      </div>

      <!-- AI 生成区域 -->
      <div class="ai-section">
        <div class="ai-banner">
          <div class="ai-banner-icon">
            <el-icon><MagicStick /></el-icon>
          </div>
          <div class="ai-banner-text">
            <h4>AI 智能生成</h4>
            <p>输入设备类型描述（如"工业级四旋翼"、"军用侦察机"），AI 将自动生成合理的设备参数</p>
          </div>
          <div class="ai-banner-action">
            <el-input
              v-model="aiModelDesc"
              placeholder="例如：工业级四旋翼"
              class="ai-input"
              @keyup.enter="handleAiGenerate"
            />
            <el-button
              type="warning"
              :icon="MagicStick"
              :loading="aiLoading"
              @click="handleAiGenerate"
            >
              {{ aiLoading ? '生成中...' : 'AI 生成' }}
            </el-button>
          </div>
        </div>
        <div v-if="aiGenerated" class="ai-result-tag">
          <el-icon><CircleCheck /></el-icon>
          以下参数由 AI 自动生成，你可以手动调整后保存
        </div>
      </div>

      <el-divider />

      <!-- 表单 -->
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="right"
        class="uav-form"
      >
        <div class="form-section-title">基本信息</div>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="注册编号" prop="uavCode">
              <el-input v-model="form.uavCode" placeholder="请输入注册编号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号" prop="model">
              <el-input v-model="form.model" placeholder="请输入型号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="制造商" prop="manufacturer">
              <el-input v-model="form.manufacturer" placeholder="请输入制造商" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" placeholder="选填" />
            </el-form-item>
          </el-col>
        </el-row>

        <div class="form-section-title">性能参数</div>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="最大载重" prop="maxPayload">
              <el-input-number v-model="form.maxPayload" :min="0" :precision="1" :step="0.5" style="width: 100%" />
              <span class="unit-label">kg</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最大高度" prop="maxAltitude">
              <el-input-number v-model="form.maxAltitude" :min="0" :step="100" style="width: 100%" />
              <span class="unit-label">m</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="续航时长" prop="maxFlightTime">
              <el-input-number v-model="form.maxFlightTime" :min="0" :step="5" style="width: 100%" />
              <span class="unit-label">min</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="最大速度" prop="maxSpeed">
              <el-input-number v-model="form.maxSpeed" :min="0" :precision="1" :step="1" style="width: 100%" />
              <span class="unit-label">m/s</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="翼展" prop="wingspan">
              <el-input-number v-model="form.wingspan" :min="0" :precision="1" :step="5" style="width: 100%" />
              <span class="unit-label">cm</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="自重" prop="weight">
              <el-input-number v-model="form.weight" :min="0" :precision="1" :step="0.5" style="width: 100%" />
              <span class="unit-label">kg</span>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 操作按钮 -->
        <el-form-item class="form-actions">
          <el-button type="primary" size="large" :icon="Check" @click="handleSubmit">
            保存设备
          </el-button>
          <el-button size="large" :icon="Back" @click="$router.back()">
            返回列表
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, MagicStick, CircleCheck, Check, Back } from '@element-plus/icons-vue'
import { createUav, aiGenerate } from '../api/uav'

const router = useRouter()
const formRef = ref(null)
const aiLoading = ref(false)
const aiGenerated = ref(false)
const aiModelDesc = ref('')

const form = reactive({
  uavCode: '', model: '', manufacturer: '',
  maxPayload: null, maxAltitude: null, maxFlightTime: null,
  maxSpeed: null, wingspan: null, weight: null, remark: ''
})

const rules = {
  uavCode: [{ required: true, message: '请输入注册编号', trigger: 'blur' }],
  model: [{ required: true, message: '请输入型号', trigger: 'blur' }],
}

const handleAiGenerate = async () => {
  if (!aiModelDesc.value.trim()) {
    ElMessage.warning('请先输入设备类型描述')
    return
  }
  aiLoading.value = true
  try {
    const res = await aiGenerate(aiModelDesc.value)
    const data = res.data
    // 将 AI 生成的数据填充到表单
    form.model = data.model || aiModelDesc.value
    form.manufacturer = data.manufacturer || 'AI 自动生成'
    form.maxPayload = data.maxPayload
    form.maxAltitude = data.maxAltitude
    form.maxFlightTime = data.maxFlightTime
    form.maxSpeed = data.maxSpeed
    form.wingspan = data.wingspan
    form.weight = data.weight
    form.remark = data.remark || `AI 生成 - ${aiModelDesc.value}`
    aiGenerated.value = true
    ElMessage.success('AI 参数生成成功，请检查并补充注册编号后保存')
  } catch (e) {
    ElMessage.error(e.message || 'AI 生成失败')
  } finally {
    aiLoading.value = false
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    await createUav(form)
    ElMessage.success('设备新增成功！')
    router.push('/uav/list')
  } catch (e) {
    ElMessage.error(e.message || '新增失败')
  }
}
</script>

<style scoped>
.uav-add-page {
  animation: fadeIn 0.4s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.form-card {
  background: rgba(17, 24, 39, 0.6);
  border: 1px solid rgba(64, 158, 255, 0.08);
  border-radius: 12px;
  padding: 28px 32px;
}

.form-header {
  margin-bottom: 24px;
}

.form-title {
  font-size: 20px;
  font-weight: 600;
  color: #e8eaf6;
  margin: 0 0 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.form-desc {
  font-size: 14px;
  color: rgba(144, 164, 210, 0.6);
  margin: 0;
}

/* ====== AI 区域 ====== */
.ai-section {
  margin-bottom: 0;
}

.ai-banner {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.08), rgba(64, 158, 255, 0.06));
  border: 1px solid rgba(230, 162, 60, 0.2);
  border-radius: 12px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.ai-banner-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background: rgba(230, 162, 60, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #e6a23c;
  flex-shrink: 0;
}

.ai-banner-text {
  flex: 1;
}

.ai-banner-text h4 {
  font-size: 15px;
  font-weight: 600;
  color: #e6a23c;
  margin: 0 0 4px;
}

.ai-banner-text p {
  font-size: 13px;
  color: rgba(144, 164, 210, 0.6);
  margin: 0;
}

.ai-banner-action {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}

.ai-input {
  width: 200px;
}

.ai-result-tag {
  margin-top: 12px;
  padding: 10px 16px;
  background: rgba(103, 194, 58, 0.08);
  border: 1px solid rgba(103, 194, 58, 0.2);
  border-radius: 8px;
  color: #67c23a;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
  animation: fadeIn 0.3s ease;
}

/* ====== 分割线 ====== */
.el-divider {
  border-color: rgba(64, 158, 255, 0.08);
  margin: 24px 0;
}

/* ====== 表单 ====== */
.form-section-title {
  font-size: 15px;
  font-weight: 600;
  color: rgba(144, 164, 210, 0.8);
  margin-bottom: 16px;
  padding-left: 10px;
  border-left: 3px solid #409eff;
}

.uav-form :deep(.el-form-item__label) {
  color: rgba(144, 164, 210, 0.8);
}

.uav-form :deep(.el-input__wrapper),
.uav-form :deep(.el-input-number) {
  background: rgba(20, 30, 70, 0.6);
  border: 1px solid rgba(64, 158, 255, 0.1);
  box-shadow: none;
}

.uav-form :deep(.el-input__wrapper:hover),
.uav-form :deep(.el-input-number:hover) {
  border-color: rgba(64, 158, 255, 0.3);
}

.uav-form :deep(.el-input__wrapper.is-focus) {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.uav-form :deep(.el-input__inner) {
  color: #e8eaf6;
}

.uav-form :deep(.el-input__inner::placeholder) {
  color: rgba(144, 164, 210, 0.3);
}

.unit-label {
  display: block;
  font-size: 12px;
  color: rgba(144, 164, 210, 0.4);
  margin-top: 2px;
}

.form-actions {
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid rgba(64, 158, 255, 0.08);
}
</style>
