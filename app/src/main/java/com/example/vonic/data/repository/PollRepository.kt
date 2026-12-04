package com.example.vonic.data.repository

import com.example.vonic.data.remote.api.ApiClient
import com.example.vonic.data.remote.dto.*
import com.example.vonic.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PollRepository {
    private val api = ApiClient.vonicApiService

    suspend fun getPolls(token: String, status: String? = null, page: Int = 1): Resource<List<PollDto>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getPolls(token, status, page)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true)
                        Resource.Success(body.data ?: emptyList())
                    else
                        Resource.Error(body?.message ?: "Gagal memuat polling")
                } else {
                    Resource.Error("Error ${response.code()}", response.code())
                }
            } catch (e: Exception) {
                Resource.Error("Tidak dapat terhubung: ${e.localizedMessage}")
            }
        }

    suspend fun getPollDetail(token: String, pollId: Int): Resource<PollDto> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getPollDetail(token, pollId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null)
                        Resource.Success(body.data)
                    else
                        Resource.Error(body?.message ?: "Polling tidak ditemukan")
                } else {
                    Resource.Error("Error ${response.code()}", response.code())
                }
            } catch (e: Exception) {
                Resource.Error("Tidak dapat terhubung: ${e.localizedMessage}")
            }
        }

    suspend fun submitVote(token: String, pollId: Int, candidateIds: List<Int>): Resource<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.submitVote(token, VoteRequest(pollId, candidateIds))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true) Resource.Success(Unit)
                    else Resource.Error(body?.message ?: "Gagal mengirim suara")
                } else {
                    Resource.Error("Error ${response.code()}", response.code())
                }
            } catch (e: Exception) {
                Resource.Error("Tidak dapat terhubung: ${e.localizedMessage}")
            }
        }
}
