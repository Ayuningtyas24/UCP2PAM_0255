package com.example.ucp2pam.data.model

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan> = emptyList()
)

data class HewanDetailResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan? = null
)

data class BaseResponse(
    val success: Boolean,
    val message: String
)
