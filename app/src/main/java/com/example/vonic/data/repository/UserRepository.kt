package com.example.vonic.data.repository

import com.example.vonic.data.remote.api.ApiClient
import com.example.vonic.data.remote.dto.VoteHistoryDto
import com.example.vonic.data.remote.dto.NotificationDto
import com.example.vonic.data.remote.dto.UserDto
import com.example.vonic.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository {
    private val api = ApiClient.vonicApiService

    suspend fun getVoteHistory(token: String, page: Int = 1): Resource<List<VoteHistoryDto>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getVoteHistory(token, page)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true)
                        Resource.Success(body.data ?: emptyList())
                    else
                        Resource.Error(body?.message ?: "Gagal memuat riwayat")
                } else {
                    Resource.Error("Error ${response.code()}", response.code())
                }
            } catch (e: Exception) {
                Resource.Error("Tidak dapat terhubung: ${e.localizedMessage}")
            }
        }

    suspend fun getNotifications(token: String): Resource<List<NotificationDto>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getNotifications(token)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true)
                        Resource.Success(body.data ?: emptyList())
                    else
                        Resource.Error(body?.message ?: "Gagal memuat notifikasi")
                } else {
                    Resource.Error("Error ${response.code()}", response.code())
                }
            } catch (e: Exception) {
                Resource.Error("Tidak dapat terhubung: ${e.localizedMessage}")
            }
        }

    suspend fun markNotificationRead(token: String, notifId: Int): Resource<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.markNotificationRead(token, notifId)
                if (response.isSuccessful) Resource.Success(Unit)
                else Resource.Error("Gagal menandai notifikasi")
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Error")
            }
        }

    suspend fun getUserProfile(token: String): Resource<UserDto> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getUserProfile(token)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null)
                        Resource.Success(body.data)
                    else
                        Resource.Error(body?.message ?: "Profil tidak ditemukan")
                } else {
                    Resource.Error("Error ${response.code()}", response.code())
                }
            } catch (e: Exception) {
                Resource.Error("Tidak dapat terhubung: ${e.localizedMessage}")
            }
        }
}
