package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.model.LoginRequest
import com.example.ucp2pam.data.model.LoginResponse
import com.example.ucp2pam.data.model.RegisterRequest
import com.example.ucp2pam.data.model.RegisterResponse
import com.example.ucp2pam.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<LoginResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val token = body.token
                    if (!token.isNullOrEmpty()) {
                        tokenManager.saveToken(token)
                        Result.success(body)
                    } else {
                        Result.failure(Exception("Token tidak ditemukan pada response server"))
                    }
                } else {
                    val errorMsg = when (response.code()) {
                        401 -> "Email atau password salah"
                        else -> "Login gagal (${response.code()})"
                    }
                    Result.failure(Exception(errorMsg))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
            }
        }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.register(RegisterRequest(username, email, password))
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Registrasi gagal (${response.code()})"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
            }
        }

    fun logout() {
        tokenManager.clearToken()
    }

    fun isLoggedIn(): Boolean = !tokenManager.getToken().isNullOrEmpty()
}
