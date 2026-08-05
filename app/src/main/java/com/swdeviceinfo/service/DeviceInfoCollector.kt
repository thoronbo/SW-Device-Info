package com.swdeviceinfo.service

import android.app.ActivityManager
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.WindowManager
import android.view.WindowManagerGlobal
import com.swdeviceinfo.model.*
import java.io.BufferedReader
import java.io.FileReader
import java.text.SimpleDateFormat
import java.util.*

class DeviceInfoCollector(private val context: Context) {

    fun collectAll(): DeviceInfo {
        return DeviceInfo(
            cpuInfo = collectCpuInfo(),
            gpuInfo = collectGpuInfo(),
            memoryInfo = collectMemoryInfo(),
            storageInfo = collectStorageInfo(),
            batteryInfo = collectBatteryInfo(),
            displayInfo = collectDisplayInfo(),
            cameraInfo = collectCameraInfo(),
            networkInfo = collectNetworkInfo(),
            systemInfo = collectSystemInfo(),
            thermalInfo = collectThermalInfo(),
            sensorInfo = collectSensors(),
            backgroundInfo = collectBackgroundInfo(),
            currentTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        )
    }

    private fun collectCpuInfo(): CpuInfo {
        val processor = Build.HARDWARE
        val architecture = System.getProperty("os.arch") ?: Build.CPU_ABI ?: ""
        val cores = Runtime.getRuntime().availableProcessors()

        var maxFreq = ""
        var minFreq = ""
        try {
            for (i in 0 until cores) {
                val freqPath = "/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq"
                val freqMinPath = "/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_min_freq"
                try {
                    val f = BufferedReader(FileReader(freqPath)).readLine()?.toIntOrNull() ?: 0
                    val curMax = f / 1000
                    if (curMax > (maxFreq.replace(" MHz", "").toIntOrNull() ?: 0)) {
                        maxFreq = "${curMax} MHz"
                    }
                } catch (_: Exception) {}
                try {
                    val f = BufferedReader(FileReader(freqMinPath)).readLine()?.toIntOrNull() ?: 0
                    val curMin = f / 1000
                    if (minFreq.isEmpty() || curMin < (minFreq.replace(" MHz", "").toIntOrNull() ?: Int.MAX_VALUE)) {
                        minFreq = "${curMin} MHz"
                    }
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}

        // 读取各核心利用率
        val coreUsages = mutableListOf<Float>()
        var totalUsage = 0f
        try {
            val statFile = BufferedReader(FileReader("/proc/stat"))
            val lines = statFile.readLines()
            statFile.close()
            val cpuLines = lines.filter { it.startsWith("cpu") && it.length > 3 && it[3].isDigit() }
            for (line in cpuLines) {
                val parts = line.split("\\s+".toRegex())
                if (parts.size >= 5) {
                    val user = parts[1].toLongOrNull() ?: 0
                    val nice = parts[2].toLongOrNull() ?: 0
                    val system = parts[3].toLongOrNull() ?: 0
                    val idle = parts[4].toLongOrNull() ?: 0
                    val total = user + nice + system + idle
                    if (total > 0) {
                        val usage = ((user + nice + system).toFloat() / total * 100).coerceIn(0f, 100f)
                        coreUsages.add(usage)
                    }
                }
            }
        } catch (_: Exception) {}

        totalUsage = if (coreUsages.isNotEmpty()) coreUsages.sum() / coreUsages.size else 0f

        return CpuInfo(
            processor = processor,
            architecture = architecture,
            cores = cores,
            maxFreq = maxFreq,
            minFreq = minFreq,
            coreUsages = coreUsages,
            totalUsage = totalUsage
        )
    }

    private fun collectGpuInfo(): GpuInfo {
        var renderer = "N/A"
        var vendor = "N/A"
        var version = "N/A"

        try {
            // 尝试从系统属性获取GPU信息
            renderer = Build.DEVICE
            vendor = Build.MANUFACTURER
            version = Build.DISPLAY

            // 尝试读取GPU信息文件
            val gpuPaths = listOf(
                "/sys/class/kgsl/kgsl-3d0/gpu_model",
                "/sys/devices/platform/kgsl-3d0.0/kgsl/kgsl-3d0/gpu_model",
                "/sys/class/misc/mali0/device/gpu_model"
            )
            for (path in gpuPaths) {
                try {
                    val br = BufferedReader(FileReader(path))
                    val model = br.readLine() ?: continue
                    br.close()
                    if (model.isNotEmpty()) {
                        renderer = model
                        break
                    }
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}

        return GpuInfo(
            renderer = renderer,
            vendor = vendor,
            version = version,
            usage = "N/A (需GPU厂商支持)"
        )
    }

    private fun collectMemoryInfo(): MemoryInfo {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)

        val totalBytes = memInfo.totalMem
        val availBytes = memInfo.availMem
        val usedBytes = totalBytes - availBytes

        val totalGB = String.format("%.2f GB", totalBytes / (1024.0 * 1024 * 1024))
        val usedGB = String.format("%.2f GB", usedBytes / (1024.0 * 1024 * 1024))
        val availGB = String.format("%.2f GB", availBytes / (1024.0 * 1024 * 1024))
        val usagePercent = if (totalBytes > 0) ((usedBytes.toFloat() / totalBytes) * 100).toInt() else 0

        return MemoryInfo(totalGB, usedGB, availGB, usagePercent)
    }

    private fun collectStorageInfo(): StorageInfo {
        try {
            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availBlocks = stat.availableBlocksLong

            val totalBytes = totalBlocks * blockSize
            val availBytes = availBlocks * blockSize
            val usedBytes = totalBytes - availBytes

            val totalGB = String.format("%.2f GB", totalBytes / (1024.0 * 1024 * 1024))
            val usedGB = String.format("%.2f GB", usedBytes / (1024.0 * 1024 * 1024))
            val availGB = String.format("%.2f GB", availBytes / (1024.0 * 1024 * 1024))
            val usagePercent = if (totalBytes > 0) ((usedBytes.toFloat() / totalBytes) * 100).toInt() else 0

            return StorageInfo(totalGB, usedGB, availGB, usagePercent)
        } catch (_: Exception) {
            return StorageInfo("N/A", "N/A", "N/A", 0)
        }
    }

    private fun collectBatteryInfo(): BatteryInfo {
        val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus = context.registerReceiver(null, intentFilter)

        if (batteryStatus != null) {
            val level = batteryStatus.getIntExtra("level", -1)
            val scale = batteryStatus.getIntExtra("scale", -1)
            val levelPercent = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
            val temp = batteryStatus.getIntExtra("temperature", 0) / 10.0f
            val voltage = batteryStatus.getIntExtra("voltage", 0)
            val technology = batteryStatus.getStringExtra("technology") ?: ""

            val status = when (batteryStatus.getIntExtra("status", -1)) {
                android.os.BatteryManager.BATTERY_STATUS_CHARGING -> "充电中"
                android.os.BatteryManager.BATTERY_STATUS_DISCHARGING -> "放电中"
                android.os.BatteryManager.BATTERY_STATUS_FULL -> "已充满"
                android.os.BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "未充电"
                else -> "未知"
            }

            val health = when (batteryStatus.getIntExtra("health", -1)) {
                android.os.BatteryManager.BATTERY_HEALTH_GOOD -> "良好"
                android.os.BatteryManager.BATTERY_HEALTH_OVERHEAT -> "过热"
                android.os.BatteryManager.BATTERY_HEALTH_DEAD -> "损坏"
                android.os.BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "电压过高"
                android.os.BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "故障"
                else -> "未知"
            }

            val isCharging = when (batteryStatus.getIntExtra("plugged", 0)) {
                0 -> "未充电"
                android.os.BatteryManager.BATTERY_PLUGGED_AC -> "交流电"
                android.os.BatteryManager.BATTERY_PLUGGED_USB -> "USB"
                android.os.BatteryManager.BATTERY_PLUGGED_WIRELESS -> "无线"
                else -> "充电中"
            }

            return BatteryInfo(
                level = "${levelPercent}%",
                status = status,
                health = health,
                temperature = "${temp}°C",
                voltage = "${voltage / 1000}.${voltage % 1000} V",
                technology = technology,
                isCharging = isCharging
            )
        }
        return BatteryInfo()
    }

    private fun collectDisplayInfo(): DisplayInfo {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getRealMetrics(displayMetrics)

        val width = displayMetrics.widthPixels
        val height = displayMetrics.heightPixels
        val density = displayMetrics.densityDpi
        val refreshRate = windowManager.defaultDisplay.refreshRate

        val densityDpiStr = when {
            density <= 120 -> "ldpi (${density})"
            density <= 160 -> "mdpi (${density})"
            density <= 240 -> "hdpi (${density})"
            density <= 320 -> "xhdpi (${density})"
            density <= 480 -> "xxhdpi (${density})"
            density <= 640 -> "xxxhdpi (${density})"
            else -> "(${density})"
        }

        // 获取屏幕亮度
        var brightness = "N/A"
        try {
            val b = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            brightness = "${(b * 100 / 255)}%"
        } catch (_: Exception) {}

        // 计算屏幕尺寸
        val xdpi = displayMetrics.xdpi
        val ydpi = displayMetrics.ydpi
        val widthInches = width / xdpi
        val heightInches = height / ydpi
        val screenSize = Math.sqrt((widthInches * widthInches + heightInches * heightInches).toDouble())

        return DisplayInfo(
            resolution = "${width} × ${height}",
            density = densityDpiStr,
            size = String.format("%.2f 英寸", screenSize),
            refreshRate = "${refreshRate} Hz",
            brightness = brightness,
            dpi = density
        )
    }

    private fun collectCameraInfo(): CameraInfo {
        try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraIds = cameraManager.cameraIdList

            var maxWidth = 0
            var maxHeight = 0
            var frontInfo = ""
            var backInfo = ""

            for (id in cameraIds) {
                try {
                    val characteristics = cameraManager.getCameraCharacteristics(id)
                    val facing = characteristics.get(android.hardware.camera2.CameraCharacteristics.LENS_FACING)
                    val configs = characteristics.get(android.hardware.camera2.CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
                    val outputSizes = configs?.getOutputSizes(android.graphics.ImageFormat.JPEG)

                    var maxW = 0
                    var maxH = 0
                    outputSizes?.forEach { size ->
                        if (size.width * size.height > maxW * maxH) {
                            maxW = size.width
                            maxH = size.height
                        }
                    }

                    if (maxW * maxH > maxWidth * maxHeight) {
                        maxWidth = maxW
                        maxHeight = maxH
                    }

                    val info = "${maxW}×${maxH}"
                    when (facing) {
                        android.hardware.camera2.CameraCharacteristics.LENS_FACING_FRONT -> frontInfo = info
                        android.hardware.camera2.CameraCharacteristics.LENS_FACING_BACK -> backInfo = info
                    }
                } catch (_: Exception) {}
            }

            return CameraInfo(
                count = cameraIds.size,
                maxResolution = if (maxWidth > 0) "${maxWidth}×${maxHeight}" else "N/A",
                frontCamera = if (frontInfo.isNotEmpty()) frontInfo else "N/A",
                backCamera = if (backInfo.isNotEmpty()) backInfo else "N/A"
            )
        } catch (_: Exception) {
            return CameraInfo(count = 0, maxResolution = "N/A", frontCamera = "N/A", backCamera = "N/A")
        }
    }

    private fun collectNetworkInfo(): NetworkInfo {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)

        var networkType = "N/A"
        var wifiStatus = "未连接"
        var mobileData = "未连接"
        var linkSpeed = "N/A"

        if (capabilities != null) {
            when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                    networkType = "WiFi"
                    wifiStatus = "已连接"
                }
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                    networkType = "移动网络"
                    mobileData = "已连接"
                }
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                    networkType = "以太网"
                }
                else -> networkType = "其他"
            }

