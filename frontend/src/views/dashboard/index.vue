<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="(stat, index) in stats" :key="index">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: stat.bgColor }">
              <el-icon :size="28" :color="stat.iconColor">{{ stat.icon }}</el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>健康趋势图表</span>
              <el-radio-group v-model="chartType" size="small" @change="updateChart">
                <el-radio-button value="bloodPressure">血压趋势</el-radio-button>
                <el-radio-button value="heartRate">心率趋势</el-radio-button>
                <el-radio-button value="bloodGlucose">血糖趋势</el-radio-button>
                <el-radio-button value="weight">体重趋势</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>最新体征数据</span>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="测量时间">
              {{ latestVitals?.recordTime || '--' }}
            </el-descriptions-item>
            <el-descriptions-item label="血压">
              <span :class="bloodPressureStatus">{{ latestVitals?.systolicPressure }}/{{ latestVitals?.diastolicPressure }} mmHg</span>
            </el-descriptions-item>
            <el-descriptions-item label="心率">
              <span :class="heartRateStatus">{{ latestVitals?.heartRate }} 次/分</span>
            </el-descriptions-item>
            <el-descriptions-item label="体温">
              {{ latestVitals?.temperature || '--' }} °C
            </el-descriptions-item>
            <el-descriptions-item label="血氧饱和度">
              {{ latestVitals?.oxygenSaturation || '--' }} %
            </el-descriptions-item>
            <el-descriptions-item label="血糖">
              <span :class="bloodGlucoseStatus">{{ latestVitals?.bloodGlucose || '--' }} mmol/L</span>
            </el-descriptions-item>
            <el-descriptions-item label="体重">
              {{ latestVitals?.weight || '--' }} kg
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快速录入体征数据</span>
          </template>
          <el-form :model="vitalsForm" label-width="100px" size="small">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="收缩压">
                  <el-input v-model.number="vitalsForm.systolicPressure" placeholder="mmHg" type="number" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="舒张压">
                  <el-input v-model.number="vitalsForm.diastolicPressure" placeholder="mmHg" type="number" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="心率">
                  <el-input v-model.number="vitalsForm.heartRate" placeholder="次/分" type="number" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="体温">
                  <el-input v-model.number="vitalsForm.temperature" placeholder="°C" type="number" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="血氧饱和度">
                  <el-input v-model.number="vitalsForm.oxygenSaturation" placeholder="%" type="number" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="血糖">
                  <el-input v-model.number="vitalsForm.bloodGlucose" placeholder="mmol/L" type="number" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="体重">
              <el-input v-model.number="vitalsForm.weight" placeholder="kg" type="number" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleSaveVitals">
                保存数据
              </el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>健康预警</span>
              <el-button type="primary" link size="small">查看全部</el-button>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(alert, index) in alerts"
              :key="index"
              :type="alert.type"
              :timestamp="alert.time"
              placement="top"
            >
              <el-card :shadow="alert.urgent ? 'hover' : 'never'" :class="{ 'urgent-alert': alert.urgent }">
                <h4>{{ alert.title }}</h4>
                <p style="color: #909399; font-size: 12px; margin-top: 8px;">{{ alert.content }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-if="alerts.length === 0" description="暂无预警信息" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  HeartFilled,
  DataAnalysis,
  Warning,
  Clock
} from '@element-plus/icons-vue'
import { getLatestVitals, getVitalsTrend, addVitals, getAlertList } from '@/api/health'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const trendChartRef = ref(null)
let trendChart = null

const chartType = ref('bloodPressure')
const saving = ref(false)
const latestVitals = ref(null)
const trendData = ref(null)

const stats = computed(() => [
  {
    icon: HeartFilled,
    value: latestVitals.value?.heartRate || '--',
    label: '心率(次/分)',
    bgColor: '#f0f9eb',
    iconColor: '#67c23a'
  },
  {
    icon: DataAnalysis,
    value: latestVitals.value?.bloodGlucose || '--',
    label: '血糖(mmol/L)',
    bgColor: '#ecf5ff',
    iconColor: '#409eff'
  },
  {
    icon: Warning,
    value: latestVitals.value ? `${latestVitals.value.systolicPressure}/${latestVitals.value.diastolicPressure}` : '--',
    label: '血压(mmHg)',
    bgColor: '#fef0f0',
    iconColor: '#f56c6c'
  },
  {
    icon: Clock,
    value: latestVitals.value?.weight || '--',
    label: '体重(kg)',
    bgColor: '#fdf6ec',
    iconColor: '#e6a23c'
  }
])

const vitalsForm = reactive({
  systolicPressure: null,
  diastolicPressure: null,
  heartRate: null,
  temperature: null,
  oxygenSaturation: null,
  bloodGlucose: null,
  weight: null
})

const alerts = ref([])

const bloodPressureStatus = computed(() => {
  if (!latestVitals.value) return ''
  const sp = latestVitals.value.systolicPressure
  const dp = latestVitals.value.diastolicPressure
  if (sp > 140 || dp > 90) return 'text-red'
  if (sp < 90 || dp < 60) return 'text-blue'
  return 'text-green'
})

const heartRateStatus = computed(() => {
  if (!latestVitals.value?.heartRate) return ''
  const hr = latestVitals.value.heartRate
  if (hr > 100) return 'text-red'
  if (hr < 60) return 'text-blue'
  return 'text-green'
})

