package com.mathewHaug.stClairBrewShop.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathewHaug.stClairBrewShop.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

//Here we extend view model to get its life cycle benefits
class BreweryViewModel : ViewModel() {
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

    private fun fetchBreweries() {
        //hey look a coroutine - you know what this is already!
        viewModelScope.launch {
            try {
                val breweries = RetrofitInstance.api.getBreweries()
                _uiState.value = BreweryUiState.Success(breweries)
            } catch (e: Exception) {
                _uiState.value = BreweryUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}