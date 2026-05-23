package com.qym.scannimport.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ServerInfoDto(
    @Json(name = "serverName") val serverName: String,
    @Json(name = "version") val version: String,
    @Json(name = "port") val port: Int,
    @Json(name = "capabilities") val capabilities: List<String>
)
