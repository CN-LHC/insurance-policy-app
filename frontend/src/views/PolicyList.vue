<template>
  <div class="policy-list">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="车型">
          <el-select v-model="searchForm.carTypeId" placeholder="全部车型" clearable style="width: 160px">
            <el-option v-for="item in carTypes" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="承保公司">
          <el-select v-model="searchForm.companyId" placeholder="全部公司" clearable style="width: 180px">
            <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="承保区域">
          <el-select v-model="searchForm.coverageAreaId" placeholder="全部区域" clearable style="width: 160px">
            <el-option v-for="item in areas" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索细则/条件/注意事项" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 工具栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增政策
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="carTypeName" label="车型" width="120" />
        <el-table-column prop="companyName" label="承保公司" width="160" />
        <el-table-column prop="coverageAreaName" label="承保区域" width="120" />
        <el-table-column prop="rules" label="细则" show-overflow-tooltip min-width="200" />
        <el-table-column prop="conditions" label="承保条件" show-overflow-tooltip min-width="180" />
        <el-table-column prop="rebateRules" label="返点规则" show-overflow-tooltip width="150" />
        <el-table-column prop="notes" label="注意事项" show-overflow-tooltip width="150" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑政策' : '新增政策'"
      width="700px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="车型" prop="carTypeId">
              <el-select v-model="formData.carTypeId" placeholder="请选择车型" style="width: 100%">
                <el-option v-for="item in carTypes" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="承保公司" prop="companyId">
              <el-select v-model="formData.companyId" placeholder="请选择承保公司" style="width: 100%">
                <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="承保区域" prop="coverageAreaId">
              <el-select v-model="formData.coverageAreaId" placeholder="请选择承保区域" style="width: 100%">
                <el-option v-for="item in areas" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="返点规则" prop="rebateRules">
              <el-input v-model="formData.rebateRules" placeholder="请输入返点规则" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="细则" prop="rules">
          <el-input v-model="formData.rules" type="textarea" :rows="3" placeholder="请输入细则" />
        </el-form-item>
        <el-form-item label="承保条件" prop="conditions">
          <el-input v-model="formData.conditions" type="textarea" :rows="3" placeholder="请输入承保条件" />
        </el-form-item>
        <el-form-item label="注意事项" prop="notes">
          <el-input v-model="formData.notes" type="textarea" :rows="3" placeholder="请输入注意事项" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { policyApi, carTypeApi, companyApi, areaApi } from '../api'

// 下拉选项数据
const carTypes = ref([])
const companies = ref([])
const areas = ref([])

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 搜索表单
const searchForm = reactive({
  carTypeId: null,
  companyId: null,
  coverageAreaId: null,
  keyword: ''
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 弹窗相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

const formData = reactive({
  id: null,
  carTypeId: null,
  companyId: null,
  coverageAreaId: null,
  rules: '',
  conditions: '',
  rebateRules: '',
  notes: ''
})

const formRules = {
  carTypeId: [{ required: true, message: '请选择车型', trigger: 'change' }],
  companyId: [{ required: true, message: '请选择承保公司', trigger: 'change' }],
  coverageAreaId: [{ required: true, message: '请选择承保区域', trigger: 'change' }]
}

// 加载下拉选项数据
const loadOptions = async () => {
  try {
    const [carTypeRes, companyRes, areaRes] = await Promise.all([
      carTypeApi.list(),
      companyApi.list(),
      areaApi.list()
    ])
    carTypes.value = carTypeRes.data
    companies.value = companyRes.data
    areas.value = areaRes.data
  } catch (error) {
    console.error('加载选项失败:', error)
  }
}

// 加载列表数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    const res = await policyApi.list(params)
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    carTypeId: null,
    companyId: null,
    coverageAreaId: null,
    keyword: ''
  })
  handleSearch()
}

// 分页变化
const handleSizeChange = () => {
  pagination.pageNum = 1
  loadData()
}

const handleCurrentChange = () => {
  loadData()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, {
    id: null,
    carTypeId: null,
    companyId: null,
    coverageAreaId: null,
    rules: '',
    conditions: '',
    rebateRules: '',
    notes: ''
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    carTypeId: row.carTypeId,
    companyId: row.companyId,
    coverageAreaId: row.coverageAreaId,
    rules: row.rules || '',
    conditions: row.conditions || '',
    rebateRules: row.rebateRules || '',
    notes: row.notes || ''
  })
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条政策吗？', '提示', {
      type: 'warning'
    })
    await policyApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    
    if (isEdit.value) {
      await policyApi.update(formData.id, formData)
      ElMessage.success('更新成功')
    } else {
      await policyApi.create(formData)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadOptions()
  loadData()
})
</script>

<style scoped>
.policy-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.search-card {
  margin-bottom: 0;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.toolbar {
  display: flex;
  justify-content: flex-start;
}

.table-card {
  margin-bottom: 0;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
