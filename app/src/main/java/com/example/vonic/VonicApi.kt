package com.example.vonic

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface VonicApi {
    @POST("api/login")
    suspend fun login(@Body body: Map<String, String>): ApiResponse<LoginData>

    @POST("api/logout")
    suspend fun logout(): ApiResponse<Any?>

    @GET("api/profile")
    suspend fun me(): ApiResponse<User>

    @POST("api/profile")
    suspend fun updateProfile(@Body body: Map<String, String?>): ApiResponse<User>

    @GET("api/polling")
    suspend fun polling(): ApiResponse<List<Poll>>

    @GET("api/polling/{id}/pilihan")
    suspend fun pollingPilihan(@Path("id") id: Int): ApiResponse<PollPilihanData>

    @GET("api/polling/{id}/hasil")
    suspend fun pollingHasil(@Path("id") id: Int): ApiResponse<Map<String, Any?>>

    @POST("api/polling/{id}/vote")
    suspend fun vote(@Path("id") id: Int, @Body body: VoteRequest): ApiResponse<Map<String, Any?>>

    @GET("api/riwayat-voting")
    suspend fun history(): ApiResponse<List<VoteHistory>>

    @GET("api/notifikasi")
    suspend fun notifications(@Query("limit") limit: Int = 10): NotifikasiResponse

    @POST("api/notifikasi/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: Int): ApiResponse<Any?>

    @POST("api/notifikasi/read-all")
    suspend fun markAllNotificationsRead(): ApiResponse<Any?>
}
