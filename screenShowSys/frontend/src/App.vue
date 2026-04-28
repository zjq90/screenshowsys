<template>
  <div class="app-container">
    <BackgroundAnimation />
    
    <div class="main-layout">
      <header class="app-header">
        <div class="header-left">
          <div class="logo">
            <span class="logo-icon">🚛</span>
            <span class="header-title">物流车实时追踪系统</span>
          </div>
        </div>
        <div class="header-right">
          <div class="header-time">{{ currentTime }}</div>
          <div class="header-status">
            <span class="status-dot online"></span>
            <span>实时监控中</span>
          </div>
        </div>
      </header>
      
      <main class="app-main">
        <section class="stats-section">
          <StatisticsPanel :statistics="statistics" />
        </section>
        
        <section class="content-section">
          <div class="left-panel">
            <MapPanel 
              :province-vehicles="provinceVehicles"
              :route-lines="routeLines"
              @province-click="handleProvinceClick"
              @vehicle-click="handleVehicleClick"
            />
          </div>
          
          <div class="right-panel">
            <div class="right-top">
              <ProvinceListPanel 
                :province-vehicles="provinceVehicles"
                @select="handleProvinceClick"
              />
            </div>
            <div class="right-bottom">
              <PieChartPanel :fault-data="faultData" />
            </div>
          </div>
        </section>
      </main>
    </div>
    
    <VehicleDetailModal 
      v-if="showVehicleModal"
      :vehicle="selectedVehicle"
      @close="closeVehicleModal"
      @start-tracking="startTracking"
    />
    
    <TrackingModal 
      v-if="showTrackingModal"
      :vehicle="trackingVehicle"
      @close="closeTrackingModal"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { dashboardApi, vehicleApi } from './api'
import BackgroundAnimation from './components/BackgroundAnimation.vue'
import StatisticsPanel from './components/StatisticsPanel.vue'
import MapPanel from './components/MapPanel.vue'
import ProvinceListPanel from './components/ProvinceListPanel.vue'
import PieChartPanel from './components/PieChartPanel.vue'
import VehicleDetailModal from './components/VehicleDetailModal.vue'
import TrackingModal from './components/TrackingModal.vue'

const currentTime = ref('')
const statistics = ref({
  totalVehicles: 0,
  runningVehicles: 0,
  maintenanceVehicles: 0,
  faultVehicles: 0,
  totalMileage: 0,
  activeRoutes: 0
})
const provinceVehicles = ref([])
const routeLines = ref([])
const faultData = ref({})

const showVehicleModal = ref(false)
const selectedVehicle = ref(null)
const showTrackingModal = ref(false)
const trackingVehicle = ref(null)

