package com.qym.scannimport.ui.screens.scan

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qym.scannimport.core.network.NetworkMonitor
import com.qym.scannimport.data.local.database.entity.UploadStatus
import com.qym.scannimport.data.model.ScanRecord
import com.qym.scannimport.data.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val scanRepository: ScanRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState = _scanState.asStateFlow()

    private val _lastScanResult = MutableStateFlow<ScanResult?>(null)
    val lastScanResult = _lastScanResult.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    val isOnline = _isOnline.asStateFlow()

    private var isProcessing = false

    init {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                _isOnline.value = online
                if (online) {
                    syncPendingRecords()
                }
            }
        }
    }

    fun onQRCodeDetected(content: String, bitmap: Bitmap) {
        if (isProcessing) return
        isProcessing = true

        viewModelScope.launch {
            _scanState.value = ScanState.Processing

            val now = Date()
            val record = ScanRecord(
                qrContent = content,
                scanTime = now,
                dateGroup = ScanRecord.fromDate(now),
                uploadStatus = UploadStatus.PENDING
            )

            val localId = scanRepository.saveLocalRecord(record)

            if (_isOnline.value) {
                _scanState.value = ScanState.Uploading

                val uploadResult = scanRepository.uploadRecord(record, bitmap)

                if (uploadResult.isSuccess) {
                    val serverRecordId = uploadResult.getOrNull()
                    scanRepository.updateRecord(
                        record.copy(
                            id = localId,
                            uploadStatus = UploadStatus.UPLOADED,
                            serverRecordId = serverRecordId
                        )
                    )
                    _lastScanResult.value = ScanResult.Success(content, serverRecordId ?: -1)
                    _scanState.value = ScanState.Success
                } else {
                    scanRepository.updateRecord(
                        record.copy(
                            id = localId,
                            uploadStatus = UploadStatus.FAILED
                        )
                    )
                    _lastScanResult.value = ScanResult.Error(uploadResult.exceptionOrNull()?.message ?: "Upload failed")
                    _scanState.value = ScanState.Error
                }
            } else {
                _lastScanResult.value = ScanResult.SavedOffline(content)
                _scanState.value = ScanState.SavedOffline
            }

            isProcessing = false
        }
    }

    private suspend fun syncPendingRecords() {
        scanRepository.syncPendingRecords()
    }

    fun resetState() {
        _scanState.value = ScanState.Idle
        _lastScanResult.value = null
    }
}

sealed class ScanState {
    object Idle : ScanState()
    object Processing : ScanState()
    object Uploading : ScanState()
    object Success : ScanState()
    object Error : ScanState()
    object SavedOffline : ScanState()
}

sealed class ScanResult {
    data class Success(val content: String, val recordId: Long) : ScanResult()
    data class Error(val message: String) : ScanResult()
    data class SavedOffline(val content: String) : ScanResult()
}
