<template>
  <div class="modal-overlay" @click.self="handleClose">
    <div class="modal-content tracking-modal">
      <div class="modal-header">
        <h3 class="modal-title">
          <span class="title-icon">📍</span>
          实时追踪 - {{ activeVehicle?.vehicleNo }}
        </h3>
        <button class="modal-close" @click="handleClose">×</button>
      </div>
      
      <div class="modal-body">
        <div class="tracking-header">
          <div class="tracking-status">
            <span class="status-badge" :class="getStatusClass(activeVehicle?.status)">
              <span class="status-dot"></span>
              {{ activeVehicle?.statusName }}
            </span>
            <span class="speed-info">
              <span class="speed-value">{{ currentSpeed }}</span>
              <span class="speed-unit">km/h</span>
            </span>
            <span v-if="isRefreshing" class="refresh-indicator">
              <span class="refresh-spinner"></span>
              刷新中...
            </span>
          </div>
          
          <div class="tracking-time">
            <span class="time-label">当前时间</span>
            <span class="time-value">{{ currentTime }}</span>
          </div>
        </div>
        
        <div class="tracking-map-container">
          <div ref="mapRef" class="tracking-map"></div>
          
          <div class="map-overlay">
            <div class="route-info-bar">
              <div class="route-point start">
                <span class="point-marker start"></span>
                <span class="point-text">{{ startProvince || '起点' }}</span>
              </div>
              <div class="route-arrow">→</div>
              <div class="route-point end">
                <span class="point-marker end"></span>
                <span class="point-text">{{ endProvince || '终点' }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="tracking-info">
          <div class="info-row">
            <div class="info-box">
              <span class="box-label">当前位置</span>
              <span class="box-value">{{ activeVehicle?.currentProvinceName || '未知' }}</span>
            </div>
            <div class="info-box">
              <span class="box-label">油量</span>
              <span class="box-value">{{ activeVehicle?.fuelLevel || 0 }}%</span>
            </div>
            <div class="info-box">
              <span class="box-label">已行驶</span>
              <span class="box-value">{{ traveledDistance }} 公里</span>
            </div>
            <div class="info-box">
              <span class="box-label">剩余距离</span>
              <span class="box-value">{{ remainingDistance }} 公里</span>
            </div>
          </div>
        </div>
        
        <div class="progress-section">
          <div class="progress-label">
            <span>行驶进度</span>
            <span>{{ progressPercent }}%</span>
          </div>
          <div class="progress-bar-large">
            <div 
              class="progress-fill-large" 
              :style="{ width: `${progressPercent}%` }"
            ></div>
            <div 
              class="progress-indicator" 
              :style="{ left: `${progressPercent}%` }"
            >
              <span class="indicator-icon">🚛</span>
            </div>
          </div>
        </div>
        
        <div class="tracking-controls">
          <button 
            class="btn control-btn" 
            :class="isPlaying ? 'btn-secondary' : 'btn-primary'"
            @click="togglePlay"
          >
            <span>{{ isPlaying ? '⏸ 暂停' : '▶ 开始追踪' }}</span>
          </button>
          <button class="btn btn-secondary" @click="resetTracking">
            <span>🔄 重置</span>
          </button>
          <button class="btn btn-secondary" @click="speedUp">
            <span>⚡ 加速</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { vehicleApi } from '../api'

const props = defineProps({
  vehicle: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close'])

const mapRef = ref(null)
const currentTime = ref('')
const isPlaying = ref(false)
const currentPointIndex = ref(0)
const playSpeed = ref(1500)
let chartInstance = null
let playInterval = null
let chinaGeoJSON = null
let refreshInterval = null

const currentVehicle = ref(null)
const isRefreshing = ref(false)
const lastRefreshTime = ref(null)

const startProvince = computed(() => {
  return currentVehicle.value?.currentRoute?.startProvinceName || 
         props.vehicle?.currentRoute?.startProvinceName ||
         (displayPoints.value.length > 0 ? '起点' : '未知')
})

const endProvince = computed(() => {
  return currentVehicle.value?.currentRoute?.endProvinceName || 
         props.vehicle?.currentRoute?.endProvinceName ||
         (displayPoints.value.length > 0 ? '终点' : '未知')
})

const activeVehicle = computed(() => {
  return currentVehicle.value || props.vehicle
})

const locationHistory = computed(() => {
  const history = currentVehicle.value?.locationHistory || props.vehicle?.locationHistory || []
  if (history.length > 0) return history
  
  return [
    { lng: 116.4074, lat: 39.9042, speed: 60 },
    { lng: 116.5000, lat: 39.8500, speed: 65 },
    { lng: 116.6000, lat: 39.8000, speed: 68 },
    { lng: 116.7000, lat: 39.7500, speed: 65 },
    { lng: 116.8000, lat: 39.7000, speed: 70 },
    { lng: 116.9000, lat: 39.6500, speed: 68 },
    { lng: 117.0000, lat: 39.6000, speed: 72 }
  ]
})

const displayPoints = computed(() => locationHistory.value)

const currentSpeed = computed(() => {
  const point = locationHistory.value[currentPointIndex.value]
  return point?.speed || 0
})

const totalDistance = computed(() => {
  return props.vehicle?.currentRoute?.totalDistance || 500
})

const progressPercent = computed(() => {
  const ratio = currentPointIndex.value / Math.max(displayPoints.value.length - 1, 1)
  return Math.round(ratio * 100)
})

const traveledDistance = computed(() => {
  const ratio = currentPointIndex.value / Math.max(displayPoints.value.length - 1, 1)
  return Math.round(totalDistance.value * ratio)
})

const remainingDistance = computed(() => {
  return Math.round(totalDistance.value - traveledDistance.value)
})

const getStatusClass = (status) => {
  switch (status) {
    case 1: return 'status-running'
    case 2: return 'status-maintenance'
    case 3: return 'status-fault'
    default: return ''
  }
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN')
}

const refreshVehicleData = async () => {
  const vehicleId = activeVehicle.value?.id || props.vehicle?.id
  if (!vehicleId) return
  
  isRefreshing.value = true
  try {
    const response = await vehicleApi.getVehicleDetail(vehicleId)
    if (response.data.code === 200 && response.data.data) {
      const newData = response.data.data
      const oldData = currentVehicle.value || props.vehicle
      
      const oldHistoryLength = oldData?.locationHistory?.length || 0
      const newHistoryLength = newData.locationHistory?.length || 0
      
      currentVehicle.value = newData
      lastRefreshTime.value = new Date()
      
      if (newHistoryLength > oldHistoryLength && currentPointIndex.value >= oldHistoryLength - 1) {
        currentPointIndex.value = newHistoryLength - 1
      }
    }
  } catch (error) {
    console.error('刷新车辆数据失败:', error)
  } finally {
    isRefreshing.value = false
  }
}

const startRefreshInterval = () => {
  if (refreshInterval) return
  
  refreshVehicleData()
  
  refreshInterval = setInterval(() => {
    refreshVehicleData()
  }, 3000)
}

const stopRefreshInterval = () => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
    refreshInterval = null
  }
}

const loadMapData = async () => {
  try {
    const response = await fetch('https://geo.datav.aliyun.com/areas_v3/bound/100000_full.json')
    chinaGeoJSON = await response.json()
    echarts.registerMap('china', chinaGeoJSON)
    return true
  } catch (error) {
    console.error('加载地图数据失败:', error)
    return false
  }
}

const initMap = async () => {
  if (!mapRef.value) return
  
  const mapLoaded = await loadMapData()
  
  chartInstance = echarts.init(mapRef.value)
  
  await renderChart(mapLoaded)
}

const renderChart = async (useGeoMap = false) => {
  if (!chartInstance) return
  
  const points = displayPoints.value.map(p => [p.lng, p.lat])
  
  if (points.length < 2) return
  
  const minLng = Math.min(...points.map(p => p[0]))
  const maxLng = Math.max(...points.map(p => p[0]))
  const minLat = Math.min(...points.map(p => p[1]))
  const maxLat = Math.max(...points.map(p => p[1]))
  
  const centerLng = (minLng + maxLng) / 2
  const centerLat = (minLat + maxLat) / 2
  
  const lngRange = maxLng - minLng
  const latRange = maxLat - minLat
  const maxRange = Math.max(lngRange, latRange, 0.5)
  const zoom = Math.max(3, Math.min(12, 8 - Math.log(maxRange) / Math.log(2)))
  
  const traveledPoints = points.slice(0, currentPointIndex.value + 1)
  const traveledLines = traveledPoints.length > 1 
    ? traveledPoints.slice(0, -1).map((p, i) => ({ coords: [p, traveledPoints[i + 1]] }))
    : []
  
  const remainingPoints = points.slice(currentPointIndex.value)
  const remainingLines = remainingPoints.length > 1
    ? remainingPoints.slice(0, -1).map((p, i) => ({ coords: [p, remainingPoints[i + 1]] }))
    : []
  
  const currentPoint = points[currentPointIndex.value] || points[0]
  
  const option = {
    backgroundColor: 'rgba(10, 22, 40, 0.9)',
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(10, 22, 40, 0.95)',
      borderColor: 'rgba(0, 212, 255, 0.5)',
      borderWidth: 1,
      textStyle: {
        color: '#ffffff'
      },
      formatter: (params) => {
        if (params.seriesName === '车辆位置') {
          return `<div style="font-weight: bold; color: #00d4ff;">当前位置</div>
                  <div>经度: ${params.value[0]}</div>
                  <div>纬度: ${params.value[1]}</div>
                  <div>速度: ${currentSpeed.value} km/h</div>`
        }
        if (params.seriesName === '起点') {
          return `<div style="font-weight: bold; color: #00ff99;">起点</div>
                  <div>经度: ${params.value[0]}</div>
                  <div>纬度: ${params.value[1]}</div>`
        }
        if (params.seriesName === '终点') {
          return `<div style="font-weight: bold; color: #ff4444;">终点</div>
                  <div>经度: ${params.value[0]}</div>
                  <div>纬度: ${params.value[1]}</div>`
        }
        return params.name
      }
    },
    geo: useGeoMap && chinaGeoJSON ? {
      map: 'china',
      roam: true,
      zoom: zoom,
      center: [centerLng, centerLat],
      label: {
        show: false
      },
      itemStyle: {
        areaColor: '#0a1628',
        borderColor: 'rgba(0, 212, 255, 0.3)',
        borderWidth: 1
      },
      emphasis: {
        itemStyle: {
          areaColor: 'rgba(0, 212, 255, 0.1)',
          borderColor: 'rgba(0, 212, 255, 0.5)'
        },
        label: {
          show: false
        }
      }
    } : undefined,
    series: [
      ...(useGeoMap && chinaGeoJSON ? [
        {
          name: '全部路线',
          type: 'lines',
          coordinateSystem: 'geo',
          zlevel: 1,
          lineStyle: {
            color: 'rgba(136, 204, 255, 0.3)',
            width: 3,
            type: 'dashed'
          },
          data: points.length > 1 ? points.slice(0, -1).map((p, i) => ({
            coords: [p, points[i + 1]]
          })) : []
        }
      ] : []),
      ...(!useGeoMap || !chinaGeoJSON ? [
        {
          name: '全部路线',
          type: 'lines',
          zlevel: 1,
          lineStyle: {
            color: 'rgba(136, 204, 255, 0.3)',
            width: 3,
            type: 'dashed'
          },
          coordinateSystem: undefined,
          data: points.length > 1 ? points.slice(0, -1).map((p, i) => ({
            coords: [p, points[i + 1]]
          })) : []
        }
      ] : []),
      ...(useGeoMap && chinaGeoJSON ? [
        {
          name: '已行驶路线',
          type: 'lines',
          coordinateSystem: 'geo',
          zlevel: 2,
          lineStyle: {
            color: '#00ff99',
            width: 5,
            shadowColor: '#00ff99',
            shadowBlur: 10
          },
          data: traveledLines
        }
      ] : []),
      ...(!useGeoMap || !chinaGeoJSON ? [
        {
          name: '已行驶路线',
          type: 'lines',
          zlevel: 2,
          lineStyle: {
            color: '#00ff99',
            width: 5,
            shadowColor: '#00ff99',
            shadowBlur: 10
          },
          coordinateSystem: undefined,
          data: traveledLines
        }
      ] : []),
      ...(useGeoMap && chinaGeoJSON ? [
        {
          name: '剩余路线',
          type: 'lines',
          coordinateSystem: 'geo',
          zlevel: 2,
          lineStyle: {
            color: 'rgba(255, 204, 0, 0.5)',
            width: 3,
            type: 'dashed'
          },
          data: remainingLines
        }
      ] : []),
      ...(!useGeoMap || !chinaGeoJSON ? [
        {
          name: '剩余路线',
          type: 'lines',
          zlevel: 2,
          lineStyle: {
            color: 'rgba(255, 204, 0, 0.5)',
            width: 3,
            type: 'dashed'
          },
          coordinateSystem: undefined,
          data: remainingLines
        }
      ] : []),
      ...(useGeoMap && chinaGeoJSON ? [
        {
          name: '动态轨迹',
          type: 'lines',
          coordinateSystem: 'geo',
          zlevel: 3,
          effect: {
            show: true,
            period: 2,
            trailLength: 0.4,
            symbol: 'arrow',
            symbolSize: 12
          },
          lineStyle: {
            color: '#00ffcc',
            width: 0,
            curveness: 0
          },
          data: traveledLines
        }
      ] : []),
      ...(!useGeoMap || !chinaGeoJSON ? [
        {
          name: '动态轨迹',
          type: 'lines',
          zlevel: 3,
          effect: {
            show: true,
            period: 2,
            trailLength: 0.4,
            symbol: 'arrow',
            symbolSize: 12
          },
          lineStyle: {
            color: '#00ffcc',
            width: 0,
            curveness: 0
          },
          coordinateSystem: undefined,
          data: traveledLines
        }
      ] : []),
      ...(useGeoMap && chinaGeoJSON ? [
        {
          name: '起点',
          type: 'scatter',
          coordinateSystem: 'geo',
          zlevel: 4,
          symbol: 'circle',
          symbolSize: 16,
          itemStyle: {
            color: '#00ff99',
            shadowColor: '#00ff99',
            shadowBlur: 15
          },
          data: [{
            name: '起点',
            value: points[0]
          }]
        }
      ] : []),
      ...(!useGeoMap || !chinaGeoJSON ? [
        {
          name: '起点',
          type: 'scatter',
          zlevel: 4,
          symbol: 'circle',
          symbolSize: 16,
          itemStyle: {
            color: '#00ff99',
            shadowColor: '#00ff99',
            shadowBlur: 15
          },
          coordinateSystem: undefined,
          data: [{
            name: '起点',
            value: points[0]
          }]
        }
      ] : []),
      ...(useGeoMap && chinaGeoJSON && points.length > 1 ? [
        {
          name: '终点',
          type: 'scatter',
          coordinateSystem: 'geo',
          zlevel: 4,
          symbol: 'circle',
          symbolSize: 16,
          itemStyle: {
            color: '#ff4444',
            shadowColor: '#ff4444',
            shadowBlur: 15
          },
          data: [{
            name: '终点',
            value: points[points.length - 1]
          }]
        }
      ] : []),
      ...(!useGeoMap || !chinaGeoJSON || points.length <= 1 ? [] : [
        {
          name: '终点',
          type: 'scatter',
          zlevel: 4,
          symbol: 'circle',
          symbolSize: 16,
          itemStyle: {
            color: '#ff4444',
            shadowColor: '#ff4444',
            shadowBlur: 15
          },
          coordinateSystem: undefined,
          data: [{
            name: '终点',
            value: points[points.length - 1]
          }]
        }
      ]),
      ...(useGeoMap && chinaGeoJSON ? [
        {
          name: '车辆位置',
          type: 'scatter',
          coordinateSystem: 'geo',
          zlevel: 5,
          symbol: 'path://M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5',
          symbolSize: [30, 30],
          itemStyle: {
            color: '#00d4ff',
            shadowColor: '#00d4ff',
            shadowBlur: 20
          },
          data: [{
            name: '车辆',
            value: currentPoint
          }]
        }
      ] : []),
      ...(!useGeoMap || !chinaGeoJSON ? [
        {
          name: '车辆位置',
          type: 'scatter',
          zlevel: 5,
          symbol: 'path://M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5',
          symbolSize: [30, 30],
          itemStyle: {
            color: '#00d4ff',
            shadowColor: '#00d4ff',
            shadowBlur: 20
          },
          coordinateSystem: undefined,
          data: [{
            name: '车辆',
            value: currentPoint
          }]
        }
      ] : [])
    ]
  }
  
  if (!useGeoMap || !chinaGeoJSON) {
    option.xAxis = {
      type: 'value',
      show: false,
      min: minLng - 0.2,
      max: maxLng + 0.2
    }
    option.yAxis = {
      type: 'value',
      show: false,
      min: minLat - 0.2,
      max: maxLat + 0.2
    }
    option.grid = {
      left: '2%',
      right: '2%',
      top: '2%',
      bottom: '2%'
    }
  }
  
  chartInstance.setOption(option, true)
}

