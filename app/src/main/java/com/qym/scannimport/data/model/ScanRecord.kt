package com.qym.scannimport.data.model

import com.qym.scannimport.data.local.database.entity.ScanRecordEntity
import com.qym.scannimport.data.local.database.entity.UploadStatus
import java.text.SimpleDateFormat
import java.util.*

data class ScanRecord(
    val id: Long = 0,
    val qrContent: String,
    val imagePath: String? = null,
    val scanTime: Date,
    val uploadTime: Date? = null,
    val deviceId: String? = null,
    val dateGroup: String,
    val serverRecordId: Long? = null,
    val uploadStatus: UploadStatus = UploadStatus.PENDING
) {
    companion object {
        private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        fun fromDate(date: Date): String {
            return dateFormat.format(date)
        }
    }

    fun toEntity(): ScanRecordEntity {
        return ScanRecordEntity(
            id = id,
            qrContent = qrContent,
            imagePath = imagePath,
            scanTime = scanTime.time,
            uploadTime = uploadTime?.time,
            deviceId = deviceId,
            dateGroup = dateGroup,
            serverRecordId = serverRecordId,
            uploadStatus = uploadStatus
        )
    }
}

fun ScanRecordEntity.toModel(): ScanRecord {
    return ScanRecord(
        id = id,
        qrContent = qrContent,
        imagePath = imagePath,
        scanTime = Date(scanTime),
        uploadTime = uploadTime?.let { Date(it) },
        deviceId = deviceId,
        dateGroup = dateGroup,
        serverRecordId = serverRecordId,
        uploadStatus = uploadStatus
    )
}
