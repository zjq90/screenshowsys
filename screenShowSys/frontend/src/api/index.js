import axios from 'axios'

const API_BASE_URL = '/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

export const dashboardApi = {
  getStatistics: () => api.get('/dashboard/statistics'),
  getProvinceVehicles: () => api.get('/dashboard/province-vehicles'),
  getRouteLines: () => api.get('/dashboard/route-lines'),
  getFaultRate: () => api.get('/dashboard/fault-rate'),
  getAllData: () => api.get('/dashboard/all-data')
}

export const vehicleApi = {
  getVehicleDetail: (vehicleId) => api.get(`/vehicles/${vehicleId}`),
  getVehiclesByProvince: (provinceCode) => api.get(`/vehicles/province/${provinceCode}`)
}

export const vehicleStatusApi = {
  getVehicleStatus: (vehicleId) => api.get(`/vehicle-status/${vehicleId}`),
  updateVehicleStatus: (vehicleId, data) => api.put(`/vehicle-status/${vehicleId}`, null, { params: data }),
  updateProvince: (vehicleId, provinceCode) => api.put(`/vehicle-status/${vehicleId}/province`, null, { params: { provinceCode } }),
  simulateMove: (data) => api.post('/vehicle-status/simulate', data)
}

export default api
