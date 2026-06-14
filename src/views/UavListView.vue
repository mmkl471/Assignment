<template>
  <div class="uav-list-page">
    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon total">
          <el-icon><Box /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ page.total }}</div>
          <div class="stat-label">设备总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon active">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ activeCount }}</div>
          <div class="stat-label">正常运行</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon stopped">
          <el-icon><CircleClose /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stoppedCount }}</div>
          <div class="stat-label">已停用</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon ai">
          <el-icon><MagicStick /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ aiCount }}</div>
          <div class="stat-label">AI 生成</div>
        </div>
      </div>
    </div>

    <!-- 搜索和操作栏 -->
    <div class="search-bar">
      <div class="search-fields">
        <el-input
          v-model="query.model"
          placeholder="搜索型号"
          clearable
          :prefix-icon="Search"
          class="search-input"
        />
        <el-input
          v-model="query.uavCode"
          placeholder="搜索注册编号"
          clearable
          class="search-input"
        />
        <el-select v-model="query.status" placeholder="设备状态" clearable class="search-select">
          <el-option label="正常" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
        <el-select v-model="query.aiGenerated" placeholder="生成方式" clearable class="search-select">
          <el-option label="AI 生成" :value="1" />
          <el-option label="手动录入" :value="0" />
        </el-select>
      </div>
      <div class="search-actions">
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        <el-button type="success" :icon="Plus" @click="$router.push('/uav/add')">新增设备</el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="table-card">
      <el-table
        :data="page.rows"
        stripe
        class="dark-table"
        v-loading="loading"
      >
        <el-table-column prop="uavCode" label="注册编号" width="140" />
        <el-table-column prop="model" label="型号" min-width="120">
          <template #default="{ row }">
            <span>{{ row.model }}</span>
            <el-tag v-if="row.aiGenerated === 1" size="small" type="warning" class="ai-tag">
              <el-icon><MagicStick /></el-icon> AI
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="manufacturer" label="制造商" width="120" />
        <el-table-column prop="maxPayload" label="载重(kg)" width="100" align="right" />
        <el-table-column prop="maxAltitude" label="高度(m)" width="90" align="right" />
        <el-table-column prop="maxFlightTime" label="续航(min)" width="90" align="right" />
        <el-table-column prop="maxSpeed" label="速度(m/s)" width="100" align="right" />
        <el-table-column prop="wingspan" label="翼展(cm)" width="90" align="right" />
        <el-table-column prop="weight" label="自重(kg)" width="90" align="right" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="dark" round>
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link :icon="Edit" @click="$router.push(`/uav/edit/${row.id}`)">
              编辑
            </el-button>
            <el-button size="small" type="danger" link :icon="Delete" @click="handleDelete(row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-area">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="page.total"
          :page-sizes="[10, 20, 50]"
          @current-change="handleSearch"
          @size-change="handleSearch"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Plus, Edit, Delete,
  Box, CircleCheck, CircleClose, MagicStick
} from '@element-plus/icons-vue'
import { getUavList, deleteUav } from '../api/uav'

const loading = ref(false)
const query = reactive({
  model: '', uavCode: '', status: null, aiGenerated: null,
  pageNum: 1, pageSize: 10
})
const page = reactive({ total: 0, rows: [] })

const activeCount = computed(() => page.rows.filter(r => r.status === 1).length)
const stoppedCount = computed(() => page.rows.filter(r => r.status === 0).length)
const aiCount = computed(() => page.rows.filter(r => r.aiGenerated === 1).length)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getUavList(query)
    page.total = res.data.total
    page.rows = res.data.rows || []
  } catch (e) {
    ElMessage.error(e.message || '获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.pageNum = 1
  fetchData()
}

const handleReset = () => {
  query.model = ''
  query.uavCode = ''
  query.status = null
  query.aiGenerated = null
  handleSearch()
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该设备吗？删除后不可恢复。', '删除确认', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
    })
    await deleteUav(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message)
  }
}

onMounted(fetchData)
</script>

<style scoped>
.uav-list-page {
  animation: fadeIn 0.4s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* ====== 统计卡片 ====== */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: rgba(17, 24, 39, 0.6);
  border: 1px solid rgba(64, 158, 255, 0.08);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s;
}

.stat-card:hover {
  border-color: rgba(64, 158, 255, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.stat-icon.total {
  background: rgba(64, 158, 255, 0.15);
  color: #409eff;
}

.stat-icon.active {
  background: rgba(103, 194, 58, 0.15);
  color: #67c23a;
}

.stat-icon.stopped {
  background: rgba(245, 108, 108, 0.15);
  color: #f56c6c;
}

.stat-icon.ai {
  background: rgba(230, 162, 60, 0.15);
  color: #e6a23c;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #e8eaf6;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: rgba(144, 164, 210, 0.6);
  margin-top: 4px;
}

/* ====== 搜索栏 ====== */
.search-bar {
  background: rgba(17, 24, 39, 0.6);
  border: 1px solid rgba(64, 158, 255, 0.08);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.search-fields {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.search-input {
  width: 180px;
}

.search-select {
  width: 130px;
}

.search-actions {
  display: flex;
  gap: 8px;
}

/* ====== 表格卡片 ====== */
.table-card {
  background: rgba(17, 24, 39, 0.6);
  border: 1px solid rgba(64, 158, 255, 0.08);
  border-radius: 12px;
  padding: 20px;
}

.ai-tag {
  margin-left: 6px;
  vertical-align: middle;
}

.ai-tag .el-icon {
  margin-right: 2px;
}

/* ====== 深色表格覆盖 ====== */
.dark-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.dark-table :deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(64, 158, 255, 0.06);
  --el-table-row-hover-bg-color: rgba(64, 158, 255, 0.08);
  --el-table-border-color: rgba(64, 158, 255, 0.08);
  --el-table-text-color: rgba(228, 231, 241, 0.85);
  --el-table-header-text-color: rgba(144, 164, 210, 0.8);
}

.dark-table :deep(.el-table__body tr.el-table__row--striped td.el-table__cell) {
  background: rgba(255, 255, 255, 0.02);
}

/* ====== 分页 ====== */
.pagination-area {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.pagination-area :deep(.el-pagination) {
  --el-pagination-bg-color: rgba(20, 30, 70, 0.6);
  --el-pagination-text-color: rgba(144, 164, 210, 0.7);
  --el-pagination-button-bg-color: rgba(20, 30, 70, 0.6);
  --el-pagination-hover-color: #409eff;
}

.pagination-area :deep(.el-pager li.is-active) {
  background: #409eff !important;
  color: #fff !important;
}
</style>