const updateMap = () => {
  if (!chartInstance) return
  
  renderChart(!!chinaGeoJSON)
}

const togglePlay = () => {
  if (isPlaying.value) {
    stopPlay()
  } else {
    startPlay()
  }
}

const startPlay = () => {
  if (currentPointIndex.value >= displayPoints.value.length - 1) {
    currentPointIndex.value = 0
  }
  
  isPlaying.value = true
  
  playInterval = setInterval(() => {
    if (currentPointIndex.value < displayPoints.value.length - 1) {
      currentPointIndex.value++
      updateMap()
    } else {
      stopPlay()
    }
  }, playSpeed.value)
}

const stopPlay = () => {
  isPlaying.value = false
  if (playInterval) {
    clearInterval(playInterval)
    playInterval = null
  }
}

const resetTracking = () => {
  stopPlay()
  currentPointIndex.value = 0
  updateMap()
}

const speedUp = () => {
  playSpeed.value = Math.max(300, playSpeed.value - 300)
  
  if (isPlaying.value) {
    stopPlay()
    startPlay()
  }
}

const handleClose = () => {
  stopPlay()
  stopRefreshInterval()
  emit('close')
}

const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

watch(() => [currentPointIndex.value, displayPoints.value], () => {
  updateMap()
}, { deep: true })

