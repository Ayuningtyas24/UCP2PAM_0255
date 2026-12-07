package com.example.ucp2pam.data.remote

import com.example.ucp2pam.data.model.BaseResponse
import com.example.ucp2pam.data.model.HewanDetailResponse
import com.example.ucp2pam.data.model.HewanListResponse
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.model.LoginRequest
import com.example.ucp2pam.data.model.LoginResponse
import com.example.ucp2pam.data.model.RegisterRequest
import com.example.ucp2pam.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

}
