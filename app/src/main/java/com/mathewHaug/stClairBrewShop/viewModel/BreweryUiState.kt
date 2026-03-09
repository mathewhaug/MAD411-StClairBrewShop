package com.mathewHaug.stClairBrewShop.viewModel

import com.mathewHaug.stClairBrewShop.models.Brewery

sealed class BreweryUiState {
    object Loading : BreweryUiState()   //no data needed - but still need to be represented
    data class Success(val breweries: List<Brewery>) : BreweryUiState()  //holds the list
    data class Error(val message: String) : BreweryUiState()   //holds the error message
}