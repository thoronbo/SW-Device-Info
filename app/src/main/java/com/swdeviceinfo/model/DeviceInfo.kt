package com.swdeviceinfo.model

data class DeviceInfo(
    val cpuInfo: CpuInfo = CpuInfo(),
    val gpuInfo: GpuInfo = GpuInfo(),
    val memoryInfo: MemoryInfo = MemoryInfo(),
    val storageInfo: StorageInfo = StorageInfo(),
    val batteryInfo: BatteryInfo = BatteryInfo(),
    val displayInfo: DisplayInfo = DisplayInfo(),
    val cameraInfo: CameraInfo = CameraInfo(),
    val networkInfo: NetworkInfo = NetworkInfo(),
    val systemInfo: SystemInfo = SystemInfo(),
    val thermalInfo: List<ThermalInfo> = emptyList(),
    val sensorInfo: List<SensorItem> = emptyList(),
    val backgroundInfo: BackgroundInfo = BackgroundInfo(),
    val currentTime: String = ""
)

data class CpuInfo(
    val processor: String = "",
    val architecture: String = "",
    val cores: Int = 0,
    val maxFreq: String = "",
    val minFreq: String = "",
    val coreUsages: List<Float> = emptyList(),
    val totalUsage: Float = 0f
)

data class GpuInfo(
    val renderer: String = "",
    val vendor: String = "",
    val version: String = "",
    val usage: String = ""
)

data class MemoryInfo(
    val totalGB: String = "",
    val usedGB: String = "",
    val availableGB: String = "",
    val usagePercent: Int = 0
)

data class StorageInfo(
    val totalGB: String = "",
    val usedGB: String = "",
    val availableGB: String = "",
    val usagePercent: Int = 0
)

data class BatteryInfo(
    val level: String = "",
    val status: String = "",
    val health: String = "",
    val temperature: String = "",
    val voltage: String = "",
    val technology: String = "",
    val isCharging: String = ""
)

data class DisplayInfo(
    val resolution: String = "",
    val density: String = "",
    val size: String = "",
    val refreshRate: String = "",
    val brightness: String = "",
    val dpi: Int = 0
)

data class CameraInfo(
    val count: Int = 0,
    val maxResolution: String = "",
    val frontCamera: String = "",
    val backCamera: String = ""
)

data class NetworkInfo(
    val type: String = "",
    val ipAddress: String = "",
    val wifiStatus: String = "",
    val mobileData: String = "",
    val linkSpeed: String = "",
    val macAddress: String = ""
)

data class SystemInfo(
    val androidVersion: String = "",
    val apiLevel: Int = 0,
    val brand: String = "",
    val model: String = "",
    val buildNumber: String = "",
    val securityPatch: String = "",
    val bootloader: String = "",
    val board: String = ""
)

data class ThermalInfo(
    val name: String = "",
    val temperature: String = ""
)

data class SensorItem(
    val name: String = "",
    val vendor: String = "",
    val type: String = "",
    val value: String = ""
)

data class BackgroundInfo(
    val runningServices: Int = 0,
    val processCount: Int = 0,
    val installedApps: Int = 0,
    val systemServices: Int = 0
)