            val downSpeed = capabilities.linkDownstreamBandwidthKbps
            val upSpeed = capabilities.linkUpstreamBandwidthKbps
            linkSpeed = "↓${downSpeed / 1000} Mbps / ↑${upSpeed / 1000} Mbps"
        }

        var ipAddress = "N/A"
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val wifiInfo = wifiManager.connectionInfo
            val ip = wifiInfo.ipAddress
            ipAddress = String.format("%d.%d.%d.%d",
                ip and 0xff, (ip shr 8) and 0xff,
                (ip shr 16) and 0xff, (ip shr 24) and 0xff)

            if (wifiInfo.ssid != null) {
                wifiStatus = "已连接: ${wifiInfo.ssid}"
                linkSpeed = "${wifiInfo.linkSpeed} Mbps"
            }
        } catch (_: Exception) {}

        var macAddress = "N/A"
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val wifiInfo = wifiManager.connectionInfo
            macAddress = wifiInfo.macAddress ?: "N/A"
            if (macAddress == "02:00:00:00:00:00") macAddress = "未获取到（需权限）"
        } catch (_: Exception) {}

        return NetworkInfo(
            type = networkType,
            ipAddress = ipAddress,
            wifiStatus = wifiStatus,
            mobileData = mobileData,
            linkSpeed = linkSpeed,
            macAddress = macAddress
        )
    }

    private fun collectSystemInfo(): SystemInfo {
        val androidVersion = Build.VERSION.RELEASE
        val apiLevel = Build.VERSION.SDK_INT
        val brand = Build.BRAND
        val model = "${Build.MANUFACTURER} ${Build.MODEL}"
        val buildNumber = Build.DISPLAY
        val securityPatch = Build.VERSION.SECURITY_PATCH ?: "N/A"
        val bootloader = Build.BOOTLOADER ?: "N/A"
        val board = Build.BOARD

        return SystemInfo(
            androidVersion = androidVersion,
            apiLevel = apiLevel,
            brand = brand,
            model = model,
            buildNumber = buildNumber,
            securityPatch = securityPatch,
            bootloader = bootloader,
            board = board
        )
    }

    private fun collectThermalInfo(): List<ThermalInfo> {
        val thermalList = mutableListOf<ThermalInfo>()

        try {
            // 尝试读取thermal zone
            val thermalBasePath = "/sys/class/thermal"
            val thermalDir = java.io.File(thermalBasePath)
            if (thermalDir.exists() && thermalDir.isDirectory) {
                val zones = thermalDir.listFiles { file -> file.name.startsWith("thermal_zone") }
                zones?.forEach { zone ->
                    try {
                        val typeFile = java.io.File(zone, "type")
                        val tempFile = java.io.File(zone, "temp")
                        if (typeFile.exists() && tempFile.exists()) {
                            val type = typeFile.readText().trim()
                            val rawTemp = tempFile.readText().trim().toIntOrNull() ?: 0
                            val tempC = rawTemp / 1000.0f
                            thermalList.add(ThermalInfo(
                                name = type,
                                temperature = "${tempC}°C"
                            ))
                        }
                    } catch (_: Exception) {}
                }
            }
        } catch (_: Exception) {}

        // 添加电池温度
        try {
            val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus = context.registerReceiver(null, intentFilter)
            if (batteryStatus != null) {
                val temp = batteryStatus.getIntExtra("temperature", 0) / 10.0f
                thermalList.add(ThermalInfo(name = "battery", temperature = "${temp}°C"))
            }
        } catch (_: Exception) {}

        if (thermalList.isEmpty()) {
            thermalList.add(ThermalInfo("N/A", "无可用的温度传感器"))
        }

        return thermalList
    }

    private fun collectSensors(): List<SensorItem> {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensors = sensorManager.getSensorList(Sensor.TYPE_ALL)

        return sensors.map { sensor ->
            val typeName = when (sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> "加速度计"
                Sensor.TYPE_GYROSCOPE -> "陀螺仪"
                Sensor.TYPE_MAGNETIC_FIELD -> "磁力计"
                Sensor.TYPE_LIGHT -> "光线传感器"
                Sensor.TYPE_PROXIMITY -> "距离传感器"
                Sensor.TYPE_PRESSURE -> "气压计"
                Sensor.TYPE_TEMPERATURE -> "温度传感器"
                Sensor.TYPE_AMBIENT_TEMPERATURE -> "环境温度"
                Sensor.TYPE_RELATIVE_HUMIDITY -> "湿度传感器"
                Sensor.TYPE_STEP_COUNTER -> "计步器"
                Sensor.TYPE_STEP_DETECTOR -> "步行检测"
                Sensor.TYPE_HEART_RATE -> "心率传感器"
                Sensor.TYPE_SIGNIFICANT_MOTION -> "运动检测"
                Sensor.TYPE_GRAVITY -> "重力传感器"
                Sensor.TYPE_LINEAR_ACCELERATION -> "线性加速度"
                Sensor.TYPE_ROTATION_VECTOR -> "旋转向量"
                Sensor.TYPE_GAME_ROTATION_VECTOR -> "游戏旋转向量"
                Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> "地磁旋转向量"
                Sensor.TYPE_HEART_BEAT -> "心跳传感器"
                Sensor.TYPE_HALL -> "霍尔传感器"
                else -> "${sensor.type}"
            }

            SensorItem(
                name = sensor.name,
                vendor = sensor.vendor,
                type = typeName,
                value = "${sensor.power} mA / ${String.format("%.1f", sensor.maximumRange)}"
            )
        }
    }

    private fun collectBackgroundInfo(): BackgroundInfo {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

        // 获取运行中的服务
        val runningServices = activityManager.getRunningServices(Int.MAX_VALUE).size

        // 获取运行中的进程
        val runningProcesses = activityManager.runningAppProcesses?.size ?: 0

        // 获取已安装应用数
        val packageManager = context.packageManager
        val installedApps = packageManager.getInstalledApplications(0).size

        // 系统服务数量
        var systemServiceCount = 0
        try {
            systemServiceCount = context.getSystemService(Context.WINDOW_SERVICE).hashCode() // 只是象征性计数
            // 实际系统服务计数
            val serviceNames = listOf(
                Context.ACTIVITY_SERVICE, Context.WINDOW_SERVICE, Context.POWER_SERVICE,
                Context.BATTERY_SERVICE, Context.CONNECTIVITY_SERVICE, Context.WIFI_SERVICE,
                Context.SENSOR_SERVICE, Context.CAMERA_SERVICE, Context.LOCATION_SERVICE,
                Context.ALARM_SERVICE, Context.NOTIFICATION_SERVICE, Context.INPUT_METHOD_SERVICE,
                Context.MEDIA_SESSION_SERVICE, Context.DOWNLOAD_SERVICE,
                Context.KEYGUARD_SERVICE, Context.LAYOUT_INFLATER_SERVICE
            )
            systemServiceCount = serviceNames.size
        } catch (_: Exception) {}

        return BackgroundInfo(
            runningServices = runningServices,
            processCount = runningProcesses,
            installedApps = installedApps,
            systemServices = systemServiceCount
        )
    }
}
