# 物流车实时追踪系统 - API测试指南

## 数据库初始化

### 1. 创建数据库和表
在MySQL中执行以下脚本：
```bash
mysql -u root -p < database/schema.sql
```

### 2. 插入测试数据
```bash
mysql -u root -p < database/test_data.sql
```

## API接口列表

### 一、数据统计接口

#### 1. 获取全部统计数据
```
GET /api/dashboard/all-data
```
返回：车辆总数、运行数量、维护数量、故障数量、省份车辆分布、路线信息、故障率数据

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "statistics": {
      "totalVehicles": 15,
      "runningVehicles": 11,
      "maintenanceVehicles": 2,
      "faultVehicles": 2,
      "totalMileage": 1565000,
      "activeRoutes": 11
    },
    "provinceVehicles": [...],
    "routeLines": [...],
    "faultRate": {...}
  }
}
```

#### 2. 获取车辆统计
```
GET /api/dashboard/statistics
```

#### 3. 获取省份车辆分布
```
GET /api/dashboard/province-vehicles
```

#### 4. 获取活跃路线
```
GET /api/dashboard/route-lines
```

#### 5. 获取故障率数据
```
GET /api/dashboard/fault-rate
```

### 二、车辆信息接口

#### 1. 获取车辆详情
```
GET /api/vehicles/{vehicleId}
```

**参数：**
- vehicleId: 车辆ID

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "vehicleNo": "京A12345",
    "brand": "解放",
    "model": "J6P",
    "loadCapacity": 30,
    "totalMileage": 125000.5,
    "status": 1,
    "statusName": "运行中",
    "currentLng": 116.4074,
    "currentLat": 39.9042,
    "speed": 65.5,
    "fuelLevel": 78.5,
    "driverName": "张三",
    "locationHistory": [...]
  }
}
```

#### 2. 获取某省份的车辆列表
```
GET /api/vehicles/province/{provinceCode}
```

**参数：**
- provinceCode: 省份编码，如 '110000' (北京市)

### 三、车辆状态更新接口（实时追踪核心接口）

#### 1. 更新车辆状态和位置
```
PUT /api/vehicle-status/{vehicleId}
```

**参数（Query参数）：**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | Integer | 否 | 状态：1-运行中，2-维护中，3-故障 |
| lng | BigDecimal | 否 | 当前经度 |
| lat | BigDecimal | 否 | 当前纬度 |
| speed | BigDecimal | 否 | 当前速度(km/h) |
| fuelLevel | BigDecimal | 否 | 油量百分比 |

**请求示例：**
```bash
# 更新车辆位置（模拟车辆移动）
curl -X PUT "http://localhost:8080/api/vehicle-status/1?lng=116.5000&lat=39.8500&speed=70.5&fuelLevel=75.0"

# 更新车辆状态为故障
curl -X PUT "http://localhost:8080/api/vehicle-status/1?status=3"

# 更新车辆状态为运行中
curl -X PUT "http://localhost:8080/api/vehicle-status/1?status=1"
```

#### 2. 更新车辆所在省份
```
PUT /api/vehicle-status/{vehicleId}/province?provinceCode=130000
```

**参数：**
- provinceCode: 省份编码

**请求示例：**
```bash
# 将车辆1从北京移动到河北
curl -X PUT "http://localhost:8080/api/vehicle-status/1/province?provinceCode=130000"
```

#### 3. 模拟车辆移动（推荐使用）
```
POST /api/vehicle-status/simulate
```

**请求体（JSON）：**
```json
{
  "vehicleId": 1,
  "status": 1,
  "lng": 116.5000,
  "lat": 39.8500,
  "speed": 70.5,
  "fuelLevel": 75.0,
  "provinceCode": "130000"
}
```

**请求示例：**
```bash
curl -X POST "http://localhost:8080/api/vehicle-status/simulate" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": 1,
    "status": 1,
    "lng": 116.5000,
    "lat": 39.8500,
    "speed": 70.5,
    "fuelLevel": 75.0,
    "provinceCode": "130000"
  }'
```

## 测试实时追踪效果

### 1. 启动后端服务
```bash
cd backend
mvn spring-boot:run
```
服务运行在 http://localhost:8080

### 2. 启动前端服务
```bash
cd frontend
npm install
npm run dev
```
前端运行在 http://localhost:3000

### 3. 模拟车辆移动测试

打开浏览器访问 http://localhost:3000

在另一个终端中执行以下命令来模拟车辆移动：

```bash
# 模拟车辆1从北京向上海移动（逐步更新位置）

# 位置1: 北京
curl -X POST "http://localhost:8080/api/vehicle-status/simulate" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": 1,
    "status": 1,
    "lng": 116.4074,
    "lat": 39.9042,
    "speed": 60.0,
    "fuelLevel": 80.0,
    "provinceCode": "110000"
  }'

# 等待5秒，查看地图变化

# 位置2: 进入河北
curl -X POST "http://localhost:8080/api/vehicle-status/simulate" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": 1,
    "status": 1,
    "lng": 116.0000,
    "lat": 38.8000,
    "speed": 75.0,
    "fuelLevel": 75.0,
    "provinceCode": "130000"
  }'

# 等待5秒，查看地图变化

# 位置3: 进入山东
curl -X POST "http://localhost:8080/api/vehicle-status/simulate" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": 1,
    "status": 1,
    "lng": 117.0000,
    "lat": 36.6000,
    "speed": 80.0,
    "fuelLevel": 70.0,
    "provinceCode": "370000"
  }'
```

### 4. 测试故障报警

```bash
# 将车辆1标记为故障
curl -X POST "http://localhost:8080/api/vehicle-status/simulate" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": 1,
    "status": 3,
    "speed": 0,
    "fuelLevel": 50.0
  }'

# 查看地图和统计数据变化，故障数量应该增加

# 修复后恢复运行
curl -X POST "http://localhost:8080/api/vehicle-status/simulate" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": 1,
    "status": 1,
    "speed": 60.0,
    "fuelLevel": 50.0
  }'
```

## 省份编码参考表

| 省份 | 编码 |
|------|------|
| 北京市 | 110000 |
| 天津市 | 120000 |
| 河北省 | 130000 |
| 山西省 | 140000 |
| 内蒙古自治区 | 150000 |
| 辽宁省 | 210000 |
| 吉林省 | 220000 |
| 黑龙江省 | 230000 |
| 上海市 | 310000 |
| 江苏省 | 320000 |
| 浙江省 | 330000 |
| 安徽省 | 340000 |
| 福建省 | 350000 |
| 江西省 | 360000 |
| 山东省 | 370000 |
| 河南省 | 410000 |
| 湖北省 | 420000 |
| 湖南省 | 430000 |
| 广东省 | 440000 |
| 广西壮族自治区 | 450000 |
| 海南省 | 460000 |
| 重庆市 | 500000 |
| 四川省 | 510000 |
| 贵州省 | 520000 |
| 云南省 | 530000 |
| 西藏自治区 | 540000 |
| 陕西省 | 610000 |
| 甘肃省 | 620000 |
| 青海省 | 630000 |
| 宁夏回族自治区 | 640000 |
| 新疆维吾尔自治区 | 650000 |

## 状态码说明

| 状态码 | 说明 |
|--------|------|
| 1 | 运行中 |
| 2 | 维护中 |
| 3 | 故障 |
