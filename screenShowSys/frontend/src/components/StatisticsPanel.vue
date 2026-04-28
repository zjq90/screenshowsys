<template>
  <div class="statistics-panel">
    <div 
      v-for="stat in stats" 
      :key="stat.key" 
      class="stat-card"
      :class="`stat-${stat.key}`"
    >
      <div class="stat-icon">{{ stat.icon }}</div>
      <div class="stat-content">
        <div class="stat-value">{{ formatNumber(statistics[stat.key]) }}{{ stat.suffix }}</div>
        <div class="stat-label">{{ stat.label }}</div>
      </div>
      <div class="stat-trend" :class="stat.trend">
        {{ stat.trendText }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  statistics: {
    type: Object,
    default: () => ({})
  }
})

const stats = computed(() => [
  {
    key: 'totalVehicles',
    icon: '🚛',
    label: '车辆总数',
    suffix: '',
    trend: 'trend-up',
    trendText: '+2.5%'
  },
  {
    key: 'runningVehicles',
    icon: '🚀',
    label: '运行中',
    suffix: '',
    trend: 'trend-up',
    trendText: '正常'
  },
  {
    key: 'maintenanceVehicles',
    icon: '🔧',
    label: '维护中',
    suffix: '',
    trend: 'trend-down',
    trendText: '-1'
  },
  {
    key: 'faultVehicles',
    icon: '⚠️',
    label: '故障',
    suffix: '',
    trend: 'trend-down',
    trendText: '待处理'
  }
])

const formatNumber = (num) => {
  if (num === null || num === undefined) return '0'
  return num.toLocaleString('zh-CN')
}
</script>

<style scoped>
.statistics-panel {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  height: 100%;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
}

.stat-icon {
  font-size: 36px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  background: linear-gradient(135deg, #00d4ff, #00ffcc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-card.stat-runningVehicles .stat-value {
  background: linear-gradient(135deg, #00ff99, #00ffcc);
  -webkit-background-clip: text;
  background-clip: text;
}

.stat-card.stat-maintenanceVehicles .stat-value {
  background: linear-gradient(135deg, #ffcc00, #ff9900);
  -webkit-background-clip: text;
  background-clip: text;
}

.stat-card.stat-faultVehicles .stat-value {
  background: linear-gradient(135deg, #ff4444, #ff6666);
  -webkit-background-clip: text;
  background-clip: text;
}

.stat-label {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 4px;
}
</style>
