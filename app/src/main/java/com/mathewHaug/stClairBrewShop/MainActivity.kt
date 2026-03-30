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
 * HOW TO USE:
 *   1. Create a new Empty Activity project in Android Studio
 *   2. Replace the contents of MainActivity.kt with this file
 *   3. Make sure your build.gradle.kts has the navigation dependency (see below)
 *
 * DEPENDENCY (build.gradle.kts -> app level):
 *   implementation("androidx.navigation:navigation-compose:2.7.7")
 */
package com.mathewHaug.stClairBrewShop

import android.content.Intent
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mathewHaug.stClairBrewShop.models.Brewery
import com.mathewHaug.stClairBrewShop.viewModel.BreweryUiState
import com.mathewHaug.stClairBrewShop.viewModel.BreweryViewModel
//Context Import
import android.content.Context
import androidx.core.content.edit

/**
 * Colour Palette used throughout the app
 *
 * Updated for Beer Theme
 */
val HopGreen    = Color(0xFF2D5016)
val BarleyCream = Color(0xFFFDF6E3)
val AmberAle    = Color(0xFFD47C0F)
val DarkMalt    = Color(0xFF5C3A1E)
//Temp global click count as the app wouldnt have access any other way
var clickCount = 0
class MainActivity : ComponentActivity() {
    /** A companion object is Kotlin's version of a static field
    It belongs to the CLASS itself, not to any instance of it
    We use it here to define our Bundle key as a constant so we
    use the exact same string when saving AND restoring if these
    don't match, the restore will silently fail and return nothing
    Think of it like a shared label on a container that both the
    person putting stuff in and the person taking it out can see
     */
    companion object {
        const val KEY_CLICK_COUNT = "click_count"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // When the activity is recreated (like after a rotation) Android
        // passes back the bundle we saved in onSaveInstanceState
        // If it is null it means this is a fresh launch with nothing to restore.
        if (savedInstanceState != null) {
            clickCount = savedInstanceState.getInt(KEY_CLICK_COUNT, 0)
        }

        Log.d("BrewHouse", "onCreate called")

        setContent {
            MaterialTheme {
                BrewHouseApp()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("BrewHouse", "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d("BrewHouse", "onResume called")
    }

    override fun onPause() {
        super.onPause()
        Log.d("BrewHouse", "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d("BrewHouse", "onStop called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("BrewHouse", "onDestroy called")
    }

    // Android calls this automatically before destroying the activity
    // This is our chance to stuff anything we want to survive into the bundle
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_CLICK_COUNT, clickCount)
    }
}

// NAV HOST
// This is the root composable every screen in the app will be registered here.

@Composable
fun BrewHouseApp() {
    // Delegating responsibility to NAV controller
    val navController = rememberNavController()
    //Create a var to hold the viewmodel
    val breweryViewModel: BreweryViewModel = viewModel()

    //Add the view model to all screens
    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        //WE will need to update the function signitures to accept a view model
        composable("login") {
            LoginScreen(
                navController = navController,
                viewModel = breweryViewModel
            )
        }
        composable("home") {
            HomeScreen(
                navController = navController,
                viewModel = breweryViewModel
            )
        }
        composable("menu") {
            BreweryScreen(
                navController = navController,
                viewModel = breweryViewModel
            )
        }
    }
}

// LOGIN SCREEN
// Username + password fields included, currently auto-login on button click.
// No validation yet We will add real auth when we get to networking

@Composable
fun LoginScreen(navController: NavController, viewModel: BreweryViewModel) {

    //Get refrence to local context
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("brewhouse_prefs", Context.MODE_PRIVATE)

    // rememberSaveable works like remember but also survives screen rotation.
    // This is the Compose equivalent of saving to a Bundle manually.
    //OLD  var username by rememberSaveable { mutableStateOf("") }
    //Getting from sharedPref iff it exists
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

        // App Name / Logo placeholder
        Text(
            text = "BrewHouse",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = HopGreen
        )

        Text(
            text = "Your Campus Brew Co.",
            fontSize = 15.sp,
            color = DarkMalt
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Username field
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

        // Password field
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

        // Login button navigates to Home (auto-login for now)
        Button(
            onClick = {
                // TODO Week 11: validate credentials against API
                // For now: any input logs in automatically
                //Store Saved creds
                prefs.edit() { putString("username", username) }
                navController.navigate("home") {
                    // Clear login from back stack so Back does not return to it
                    popUpTo("login") { inclusive = true }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HopGreen)
        ) {
            Text(
                text = "Login",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = AmberAle
            )
        }
    }
}

// HOME SCREEN
// Placeholder we'll build this out in class. Will eventually show the menu,
// orders, etc.

@Composable
fun HomeScreen(navController: NavController, viewModel: BreweryViewModel) {

    //This local state reads the current clickCount from MainActivity.
    //When the button is clicked we update both the local state (to trigger recomposition and update the UI)
    var count by remember { mutableStateOf(clickCount) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BarleyCream)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🍺",
            fontSize = 64.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome to BrewHouse!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = HopGreen
        )

        Text(
            text = "Home screen: more coming soon!",
            fontSize = 14.sp,
            color = DarkMalt
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Click counter saved via Bundle.
        //Click the button then rotate the screen The count should survive
        //because we save it in onSaveInstanceState and restore it in onCreate.
        Text(
            text = "Click Count: $count",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = HopGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                count++
                //We also update the MainActivity variable so onSaveInstanceState has the latest value to write to the Bundle.
                clickCount = count
            },
            colors = ButtonDefaults.buttonColors(containerColor = HopGreen)
        ) {
            Text("Click Me", color = AmberAle)
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Implicit Intent open the phone dialer with St Clairs number
        //LocalContext is how we get access to android context inside a composable

        val context = LocalContext.current

        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    //Uri is similar to URL
                    data = Uri.parse("tel:5199661656")
                }
                context.startActivity(intent)
            },
            colors = ButtonDefaults.buttonColors(containerColor = HopGreen)
        ) {
            Text("Call St. Clair College", color = AmberAle)
        }

        Button(
            onClick = {
                navController.navigate("menu")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HopGreen)
        ) {
            Text(
                text = "View Breweries",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = AmberAle
            )
        }
        // TODO Week 9 in-class: add a "View Menu" button
        // that navigates to composable("menu")

        // TODO Week 10: load and display the menu from local storage
    }
}