onMounted(() => {
  updateTime()
  initMap()
  startRefreshInterval()
  
  const timeInterval = setInterval(updateTime, 1000)
  window.addEventListener('resize', handleResize)
  
  onUnmounted(() => {
    clearInterval(timeInterval)
    window.removeEventListener('resize', handleResize)
  })
})

onUnmounted(() => {
  stopPlay()
  stopRefreshInterval()
  if (chartInstance) {
    chartInstance.dispose()
  }
})
</script>

<style scoped>
.tracking-modal {
  max-width: 900px;
  width: 90%;
}

.tracking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: rgba(0, 212, 255, 0.05);
  border-radius: 8px;
  margin-bottom: 16px;
  border: 1px solid var(--border-color);
}

.tracking-status {
  display: flex;
  align-items: center;
  gap: 16px;
}

.speed-info {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.speed-value {
  font-size: 28px;
  font-weight: bold;
  color: var(--primary-color);
}

.speed-unit {
  font-size: 12px;
  color: var(--text-muted);
}

.refresh-indicator {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--primary-color);
}

.refresh-spinner {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(0, 212, 255, 0.3);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.tracking-time {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.time-label {
  font-size: 12px;
  color: var(--text-muted);
}

.time-value {
  font-size: 18px;
  font-weight: bold;
  color: var(--text-primary);
  font-family: 'Courier New', monospace;
}

.tracking-map-container {
  position: relative;
  height: 320px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--border-color);
  margin-bottom: 16px;
}

.tracking-map {
  width: 100%;
  height: 100%;
}

.map-overlay {
  position: absolute;
  bottom: 12px;
  left: 12px;
  right: 12px;
}

.route-info-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 10px 16px;
  background: rgba(10, 22, 40, 0.9);
  border-radius: 6px;
  border: 1px solid var(--border-color);
}

