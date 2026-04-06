package com.mathewHaug.stClairBrewShop.viewModel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mathewHaug.stClairBrewShop.data.BreweryDatabase
import com.mathewHaug.stClairBrewShop.models.Brewery
import com.mathewHaug.stClairBrewShop.models.Favourite
import com.mathewHaug.stClairBrewShop.network.RetrofitInstance
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BreweryViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = BreweryDatabase.getDatabase(application).breweryDao()
    private val favouriteDao = BreweryDatabase.getDatabase(application).favouriteDao()

    // --- Country filter ---

    private val _selectedCountry = MutableStateFlow("All")
    val selectedCountry: StateFlow<String> = _selectedCountry

    /*
    flatMapLatest cancels the previous Room query whenever the selected country
    changes and switches to the new one automatically.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<BreweryUiState> = _selectedCountry
        .flatMapLatest { country ->
            if (country == "All") dao.getAllBreweries()
            else dao.getBreweriesByCountry(country)
        }
        .map { breweries ->
            if (breweries.isEmpty()) BreweryUiState.Loading
            else BreweryUiState.Success(breweries)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BreweryUiState.Loading
        )

    // --- Favourites ---

    // A flat set of IDs so every BreweryCard can cheaply check `id in favouriteIds`.
    val favouriteIds: StateFlow<Set<String>> = favouriteDao.getAllFavouriteIds()
        .map { it.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    // Full brewery objects for the Favourites tab.
    val favouriteBreweries: StateFlow<List<Brewery>> = favouriteDao.getFavouriteBreweries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleFavourite(breweryId: String) {
        viewModelScope.launch {
            if (breweryId in favouriteIds.value) {
                favouriteDao.removeFavourite(Favourite(breweryId))
            } else {
                favouriteDao.addFavourite(Favourite(breweryId))
            }
        }
    }

    // --- Detail screen ---

    private val _selectedBrewery = MutableStateFlow<Brewery?>(null)
    val selectedBrewery: StateFlow<Brewery?> = _selectedBrewery

    fun selectBrewery(id: String) {
        viewModelScope.launch {
            _selectedBrewery.value = dao.getBreweryById(id)
        }
    }

    // --- Filter + fetch ---

    fun setCountryFilter(country: String) {
        _selectedCountry.value = country
        // Re-fetch from the API for the newly selected country so we get
        // all pages rather than relying only on whatever is already cached.
        fetchBreweriesForCountry(country)
    }

    init {
        fetchBreweriesForCountry("All")
    }

    /*
    Per-country pagination:
    - Pass null for "All" (no by_country param) to get the global list.
    - Otherwise convert the display name to the API's snake_case format.
    - Keep requesting pages until a page comes back smaller than perPage,
      which tells us we've reached the last page.
     */
    private fun fetchBreweriesForCountry(country: String) {
        viewModelScope.launch {
            try {
                val perPage = 50
                var page = 1
                val countryParam = if (country == "All") null else countryToApiParam(country)

                while (true) {
                    val batch = RetrofitInstance.api.getBreweries(
                        country = countryParam,
                        page = page,
                        perPage = perPage
                    )
                    dao.insertAll(batch)
                    Log.d("BrewHouse", "Fetched page $page — ${batch.size} breweries (country=$country)")
                    if (batch.size < perPage) break
                    page++
                }
            } catch (e: Exception) {
                Log.e("BrewHouse", "Error fetching breweries for $country: ${e.message}")
                // If Room already has cached data the UI will still show it;
                // only emit Error if the cache is also empty.
                if (dao.getAllBreweries().first().isEmpty()) {
                    // uiState will stay as Loading — could upgrade to Error here if desired
                }
            }
        }
    }

    // "United States" → "united_states", "South Korea" → "south_korea", etc.
    private fun countryToApiParam(country: String): String =
        country.lowercase().replace(" ", "_")
}