@Composable
fun BreweryScreen(
    navController: NavController,
    viewModel: BreweryViewModel
) {
    // Collect the current UI state from the ViewModel
    //Any time the state changes, Compose will recompose this screen
    val uiState by viewModel.uiState.collectAsState()
    //grab the current filter so we can highlight whats selected
    val selectedCountry by viewModel.selectedCountry.collectAsState()

    //hardcoded list for now, could pull distinct countries from room later
    val countries = listOf("All", "Canada", "United States", "England", "Ireland", "South Korea")

    //track whether the dropdown is open or closed
    var expanded by remember { mutableStateOf(false) }

    // We use a when expression to handle all three possible states
    // The compiler will warn us if we forget to handle one
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BarleyCream)
            .statusBarsPadding()
    ) {
        //filter bar sits above the list
        //Box wraps the button and the dropdown so the menu anchors to the button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            //the button that opens the dropdown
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

            //material3 dropdown, it pops open anchored to the Box
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                countries.forEach { country ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = country,
                                //bold the one thats currently picked so its obvious
                                fontWeight = if (country == selectedCountry) FontWeight.Bold else FontWeight.Normal,
                                color = if (country == selectedCountry) AmberAle else DarkMalt
                            )
                        },
                        onClick = {
                            //tell the viewmodel to switch the room query
                            viewModel.setCountryFilter(country)
                            expanded = false
                        }
                    )
                }
            }
        }

        //now the actual content based on state
        when (uiState) {

            // State 1 Loading: show a spinner while the API call is in progress
            is BreweryUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AmberAle)
                }
            }

            // State 2 Success: we have data, show it in a scrollable list
            is BreweryUiState.Success -> {
                val breweries = (uiState as BreweryUiState.Success).breweries
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    items(breweries) { brewery ->
                        //see - highly modular - another element
                        BreweryCard(brewery = brewery)
                    }
                }
            }

            // State 3 Error: something went wrong, show the error message
            is BreweryUiState.Error -> {
                val message = (uiState as BreweryUiState.Error).message
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = message, color = Color.Red)
                }
            }
        }
    }
}

@Composable
fun BreweryCard(brewery: Brewery) {
    // Card is a material design component that gives us
    // a nice elevated box to display our brewery info
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(8.dp), // rounded corners
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp) // gives us the drop shadow
    ) {
        // Column stacks our text elements vertically inside the card
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Brewery name - largest and boldest text
            Text(
                text = brewery.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = HopGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Combine city and province into one string useing string templates
            Text(
                text = "${brewery.city}, ${brewery.state_province}",
                fontSize = 14.sp,
                color = DarkMalt
            )
            Spacer(modifier = Modifier.height(4.dp))
            // brewery type - micro, large, brewpub etc
            Text(
                text = "Type: ${brewery.brewery_type}",
                fontSize = 12.sp,
                color = AmberAle // uses our apps colour palette
            )
        }
    }
}