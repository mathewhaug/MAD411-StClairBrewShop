package com.mathewHaug.stClairBrewShop.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.mathewHaug.stClairBrewShop.AmberAle
import com.mathewHaug.stClairBrewShop.BarleyCream
import com.mathewHaug.stClairBrewShop.DarkMalt
import com.mathewHaug.stClairBrewShop.HopGreen
import com.mathewHaug.stClairBrewShop.viewModel.BreweryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreweryDetailScreen(
    breweryId: String,
    navController: NavController,
    viewModel: BreweryViewModel
) {
    // Ask the ViewModel to load this brewery from Room whenever the ID changes
    LaunchedEffect(breweryId) {
        viewModel.selectBrewery(breweryId)
    }

    val brewery by viewModel.selectedBrewery.collectAsState()
    val favouriteIds by viewModel.favouriteIds.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = brewery?.name ?: "Brewery Details", color = BarleyCream) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = BarleyCream
                        )
                    }
                },
                actions = {
                    brewery?.let {
                        val isFav = it.id in favouriteIds
                        IconButton(onClick = { viewModel.toggleFavourite(it.id) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isFav) "Remove favourite" else "Add favourite",
                                tint = if (isFav) Color.Red else BarleyCream
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = HopGreen)
            )
        },
        containerColor = BarleyCream
    ) { innerPadding ->

        if (brewery == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AmberAle)
            }
            return@Scaffold
        }

        val b = brewery!!
        val lat = b.latitude?.toDoubleOrNull()
        val lng = b.longitude?.toDoubleOrNull()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // --- Map section ---
            if (lat != null && lng != null) {
                val location = LatLng(lat, lng)
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(location, 14f)
                }
                GoogleMap(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    cameraPositionState = cameraPositionState
                ) {
                    Marker(
                        state = MarkerState(position = location),
                        title = b.name,
                        snippet = "${b.city}, ${b.state_province}"
                    )
                }
            } else {
                // No coordinates returned by the API for this brewery
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(Color(0xFFD0D0D0)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Location not available",
                        color = DarkMalt,
                        fontSize = 14.sp
                    )
                }
            }

            // --- Details section ---
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = b.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = HopGreen
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = b.brewery_type.replaceFirstChar { it.uppercase() },
                    fontSize = 14.sp,
                    color = AmberAle,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFDDDDDD))
                Spacer(modifier = Modifier.height(16.dp))

                DetailRow(label = "City", value = b.city)
                DetailRow(label = "State / Province", value = b.state_province)
                DetailRow(label = "Country", value = b.country)

                if (!b.phone.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color(0xFFDDDDDD))
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:${b.phone}")
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HopGreen)
                    ) {
                        Text(text = "Call: ${b.phone}", color = AmberAle)
                    }
                }

                if (!b.website_url.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse(b.website_url)
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = HopGreen)
                    ) {
                        Text(text = "Visit Website")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "$label:",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkMalt,
            modifier = Modifier.width(140.dp)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = DarkMalt
        )
    }
}
