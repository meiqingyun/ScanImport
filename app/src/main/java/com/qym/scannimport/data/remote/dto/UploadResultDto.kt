package com.qym.scannimport.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UploadResultDto(
    @Json(name = "recordId") val recordId: Long,
    @Json(name = "scanTime") val scanTime: String,
    @Json(name = "imageSaved") val imageSaved: Boolean
)
