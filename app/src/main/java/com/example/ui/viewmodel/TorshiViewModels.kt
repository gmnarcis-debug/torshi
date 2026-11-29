package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.GeneralTipEntity
import com.example.data.local.entity.PickleEntity
import com.example.data.local.entity.PickleWithDetails
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.repository.SearchFilterState
import com.example.data.repository.TorshiRepository
import com.example.util.PersianUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val categories: List<CategoryEntity> = emptyList(),
    val allPickles: List<PickleEntity> = emptyList(),
    val popularPickles: List<PickleEntity> = emptyList(),
    val newestPickles: List<PickleEntity> = emptyList(),
    val traditionalPickles: List<PickleEntity> = emptyList(),
    val localPickles: List<PickleEntity> = emptyList(),
    val internationalPickles: List<PickleEntity> = emptyList(),
    val instantPickles: List<PickleEntity> = emptyList(),
    val specialTutorials: List<PickleEntity> = emptyList(),
    val featuredTips: List<GeneralTipEntity> = emptyList(),
    val totalTipsCount: Int = 0,
    val favoriteIds: Set<Long> = emptySet(),
    val jalaliDateFormatted: String = PersianUtils.currentJalaliDate().formatted(),
    val seasonalTip: String = PersianUtils.seasonalPicklingTip()
)

data class TipsFilterState(
    val query: String = "",
    val selectedCategory: String? = null
)

