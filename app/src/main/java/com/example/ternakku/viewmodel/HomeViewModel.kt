package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.repositori.AuthRepository
import com.example.ternakku.repositori.HewanRepository
import com.example.ternakku.repositori.SessionManager
import kotlinx.coroutines.launch

enum class StatusFilter(val label: String) {
    SEMUA("Semua"),
    TERSEDIA("Tersedia"),
    TERJUAL("Terjual")
}

data class TernakStats(
    val totalCount: Int = 0,
    val tersediaCount: Int = 0,
    val terjualCount: Int = 0,
    val totalNilaiTersedia: Long = 0L
)

sealed interface StatusUiHewan {
    data object Loading : StatusUiHewan
    data class Success(
        val allHewan: List<Hewan>,
        val filteredHewan: List<Hewan>,
        val stats: TernakStats
    ) : StatusUiHewan
    data class Error(val message: String) : StatusUiHewan
}

class HomeViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var uiState: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedStatus by mutableStateOf(StatusFilter.SEMUA)
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    var actionMessage by mutableStateOf<String?>(null)
        private set

    private var cachedList: List<Hewan> = emptyList()

    val username: String
        get() = sessionManager.getUsername()

    init {
        loadHewan()
    }

    fun loadHewan(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                isRefreshing = true
            } else if (cachedList.isEmpty()) {
                uiState = StatusUiHewan.Loading
            }

            hewanRepository.getAllHewan()
                .onSuccess { list ->
                    cachedList = list
                    isRefreshing = false
                    publishFilteredState()
                }
                .onFailure { err ->
                    isRefreshing = false
                    if (cachedList.isEmpty()) {
                        uiState = StatusUiHewan.Error(err.message ?: "Gagal memuat data ternak")
                    } else {
                        actionMessage = err.message ?: "Gagal memperbarui data"
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        if (cachedList.isNotEmpty() || uiState is StatusUiHewan.Success) {
            publishFilteredState()
        }
    }

    fun onStatusFilterChange(filter: StatusFilter) {
        selectedStatus = filter
        if (cachedList.isNotEmpty() || uiState is StatusUiHewan.Success) {
            publishFilteredState()
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            hewanRepository.deleteHewan(id)
                .onSuccess { msg ->
                    actionMessage = msg
                    loadHewan(isRefresh = true)
                }
                .onFailure { err ->
                    actionMessage = err.message ?: "Gagal menghapus data ternak"
                }
        }
    }

    fun clearActionMessage() {
        actionMessage = null
    }

    fun logout() {
        authRepository.logout()
    }

    private fun publishFilteredState() {
        val query = searchQuery.trim().lowercase()
        val filtered = cachedList.filter { item ->
            val matchesQuery = query.isEmpty() ||
                item.nama.lowercase().contains(query) ||
                item.jenis.lowercase().contains(query)
            val matchesStatus = when (selectedStatus) {
                StatusFilter.SEMUA -> true
                StatusFilter.TERSEDIA -> item.isTersedia
                StatusFilter.TERJUAL -> !item.isTersedia
            }
            matchesQuery && matchesStatus
        }

        val tersediaItems = cachedList.filter { it.isTersedia }
        val stats = TernakStats(
            totalCount = cachedList.size,
            tersediaCount = tersediaItems.size,
            terjualCount = cachedList.size - tersediaItems.size,
            totalNilaiTersedia = tersediaItems.sumOf { it.harga }
        )

        uiState = StatusUiHewan.Success(
            allHewan = cachedList,
            filteredHewan = filtered,
            stats = stats
        )
    }
}
