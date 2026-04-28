<template>
  <div class="map-panel panel">
    <div class="panel-header">
      <span class="panel-title">全国车辆分布地图</span>
      <div class="map-legend">
        <span class="legend-item">
          <span class="legend-dot dot-running"></span>
          运行中
        </span>
        <span class="legend-item">
          <span class="legend-dot dot-maintenance"></span>
          维护中
        </span>
        <span class="legend-item">
          <span class="legend-dot dot-fault"></span>
          故障
        </span>
      </div>
    </div>
    <div class="panel-body">
      <div ref="mapRef" class="map-container"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  provinceVehicles: {
    type: Array,
    default: () => []
  },
  routeLines: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['province-click', 'vehicle-click'])

const mapRef = ref(null)
let chartInstance = null
let chinaGeoJSON = null

const provinceNameMap = {
  '北京': '北京市', '天津': '天津市', '河北': '河北省', '山西': '山西省',
  '内蒙古': '内蒙古自治区', '辽宁': '辽宁省', '吉林': '吉林省', '黑龙江': '黑龙江省',
  '上海': '上海市', '江苏': '江苏省', '浙江': '浙江省', '安徽': '安徽省',
  '福建': '福建省', '江西': '江西省', '山东': '山东省', '河南': '河南省',
  '湖北': '湖北省', '湖南': '湖南省', '广东': '广东省', '广西': '广西壮族自治区',
  '海南': '海南省', '重庆': '重庆市', '四川': '四川省', '贵州': '贵州省',
  '云南': '云南省', '西藏': '西藏自治区', '陕西': '陕西省', '甘肃': '甘肃省',
  '青海': '青海省', '宁夏': '宁夏回族自治区', '新疆': '新疆维吾尔自治区',
  '台湾': '台湾省', '香港': '香港特别行政区', '澳门': '澳门特别行政区'
}

const shortToFullName = {
  '北京市': '北京', '天津市': '天津', '河北省': '河北', '山西省': '山西',
  '内蒙古自治区': '内蒙古', '辽宁省': '辽宁', '吉林省': '吉林', '黑龙江省': '黑龙江',
  '上海市': '上海', '江苏省': '江苏', '浙江省': '浙江', '安徽省': '安徽',
  '福建省': '福建', '江西省': '江西', '山东省': '山东', '河南省': '河南',
  '湖北省': '湖北', '湖南省': '湖南', '广东省': '广东', '广西壮族自治区': '广西',
  '海南省': '海南', '重庆市': '重庆', '四川省': '四川', '贵州省': '贵州',
  '云南省': '云南', '西藏自治区': '西藏', '陕西省': '陕西', '甘肃省': '甘肃',
  '青海省': '青海', '宁夏回族自治区': '宁夏', '新疆维吾尔自治区': '新疆',
  '台湾省': '台湾', '香港特别行政区': '香港', '澳门特别行政区': '澳门'
}

const getFullName = (name) => {
  return provinceNameMap[name] || name
}

const getShortName = (name) => {
  return shortToFullName[name] || name
}

const initMap = async () => {
  if (!mapRef.value) return
  
  try {
    const response = await fetch('https://geo.datav.aliyun.com/areas_v3/bound/100000_full.json')
    chinaGeoJSON = await response.json()
    echarts.registerMap('china', chinaGeoJSON)
  } catch (error) {
    console.error('加载地图数据失败:', error)
    useMockMap()
    return
  }
  
  renderChart()
}

const useMockMap = () => {
  if (!mapRef.value) return
  
  chartInstance = echarts.init(mapRef.value)
  
  const option = {
    backgroundColor: 'transparent',
    title: {
      text: '地图数据加载中...',
      left: 'center',
      top: 'center',
      textStyle: {
        color: '#88ccff',
        fontSize: 14
      }
    },
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(10, 22, 40, 0.9)',
      borderColor: 'rgba(0, 212, 255, 0.5)',
      borderWidth: 1,
      textStyle: {
        color: '#ffffff'
      },
      formatter: (params) => {
        const count = params.value || 0
        return `<div style="font-weight: bold; margin-bottom: 4px;">${params.name}</div>
                <div>车辆数量: <span style="color: #00d4ff; font-weight: bold;">${count}</span> 辆</div>`
      }
    }
  }
  
  chartInstance.setOption(option)
}

const createProvinceLookup = () => {
  const lookup = {}
  
  props.provinceVehicles.forEach(p => {
    const shortName = getShortName(p.provinceName)
    const fullName = p.provinceName
    
    lookup[fullName] = p
    lookup[shortName] = p
  })
  
  return lookup
}

