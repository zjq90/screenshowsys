-- 物流车实时追踪系统数据库脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS logistics_track DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE logistics_track;

-- 省份表
CREATE TABLE IF NOT EXISTS provinces (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    province_code VARCHAR(10) NOT NULL UNIQUE COMMENT '省份编码',
    province_name VARCHAR(50) NOT NULL COMMENT '省份名称',
    center_lng DECIMAL(10, 6) COMMENT '中心经度',
    center_lat DECIMAL(10, 6) COMMENT '中心纬度',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_province_code (province_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='省份表';

-- 司机表
CREATE TABLE IF NOT EXISTS drivers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    driver_name VARCHAR(50) NOT NULL COMMENT '司机姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    id_card VARCHAR(20) COMMENT '身份证号',
    license_number VARCHAR(50) COMMENT '驾驶证号',
    license_type VARCHAR(20) COMMENT '驾驶证类型',
    status TINYINT DEFAULT 1 COMMENT '状态：0-离职，1-在职',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_driver_name (driver_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='司机表';

-- 车辆表
CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    vehicle_no VARCHAR(20) NOT NULL UNIQUE COMMENT '车牌号',
    brand VARCHAR(50) COMMENT '品牌',
    model VARCHAR(50) COMMENT '型号',
    load_capacity DECIMAL(10, 2) COMMENT '载重（吨）',
    total_mileage DECIMAL(12, 2) DEFAULT 0 COMMENT '总行驶里程（公里）',
    purchase_date DATE COMMENT '购买日期',
    current_province_code VARCHAR(10) COMMENT '当前所在省份编码',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_vehicle_no (vehicle_no),
    INDEX idx_current_province (current_province_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- 车辆状态表
CREATE TABLE IF NOT EXISTS vehicle_status (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    status TINYINT DEFAULT 1 COMMENT '状态：1-运行中，2-维护中，3-故障',
    current_lng DECIMAL(10, 6) COMMENT '当前经度',
    current_lat DECIMAL(10, 6) COMMENT '当前纬度',
    speed DECIMAL(10, 2) DEFAULT 0 COMMENT '当前速度（km/h）',
    fuel_level DECIMAL(5, 2) COMMENT '油量百分比',
    last_update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_status (status),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆状态表';

-- 车辆位置历史表（用于追踪路线）
CREATE TABLE IF NOT EXISTS vehicle_location_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    lng DECIMAL(10, 6) NOT NULL COMMENT '经度',
    lat DECIMAL(10, 6) NOT NULL COMMENT '纬度',
    province_code VARCHAR(10) COMMENT '所在省份编码',
    speed DECIMAL(10, 2) DEFAULT 0 COMMENT '速度',
    record_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_record_time (record_time),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆位置历史表';

-- 车辆运行路线表（跨省运输路线）
CREATE TABLE IF NOT EXISTS vehicle_routes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    driver_id BIGINT COMMENT '司机ID',
    start_province_code VARCHAR(10) NOT NULL COMMENT '出发省份编码',
    end_province_code VARCHAR(10) NOT NULL COMMENT '目的省份编码',
    start_time TIMESTAMP COMMENT '出发时间',
    expected_arrival_time TIMESTAMP COMMENT '预计到达时间',
    actual_arrival_time TIMESTAMP COMMENT '实际到达时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待出发，1-运输中，2-已完成',
    total_distance DECIMAL(10, 2) COMMENT '总距离（公里）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_status (status),
    INDEX idx_start_province (start_province_code),
    INDEX idx_end_province (end_province_code),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    FOREIGN KEY (driver_id) REFERENCES drivers(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆运行路线表';
