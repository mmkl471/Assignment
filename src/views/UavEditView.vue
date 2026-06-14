<template>
  <div class="uav-edit-page">
    <div class="form-card">
      <!-- 页面标题 -->
      <div class="form-header">
        <h3 class="form-title">
          <el-icon><Edit /></el-icon>
          编辑无人机设备
        </h3>
        <p class="form-desc">修改设备信息，注册编号不可更改</p>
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
        v-loading="pageLoading"
      >
        <div class="form-section-title">基本信息</div>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="注册编号">
              <el-input v-model="form.uavCode" disabled />
              <span class="field-hint">注册编号创建后不可修改</span>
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
            <el-form-item label="设备状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">
                  <el-tag type="success" effect="plain" round>正常运行</el-tag>
                </el-radio>
                <el-radio :value="0">
                  <el-tag type="danger" effect="plain" round>停用</el-tag>
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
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

        <!-- AI 标识 -->
        <div v-if="form.aiGenerated === 1" class="ai-badge">
          <el-icon><MagicStick /></el-icon>
          该设备由 AI 自动生成
        </div>

        <!-- 操作按钮 -->
        <el-form-item class="form-actions">
          <el-button type="primary" size="large" :icon="Check" @click="handleSubmit">
            保存修改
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
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit, Check, Back, MagicStick } from '@element-plus/icons-vue'
import { getUavById, updateUav } from '../api/uav'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const pageLoading = ref(false)

const form = reactive({
  id: null, uavCode: '', model: '', manufacturer: '',
  maxPayload: null, maxAltitude: null, maxFlightTime: null,
  maxSpeed: null, wingspan: null, weight: null,
  status: 1, remark: '', aiGenerated: 0
})

const rules = {
  model: [{ required: true, message: '请输入型号', trigger: 'blur' }],
}

onMounted(async () => {
  pageLoading.value = true
  try {
    const res = await getUavById(route.params.id)
    Object.assign(form, res.data)
  } catch (e) {
    ElMessage.error(e.message || '获取设备信息失败')
  } finally {
    pageLoading.value = false
  }
})

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    await updateUav(form.id, form)
    ElMessage.success('设备信息修改成功！')
    router.push('/uav/list')
  } catch (e) {
    ElMessage.error(e.message || '修改失败')
  }
}
</script>

<style scoped>
.uav-edit-page {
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

.el-divider {
  border-color: rgba(64, 158, 255, 0.08);
  margin: 24px 0;
}

.form-section-title {
  font-size: 15px;
  font-weight: 600;
  color: rgba(144, 164, 210, 0.8);
  margin-bottom: 16px;
  padding-left: 10px;
  border-left: 3px solid #409eff;
}

.field-hint {
  display: block;
  font-size: 12px;
  color: rgba(144, 164, 210, 0.4);
  margin-top: 2px;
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

.uav-form :deep(.el-textarea__inner) {
  background: rgba(20, 30, 70, 0.6);
  border: 1px solid rgba(64, 158, 255, 0.1);
  color: #e8eaf6;
  box-shadow: none;
}

.uav-form :deep(.el-textarea__inner:focus) {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.unit-label {
  display: block;
  font-size: 12px;
  color: rgba(144, 164, 210, 0.4);
  margin-top: 2px;
}

.uav-form :deep(.el-radio__input.is-checked .el-radio__inner) {
  background: #409eff;
  border-color: #409eff;
}

.ai-badge {
  margin-top: 8px;
  padding: 10px 16px;
  background: rgba(230, 162, 60, 0.08);
  border: 1px solid rgba(230, 162, 60, 0.15);
  border-radius: 8px;
  color: #e6a23c;
  font-size: 13px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.form-actions {
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid rgba(64, 158, 255, 0.08);
}
</style>