const renderChart = () => {
  if (!chartInstance) {
    chartInstance = echarts.init(mapRef.value)
  }
  
  const provinceLookup = createProvinceLookup()
  
  let mapData = []
  if (chinaGeoJSON && chinaGeoJSON.features) {
    mapData = chinaGeoJSON.features.map(feature => {
      const name = feature.properties.name
      const province = provinceLookup[name]
      
      if (province) {
        return {
          name: name,
          value: province.vehicleCount,
          provinceCode: province.provinceCode,
          centerLng: province.centerLng,
          centerLat: province.centerLat
        }
      }
      
      return {
        name: name,
        value: 0
      }
    })
  } else {
    mapData = props.provinceVehicles.map(p => ({
      name: p.provinceName,
      value: p.vehicleCount,
      provinceCode: p.provinceCode,
      centerLng: p.centerLng,
      centerLat: p.centerLat
    }))
  }
  
  const routeLinesData = props.routeLines.map(route => ({
    fromName: route.startProvinceName,
    toName: route.endProvinceName,
    coords: [
      [route.startLng, route.startLat],
      [route.endLng, route.endLat]
    ],
    vehicleId: route.vehicleId,
    routeId: route.routeId
  }))
  
  const effectLines = routeLinesData.map(route => ({
    coords: route.coords
  }))
  
  const lines = routeLinesData.map(route => ({
    coords: route.coords
  }))
  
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
      formatter: (params) => {
        if (params.seriesType === 'map') {
          const count = params.value || 0
          return `<div style="font-weight: bold; margin-bottom: 4px;">${params.name}</div>
                  <div>车辆数量: <span style="color: #00d4ff; font-weight: bold;">${count}</span> 辆</div>
                  <div style="margin-top: 8px; color: #88ccff; font-size: 12px;">点击查看详情</div>`
        }
        return params.name || ''
      }
    },
    visualMap: {
      min: 0,
      max: 5,
      left: 'left',
      bottom: '5%',
      show: true,
      textStyle: {
        color: '#88ccff'
      },
      inRange: {
        color: [
          '#0a1628',
          '#0d2137',
          '#0d3d5c',
          '#0a5a8a',
          '#0077b6',
          '#0099cc',
          '#00b4d8'
        ]
      },
      calculable: true
    },
    geo: {
      map: 'china',
      roam: true,
      zoom: 1.2,
      center: [104, 35],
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
          areaColor: 'rgba(0, 212, 255, 0.2)',
          borderColor: '#00d4ff',
          borderWidth: 2
        },
        label: {
          show: true,
          color: '#00d4ff'
        }
      }
    },
    series: [
      {
        name: '车辆分布',
        type: 'map',
        map: 'china',
        geoIndex: 0,
        data: mapData
      },
      {
        name: '路线',
        type: 'lines',
        zlevel: 1,
        effect: {
          show: true,
          period: 4,
          trailLength: 0.1,
          symbol: 'arrow',
          symbolSize: 8
        },
        lineStyle: {
          color: '#00ffcc',
          width: 0,
          curveness: 0.2
        },
        data: effectLines
      },
      {
        name: '路线背景',
        type: 'lines',
        zlevel: 2,
        lineStyle: {
          color: 'rgba(0, 212, 255, 0.6)',
          width: 2,
          curveness: 0.2,
          type: 'dashed'
        },
        data: lines
      },
      {
        name: '省份标记',
        type: 'scatter',
        coordinateSystem: 'geo',
        zlevel: 3,
        symbol: 'circle',
        symbolSize: [12, 12],
        label: {
          show: true,
          formatter: '{b}',
          position: 'right',
          color: '#ffffff',
          fontSize: 11
        },
        itemStyle: {
          color: '#00d4ff',
          shadowBlur: 10,
          shadowColor: '#00d4ff'
        },
        data: mapData.filter(p => p.value > 0).map(p => ({
          name: p.value.toString(),
          value: [p.centerLng, p.centerLat, p.value],
          provinceCode: p.provinceCode,
          provinceName: p.name
        }))
      }
    ]
  }
  
  chartInstance.setOption(option)
  
  chartInstance.on('click', (params) => {
    if (params.componentType === 'series') {
      if (params.seriesType === 'map') {
        const provinceLookup = createProvinceLookup()
        const province = provinceLookup[params.name]
        
        if (province && province.vehicleCount > 0) {
          emit('province-click', province)
        }
      } else if (params.seriesType === 'scatter') {
        const province = props.provinceVehicles.find(p => 
          p.provinceCode === params.data.provinceCode
        )
        if (province) {
          emit('province-click', province)
        }
      }
    }
  })
}

const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

onMounted(() => {
  initMap()
  window.addEventListener('resize', handleResize)
})

watch(() => [props.provinceVehicles, props.routeLines], () => {
  if (chartInstance && chinaGeoJSON) {
    renderChart()
  }
}, { deep: true })

onUnmounted(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.map-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.panel-body {
  flex: 1;
  padding: 0;
  min-height: 0;
}

.map-container {
  width: 100%;
  height: 100%;
}

.map-legend {
  display: flex;
  gap: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-secondary);
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.dot-running {
  background: var(--success-color);
}

.dot-maintenance {
  background: var(--warning-color);
}

.dot-fault {
  background: var(--danger-color);
}
</style>
