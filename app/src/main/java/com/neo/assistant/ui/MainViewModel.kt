package com.neo.assistant.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.neo.assistant.data.entities.LogEntry
import com.neo.assistant.data.repository.LogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * MainViewModel — exposes service state, permission state,
 * accessibility state, and logs to the UI via LiveData.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val logRepository: LogRepository
) : ViewModel() {

    // ─── Service State ──────────────────────────────────────────────────────
    private val _serviceRunning = MutableLiveData(false)
    val serviceRunning: LiveData<Boolean> = _serviceRunning

    private val _neoStatus = MutableLiveData("Setup Incomplete")
    val neoStatus: LiveData<String> = _neoStatus

    // ─── Permission State ───────────────────────────────────────────────────
    private val _accessibilityEnabled = MutableLiveData(false)
    val accessibilityEnabled: LiveData<Boolean> = _accessibilityEnabled

    private val _permissionsGranted = MutableLiveData(0)
    val permissionsGranted: LiveData<Int> = _permissionsGranted

    private val _permissionsTotal = MutableLiveData(0)
    val permissionsTotal: LiveData<Int> = _permissionsTotal

    private val _allPermissionsGranted = MutableLiveData(false)
    val allPermissionsGranted: LiveData<Boolean> = _allPermissionsGranted

    // ─── Logs ───────────────────────────────────────────────────────────────
    val logs: LiveData<List<LogEntry>> = logRepository.getAllLive()

    // ─── Actions ────────────────────────────────────────────────────────────

    fun updateServiceState(running: Boolean) {
        _serviceRunning.postValue(running)
        updateOverallStatus()
    }

    fun updateAccessibilityState(enabled: Boolean) {
        _accessibilityEnabled.postValue(enabled)
        updateOverallStatus()
    }

    fun updatePermissionState(granted: Int, total: Int) {
        _permissionsGranted.postValue(granted)
        _permissionsTotal.postValue(total)
        _allPermissionsGranted.postValue(granted >= total)
        updateOverallStatus()
    }

    suspend fun clearLogs() {
        logRepository.clearAll()
    }

    private fun updateOverallStatus() {
        val accessibility = _accessibilityEnabled.value ?: false
        val allPerms = _allPermissionsGranted.value ?: false
        val running = _serviceRunning.value ?: false

        val status = when {
            running -> "Active — Listening"
            accessibility && allPerms -> "Ready"
            !accessibility && !allPerms -> "Setup Incomplete"
            !accessibility -> "Accessibility Required"
            !allPerms -> "Permissions Required"
            else -> "Setup Incomplete"
        }
        _neoStatus.postValue(status)
    }

    /**
     * Checks if all requirements are met to start the service.
     */
    fun canStartService(): Boolean {
        return (_accessibilityEnabled.value == true) &&
                (_allPermissionsGranted.value == true)
    }
}
