package com.swdeviceinfo.viewmodel

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.swdeviceinfo.model.DeviceInfo
import com.swdeviceinfo.service.DeviceInfoCollector
import java.text.SimpleDateFormat
import java.util.*

class DeviceInfoViewModel(application: Application) : AndroidViewModel(application) {

    private val collector = DeviceInfoCollector(application)
    private val _deviceInfo = MutableLiveData<DeviceInfo>()
    val deviceInfo: LiveData<DeviceInfo> = _deviceInfo

    private val handler = Handler(Looper.getMainLooper())
    private var isRefreshing = false
    private val refreshRunnable = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 2000)
        }
    }

    fun startAutoRefresh() {
        if (!isRefreshing) {
            isRefreshing = true
            refresh()
            handler.postDelayed(refreshRunnable, 2000)
        }
    }

    fun stopAutoRefresh() {
        isRefreshing = false
        handler.removeCallbacks(refreshRunnable)
    }

    fun refresh() {
        try {
            val info = collector.collectAll()
            _deviceInfo.postValue(info)
        } catch (_: Exception) {}
    }

    override fun onCleared() {
        super.onCleared()
        stopAutoRefresh()
    }
}
