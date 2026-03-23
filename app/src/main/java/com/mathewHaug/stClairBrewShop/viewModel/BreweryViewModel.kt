package com.mathewHaug.stClairBrewShop.viewModel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mathewHaug.stClairBrewShop.models.Brewery
import com.mathewHaug.stClairBrewShop.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

//Here we extend view model to get its life cycle benefits
//Replaced the class def with a specific one for the ViewModel
class BreweryViewModel(application: Application) : AndroidViewModel(application) {
    //File name constant to save into
    private val FILE_NAME = "breweries.json"

    //MutableStateFlow is just a stream of live data that can be updated
    //however - only the view model can write to it
    private val _uiState = MutableStateFlow<BreweryUiState>(BreweryUiState.Loading)
    //State flow is the RO version that the UI can read from, we don NOT want the
    //ui able to directly modify it
    val uiState: StateFlow<BreweryUiState> = _uiState
    //runs automatically when the viewmodel is created
    init {
        fetchBreweries()
    }

    //Updated Fetch to use save and load
    private fun fetchBreweries() {
        viewModelScope.launch { // <- Main thread
            // Load from cache first so the screen is not empty while we wait
            //Notice the withContext
            val cached = withContext(Dispatchers.IO) { loadBreweriesFromFile() }
            if (cached != null) {
                _uiState.value = BreweryUiState.Success(cached)
            }
            // Then fetch fresh data from the API and update the cache
            try {
                val breweries = RetrofitInstance.api.getBreweries()
                _uiState.value = BreweryUiState.Success(breweries)
                saveBreweriesToFile(breweries)
            } catch (e: Exception) {
                //Whats special about this exception?
                if (cached == null) {
                    _uiState.value = BreweryUiState.Error(e.message ?: "Unknown error")
                }
            }
        }
    }


    //Save to file after successful api call
    private fun saveBreweriesToFile(breweries: List<Brewery>) {
        //File IO Should NEVER be done on main thread and instead IO thread
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val json = Gson().toJson(breweries)
                val file = File(getApplication<Application>().filesDir, FILE_NAME)
                file.writeText(json)
            } catch (e: Exception) {
                Log.e("BrewHouse", "Failed to save breweries: ${e.message}")
            }
        }
    }
    //Load from file on startup
    private fun loadBreweriesFromFile(): List<Brewery>? {
        return try {
            val file = File(getApplication<Application>().filesDir, FILE_NAME)
            if (!file.exists()) return null
            val json = file.readText()
            val type = object : TypeToken<List<Brewery>>() {}.type
            Gson().fromJson(json, type)
        } catch (e: Exception) {
            Log.e("BrewHouse", "Failed to load breweries: ${e.message}")
            null
        }
    }
}