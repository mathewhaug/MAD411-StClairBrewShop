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
import androidx.compose.runtime.saveable.rememberSaveable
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

/**
 * Colour Pallette used throughout the app
 */
val Espresso    = Color(0xFF2C1810)
val LatteCreak  = Color(0xFFF5EFE6)
val CoffeeGold  = Color(0xFFC8963E)
val MediumRoast = Color(0xFF6B3D2E)


// MAIN ACTIVITY
//Lifecycle callbacks are overridden here so you can watch them fire in Logcat.
//Filter Logcat by "BrewHouse" to see them.

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
}


//NAV HOST
// This is the root composable every screen in the app will be registered here

@Composable
fun BrewHouseApp() {
    //Delegating responsibility to NAV controller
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

        // TODO Week 10 -add more screens here as we learn them
        // composable("menu")   { MenuScreen(navController) }
        // composable("cart")   { CartScreen(navController) }
    }
}


// LOGIN SCREEN
// Username + password fields included currently it auto-login on button click
// (no validation yet We will add real auth when we get to networking

@Composable
fun LoginScreen(navController: NavController) {

    // State, holds what the user is typing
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

        //App Name / Logo placeholder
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

        //Username field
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

        //Password field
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

        //Login button — navigates to Home (auto-login for now)
        Button(
            onClick = {
                // TODO Week 11 validate credentials against API
                // For now: any input logs in automatically
                navController.navigate("home") {
                    //Clear login from back stack so Back doesn't return to it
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

        Spacer(modifier = Modifier.height(40.dp))

        // TODO Week 9 in-class: add a "View Menu" button
        // that navigates to composable("menu")

        // TODO Week 10: load and display the menu from local storage
    }
}