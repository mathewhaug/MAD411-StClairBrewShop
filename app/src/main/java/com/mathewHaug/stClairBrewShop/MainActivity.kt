/**
 * BrewHouse — MAD 411 Class Example
 * Week 9: Lifecycle & Navigation
 *
 * This is the foundation of the app we'll build together for the rest of
 * the semester each week we'll bolt on new features as we learn them.
 *
 * WEEK 9 GOALS:
 *   - Login screen (username + password fields, auto-login on button click)
 *   - NavHost / NavController setup
 *   - Navigate from Login -> Home
 *
 * WEEK 12 AFTER-CLASS additions:
 *   - Favourites tab (bottom navigation)
 *   - Brewery detail screen with Google Maps (see ui/BreweryDetailScreen.kt)
 *   - Per-country pagination — no more 200-result cap
 *
 * WEEK 14 additions:
 *   - Foreground sync service (services/BrewerySyncService.kt)
 *   - WorkManager cache cleanup (services/CacheCleanupWorker.kt)
 *   - Network change BroadcastReceiver (receivers/NetworkChangeReceiver.kt)
 */
package com.mathewHaug.stClairBrewShop

import android.content.Intent
import android.content.IntentFilter
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.mathewHaug.stClairBrewShop.receivers.NetworkChangeReceiver
import com.mathewHaug.stClairBrewShop.services.BrewerySyncService
import com.mathewHaug.stClairBrewShop.services.CacheCleanupWorker
import com.mathewHaug.stClairBrewShop.ui.BreweryDetailScreen
import com.mathewHaug.stClairBrewShop.ui.BreweryListScreen
import com.mathewHaug.stClairBrewShop.ui.FavouritesScreen
import com.mathewHaug.stClairBrewShop.viewModel.BreweryViewModel
import java.util.concurrent.TimeUnit

/**
 * Colour Palette used throughout the app — defined here so all screens can import them.
 */
val HopGreen    = Color(0xFF2D5016)
val BarleyCream = Color(0xFFFDF6E3)
val AmberAle    = Color(0xFFD47C0F)
val DarkMalt    = Color(0xFF5C3A1E)

// Temp global click count for the Bundle demo in HomeScreen
var clickCount = 0

class MainActivity : ComponentActivity() {

    companion object {
        const val KEY_CLICK_COUNT = "click_count"
    }

    //hold a reference so we can unregister it in onDestroy
    //if we dont unregister it we get a memory leak
    private lateinit var networkReceiver: NetworkChangeReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            clickCount = savedInstanceState.getInt(KEY_CLICK_COUNT, 0)
        }
        Log.d("BrewHouse", "onCreate called")

        //ask for notification permission on android 13+ (API 33)
        //without this the user wont see any of our notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }

        //register the network change receiver dynamically
        //we do this here instead of the manifest because android 7+ restricts
        //manifest registered CONNECTIVITY_CHANGE receivers
        networkReceiver = NetworkChangeReceiver()
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(networkReceiver, filter)

        //schedule the cache cleanup worker
        //runs once a day when theres an internet connection
        //KEEP policy means if theres already one scheduled dont stack another
        scheduleCacheCleanup()

        setContent {
            MaterialTheme {
                BrewHouseApp()
            }
        }
    }

    override fun onStart()   { super.onStart();   Log.d("BrewHouse", "onStart called") }
    override fun onResume()  { super.onResume();  Log.d("BrewHouse", "onResume called") }
    override fun onPause()   { super.onPause();   Log.d("BrewHouse", "onPause called") }
    override fun onStop()    { super.onStop();    Log.d("BrewHouse", "onStop called") }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("BrewHouse", "onDestroy called")
        //unregister the receiver so we dont leak it
        unregisterReceiver(networkReceiver)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_CLICK_COUNT, clickCount)
    }

    /*
     schedules a periodic cache cleanup worker that runs once a day
     only when theres an internet connection. This way stale data
     gets cleared out automatically and the user always has fresh stuff
     */
    private fun scheduleCacheCleanup() {
        val cleanupRequest = PeriodicWorkRequestBuilder<CacheCleanupWorker>(
            1, TimeUnit.DAYS
        ).setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "brewery_cache_cleanup",
            ExistingPeriodicWorkPolicy.KEEP,
            cleanupRequest
        )
        Log.d("BrewHouse", "cache cleanup worker scheduled")
    }
}

// ─────────────────────────────────────────────
// ROOT NAV HOST
// ─────────────────────────────────────────────

