<template>
  <div class="pie-chart-panel panel">
    <div class="panel-header">
      <span class="panel-title">车辆状态分布</span>
    </div>
    <div class="panel-body">
      <div class="chart-container">
        <div ref="chartRef" class="pie-chart"></div>
      </div>
      
      <div class="summary-info">
        <div class="info-item">
          <span class="info-label">总运营里程</span>
          <span class="info-value">{{ formatMileage(faultData.totalMileage) }}</span>
          <span class="info-unit">万公里</span>
        </div>
      </div>
      
      <div class="legend-list">
        <div 
          v-for="item in legendItems" 
          :key="item.name"
          class="legend-item"
        >
          <span class="legend-color" :style="{ background: item.color }"></span>
          <span class="legend-name">{{ item.name }}</span>
          <span class="legend-value">{{ item.value }}辆</span>
          <span class="legend-percent">{{ item.percent }}%</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  faultData: {
    type: Object,
    default: () => ({})
  }
})

const chartRef = ref(null)
let chartInstance = null

const legendItems = computed(() => {
  const pieData = props.faultData.pieData || []
  const total = props.faultData.total || 1
  
  const colorMap = {
    '运行中': '#00ff99',
    '维护中': '#ffcc00',
    '故障': '#ff4444'
  }
  
  return pieData.map(item => ({
    name: item.name,
    value: item.value,
    color: colorMap[item.name] || '#88ccff',
    percent: ((item.value / total) * 100).toFixed(1)
  }))
})

const formatMileage = (mileage) => {
  if (!mileage) return '0'
  return (mileage / 10000).toFixed(1)
}

const renderChart = () => {
  if (!chartRef.value) return
  
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }
  
  const pieData = props.faultData.pieData || []
  
  const colorMap = {
    '运行中': '#00ff99',
    '维护中': '#ffcc00',
    '故障': '#ff4444'
  }
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(10, 22, 40, 0.95)',
      borderColor: 'rgba(0, 212, 255, 0.5)',
      borderWidth: 1,
      textStyle: {
        color: '#ffffff'
      },
      formatter: '{b}: {c}辆 ({d}%)'
    },
    series: [
      {
        name: '车辆状态',
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: 'rgba(10, 22, 40, 1)',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 12,
            fontWeight: 'bold',
            color: '#ffffff'
          },
          itemStyle: {
            shadowBlur: 15,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 212, 255, 0.5)'
          }
        },
        labelLine: {
          show: false
        },
        data: pieData.map(item => ({
          name: item.name,
          value: item.value,
          itemStyle: {
            color: colorMap[item.name] || '#88ccff'
          }
        }))
      }
    ]
  }
  
  chartInstance.setOption(option)
}

const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

onMounted(() => {
  renderChart()
  window.addEventListener('resize', handleResize)
})

watch(() => props.faultData, () => {
  renderChart()
}, { deep: true })

onUnmounted(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.pie-chart-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.panel-body {
  flex: 1;
  padding: 8px 16px;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.chart-container {
  flex: 1;
  min-height: 0;
}

.pie-chart {
  width: 100%;
  height: 100%;
}

.summary-info {
  padding: 8px 0;
  border-top: 1px solid var(--border-color);
  margin-top: 8px;
}

.info-item {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--text-muted);
}

.info-value {
  font-size: 20px;
  font-weight: bold;
  background: linear-gradient(135deg, #00d4ff, #00ffcc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.info-unit {
  font-size: 12px;
  color: var(--text-secondary);
}

.legend-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-top: 8px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.legend-color {
  width: 10px;
  height: 10px;
  border-radius: 2px;
}

.legend-name {
  flex: 1;
  color: var(--text-secondary);
}

.legend-value {
  color: var(--text-primary);
  font-weight: 500;
  min-width: 35px;
  text-align: right;
}

.legend-percent {
  color: var(--primary-color);
  min-width: 45px;
  text-align: right;
}
</style>
