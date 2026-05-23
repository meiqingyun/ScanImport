package com.qym.scannimport.data.model

data class ServerConnection(
    val ip: String,
    val port: Int,
    val serverName: String,
    val version: String
) {
    val baseUrl: String
        get() = "http://$ip:$port/"
}
