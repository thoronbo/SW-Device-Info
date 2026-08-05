# SW设备信息

深维工坊工作室开发的基础版 Android 设备信息查看工具，无需复杂操作，打开即可全面查看手机的硬件配置与系统运行状态。

## 功能特性

- **CPU 处理器**：核心数量、架构、处理器型号、频率、实时使用率
- **GPU 图形处理器**：渲染器、厂商、版本、使用率
- **内存**：总量、已使用、可用、使用率
- **存储空间**：内部存储已使用、可用、总容量
- **系统信息**：Android 版本、API 级别、品牌、型号、构建版本、安全补丁、Bootloader
- **网络状态**：网络类型、IP 地址、MAC 地址、WiFi / 移动数据状态、连接速度
- **电池信息**：电量、状态、温度、电压、健康度、技术、充电状态
- **屏幕信息**：分辨率、像素密度、屏幕尺寸、刷新率、亮度
- **摄像头**：数量、最大分辨率、前后置信息
- **传感器**：数量与列表
- **设备温度**：实时设备温度
- **后台软件与服务**：运行中服务、进程数、后台应用

## 技术栈

- Kotlin
- MVVM 架构（ViewModel + LiveData）
- ViewBinding
- AndroidX / Material Design
- Gradle Kotlin DSL

## 项目结构

```
app/
├── src/main/
│   ├── java/com/swdeviceinfo/
│   │   ├── MainActivity.kt              # 主界面
│   │   ├── model/DeviceInfo.kt          # 数据模型
│   │   ├── service/DeviceInfoCollector.kt  # 设备信息采集
│   │   └── viewmodel/DeviceInfoViewModel.kt # 视图模型
│   └── res/                             # 布局与资源
├── build.gradle.kts
└── proguard-rules.pro
```

## 环境要求

- Android 8.0（API 26）及以上
- minSdk 26 / targetSdk 36 / compileSdk 36
- JDK 17
- Android Studio 或 Gradle 8.5+

## 构建

```bash
# 生成 Release APK
./gradlew assembleRelease
```

APK 输出路径：`app/build/outputs/apk/release/`

## 下载

预编译 APK 位于仓库 `APK/SW设备信息.apk`，可直接安装使用。

## 许可与声明

本应用仅用于查看本机设备信息，所有数据均在本地读取，不收集、不上传任何用户数据。

- 署名：**深维工坊工作室**
- 仅供学习交流使用
