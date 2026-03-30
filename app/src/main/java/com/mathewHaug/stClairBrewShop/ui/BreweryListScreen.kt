package com.mathewHaug.stClairBrewShop.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mathewHaug.stClairBrewShop.AmberAle
import com.mathewHaug.stClairBrewShop.BarleyCream
import com.mathewHaug.stClairBrewShop.DarkMalt
import com.mathewHaug.stClairBrewShop.HopGreen
import com.mathewHaug.stClairBrewShop.models.Brewery
import com.mathewHaug.stClairBrewShop.viewModel.BreweryUiState
import com.mathewHaug.stClairBrewShop.viewModel.BreweryViewModel

@Composable
fun BreweryListScreen(
    navController: NavController,
    viewModel: BreweryViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedCountry by viewModel.selectedCountry.collectAsState()
    val favouriteIds by viewModel.favouriteIds.collectAsState()

    val countries = listOf("All", "Canada", "United States", "England", "Ireland", "South Korea")
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BarleyCream)
            .statusBarsPadding()
    ) {
        // Country filter dropdown
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HopGreen)
            ) {
                Text(
                    text = if (selectedCountry == "All") "Filter by Country" else selectedCountry,
                    fontWeight = FontWeight.Bold
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                countries.forEach { country ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = country,
                                fontWeight = if (country == selectedCountry) FontWeight.Bold else FontWeight.Normal,
                                color = if (country == selectedCountry) AmberAle else DarkMalt
                            )
                        },
                        onClick = {
                            viewModel.setCountryFilter(country)
                            expanded = false
                        }
                    )
                }
            }
        }

        when (uiState) {
            is BreweryUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AmberAle)
                }
            }

            is BreweryUiState.Success -> {
                val breweries = (uiState as BreweryUiState.Success).breweries
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    items(breweries) { brewery ->
                        BreweryCard(
                            brewery = brewery,
                            isFavourite = brewery.id in favouriteIds,
                            onFavouriteClick = { viewModel.toggleFavourite(brewery.id) },
                            onCardClick = {
                                // Encode the ID so hyphens or special chars don't break the route
                                navController.navigate("detail/${Uri.encode(brewery.id)}")
                            }
                        )
                    }
                }
            }

            is BreweryUiState.Error -> {
                val message = (uiState as BreweryUiState.Error).message
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = message, color = Color.Red)
                }
            }
        }
    }
}

@Composable
fun BreweryCard(
    brewery: Brewery,
    isFavourite: Boolean,
    onFavouriteClick: () -> Unit,
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onCardClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = brewery.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = HopGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${brewery.city}, ${brewery.state_province}",
                    fontSize = 14.sp,
                    color = DarkMalt
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Type: ${brewery.brewery_type}",
                    fontSize = 12.sp,
                    color = AmberAle
                )
            }

            // Favourite toggle heart icon
            IconButton(onClick = onFavouriteClick) {
                Icon(
                    imageVector = if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavourite) "Remove from favourites" else "Add to favourites",
                    tint = if (isFavourite) Color.Red else DarkMalt
                )
            }
        }
    }
}
