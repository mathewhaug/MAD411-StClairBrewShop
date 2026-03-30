package com.mathewHaug.stClairBrewShop.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mathewHaug.stClairBrewShop.BarleyCream
import com.mathewHaug.stClairBrewShop.DarkMalt
import com.mathewHaug.stClairBrewShop.HopGreen
import com.mathewHaug.stClairBrewShop.viewModel.BreweryViewModel

@Composable
fun FavouritesScreen(
    navController: NavController,
    viewModel: BreweryViewModel
) {
    val favouriteBreweries by viewModel.favouriteBreweries.collectAsState()
    val favouriteIds by viewModel.favouriteIds.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BarleyCream)
            .statusBarsPadding()
    ) {
        Text(
            text = "Favourites",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = HopGreen,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        if (favouriteBreweries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No favourites yet!\nTap the heart on any brewery to save it here.",
                    color = DarkMalt,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(32.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(favouriteBreweries) { brewery ->
                    BreweryCard(
                        brewery = brewery,
                        isFavourite = brewery.id in favouriteIds,
                        onFavouriteClick = { viewModel.toggleFavourite(brewery.id) },
                        onCardClick = {
                            navController.navigate("detail/${Uri.encode(brewery.id)}")
                        }
                    )
                }
            }
        }
    }
}