@Composable
fun BrewHouseApp() {
    val navController = rememberNavController()
    val breweryViewModel: BreweryViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(navController = navController, viewModel = breweryViewModel)
        }
        composable("home") {
            HomeScreen(navController = navController, viewModel = breweryViewModel)
        }
        // Main tab area — Breweries list + Favourites tab live here
        composable("menu") {
            MainTabbedScreen(navController = navController, viewModel = breweryViewModel)
        }
        // Detail screen — full-screen, no bottom bar
        composable("detail/{breweryId}") { backStackEntry ->
            val breweryId = backStackEntry.arguments?.getString("breweryId") ?: return@composable
            BreweryDetailScreen(
                breweryId = breweryId,
                navController = navController,
                viewModel = breweryViewModel
            )
        }
    }
}

// ─────────────────────────────────────────────
// MAIN TABBED SCREEN  (Breweries | Favourites)
// ─────────────────────────────────────────────

/*
 Two tabs share a single Scaffold so the BottomNavigationBar stays put while
 the content area swaps between BreweryListScreen and FavouritesScreen.
 Navigation to the detail screen goes through the top-level NavController so
 the detail page replaces the whole screen (no bottom bar).
 */
@Composable
fun MainTabbedScreen(
    navController: NavController,
    viewModel: BreweryViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = HopGreen) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.List,
                            contentDescription = "Breweries"
                        )
                    },
                    label = { Text("Breweries") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AmberAle,
                        selectedTextColor = AmberAle,
                        unselectedIconColor = BarleyCream,
                        unselectedTextColor = BarleyCream,
                        indicatorColor = HopGreen
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Favourites"
                        )
                    },
                    label = { Text("Favourites") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AmberAle,
                        selectedTextColor = AmberAle,
                        unselectedIconColor = BarleyCream,
                        unselectedTextColor = BarleyCream,
                        indicatorColor = HopGreen
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> BreweryListScreen(navController = navController, viewModel = viewModel)
                1 -> FavouritesScreen(navController = navController, viewModel = viewModel)
            }
        }
    }
}

// ─────────────────────────────────────────────
// LOGIN SCREEN
// ─────────────────────────────────────────────

@Composable
fun LoginScreen(navController: NavController, viewModel: BreweryViewModel) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("brewhouse_prefs", Context.MODE_PRIVATE)

    var username by rememberSaveable {
        mutableStateOf(prefs.getString("username", "") ?: "")
    }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BarleyCream)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "BrewHouse", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = HopGreen)
        Text(text = "Your Campus Brew Co.", fontSize = 15.sp, color = DarkMalt)

        Spacer(modifier = Modifier.height(48.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AmberAle,
                focusedLabelColor = AmberAle,
                cursorColor = HopGreen
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AmberAle,
                focusedLabelColor = AmberAle,
                cursorColor = HopGreen
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                prefs.edit() { putString("username", username) }
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HopGreen)
        ) {
            Text(text = "Login", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AmberAle)
        }
    }
}

// ─────────────────────────────────────────────
// HOME SCREEN
// ─────────────────────────────────────────────

@Composable
fun HomeScreen(navController: NavController, viewModel: BreweryViewModel) {
    var count by remember { mutableStateOf(clickCount) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BarleyCream)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "🍺", fontSize = 64.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Welcome to BrewHouse!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = HopGreen)
        Text(text = "Home screen: more coming soon!", fontSize = 14.sp, color = DarkMalt)

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Click Count: $count", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HopGreen)
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { count++; clickCount = count },
            colors = ButtonDefaults.buttonColors(containerColor = HopGreen)
        ) {
            Text("Click Me", color = AmberAle)
        }

        Spacer(modifier = Modifier.height(40.dp))

        val context = LocalContext.current
        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_DIAL).apply { data = Uri.parse("tel:5199661656") }
                context.startActivity(intent)
            },
            colors = ButtonDefaults.buttonColors(containerColor = HopGreen)
        ) {
            Text("Call St. Clair College", color = AmberAle)
        }

        Button(
            onClick = { navController.navigate("menu") },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HopGreen)
        ) {
            Text(text = "View Breweries", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AmberAle)
        }

        Spacer(modifier = Modifier.height(8.dp))

        //kicks off the foreground sync service manually
        //in a real app you might trigger this on a schedule or on app launch
        //but a button is nice for demo purposes so we can see it happen
        Button(
            onClick = {
                val syncIntent = Intent(context, BrewerySyncService::class.java)
                ContextCompat.startForegroundService(context, syncIntent)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AmberAle)
        ) {
            Text(text = "Sync Breweries", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = HopGreen)
        }
    }
}
