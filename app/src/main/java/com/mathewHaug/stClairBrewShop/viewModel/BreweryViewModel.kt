package com.mathewHaug.stClairBrewShop.viewModel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.mathewHaug.stClairBrewShop.data.BreweryDatabase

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

    /*
    This single line actually replaces need for our save,load, and file
     */
    private val dao = BreweryDatabase.getDatabase(application).breweryDao()

    /*
    Track the currently selected country filter
    "All" means no filter is applied
     */
    private val _selectedCountry = MutableStateFlow("All")
    val selectedCountry: StateFlow<String> = _selectedCountry

    /*
    Here is really cool

    flatMapLatest watches _selectedCountry Every time it changes
    it cancels the previous Room query and switches to a new one
    If "All" is selected we get everything, otherwise we filter by country.

    Then .map transforms Rooms Flow<List<Brewery>> into a Flow<BreweryUiState>
    Every time the breweries table changes, Room emits a new List<Brewery>
    the .map converts it into either Loading (if the list is empty)
    or Success (if we have data).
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
        //converts a cold Flow into a hot StateFlow
        //we need this because Composes collectAsState() expects a StateFlow with a current value
        .stateIn(
            scope = viewModelScope, // ties the Flow's lifecycle to the ViewModel, when the ViewModel dies, the Flow stops collecting
            started = SharingStarted.WhileSubscribed(5000), //stay active for 5 seconds after the last collector leaves - this will help handle screen rotation gracefully
            initialValue = BreweryUiState.Loading
        )

    /*
    Called from the UI when the user picks a country from the dropdown
    Changing this value triggers flatMapLatest to switch the Room query
     */
    fun setCountryFilter(country: String) {
        _selectedCountry.value = country
    }

    init {
        fetchBreweries()
    }

    //Look how simple this is now. Fetch from the API. Insert into Room. That is it
    private fun fetchBreweries() {
        viewModelScope.launch {
            try {

                val breweries = RetrofitInstance.api.getBreweries()
                Log.d("BrewHouse", "Fetched ${breweries.size} breweries")
                dao.insertAll(breweries)
            } catch (e: Exception) {
                if (dao.getAllBreweries().first().isEmpty()) {
                    //only show error if we have no cached data
                }
            }
        }
    }
}