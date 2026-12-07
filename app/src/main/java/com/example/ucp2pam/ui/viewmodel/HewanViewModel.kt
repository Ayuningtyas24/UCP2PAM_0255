package com.example.ucp2pam.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.repository.HewanRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface StatusUiHewan {
    data class Success(val hewan: List<Hewan> = emptyList()) : StatusUiHewan
    data class Error(val message: String, val isUnauthorized: Boolean = false) : StatusUiHewan
    data object Loading : StatusUiHewan
}

sealed interface StatusUiDetailHewan {
    data class Success(val hewan: Hewan) : StatusUiDetailHewan
    data class Error(val message: String, val isUnauthorized: Boolean = false) : StatusUiDetailHewan
    data object Loading : StatusUiDetailHewan
}

data class FormHewanState(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isEntryValid: Boolean = false
)

fun FormHewanState.toHewanRequest(): HewanRequest = HewanRequest(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggal_lahir = tanggalLahir.trim().ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

fun Hewan.toFormHewanState(): FormHewanState = FormHewanState(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggal_lahir ?: "",
    harga = harga.toString(),
    status = status,
    isEntryValid = true
)

class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var statusUiDetail: StatusUiDetailHewan by mutableStateOf(StatusUiDetailHewan.Loading)
        private set

    var formState: FormHewanState by mutableStateOf(FormHewanState())
        private set

    var searchQuery: String by mutableStateOf("")
        private set

    private var allHewanCache: List<Hewan> = emptyList()

    init {
        loadHewan()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        val filtered = if (query.isBlank()) {
            allHewanCache
        } else {
            allHewanCache.filter {
                it.nama.contains(query, ignoreCase = true) ||
                    it.jenis.contains(query, ignoreCase = true)
            }
        }
        statusUiHewan = StatusUiHewan.Success(filtered)
    }

    fun loadHewan() {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            statusUiHewan = try {
                val response = hewanRepository.getAllHewan()
                if (response.isSuccessful && response.body() != null) {
                    allHewanCache = response.body()!!.data
                    onSearchQueryChange(searchQuery)
                    statusUiHewan
                } else {
                    StatusUiHewan.Error(
                        message = "Gagal memuat data (${response.code()})",
                        isUnauthorized = response.code() == 401
                    )
                }
            } catch (e: IOException) {
                StatusUiHewan.Error("Gagal terhubung ke server")
            } catch (e: HttpException) {
                StatusUiHewan.Error("Kesalahan server (${e.code()})", e.code() == 401)
            }
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetailHewan.Loading
            statusUiDetail = try {
                val response = hewanRepository.getHewanById(id)
                val hewan = response.body()?.data
                if (response.isSuccessful && hewan != null) {
                    formState = hewan.toFormHewanState()
                    StatusUiDetailHewan.Success(hewan)
                } else {
                    StatusUiDetailHewan.Error(
                        message = "Data tidak ditemukan (${response.code()})",
                        isUnauthorized = response.code() == 401
                    )
                }
            } catch (e: IOException) {
                StatusUiDetailHewan.Error("Gagal terhubung ke server")
            } catch (e: HttpException) {
                StatusUiDetailHewan.Error("Kesalahan server (${e.code()})", e.code() == 401)
            }
        }
    }

    fun updateFormState(newState: FormHewanState) {
        formState = newState.copy(isEntryValid = validasiInput(newState))
    }

    fun resetFormState() {
        formState = FormHewanState()
    }

    private fun validasiInput(state: FormHewanState): Boolean {
        return state.nama.isNotBlank() &&
            state.jenis.isNotBlank() &&
            (state.harga.toIntOrNull() ?: 0) > 0
    }

    suspend fun saveHewan(): Boolean {
        if (!validasiInput(formState)) return false
        return try {
            val response = if (formState.id == 0) {
                hewanRepository.createHewan(formState.toHewanRequest())
            } else {
                hewanRepository.updateHewan(formState.id, formState.toHewanRequest())
            }
            if (response.isSuccessful) {
                loadHewan()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteHewan(id: Int): Boolean {
        return try {
            val response = hewanRepository.deleteHewan(id)
            if (response.isSuccessful) {
                loadHewan()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}

class HewanViewModelFactory(private val hewanRepository: HewanRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HewanViewModel::class.java)) {
            return HewanViewModel(hewanRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
