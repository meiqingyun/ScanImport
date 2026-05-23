package com.qym.scannimport.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.qym.scannimport.data.local.database.AppDatabase
import com.qym.scannimport.data.local.database.entity.UploadStatus
import com.qym.scannimport.data.local.preferences.AppPreferences
import com.qym.scannimport.data.model.ScanRecord
import com.qym.scannimport.data.model.ServerConnection
import com.qym.scannimport.data.model.toModel
import com.qym.scannimport.data.remote.ApiService

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScanRepository @Inject constructor(
    private val apiService: ApiService,
    private val database: AppDatabase,
    private val preferences: AppPreferences,
    private val context: Context
) {
    private val scanRecordDao = database.scanRecordDao()
    val allRecords: Flow<List<ScanRecord>> = scanRecordDao.getAllRecords().map { entities ->
        entities.map { it.toModel() }
    }

    fun getRecordsByDate(date: String): Flow<List<ScanRecord>> {
        return scanRecordDao.getRecordsByDate(date).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun searchRecords(keyword: String): Flow<List<ScanRecord>> {
        return scanRecordDao.searchRecords(keyword).map { entities ->
            entities.map { it.toModel() }
        }
    }

    val availableDates: Flow<List<String>> = scanRecordDao.getAvailableDates()

    suspend fun saveLocalRecord(record: ScanRecord): Long {
        return scanRecordDao.insertRecord(record.toEntity())
    }

    suspend fun updateRecord(record: ScanRecord) {
        scanRecordDao.updateRecord(record.toEntity())
    }

    suspend fun getPendingRecords(): List<ScanRecord> {
        return scanRecordDao.getRecordsByStatus(UploadStatus.PENDING).map { it.toModel() }
    }

    suspend fun getFailedRecords(): List<ScanRecord> {
        return scanRecordDao.getRecordsByStatus(UploadStatus.FAILED).map { it.toModel() }
    }

    suspend fun uploadRecord(record: ScanRecord, bitmap: Bitmap? = null): Result<Long> {
        return try {
            val contentBody = record.qrContent.toRequestBody("text/plain".toMediaTypeOrNull())
            val scanTimeBody = record.scanTime.toInstant().toString()
                .toRequestBody("text/plain".toMediaTypeOrNull())
            val deviceIdBody = record.deviceId?.toRequestBody("text/plain".toMediaTypeOrNull())

            val imagePart = if (bitmap != null) {
                val file = saveTempImage(bitmap)
                val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("image", "scan.jpg", requestFile)
            } else null

            val response = apiService.uploadScan(
                content = contentBody,
                image = imagePart,
                scanTime = scanTimeBody,
                deviceId = deviceIdBody
            )

            if (response.isSuccessful && response.body()?.code == 0) {
                val result = response.body()?.data
                Result.success(result?.recordId ?: -1)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Upload failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun checkServerConnection(connection: ServerConnection): Result<Boolean> {
        return try {
            val response = apiService.getServerInfo()
            if (response.isSuccessful && response.body()?.code == 0) {
                Result.success(true)
            } else {
                Result.success(false)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncPendingRecords() {
        val pendingRecords = getPendingRecords()
        for (record in pendingRecords) {
            val result = uploadRecord(record)
            if (result.isSuccess) {
                updateRecord(record.copy(
                    uploadStatus = UploadStatus.UPLOADED,
                    serverRecordId = result.getOrNull()
                ))
            } else {
                updateRecord(record.copy(uploadStatus = UploadStatus.FAILED))
            }
        }
    }

    private fun saveTempImage(bitmap: Bitmap): File {
        val file = File(context.cacheDir, "temp_scan_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        return file
    }

    suspend fun saveServerConnection(connection: ServerConnection) {
        preferences.saveServerIp(connection.ip)
    }
}
