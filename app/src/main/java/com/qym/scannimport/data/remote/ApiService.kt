package com.qym.scannimport.data.remote

import com.qym.scannimport.data.remote.dto.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("api/v1/server/info")
    suspend fun getServerInfo(): Response<ApiResponse<ServerInfoDto>>

    @Multipart
    @POST("api/v1/upload")
    suspend fun uploadScan(
        @Part("content") content: RequestBody,
        @Part image: MultipartBody.Part?,
        @Part("scanTime") scanTime: RequestBody?,
        @Part("deviceId") deviceId: RequestBody?
    ): Response<ApiResponse<UploadResultDto>>

    @GET("api/v1/history")
    suspend fun getHistory(
        @Query("date") date: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): Response<ApiResponse<HistoryResponseDto>>

    @GET("api/v1/history/dates")
    suspend fun getAvailableDates(): Response<ApiResponse<DatesResponseDto>>

    @GET("api/v1/search")
    suspend fun search(
        @Query("keyword") keyword: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): Response<ApiResponse<HistoryResponseDto>>
}
