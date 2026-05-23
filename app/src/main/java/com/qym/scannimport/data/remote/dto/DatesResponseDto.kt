package com.qym.scannimport.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DatesResponseDto(
    @Json(name = "dates") val dates: List<String>
)
