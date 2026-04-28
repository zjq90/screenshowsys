<template>
  <div class="province-list-panel panel">
    <div class="panel-header">
      <span class="panel-title">各省车辆运行情况</span>
    </div>
    <div class="panel-body">
      <div class="list-container">
        <div 
          v-for="province in sortedProvinces" 
          :key="province.provinceCode"
          class="list-item"
          @click="handleSelect(province)"
        >
          <div class="item-left">
            <span class="rank" :class="`rank-${getRankIndex(province)}`">
              {{ getRankIndex(province) + 1 }}
            </span>
            <span class="province-name">{{ province.provinceName }}</span>
          </div>
          <div class="item-right">
            <div class="progress-bar">
              <div 
                class="progress-fill" 
                :style="{ width: getProgressWidth(province) }"
              ></div>
            </div>
            <span class="vehicle-count">{{ province.vehicleCount }}辆</span>
          </div>
        </div>
        
        <div v-if="sortedProvinces.length === 0" class="empty-state">
          暂无数据
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  provinceVehicles: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['select'])

const sortedProvinces = computed(() => {
  return [...props.provinceVehicles]
    .filter(p => p.vehicleCount > 0)
    .sort((a, b) => b.vehicleCount - a.vehicleCount)
})

const maxVehicleCount = computed(() => {
  if (sortedProvinces.value.length === 0) return 1
  return Math.max(...sortedProvinces.value.map(p => p.vehicleCount))
})

const getRankIndex = (province) => {
  return sortedProvinces.value.findIndex(p => p.provinceCode === province.provinceCode)
}

const getProgressWidth = (province) => {
  const percentage = (province.vehicleCount / maxVehicleCount.value) * 100
  return `${percentage}%`
}

const handleSelect = (province) => {
  emit('select', province)
}
</script>

<style scoped>
.province-list-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.panel-body {
  flex: 1;
  padding: 8px;
  min-height: 0;
  overflow: hidden;
}

.list-container {
  height: 100%;
  overflow-y: auto;
  padding-right: 4px;
}

.list-container::-webkit-scrollbar {
  width: 4px;
}

.list-container::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 2px;
}

.list-container::-webkit-scrollbar-thumb {
  background: rgba(0, 212, 255, 0.3);
  border-radius: 2px;
}

.list-container::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 212, 255, 0.5);
}

.list-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  margin-bottom: 4px;
  border-radius: 4px;
  background: rgba(0, 212, 255, 0.03);
  border: 1px solid rgba(0, 212, 255, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
}

.list-item:hover {
  background: rgba(0, 212, 255, 0.1);
  border-color: rgba(0, 212, 255, 0.3);
}

.item-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rank {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  font-size: 11px;
  font-weight: bold;
  background: rgba(0, 212, 255, 0.1);
  color: var(--text-secondary);
}

.rank.rank-0 {
  background: linear-gradient(135deg, #ffd700, #ffcc00);
  color: #000;
}

.rank.rank-1 {
  background: linear-gradient(135deg, #c0c0c0, #b0b0b0);
  color: #000;
}

.rank.rank-2 {
  background: linear-gradient(135deg, #cd7f32, #b87333);
  color: #000;
}

.province-name {
  font-size: 13px;
  color: var(--text-primary);
}

.item-right {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 120px;
}

.progress-bar {
  flex: 1;
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--primary-color), var(--accent-color));
  border-radius: 2px;
  transition: width 0.5s ease;
}

.vehicle-count {
  font-size: 12px;
  font-weight: bold;
  color: var(--primary-color);
  min-width: 40px;
  text-align: right;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: var(--text-muted);
  font-size: 14px;
}
</style>
