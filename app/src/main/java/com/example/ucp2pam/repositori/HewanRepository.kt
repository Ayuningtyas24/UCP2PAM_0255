package com.example.ucp2pam.repositori

import com.example.ucp2pam.modeldata.BaseResponse
import com.example.ucp2pam.modeldata.Hewan
import com.example.ucp2pam.modeldata.HewanDetailResponse
import com.example.ucp2pam.modeldata.HewanListResponse
import com.example.ucp2pam.modeldata.HewanRequest
import com.example.ucp2pam.apiservice.ApiService
import retrofit2.Response

interface HewanRepository {
    suspend fun getAllHewan(): Response<HewanListResponse>
    suspend fun getHewanById(id: Int): Response<HewanDetailResponse>
    suspend fun createHewan(request: HewanRequest): Response<HewanDetailResponse>
    suspend fun updateHewan(id: Int, request: HewanRequest): Response<HewanDetailResponse>
    suspend fun deleteHewan(id: Int): Response<BaseResponse>
}

class JaringanHewanRepository(
    private val apiService: ApiService
) : HewanRepository {
    override suspend fun getAllHewan(): Response<HewanListResponse> = apiService.getAllHewan()

    override suspend fun getHewanById(id: Int): Response<HewanDetailResponse> =
        apiService.getHewanById(id)

    override suspend fun createHewan(request: HewanRequest): Response<HewanDetailResponse> =
        apiService.createHewan(request)

    override suspend fun updateHewan(id: Int, request: HewanRequest): Response<HewanDetailResponse> =
        apiService.updateHewan(id, request)

    override suspend fun deleteHewan(id: Int): Response<BaseResponse> =
        apiService.deleteHewan(id)
}
