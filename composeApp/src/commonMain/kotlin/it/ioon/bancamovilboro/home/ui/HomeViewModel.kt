package it.ioon.bancamovilboro.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.ioon.bancamovilboro.home.data.HomeRepository
import it.ioon.bancamovilboro.home.model.HomeData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Estado de la UI del Home
// ---------------------------------------------------------------------------

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val data: HomeData) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

// ---------------------------------------------------------------------------
// Tabs de la bottom navigation
// ---------------------------------------------------------------------------

enum class HomeTab { INICIO, PUNTOS, MENU }

// ---------------------------------------------------------------------------
// ViewModel
// ---------------------------------------------------------------------------

class HomeViewModel(
    private val repository: HomeRepository = HomeRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow(HomeTab.INICIO)
    val selectedTab: StateFlow<HomeTab> = _selectedTab.asStateFlow()

    init {
        loadData()
    }

    fun loadData(userId: String = "usr_001") {
        viewModelScope.launch {
            _uiState.update { HomeUiState.Loading }
            repository.loadHomeData(userId).fold(
                onSuccess = { data -> _uiState.update { HomeUiState.Success(data) } },
                onFailure = { e  -> _uiState.update { HomeUiState.Error(e.message ?: "Error desconocido") } }
            )
        }
    }

    fun onTabSelected(tab: HomeTab) {
        _selectedTab.update { tab }
    }

    fun onRedeemReward(rewardId: String) {
        // TODO: implementar canje cuando haya backend
    }

    fun onRetry() = loadData()
}
