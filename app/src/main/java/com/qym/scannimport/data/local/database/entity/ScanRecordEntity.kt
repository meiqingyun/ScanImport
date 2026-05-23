package com.qym.scannimport.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val qrContent: String,
    val imagePath: String?,
    val scanTime: Long,
    val uploadTime: Long?,
    val deviceId: String?,
    val dateGroup: String,
    val serverRecordId: Long?,
    val uploadStatus: UploadStatus
)

enum class UploadStatus {
    PENDING,
    UPLOADING,
    UPLOADED,
    FAILED
}
