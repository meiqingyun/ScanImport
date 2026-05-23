package com.qym.scannimport.data.local.database.dao

import androidx.room.*
import com.qym.scannimport.data.local.database.entity.ScanRecordEntity
import com.qym.scannimport.data.local.database.entity.UploadStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanRecordDao {

    @Query("SELECT * FROM scan_records ORDER BY scanTime DESC")
    fun getAllRecords(): Flow<List<ScanRecordEntity>>

    @Query("SELECT * FROM scan_records WHERE dateGroup = :date ORDER BY scanTime DESC")
    fun getRecordsByDate(date: String): Flow<List<ScanRecordEntity>>

    @Query("SELECT * FROM scan_records WHERE qrContent LIKE '%' || :keyword || '%' ORDER BY scanTime DESC")
    fun searchRecords(keyword: String): Flow<List<ScanRecordEntity>>

    @Query("SELECT DISTINCT dateGroup FROM scan_records ORDER BY dateGroup DESC")
    fun getAvailableDates(): Flow<List<String>>

    @Query("SELECT * FROM scan_records WHERE uploadStatus = :status")
    suspend fun getRecordsByStatus(status: UploadStatus): List<ScanRecordEntity>

    @Query("SELECT * FROM scan_records WHERE uploadStatus IN (:statuses)")
    suspend fun getRecordsByStatuses(statuses: List<UploadStatus>): List<ScanRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ScanRecordEntity): Long

    @Update
    suspend fun updateRecord(record: ScanRecordEntity)

    @Delete
    suspend fun deleteRecord(record: ScanRecordEntity)

    @Query("DELETE FROM scan_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM scan_records WHERE uploadStatus = :status")
    suspend fun getCountByStatus(status: UploadStatus): Int
}
