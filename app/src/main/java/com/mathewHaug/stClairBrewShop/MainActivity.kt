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

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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

/**
 * Colour Palette used throughout the app
 */
val Espresso    = Color(0xFF2C1810)
val LatteCreak  = Color(0xFFF5EFE6)
val CoffeeGold  = Color(0xFFC8963E)
val MediumRoast = Color(0xFF6B3D2E)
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

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(navController = navController)
        }
        composable("home") {
            HomeScreen(navController = navController)
        }

        // TODO Week 10: add more screens here as we learn them
        // composable("menu")   { MenuScreen(navController) }
        // composable("cart")   { CartScreen(navController) }
    }
}

// LOGIN SCREEN
// Username + password fields included, currently auto-login on button click.
// No validation yet We will add real auth when we get to networking

@Composable
fun LoginScreen(navController: NavController) {

    // rememberSaveable works like remember but also survives screen rotation.
    // This is the Compose equivalent of saving to a Bundle manually.
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LatteCreak)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // App Name / Logo placeholder
        Text(
            text = "BrewHouse",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = Espresso
        )

        Text(
            text = "Your Campus Coffee Co.",
            fontSize = 15.sp,
            color = MediumRoast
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
                focusedBorderColor = CoffeeGold,
                focusedLabelColor = CoffeeGold,
                cursorColor = Espresso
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
                focusedBorderColor = CoffeeGold,
                focusedLabelColor = CoffeeGold,
                cursorColor = Espresso
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Login button navigates to Home (auto-login for now)
        Button(
            onClick = {
                // TODO Week 11: validate credentials against API
                // For now: any input logs in automatically
                navController.navigate("home") {
                    // Clear login from back stack so Back does not return to it
                    popUpTo("login") { inclusive = true }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Espresso)
        ) {
            Text(
                text = "Login",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = CoffeeGold
            )
        }
    }
}

// HOME SCREEN
// Placeholder we'll build this out in class. Will eventually show the menu,
// orders, etc.

@Composable
fun HomeScreen(navController: NavController) {

    //This local state reads the current clickCount from MainActivity.
    //When the button is clicked we update both the local state (to trigger recomposition and update the UI)
    var count by remember { mutableStateOf(clickCount) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LatteCreak)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "☕",
            fontSize = 64.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome to BrewHouse!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Espresso
        )

        Text(
            text = "Home screen: more coming soon!",
            fontSize = 14.sp,
            color = MediumRoast
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Click counter saved via Bundle.
        //Click the button then rotate the screen The count should survive
        //because we save it in onSaveInstanceState and restore it in onCreate.
        Text(
            text = "Click Count: $count",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Espresso
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                count++
                //We also update the MainActivity variable so onSaveInstanceState has the latest value to write to the Bundle.
                clickCount = count
            },
            colors = ButtonDefaults.buttonColors(containerColor = Espresso)
        ) {
            Text("Click Me", color = CoffeeGold)
        }

        Spacer(modifier = Modifier.height(40.dp))

        // TODO Week 9 in-class: add a "View Menu" button
        // that navigates to composable("menu")

        // TODO Week 10: load and display the menu from local storage
    }
}