class MainViewModel(
    private val repository: TorshiRepository,
    private val themePreferences: ThemePreferencesRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val themeMode: StateFlow<AppThemeMode> = themePreferences.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppThemeMode.SYSTEM
    )

    val homeUiState: StateFlow<HomeUiState> = combine(
        repository.getAllCategories(),
        repository.getAllPickles(),
        repository.getFavoritePickleIds(),
        repository.getAllGeneralTips()
    ) { categories, pickles, favIds, allTips ->
        val highlightedTips = allTips.filter { it.imagePath.isNotBlank() }
            .ifEmpty { allTips.take(4) }
        HomeUiState(
            isLoading = pickles.isEmpty(),
            categories = categories,
            allPickles = pickles,
            popularPickles = pickles.filter { it.isPopular },
            newestPickles = pickles.filter { it.isNew }.ifEmpty { pickles.takeLast(6) },
            traditionalPickles = pickles.filter { it.isTraditional },
            localPickles = pickles.filter { it.isLocal },
            internationalPickles = pickles.filter { it.categoryId == 6L },
            instantPickles = pickles.filter { it.isInstant },
            specialTutorials = pickles.filter { it.isSpecialTutorial },
            featuredTips = highlightedTips,
            totalTipsCount = allTips.size,
            favoriteIds = favIds,
            jalaliDateFormatted = PersianUtils.currentJalaliDate().formatted(),
            seasonalTip = PersianUtils.seasonalPicklingTip()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    val favoritePickles: StateFlow<List<PickleEntity>> = repository.getFavoritePickles()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _searchFilter = MutableStateFlow(SearchFilterState())
    val searchFilter: StateFlow<SearchFilterState> = _searchFilter.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<PickleEntity>> = _searchFilter
        .flatMapLatest { filter -> repository.searchPickles(filter) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _tipsFilter = MutableStateFlow(TipsFilterState())
    val tipsFilter: StateFlow<TipsFilterState> = _tipsFilter.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredTips: StateFlow<List<GeneralTipEntity>> = _tipsFilter
        .flatMapLatest { filter ->
            repository.searchGeneralTips(filter.query, filter.selectedCategory)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateTipsQuery(query: String) {
        _tipsFilter.update { it.copy(query = query) }
    }

    fun selectTipsCategory(category: String?) {
        _tipsFilter.update { it.copy(selectedCategory = category) }
    }

    fun clearTipsFilter() {
        _tipsFilter.value = TipsFilterState()
    }

    fun updateSearchQuery(query: String) {
        _searchFilter.update { it.copy(query = query) }
    }

    fun selectCategoryFilter(categoryId: Long?) {
        _searchFilter.update { it.copy(categoryId = categoryId) }
    }

    fun toggleInstantFilter() = _searchFilter.update { it.copy(onlyInstant = !it.onlyInstant) }
    fun toggleNoCookFilter() = _searchFilter.update { it.copy(onlyNoCook = !it.onlyNoCook) }
    fun toggleSpicyFilter() = _searchFilter.update { it.copy(onlySpicy = !it.onlySpicy) }
    fun toggleSweetSourFilter() = _searchFilter.update { it.copy(onlySweetSour = !it.onlySweetSour) }
    fun toggleLocalFilter() = _searchFilter.update { it.copy(onlyLocal = !it.onlyLocal) }
    fun toggleEasyFilter() = _searchFilter.update { it.copy(onlyEasy = !it.onlyEasy) }
    fun toggleFermentedFilter() = _searchFilter.update { it.copy(onlyFermented = !it.onlyFermented) }

    fun clearAllFilters() {
        _searchFilter.value = SearchFilterState()
    }

    fun toggleFavorite(pickleId: Long) {
        viewModelScope.launch {
            repository.toggleFavorite(pickleId)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            themePreferences.setThemeMode(mode)
        }
    }
}

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(
        val details: PickleWithDetails,
        val isFavorite: Boolean,
        val targetJars: Int,
        val relatedTips: List<GeneralTipEntity> = emptyList()
    ) : DetailUiState
    data object NotFound : DetailUiState
}

class DetailViewModel(
    private val pickleId: Long,
    private val repository: TorshiRepository
) : ViewModel() {

    private val _targetJars = MutableStateFlow<Int?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val relatedTipsFlow = repository.observePickleDetails(pickleId)
        .flatMapLatest { details ->
            if (details == null) flowOf(emptyList())
            else repository.getRelatedTipsForPickle(details.pickle, maxResults = 4)
        }

    val uiState: StateFlow<DetailUiState> = combine(
        repository.observePickleDetails(pickleId),
        repository.getFavoritePickleIds(),
        _targetJars,
        relatedTipsFlow
    ) { details, favIds, customJars, relatedTips ->
        if (details == null) {
            DetailUiState.NotFound
        } else {
            val baseServings = details.pickle.servings.coerceAtLeast(1)
            val jars = (customJars ?: baseServings).coerceIn(1, 50)
            DetailUiState.Success(
                details = details,
                isFavorite = favIds.contains(pickleId),
                targetJars = jars,
                relatedTips = relatedTips
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetailUiState.Loading
    )

    fun setTargetJars(jars: Int) {
        _targetJars.value = jars.coerceIn(1, 50)
    }

    fun incrementJars(currentBase: Int) {
        val current = (_targetJars.value ?: currentBase).coerceIn(1, 50)
        if (current < 50) _targetJars.value = current + 1
    }

    fun decrementJars(currentBase: Int) {
        val current = (_targetJars.value ?: currentBase).coerceIn(1, 50)
        if (current > 1) _targetJars.value = current - 1
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            repository.toggleFavorite(pickleId)
        }
    }
}

sealed interface TipDetailUiState {
    data object Loading : TipDetailUiState
    data class Success(val tip: GeneralTipEntity) : TipDetailUiState
    data object NotFound : TipDetailUiState
}

class TipDetailViewModel(
    tipId: Long,
    repository: TorshiRepository
) : ViewModel() {
    val uiState: StateFlow<TipDetailUiState> = repository.observeGeneralTip(tipId)
        .flatMapLatest { tip ->
            flowOf(if (tip == null) TipDetailUiState.NotFound else TipDetailUiState.Success(tip))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TipDetailUiState.Loading
        )
}

class TorshiViewModelFactory(
    private val repository: TorshiRepository,
    private val themePreferences: ThemePreferencesRepository,
    private val itemId: Long = 0L
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) ->
                MainViewModel(repository, themePreferences) as T
            modelClass.isAssignableFrom(DetailViewModel::class.java) ->
                DetailViewModel(itemId, repository) as T
            modelClass.isAssignableFrom(TipDetailViewModel::class.java) ->
                TipDetailViewModel(itemId, repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
