<template>
  <div class="modal-overlay" @click.self="handleClose">
    <div class="modal-content">
      <div class="modal-header">
        <h3 class="modal-title">
          <span class="title-icon">🚛</span>
          车辆详情 - {{ vehicle?.vehicleNo }}
        </h3>
        <button class="modal-close" @click="handleClose">×</button>
      </div>
      
      <div class="modal-body">
        <div class="vehicle-status">
          <span class="status-badge" :class="getStatusClass(vehicle?.status)">
            <span class="status-dot"></span>
            {{ vehicle?.statusName || '未知' }}
          </span>
        </div>
        
        <div class="detail-section">
          <h4 class="section-title">基本信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">车牌号</span>
              <span class="info-value">{{ vehicle?.vehicleNo }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">品牌型号</span>
              <span class="info-value">{{ vehicle?.brand }} {{ vehicle?.model }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">载重</span>
              <span class="info-value">{{ vehicle?.loadCapacity }} 吨</span>
            </div>
            <div class="info-item">
              <span class="info-label">总行驶里程</span>
              <span class="info-value">{{ formatNumber(vehicle?.totalMileage) }} 公里</span>
            </div>
            <div class="info-item">
              <span class="info-label">当前位置</span>
              <span class="info-value">{{ vehicle?.currentProvinceName }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">当前速度</span>
              <span class="info-value">{{ vehicle?.speed || 0 }} km/h</span>
            </div>
          </div>
        </div>
        
        <div class="detail-section" v-if="vehicle?.fuelLevel !== null">
          <h4 class="section-title">车辆状态</h4>
          <div class="fuel-section">
            <div class="info-item fuel-item">
              <span class="info-label">油量</span>
              <div class="fuel-display">
                <div class="fuel-bar">
                  <div 
                    class="fuel-fill" 
                    :class="getFuelClass(vehicle?.fuelLevel)"
                    :style="{ width: `${vehicle?.fuelLevel || 0}%` }"
                  ></div>
                </div>
                <span class="fuel-value">{{ vehicle?.fuelLevel || 0 }}%</span>
              </div>
            </div>
            <div class="info-item">
              <span class="info-label">最后更新时间</span>
              <span class="info-value">{{ vehicle?.lastUpdateTime }}</span>
            </div>
          </div>
        </div>
        
        <div class="detail-section" v-if="vehicle?.driverName">
          <h4 class="section-title">司机信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">司机姓名</span>
              <span class="info-value">{{ vehicle?.driverName }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">联系电话</span>
              <span class="info-value">{{ vehicle?.driverPhone || '暂无' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">驾驶证类型</span>
              <span class="info-value">{{ vehicle?.licenseType || '暂无' }}</span>
            </div>
          </div>
        </div>
        
        <div class="detail-section" v-if="vehicle?.currentRoute">
          <h4 class="section-title">当前运输路线</h4>
          <div class="route-info">
            <div class="route-path">
              <div class="route-point start">
                <span class="point-dot"></span>
                <span class="point-name">{{ vehicle?.currentRoute?.startProvinceName }}</span>
              </div>
              <div class="route-arrow">→</div>
              <div class="route-point end">
                <span class="point-dot"></span>
                <span class="point-name">{{ vehicle?.currentRoute?.endProvinceName }}</span>
              </div>
            </div>
            <div class="route-details">
              <div class="info-item">
                <span class="info-label">出发时间</span>
                <span class="info-value">{{ vehicle?.currentRoute?.startTime }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">预计到达</span>
                <span class="info-value">{{ vehicle?.currentRoute?.expectedArrivalTime }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">总距离</span>
                <span class="info-value">{{ formatNumber(vehicle?.currentRoute?.totalDistance) }} 公里</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="modal-footer">
        <button class="btn btn-secondary" @click="handleClose">关闭</button>
        <button class="btn btn-primary" @click="handleTracking">
          <span>📍</span>
          实时追踪
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  vehicle: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close', 'start-tracking'])

const getStatusClass = (status) => {
  switch (status) {
    case 1: return 'status-running'
    case 2: return 'status-maintenance'
    case 3: return 'status-fault'
    default: return ''
  }
}

const getFuelClass = (level) => {
  if (level >= 60) return 'fuel-high'
  if (level >= 30) return 'fuel-medium'
  return 'fuel-low'
}

const formatNumber = (num) => {
  if (num === null || num === undefined) return '0'
  return num.toLocaleString('zh-CN')
}

const handleClose = () => {
  emit('close')
}

const handleTracking = () => {
  emit('start-tracking', props.vehicle)
}
</script>

<style scoped>
.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  border-bottom: 1px solid var(--border-color);
}

.modal-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  color: var(--primary-color);
}

.title-icon {
  font-size: 24px;
}

.modal-body {
  padding: 24px;
  max-height: 60vh;
  overflow-y: auto;
}

.vehicle-status {
  margin-bottom: 20px;
}

.detail-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-color);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--text-muted);
}

.info-value {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
}

.fuel-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.fuel-item {
  flex-direction: row;
  align-items: center;
  gap: 12px;
}

.fuel-display {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
}

.fuel-bar {
  flex: 1;
  height: 8px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  overflow: hidden;
}

.fuel-fill {
  height: 100%;
  border-radius: 4px;
  transition: all 0.5s ease;
}

.fuel-fill.fuel-high {
  background: linear-gradient(90deg, #00ff99, #00cc77);
}

.fuel-fill.fuel-medium {
  background: linear-gradient(90deg, #ffcc00, #ff9900);
}

.fuel-fill.fuel-low {
  background: linear-gradient(90deg, #ff4444, #ff6666);
}

.fuel-value {
  min-width: 50px;
  text-align: right;
  font-weight: bold;
  color: var(--text-primary);
}

.route-info {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.route-path {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  padding: 16px;
  background: rgba(0, 212, 255, 0.05);
  border-radius: 8px;
  border: 1px dashed var(--border-color);
}

.route-point {
  display: flex;
  align-items: center;
  gap: 8px;
}

.point-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.route-point.start .point-dot {
  background: #00ff99;
  box-shadow: 0 0 10px #00ff99;
}

.route-point.end .point-dot {
  background: #ff4444;
  box-shadow: 0 0 10px #ff4444;
}

.point-name {
  font-weight: bold;
  color: var(--text-primary);
}

.route-arrow {
  font-size: 20px;
  color: var(--primary-color);
  font-weight: bold;
}

.route-details {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid var(--border-color);
}
</style>
