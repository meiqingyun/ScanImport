package com.qym.scannimport.ui.screens.connection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qym.scannimport.core.network.DiscoveryState
import com.qym.scannimport.core.network.NetworkMonitor
import com.qym.scannimport.core.network.ServiceDiscovery
import com.qym.scannimport.data.model.ServerConnection
import com.qym.scannimport.data.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConnectionViewModel @Inject constructor(
    private val serviceDiscovery: ServiceDiscovery,
    private val scanRepository: ScanRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _discoveryState = MutableStateFlow<DiscoveryState>(DiscoveryState.Started)
    val discoveryState = _discoveryState.asStateFlow()

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState = _connectionState.asStateFlow()

    val isOnline = networkMonitor.isOnline.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        false
    )

    private val _manualIp = MutableStateFlow("")
    val manualIp = _manualIp.asStateFlow()

    private val _manualPort = MutableStateFlow("5000")
    val manualPort = _manualPort.asStateFlow()

    init {
        startDiscovery()
    }

    fun startDiscovery() {
        viewModelScope.launch {
            serviceDiscovery.discoverServices().collect { state ->
                _discoveryState.value = state
            }
        }
    }

    fun updateManualIp(ip: String) {
        _manualIp.value = ip
    }

    fun updateManualPort(port: String) {
        _manualPort.value = port
    }

    fun connectToService(connection: ServerConnection) {
        viewModelScope.launch {
            _connectionState.value = ConnectionState.Connecting
            val result = scanRepository.checkServerConnection(connection)
            if (result.isSuccess && result.getOrNull() == true) {
                scanRepository.saveServerConnection(connection)
                _connectionState.value = ConnectionState.Connected(connection)
            } else {
                _connectionState.value = ConnectionState.Error(
                    result.exceptionOrNull()?.message ?: "Connection failed"
                )
            }
        }
    }

    fun connectManual() {
        val ip = _manualIp.value.trim()
        val port = _manualPort.value.trim().toIntOrNull() ?: 5000

        if (ip.isEmpty()) {
            _connectionState.value = ConnectionState.Error("Please enter IP address")
            return
        }

        connectToService(ServerConnection(ip, port, "Manual", "1.0.0"))
    }

    fun resetConnection() {
        _connectionState.value = ConnectionState.Disconnected
    }
}

sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    data class Connected(val connection: ServerConnection) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}
