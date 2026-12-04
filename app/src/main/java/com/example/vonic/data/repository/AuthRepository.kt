package com.example.vonic.data.repository

import com.example.vonic.data.model.*
import com.example.vonic.data.remote.api.ApiClient
import com.example.vonic.data.remote.dto.*
import com.example.vonic.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository {
    private val api = ApiClient.vonicApiService

    suspend fun login(email: String, password: String): Resource<LoginData> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.login(LoginRequest(email, password))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        Resource.Success(body.data)
                    } else {
                        Resource.Error(body?.message ?: "Login gagal")
                    }
                } else {
                    Resource.Error("Error ${response.code()}: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Resource.Error("Tidak dapat terhubung ke server: ${e.localizedMessage}")
            }
        }

    suspend fun logout(token: String): Resource<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.logout(token)
                if (response.isSuccessful) Resource.Success(Unit)
                else Resource.Error("Logout gagal: ${response.code()}")
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Logout error")
            }
        }
}
