package it.ioon.bancamovilboro.all_rewards.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.ioon.bancamovilboro.all_rewards.data.AllRewardsApiService
import it.ioon.bancamovilboro.all_rewards.model.RewardCategory
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AllRewardsUiState {
    object Loading : AllRewardsUiState()
    data class Success(val products: List<RewardProduct>) : AllRewardsUiState()
    data class Error(val message: String) : AllRewardsUiState()
}

class AllRewardsViewModel(
    private val apiService: AllRewardsApiService = AllRewardsApiService(),
) : ViewModel() {

    private val _products = MutableStateFlow<List<RewardProduct>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _categories = MutableStateFlow<List<RewardCategory>>(emptyList())
    val categories: StateFlow<List<RewardCategory>> = _categories

    /** `null` = todas las categorías. */
    private val _selectedCategorySlug = MutableStateFlow<String?>(null)
    val selectedCategorySlug: StateFlow<String?> = _selectedCategorySlug

    private val _isLoading = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AllRewardsUiState> =
        combine(
            _products,
            _searchQuery,
            _selectedCategorySlug,
            _isLoading,
            _error,
        ) { products, query, categorySlug, isLoading, error ->
            when {
                isLoading -> AllRewardsUiState.Loading
                error != null -> AllRewardsUiState.Error(error)
                else -> {
                    val filtered =
                        products.filter { product ->
                            val matchesCategory =
                                categorySlug == null || product.categorySlug == categorySlug
                            val matchesSearch = product.title.contains(query, ignoreCase = true)
                            matchesCategory && matchesSearch
                        }
                    AllRewardsUiState.Success(filtered)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AllRewardsUiState.Loading)

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val productsDeferred = async { apiService.getRewards() }
                val categoriesDeferred = async { apiService.getCategories() }
                _products.value = productsDeferred.await()
                _categories.value = categoriesDeferred.await()
                _error.value = null
            } catch (_: Exception) {
                _error.value = "Error al cargar los productos"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(slug: String?) {
        _selectedCategorySlug.value = slug
    }

    fun onRetry() {
        loadProducts()
    }
}