let refreshInterval = null

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const fetchDashboardData = async () => {
  try {
    const response = await dashboardApi.getAllData()
    if (response.data.code === 200) {
      const data = response.data.data
      statistics.value = data.statistics || statistics.value
      provinceVehicles.value = data.provinceVehicles || []
      routeLines.value = data.routeLines || []
      faultData.value = data.faultRate || {}
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    useMockData()
  }
}

const useMockData = () => {
  statistics.value = {
    totalVehicles: 15,
    runningVehicles: 11,
    maintenanceVehicles: 2,
    faultVehicles: 2,
    totalMileage: 1565000,
    activeRoutes: 11
  }
  
  provinceVehicles.value = [
    { provinceCode: '110000', provinceName: '北京市', vehicleCount: 2, centerLng: 116.4074, centerLat: 39.9042 },
    { provinceCode: '310000', provinceName: '上海市', vehicleCount: 2, centerLng: 121.4737, centerLat: 31.2304 },
    { provinceCode: '440000', provinceName: '广东省', vehicleCount: 2, centerLng: 113.2662, centerLat: 23.1323 },
    { provinceCode: '330000', provinceName: '浙江省', vehicleCount: 1, centerLng: 120.1536, centerLat: 30.2875 },
    { provinceCode: '320000', provinceName: '江苏省', vehicleCount: 1, centerLng: 118.7632, centerLat: 32.0617 },
    { provinceCode: '510000', provinceName: '四川省', vehicleCount: 1, centerLng: 104.0759, centerLat: 30.6512 },
    { provinceCode: '370000', provinceName: '山东省', vehicleCount: 1, centerLng: 117.0009, centerLat: 36.6758 },
    { provinceCode: '410000', provinceName: '河南省', vehicleCount: 1, centerLng: 113.7533, centerLat: 34.7659 },
    { provinceCode: '420000', provinceName: '湖北省', vehicleCount: 1, centerLng: 114.3423, centerLat: 30.5454 },
    { provinceCode: '130000', provinceName: '河北省', vehicleCount: 1, centerLng: 114.5303, centerLat: 38.0374 },
    { provinceCode: '210000', provinceName: '辽宁省', vehicleCount: 1, centerLng: 123.4315, centerLat: 41.8057 },
    { provinceCode: '610000', provinceName: '陕西省', vehicleCount: 1, centerLng: 108.9398, centerLat: 34.3416 }
  ]
  
  routeLines.value = [
    { routeId: 1, vehicleId: 1, startProvinceName: '北京市', endProvinceName: '上海市', startLng: 116.4074, startLat: 39.9042, endLng: 121.4737, endLat: 31.2304 },
    { routeId: 2, vehicleId: 2, startProvinceName: '北京市', endProvinceName: '山东省', startLng: 116.4074, startLat: 39.9042, endLng: 117.0009, endLat: 36.6758 },
    { routeId: 3, vehicleId: 3, startProvinceName: '上海市', endProvinceName: '浙江省', startLng: 121.4737, startLat: 31.2304, endLng: 120.1536, endLat: 30.2875 },
    { routeId: 4, vehicleId: 5, startProvinceName: '广东省', endProvinceName: '湖南省', startLng: 113.2662, startLat: 23.1323, endLng: 112.9834, endLat: 28.1127 },
    { routeId: 5, vehicleId: 7, startProvinceName: '浙江省', endProvinceName: '江苏省', startLng: 120.1536, startLat: 30.2875, endLng: 118.7632, endLat: 32.0617 },
    { routeId: 6, vehicleId: 8, startProvinceName: '江苏省', endProvinceName: '河南省', startLng: 118.7632, startLat: 32.0617, endLng: 113.7533, endLat: 34.7659 },
    { routeId: 7, vehicleId: 9, startProvinceName: '四川省', endProvinceName: '陕西省', startLng: 104.0759, startLat: 30.6512, endLng: 108.9398, endLat: 34.3416 },
    { routeId: 8, vehicleId: 10, startProvinceName: '山东省', endProvinceName: '河北省', startLng: 117.0009, startLat: 36.6758, endLng: 114.5303, endLat: 38.0374 },
    { routeId: 9, vehicleId: 11, startProvinceName: '河南省', endProvinceName: '湖北省', startLng: 113.7533, startLat: 34.7659, endLng: 114.3423, endLat: 30.5454 },
    { routeId: 10, vehicleId: 13, startProvinceName: '河北省', endProvinceName: '辽宁省', startLng: 114.5303, startLat: 38.0374, endLng: 123.4315, endLat: 41.8057 },
    { routeId: 11, vehicleId: 14, startProvinceName: '辽宁省', endProvinceName: '吉林省', startLng: 123.4315, startLat: 41.8057, endLng: 125.3284, endLat: 43.8171 }
  ]
  
  faultData.value = {
    total: 15,
    running: 11,
    maintenance: 2,
    fault: 2,
    totalMileage: 1565000,
    pieData: [
      { name: '运行中', value: 11 },
      { name: '维护中', value: 2 },
      { name: '故障', value: 2 }
    ]
  }
}

const handleProvinceClick = async (province) => {
  try {
    const response = await vehicleApi.getVehiclesByProvince(province.provinceCode)
    if (response.data.code === 200 && response.data.data.length > 0) {
      selectedVehicle.value = response.data.data[0]
      showVehicleModal.value = true
    }
  } catch (error) {
    console.error('获取省份车辆失败:', error)
    const mockVehicles = [
      {
        id: 1,
        vehicleNo: '京A12345',
        brand: '解放',
        model: 'J6P',
        loadCapacity: 30,
        totalMileage: 125000.5,
        status: 1,
        statusName: '运行中',
        currentLng: 116.4074,
        currentLat: 39.9042,
        speed: 65.5,
        fuelLevel: 78.5,
        driverName: '张三',
        driverPhone: '13800138001',
        locationHistory: [
          { lng: 116.4074, lat: 39.9042, speed: 60, recordTime: '2026-04-28 17:00:00' },
          { lng: 116.5000, lat: 39.8500, speed: 65, recordTime: '2026-04-28 17:30:00' },
          { lng: 116.6000, lat: 39.8000, speed: 68, recordTime: '2026-04-28 18:00:00' },
          { lng: 116.7000, lat: 39.7500, speed: 65.5, recordTime: '2026-04-28 18:30:00' }
        ]
      }
    ]
    selectedVehicle.value = mockVehicles[0]
    showVehicleModal.value = true
  }
}

const handleVehicleClick = (vehicle) => {
  selectedVehicle.value = vehicle
  showVehicleModal.value = true
}

const closeVehicleModal = () => {
  showVehicleModal.value = false
  selectedVehicle.value = null
}

const startTracking = (vehicle) => {
  trackingVehicle.value = vehicle
  showTrackingModal.value = true
  closeVehicleModal()
}

const closeTrackingModal = () => {
  showTrackingModal.value = false
  trackingVehicle.value = null
}

onMounted(() => {
  updateTime()
  fetchDashboardData()
  
  const timeInterval = setInterval(updateTime, 1000)
  refreshInterval = setInterval(fetchDashboardData, 5000)
  
  onUnmounted(() => {
    clearInterval(timeInterval)
    if (refreshInterval) clearInterval(refreshInterval)
  })
})
</script>

<style scoped>
.app-container {
  width: 100vw;
  height: 100vh;
  position: relative;
}

.main-layout {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 12px 20px;
  box-sizing: border-box;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px;
  margin-bottom: 12px;
  background: rgba(10, 22, 40, 0.6);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 8px;
}

.header-left .logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  font-size: 28px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.header-status {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--text-secondary);
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-dot.online {
  background: var(--success-color);
  animation: pulse 2s infinite;
}

.app-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow: hidden;
}

.stats-section {
  height: 100px;
}

.content-section {
  flex: 1;
  display: flex;
  gap: 12px;
  min-height: 0;
}

.left-panel {
  flex: 3;
  min-width: 0;
}

.right-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 300px;
}

.right-top {
  flex: 1;
  min-height: 0;
}

.right-bottom {
  flex: 1;
  min-height: 0;
}
</style>
