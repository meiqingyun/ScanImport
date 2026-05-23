package com.qym.scannimport.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class HistoryResponseDto(
    @Json(name = "records") val records: List<ScanRecordDto>,
    @Json(name = "total") val total: Int,
    @Json(name = "page") val page: Int,
    @Json(name = "pageSize") val pageSize: Int
)

@JsonClass(generateAdapter = true)
data class ScanRecordDto(
    @Json(name = "id") val id: Long,
    @Json(name = "qrContent") val qrContent: String,
    @Json(name = "imagePath") val imagePath: String?,
    @Json(name = "scanTime") val scanTime: String,
    @Json(name = "uploadTime") val uploadTime: String,
    @Json(name = "deviceId") val deviceId: String?,
    @Json(name = "dateGroup") val dateGroup: String
)
