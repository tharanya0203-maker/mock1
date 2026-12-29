package com.foodprep.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.foodprep.app.ui.navigation.FoodPrepNavHost
import com.foodprep.app.ui.theme.FoodPrepTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as FoodPrepApplication).container
        setContent {
            FoodPrepTheme {
                FoodPrepNavHost(appContainer = appContainer)
            }
        }
    }
}
