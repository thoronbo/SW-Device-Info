package com.swdeviceinfo

import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.swdeviceinfo.model.DeviceInfo
import com.swdeviceinfo.model.SensorItem
import com.swdeviceinfo.model.ThermalInfo
import com.swdeviceinfo.viewmodel.DeviceInfoViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: DeviceInfoViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[DeviceInfoViewModel::class.java]
        viewModel.deviceInfo.observe(this) { info ->
            updateUI(info)
        }

        viewModel.startAutoRefresh()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::viewModel.isInitialized) {
            viewModel.stopAutoRefresh()
        }
    }

    private fun updateUI(info: DeviceInfo) {
        // 更新时间
        findViewById<TextView>(R.id.tvRefreshTime).text = "更新: ${info.currentTime}"

        // ===== CPU =====
        updateCpuInfo(info)

        // ===== GPU =====
        findViewById<TextView>(R.id.gpuRenderer).text = info.gpuInfo.renderer.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.gpuVendor).text = info.gpuInfo.vendor.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.gpuVersion).text = info.gpuInfo.version.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.gpuUsage).text = info.gpuInfo.usage.ifEmpty { "N/A" }

        // ===== 内存 =====
        findViewById<TextView>(R.id.memoryUsagePercent).text = "${info.memoryInfo.usagePercent}%"
        findViewById<ProgressBar>(R.id.memoryProgress).progress = info.memoryInfo.usagePercent
        findViewById<TextView>(R.id.memoryTotal).text = info.memoryInfo.totalGB.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.memoryUsed).text = info.memoryInfo.usedGB.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.memoryAvailable).text = info.memoryInfo.availableGB.ifEmpty { "N/A" }

        // ===== 存储 =====
        findViewById<TextView>(R.id.storageUsagePercent).text = "${info.storageInfo.usagePercent}%"
        findViewById<ProgressBar>(R.id.storageProgress).progress = info.storageInfo.usagePercent
        findViewById<TextView>(R.id.storageTotal).text = info.storageInfo.totalGB.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.storageUsed).text = info.storageInfo.usedGB.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.storageAvailable).text = info.storageInfo.availableGB.ifEmpty { "N/A" }

        // ===== 电池 =====
        findViewById<TextView>(R.id.batteryLevel).text = info.batteryInfo.level.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.batteryStatus).text = info.batteryInfo.status.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.batteryHealth).text = info.batteryInfo.health.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.batteryTemp).text = info.batteryInfo.temperature.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.batteryVoltage).text = info.batteryInfo.voltage.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.batteryTech).text = info.batteryInfo.technology.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.batteryCharging).text = info.batteryInfo.isCharging.ifEmpty { "N/A" }

        // ===== 系统 =====
        findViewById<TextView>(R.id.systemAndroid).text = info.systemInfo.androidVersion.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.systemApi).text = "API ${info.systemInfo.apiLevel}"
        findViewById<TextView>(R.id.systemBrand).text = info.systemInfo.brand.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.systemModel).text = info.systemInfo.model.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.systemBuild).text = info.systemInfo.buildNumber.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.systemSecurityPatch).text = info.systemInfo.securityPatch.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.systemBootloader).text = info.systemInfo.bootloader.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.systemBoard).text = info.systemInfo.board.ifEmpty { "N/A" }

        // ===== 屏幕 =====
        findViewById<TextView>(R.id.displayResolution).text = info.displayInfo.resolution.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.displayDensity).text = info.displayInfo.density.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.displaySize).text = info.displayInfo.size.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.displayRefreshRate).text = info.displayInfo.refreshRate.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.displayBrightness).text = info.displayInfo.brightness.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.displayDpi).text = "${info.displayInfo.dpi} DPI"

        // ===== 摄像头 =====
        findViewById<TextView>(R.id.cameraCount).text = "${info.cameraInfo.count}"
        findViewById<TextView>(R.id.cameraResolution).text = info.cameraInfo.maxResolution.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.cameraFront).text = info.cameraInfo.frontCamera.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.cameraBack).text = info.cameraInfo.backCamera.ifEmpty { "N/A" }

        // ===== 网络 =====
        findViewById<TextView>(R.id.networkType).text = info.networkInfo.type.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.networkIp).text = info.networkInfo.ipAddress.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.networkWifi).text = info.networkInfo.wifiStatus.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.networkMobile).text = info.networkInfo.mobileData.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.networkSpeed).text = info.networkInfo.linkSpeed.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.networkMac).text = info.networkInfo.macAddress.ifEmpty { "N/A" }

        // ===== 温度 =====
        updateThermalInfo(info.thermalInfo)

        // ===== 传感器 =====
        updateSensorInfo(info.sensorInfo)

        // ===== 后台服务 =====
        findViewById<TextView>(R.id.bgRunningServices).text = "${info.backgroundInfo.runningServices}"
        findViewById<TextView>(R.id.bgProcesses).text = "${info.backgroundInfo.processCount}"
        findViewById<TextView>(R.id.bgInstalledApps).text = "${info.backgroundInfo.installedApps}"
        findViewById<TextView>(R.id.bgSystemServices).text = "${info.backgroundInfo.systemServices}"
    }

    private fun updateCpuInfo(info: DeviceInfo) {
        val cpu = info.cpuInfo
        findViewById<TextView>(R.id.cpuUsagePercent).text = String.format("%.0f%%", cpu.totalUsage)
        findViewById<ProgressBar>(R.id.cpuProgressTotal).progress = cpu.totalUsage.toInt()
        findViewById<TextView>(R.id.cpuProcessor).text = cpu.processor.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.cpuArchitecture).text = cpu.architecture.ifEmpty { "N/A" }
        findViewById<TextView>(R.id.cpuCores).text = "${cpu.cores}"
        findViewById<TextView>(R.id.cpuMaxFreq).text = cpu.maxFreq.ifEmpty { "N/A" }

        // 动态添加各核心进度条
        val container = findViewById<LinearLayout>(R.id.cpuCoreContainer)
        container.removeAllViews()

        if (cpu.coreUsages.isNotEmpty()) {
            for (i in cpu.coreUsages.indices) {
                val usage = cpu.coreUsages[i]
                val itemLayout = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, 4, 0, 4) }
                    gravity = Gravity.CENTER_VERTICAL
                }

                val label = TextView(this).apply {
                    text = "Core $i"
                    textSize = 12f
                    setTextColor(getColor(R.color.text_secondary))
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        0.3f
                    )
                }

                val progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        dip2px(6),
                        0.5f
                    )
                    max = 100
                    progress = usage.toInt()
                    progressDrawable = getDrawable(R.drawable.progress_bar_cyan)
                }

                val percentText = TextView(this).apply {
                    text = String.format("%.0f%%", usage)
                    textSize = 11f
                    setTextColor(getColor(R.color.text_primary))
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        0.2f
                    )
                    gravity = Gravity.END
                }

                itemLayout.addView(label)
                itemLayout.addView(progressBar)
                itemLayout.addView(percentText)
                container.addView(itemLayout)
            }
        } else {
            val tv = TextView(this).apply {
                text = "无法读取各核心利用率"
                textSize = 12f
                setTextColor(getColor(R.color.text_secondary))
            }
            container.addView(tv)
        }
    }

    private fun updateThermalInfo(thermalList: List<ThermalInfo>) {
        val container = findViewById<LinearLayout>(R.id.thermalContainer)
        val infoText = findViewById<TextView>(R.id.thermalInfo)

        container.removeAllViews()

        if (thermalList.isNotEmpty()) {
            infoText.visibility = android.view.View.GONE
            for (thermal in thermalList) {
                val itemLayout = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, 2, 0, 2) }
                }

                val nameText = TextView(this).apply {
                    text = thermal.name
                    textSize = 12f
                    setTextColor(getColor(R.color.text_secondary))
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )
                }

                val tempText = TextView(this).apply {
                    text = thermal.temperature
                    textSize = 12f
                    setTextColor(getColor(R.color.text_primary))
                    gravity = Gravity.END
                }

                itemLayout.addView(nameText)
                itemLayout.addView(tempText)
                container.addView(itemLayout)
            }
        } else {
            infoText.visibility = android.view.View.VISIBLE
        }
    }

    private fun updateSensorInfo(sensors: List<SensorItem>) {
        val countText = findViewById<TextView>(R.id.sensorCount)
        val container = findViewById<LinearLayout>(R.id.sensorContainer)

        countText.text = "共 ${sensors.size} 个传感器"
        container.removeAllViews()

        for (sensor in sensors) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 4, 0, 4) }
                setPadding(dip2px(8), dip2px(8), dip2px(8), dip2px(8))
                setBackgroundResource(R.drawable.bg_item)
            }

            val nameTypeRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            val nameText = TextView(this).apply {
                text = sensor.name
                textSize = 12f
                setTextColor(getColor(R.color.text_accent))
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val typeText = TextView(this).apply {
                text = sensor.type
                textSize = 11f
                setTextColor(getColor(R.color.text_secondary))
                gravity = Gravity.END
            }

            nameTypeRow.addView(nameText)
            nameTypeRow.addView(typeText)

            val vendorText = TextView(this).apply {
                text = "厂商: ${sensor.vendor} | ${sensor.value}"
                textSize = 11f
                setTextColor(getColor(R.color.text_secondary))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = 2 }
            }

            card.addView(nameTypeRow)
            card.addView(vendorText)
            container.addView(card)
        }
    }

    private fun dip2px(dip: Int): Int {
        val density = resources.displayMetrics.density
        return (dip * density + 0.5f).toInt()
    }
}