const bloodGlucoseStatus = computed(() => {
  if (!latestVitals.value?.bloodGlucose) return ''
  const bg = latestVitals.value.bloodGlucose
  if (bg > 7.0) return 'text-red'
  if (bg < 3.9) return 'text-blue'
  return 'text-green'
})

const initChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  updateChart()
}

const updateChart = () => {
  if (!trendChart) return
  
  const dates = trendData.value?.dates || ['2024-01-10', '2024-01-11', '2024-01-12', '2024-01-13', '2024-01-14', '2024-01-15']
  
  let option = {}
  
  switch (chartType.value) {
    case 'bloodPressure':
      option = {
        title: { text: '血压趋势' },
        tooltip: { trigger: 'axis' },
        legend: { data: ['收缩压', '舒张压'] },
        xAxis: { type: 'category', data: dates },
        yAxis: { type: 'value', name: 'mmHg' },
        series: [
          { name: '收缩压', type: 'line', smooth: true, data: trendData.value?.systolicPressures || [120, 118, 122, 119, 125, 121] },
          { name: '舒张压', type: 'line', smooth: true, data: trendData.value?.diastolicPressures || [80, 78, 82, 79, 85, 81] }
        ]
      }
      break
    case 'heartRate':
      option = {
        title: { text: '心率趋势' },
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: dates },
        yAxis: { type: 'value', name: '次/分' },
        series: [
          { name: '心率', type: 'line', smooth: true, areaStyle: {}, data: trendData.value?.heartRates || [72, 75, 70, 68, 73, 71] }
        ]
      }
      break
    case 'bloodGlucose':
      option = {
        title: { text: '血糖趋势' },
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: dates },
        yAxis: { type: 'value', name: 'mmol/L' },
        series: [
          { name: '血糖', type: 'line', smooth: true, areaStyle: {}, data: trendData.value?.bloodGlucoses || [5.6, 5.8, 5.5, 5.4, 5.9, 5.7] }
        ]
      }
      break
    case 'weight':
      option = {
        title: { text: '体重趋势' },
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: dates },
        yAxis: { type: 'value', name: 'kg' },
        series: [
          { name: '体重', type: 'line', smooth: true, areaStyle: {}, data: trendData.value?.weights || [68.5, 68.3, 68.1, 68.2, 67.9, 67.8] }
        ]
      }
      break
  }
  
  trendChart.setOption(option)
}

const fetchLatestVitals = async () => {
  try {
    const res = await getLatestVitals()
    if (res.code === 200 && res.data) {
      latestVitals.value = {
        ...res.data,
        recordTime: res.data.recordTime ? dayjs(res.data.recordTime).format('YYYY-MM-DD HH:mm') : '--'
      }
    }
  } catch (error) {
    console.error('获取最新体征数据失败:', error)
  }
}

const fetchTrendData = async () => {
  try {
    const endDate = dayjs().format('YYYY-MM-DD HH:mm:ss')
    const startDate = dayjs().subtract(7, 'day').format('YYYY-MM-DD HH:mm:ss')
    const res = await getVitalsTrend({ startDate, endDate })
    if (res.code === 200) {
      trendData.value = res.data
      nextTick(updateChart)
    }
  } catch (error) {
    console.error('获取趋势数据失败:', error)
  }
}

const handleSaveVitals = async () => {
  const hasData = Object.values(vitalsForm).some(v => v !== null)
  if (!hasData) {
    ElMessage.warning('请至少填写一项体征数据')
    return
  }

  saving.value = true
  try {
    const data = { ...vitalsForm }
    Object.keys(data).forEach(key => {
      if (data[key] === null) delete data[key]
    })
    const res = await addVitals(data)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      resetForm()
      fetchLatestVitals()
      fetchTrendData()
    }
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

const resetForm = () => {
  Object.assign(vitalsForm, {
    systolicPressure: null,
    diastolicPressure: null,
    heartRate: null,
    temperature: null,
    oxygenSaturation: null,
    bloodGlucose: null,
    weight: null
  })
}

const handleResize = () => {
  trendChart?.resize()
}

const fetchAlerts = async () => {
  try {
    const res = await getAlertList({ limit: 10 })
    if (res.code === 200 && res.data) {
      alerts.value = res.data.map(alert => {
        let type = 'info'
        if (alert.alertLevel === 3) {
          type = 'danger'
        } else if (alert.alertLevel === 2) {
          type = 'warning'
        } else if (alert.alertLevel === 1) {
          type = 'primary'
        }
        
        return {
          id: alert.id,
          title: alert.title,
          content: alert.content,
          time: alert.createTime ? dayjs(alert.createTime).format('YYYY-MM-DD HH:mm') : '',
          type: type,
          urgent: alert.alertLevel === 3,
          status: alert.status,
          alertLevel: alert.alertLevel
        }
      })
    }
  } catch (error) {
    console.error('获取预警列表失败:', error)
  }
}

onMounted(() => {
  fetchLatestVitals()
  fetchTrendData()
  fetchAlerts()
  nextTick(initChart)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.dashboard {
  min-height: 100%;
}

.stat-card {
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: 350px;
  width: 100%;
}

.urgent-alert {
  border-left: 3px solid #f56c6c !important;
}

.text-red {
  color: #f56c6c;
  font-weight: 600;
}

.text-green {
  color: #67c23a;
  font-weight: 600;
}

.text-blue {
  color: #409eff;
  font-weight: 600;
}
</style>
