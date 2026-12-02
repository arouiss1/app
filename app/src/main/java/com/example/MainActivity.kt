package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.GeminiRecipeService
import com.example.data.ai.configureAppCheck
import com.example.data.local.PantryDatabase
import com.example.data.local.RecipeRepository
import com.example.ui.PantryPulseApp
import com.example.ui.theme.PantryPulseTheme
import com.example.ui.viewmodel.CookModeViewModel
import com.example.ui.viewmodel.PantryViewModel

class MainActivity : ComponentActivity() {

    private val pantryViewModel: PantryViewModel by viewModels {
        val db = PantryDatabase.getInstance(applicationContext)
        val repository = RecipeRepository(applicationContext, db.recipeDao())
        val geminiService = GeminiRecipeService()
        PantryViewModel.Factory(repository, geminiService)
    }

    private val cookModeViewModel: CookModeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val isDarkTheme by pantryViewModel.isDarkTheme.collectAsStateWithLifecycle()

            LaunchedEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }

            PantryPulseTheme(darkTheme = isDarkTheme) {
                PantryPulseApp(
                    pantryViewModel = pantryViewModel,
                    cookModeViewModel = cookModeViewModel
                )
            }
        }
    }
}
