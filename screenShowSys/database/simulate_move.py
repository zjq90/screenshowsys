#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
物流车实时追踪系统 - 车辆移动模拟脚本
用于测试实时数据更新功能
"""

import requests
import time
import json
from datetime import datetime

BASE_URL = "http://localhost:8080"

# 车辆路线数据
ROUTES = {
    1: {
        "name": "北京 → 上海",
        "vehicleId": 1,
        "points": [
            {"lng": 116.4074, "lat": 39.9042, "province": "110000", "speed": 60},  # 北京
            {"lng": 116.0000, "lat": 38.8000, "province": "130000", "speed": 70},  # 河北
            {"lng": 117.0000, "lat": 36.6000, "province": "370000", "speed": 75},  # 山东
            {"lng": 118.8000, "lat": 32.0000, "province": "320000", "speed": 80},  # 江苏
            {"lng": 121.4737, "lat": 31.2304, "province": "310000", "speed": 50},  # 上海
        ]
    },
    5: {
        "name": "广东 → 湖南",
        "vehicleId": 5,
        "points": [
            {"lng": 113.2662, "lat": 23.1323, "province": "440000", "speed": 65},  # 广东
            {"lng": 113.0000, "lat": 25.0000, "province": "430000", "speed": 70},  # 湖南
            {"lng": 112.9834, "lat": 28.1127, "province": "430000", "speed": 45},  # 长沙
        ]
    },
    9: {
        "name": "四川 → 陕西",
        "vehicleId": 9,
        "points": [
            {"lng": 104.0759, "lat": 30.6512, "province": "510000", "speed": 55},  # 四川
            {"lng": 106.0000, "lat": 32.0000, "province": "510000", "speed": 60},  # 四川北部
            {"lng": 108.9398, "lat": 34.3416, "province": "610000", "speed": 50},  # 陕西
        ]
    }
}


def simulate_vehicle_move(route_info, interval=5):
    """
    模拟单辆车移动
    """
    vehicle_id = route_info["vehicleId"]
    route_name = route_info["name"]
    points = route_info["points"]
    
    print(f"\n{'='*60}")
    print(f"开始模拟路线: {route_name}")
    print(f"{'='*60}")
    
    for i, point in enumerate(points):
        payload = {
            "vehicleId": vehicle_id,
            "status": 1,
            "lng": point["lng"],
            "lat": point["lat"],
            "speed": point["speed"],
            "fuelLevel": 80 - i * 5,
            "provinceCode": point["province"]
        }
        
        try:
            response = requests.post(
                f"{BASE_URL}/api/vehicle-status/simulate",
                json=payload,
                headers={"Content-Type": "application/json"},
                timeout=10
            )
            
            if response.status_code == 200:
                result = response.json()
                if result.get("code") == 200:
                    print(f"[{datetime.now().strftime('%H:%M:%S')}] 位置 {i+1}/{len(points)}: "
                          f"lng={point['lng']}, lat={point['lat']}, "
                          f"省={point['province']}, 速度={point['speed']}km/h ✓")
                else:
                    print(f"[{datetime.now().strftime('%H:%M:%S')}] API错误: {result.get('message')}")
            else:
                print(f"[{datetime.now().strftime('%H:%M:%S')}] HTTP错误: {response.status_code}")
                
        except requests.exceptions.RequestException as e:
            print(f"[{datetime.now().strftime('%H:%M:%S')}] 连接失败: {e}")
            print("请确保后端服务已启动 (http://localhost:8080)")
            return False
        
        # 等待下一个位置更新
        if i < len(points) - 1:
            print(f"    等待 {interval} 秒后移动到下一个位置...")
            time.sleep(interval)
    
    print(f"\n路线完成: {route_name}")
    return True


def simulate_fault(vehicle_id):
    """
    模拟车辆故障
    """
    print(f"\n{'='*60}")
    print(f"模拟车辆故障: 车辆ID {vehicle_id}")
    print(f"{'='*60}")
    
    try:
        payload = {
            "vehicleId": vehicle_id,
            "status": 3,
            "speed": 0
        }
        
        response = requests.post(
            f"{BASE_URL}/api/vehicle-status/simulate",
            json=payload,
            headers={"Content-Type": "application/json"},
            timeout=10
        )
        
        if response.status_code == 200:
            result = response.json()
            if result.get("code") == 200:
                print(f"[{datetime.now().strftime('%H:%M:%S')}] 车辆 {vehicle_id} 已标记为故障状态 ✓")
                print("    查看前端页面，故障数量应该增加")
                return True
            else:
                print(f"API错误: {result.get('message')}")
        else:
            print(f"HTTP错误: {response.status_code}")
            
    except requests.exceptions.RequestException as e:
        print(f"连接失败: {e}")
    
    return False


def simulate_repair(vehicle_id):
    """
    模拟车辆修复
    """
    print(f"\n{'='*60}")
    print(f"模拟车辆修复: 车辆ID {vehicle_id}")
    print(f"{'='*60}")
    
    try:
        payload = {
            "vehicleId": vehicle_id,
            "status": 1,
            "speed": 60
        }
        
        response = requests.post(
            f"{BASE_URL}/api/vehicle-status/simulate",
            json=payload,
            headers={"Content-Type": "application/json"},
            timeout=10
        )
        
        if response.status_code == 200:
            result = response.json()
            if result.get("code") == 200:
                print(f"[{datetime.now().strftime('%H:%M:%S')}] 车辆 {vehicle_id} 已恢复运行 ✓")
                print("    查看前端页面，故障数量应该减少")
                return True
            else:
                print(f"API错误: {result.get('message')}")
        else:
            print(f"HTTP错误: {response.status_code}")
            
    except requests.exceptions.RequestException as e:
        print(f"连接失败: {e}")
    
    return False


def get_dashboard_data():
    """
    获取仪表盘数据
    """
    print(f"\n{'='*60}")
    print(f"获取仪表盘数据")
    print(f"{'='*60}")
    
    try:
        response = requests.get(
            f"{BASE_URL}/api/dashboard/all-data",
            timeout=10
        )
        
        if response.status_code == 200:
            result = response.json()
            if result.get("code") == 200:
                data = result.get("data", {})
                stats = data.get("statistics", {})
                
                print(f"\n车辆统计:")
                print(f"  车辆总数: {stats.get('totalVehicles', 0)}")
                print(f"  运行中: {stats.get('runningVehicles', 0)}")
                print(f"  维护中: {stats.get('maintenanceVehicles', 0)}")
                print(f"  故障: {stats.get('faultVehicles', 0)}")
                print(f"  活跃路线: {stats.get('activeRoutes', 0)}")
                print(f"  总里程: {stats.get('totalMileage', 0)} 公里")
                
                return data
            else:
                print(f"API错误: {result.get('message')}")
        else:
            print(f"HTTP错误: {response.status_code}")
            
    except requests.exceptions.RequestException as e:
        print(f"连接失败: {e}")
    
    return None


def main():
    """
    主函数
    """
    print("=" * 60)
    print("  物流车实时追踪系统 - 模拟测试工具")
    print("=" * 60)
    print("\n请确保:")
    print("  1. MySQL数据库已创建并导入测试数据")
    print("  2. 后端服务已启动 (http://localhost:8080)")
    print("  3. 前端服务已启动 (http://localhost:3000)")
    print("\n可用功能:")
    print("  1. 模拟车辆1从北京到上海的移动")
    print("  2. 模拟车辆5从广东到湖南的移动")
    print("  3. 模拟车辆9从四川到陕西的移动")
    print("  4. 模拟车辆故障")
    print("  5. 模拟车辆修复")
    print("  6. 获取当前仪表盘数据")
    print("  7. 同时模拟多辆车移动")
    
    while True:
        print("\n" + "-" * 60)
        choice = input("请选择功能 (1-7, q退出): ").strip().lower()
        
        if choice == 'q':
            print("退出测试工具")
            break
        
        elif choice == '1':
            interval = input("移动间隔秒数 (默认5): ").strip()
            interval = int(interval) if interval else 5
            simulate_vehicle_move(ROUTES[1], interval)
        
        elif choice == '2':
            interval = input("移动间隔秒数 (默认5): ").strip()
            interval = int(interval) if interval else 5
            simulate_vehicle_move(ROUTES[5], interval)
        
        elif choice == '3':
            interval = input("移动间隔秒数 (默认5): ").strip()
            interval = int(interval) if interval else 5
            simulate_vehicle_move(ROUTES[9], interval)
        
        elif choice == '4':
            vehicle_id = input("车辆ID (默认1): ").strip()
            vehicle_id = int(vehicle_id) if vehicle_id else 1
            simulate_fault(vehicle_id)
        
        elif choice == '5':
            vehicle_id = input("车辆ID (默认1): ").strip()
            vehicle_id = int(vehicle_id) if vehicle_id else 1
            simulate_repair(vehicle_id)
        
        elif choice == '6':
            get_dashboard_data()
        
        elif choice == '7':
            print("\n同时模拟多辆车移动 (3辆车)")
            print("这将在前端地图上显示多条移动路线")
            interval = input("移动间隔秒数 (默认3): ").strip()
            interval = int(interval) if interval else 3
            
            import threading
            
            def run_route(route):
                simulate_vehicle_move(route, interval)
            
            threads = []
            for route in ROUTES.values():
                t = threading.Thread(target=run_route, args=(route,))
                threads.append(t)
                t.start()
            
            for t in threads:
                t.join()
            
            print("\n所有路线模拟完成")
        
        else:
            print("无效选择，请重试")


if __name__ == "__main__":
    main()