.route-point {
  display: flex;
  align-items: center;
  gap: 8px;
}

.point-marker {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.point-marker.start {
  background: #00ff99;
  box-shadow: 0 0 10px #00ff99;
}

.point-marker.end {
  background: #ff4444;
  box-shadow: 0 0 10px #ff4444;
}

.point-text {
  font-size: 13px;
  color: var(--text-primary);
  font-weight: 500;
}

.route-arrow {
  font-size: 18px;
  color: var(--primary-color);
  font-weight: bold;
}

.tracking-info {
  margin-bottom: 16px;
}

.info-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.info-box {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px;
  background: rgba(0, 212, 255, 0.05);
  border-radius: 6px;
  border: 1px solid var(--border-color);
}

.box-label {
  font-size: 12px;
  color: var(--text-muted);
}

.box-value {
  font-size: 16px;
  font-weight: bold;
  color: var(--primary-color);
}

.progress-section {
  margin-bottom: 16px;
  padding: 12px;
  background: rgba(0, 212, 255, 0.03);
  border-radius: 6px;
  border: 1px solid var(--border-color);
}

.progress-label {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
  color: var(--text-secondary);
}

.progress-label span:last-child {
  color: var(--primary-color);
  font-weight: bold;
}

.progress-bar-large {
  position: relative;
  height: 10px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 5px;
  overflow: visible;
}

.progress-fill-large {
  height: 100%;
  background: linear-gradient(90deg, #00ff99, #00d4ff);
  border-radius: 5px;
  transition: width 0.5s ease;
}

.progress-indicator {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  transition: left 0.5s ease;
}

.indicator-icon {
  font-size: 20px;
  filter: drop-shadow(0 0 5px rgba(0, 212, 255, 0.8));
}

.tracking-controls {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.control-btn {
  min-width: 120px;
}
</style>
