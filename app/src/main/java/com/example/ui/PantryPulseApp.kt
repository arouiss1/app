package com.example.ui

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.screens.CookModeScreen
import com.example.ui.screens.RecipeDetailScreen
import com.example.ui.screens.SavedRecipesScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.theme.NavBarAlabaster
import com.example.ui.theme.NavBarEspresso
import com.example.ui.viewmodel.CookModeViewModel
import com.example.ui.viewmodel.PantryViewModel
import kotlinx.coroutines.launch

const val ROUTE_SCAN = "scan"
const val ROUTE_SAVED = "saved"
const val ROUTE_DETAIL = "detail/{recipeId}"
const val ROUTE_COOK = "cook/{recipeId}"

private fun detailRoute(recipeId: String): String = "detail/${Uri.encode(recipeId)}"
private fun cookRoute(recipeId: String): String = "cook/${Uri.encode(recipeId)}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryPulseApp(
    pantryViewModel: PantryViewModel,
    cookModeViewModel: CookModeViewModel
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val isDarkTheme by pantryViewModel.isDarkTheme.collectAsStateWithLifecycle()
    val selectedPhoto by pantryViewModel.selectedPhoto.collectAsStateWithLifecycle()
    val ingredientInput by pantryViewModel.ingredientInput.collectAsStateWithLifecycle()
    val manualIngredients by pantryViewModel.manualIngredients.collectAsStateWithLifecycle()
    val selectedFilters by pantryViewModel.selectedFilters.collectAsStateWithLifecycle()
    val scanUiState by pantryViewModel.scanUiState.collectAsStateWithLifecycle()
    val savedRecipes by pantryViewModel.savedRecipes.collectAsStateWithLifecycle()
    val filteredSavedRecipes by pantryViewModel.filteredSavedRecipes.collectAsStateWithLifecycle()
    val savedRecipeIds by pantryViewModel.savedRecipeIds.collectAsStateWithLifecycle()
    val savedSearchQuery by pantryViewModel.savedSearchQuery.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = currentRoute == ROUTE_SCAN || currentRoute == ROUTE_SAVED

    val navBarSurface = if (isDarkTheme) NavBarEspresso else NavBarAlabaster
    val activeIndicatorTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isTopLevel && useNavigationRail) {
                val railColors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = activeIndicatorTint,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NavigationRail(
                    containerColor = navBarSurface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    NavigationRailItem(
                        selected = currentRoute == ROUTE_SCAN,
                        onClick = { navigateTopLevel(ROUTE_SCAN) },
                        colors = railColors,
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_SCAN) {
                                    Icons.Filled.AutoAwesome
                                } else {
                                    Icons.Outlined.AutoAwesome
                                },
                                contentDescription = stringResource(R.string.nav_scan)
                            )
                        },
                        label = { Text(text = stringResource(R.string.nav_scan)) },
                        modifier = Modifier.testTag("nav_scan_tab")
                    )
                    NavigationRailItem(
                        selected = currentRoute == ROUTE_SAVED,
                        onClick = { navigateTopLevel(ROUTE_SAVED) },
                        colors = railColors,
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (savedRecipes.isNotEmpty()) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ) {
                                            Text(text = savedRecipes.size.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (currentRoute == ROUTE_SAVED) {
                                        Icons.Filled.Bookmark
                                    } else {
                                        Icons.Outlined.BookmarkBorder
                                    },
                                    contentDescription = stringResource(R.string.nav_saved)
                                )
                            }
                        },
                        label = { Text(text = stringResource(R.string.nav_saved)) },
                        modifier = Modifier.testTag("nav_saved_tab")
                    )
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    if (isTopLevel) {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            },
                            actions = {
                                IconButton(
                                    onClick = { pantryViewModel.toggleTheme() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("theme_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = stringResource(R.string.cd_toggle_theme),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    }
                },
                bottomBar = {
                    if (isTopLevel && !useNavigationRail) {
                        val navBarColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = activeIndicatorTint,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            NavigationBar(
                                containerColor = navBarSurface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                NavigationBarItem(
                                    selected = currentRoute == ROUTE_SCAN,
                                    onClick = { navigateTopLevel(ROUTE_SCAN) },
                                    colors = navBarColors,
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == ROUTE_SCAN) {
                                                Icons.Filled.AutoAwesome
                                            } else {
                                                Icons.Outlined.AutoAwesome
                                            },
                                            contentDescription = stringResource(R.string.nav_scan)
                                        )
                                    },
                                    label = { Text(text = stringResource(R.string.nav_scan)) },
                                    modifier = Modifier.testTag("nav_scan_tab")
                                )
                                NavigationBarItem(
                                    selected = currentRoute == ROUTE_SAVED,
                                    onClick = { navigateTopLevel(ROUTE_SAVED) },
                                    colors = navBarColors,
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (savedRecipes.isNotEmpty()) {
                                                    Badge(
                                                        containerColor = MaterialTheme.colorScheme.primary,
                                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                                    ) {
                                                        Text(text = savedRecipes.size.toString())
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (currentRoute == ROUTE_SAVED) {
                                                    Icons.Filled.Bookmark
                                                } else {
                                                    Icons.Outlined.BookmarkBorder
                                                },
                                                contentDescription = stringResource(R.string.nav_saved)
                                            )
                                        }
                                    },
                                    label = { Text(text = stringResource(R.string.nav_saved)) },
                                    modifier = Modifier.testTag("nav_saved_tab")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isTopLevel) innerPadding else PaddingValues(0.dp)),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_SCAN,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                    ) {
                        composable(ROUTE_SCAN) {
                            ScanScreen(
                                selectedPhoto = selectedPhoto,
                                ingredientInput = ingredientInput,
                                manualIngredients = manualIngredients,
                                selectedFilters = selectedFilters,
                                scanUiState = scanUiState,
                                savedRecipeIds = savedRecipeIds,
                                sampleRecipesPreview = savedRecipes,
                                onPhotoUriSelected = { uri ->
                                    pantryViewModel.onPhotoUriSelected(context, uri)
                                },
                                onClearPhoto = pantryViewModel::clearPhoto,
                                onIngredientInputChange = pantryViewModel::onIngredientInputChanged,
                                onAddIngredients = pantryViewModel::addIngredientsFromInput,
                                onAddQuickIngredient = pantryViewModel::addQuickIngredient,
                                onRemoveManualIngredient = pantryViewModel::removeManualIngredient,
                                onToggleFilter = pantryViewModel::toggleFilter,
                                onGenerateRecipes = pantryViewModel::generateRecipes,
                                onRecipeClick = { recipe ->
                                    pantryViewModel.cacheOpenedRecipe(recipe)
                                    navController.navigate(detailRoute(recipe.id))
                                },
                                onToggleSaveRecipe = { recipe ->
                                    val wasSaved = recipe.id in savedRecipeIds
                                    pantryViewModel.toggleSaveRecipe(recipe)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (wasSaved) "Removed from Saved Recipes" else "Saved to your cookbook"
                                        )
                                    }
                                },
                                onShowMessage = { msg ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                },
                                onOpenSavedTab = { navigateTopLevel(ROUTE_SAVED) }
                            )
                        }

                        composable(ROUTE_SAVED) {
                            SavedRecipesScreen(
                                recipes = filteredSavedRecipes,
                                totalSavedCount = savedRecipes.size,
                                searchQuery = savedSearchQuery,
                                onSearchQueryChange = pantryViewModel::setSavedSearchQuery,
                                onRecipeClick = { recipe ->
                                    pantryViewModel.cacheOpenedRecipe(recipe)
                                    navController.navigate(detailRoute(recipe.id))
                                },
                                onDeleteRecipe = { recipe ->
                                    pantryViewModel.deleteSavedRecipe(recipe.id)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Removed ${recipe.title}")
                                    }
                                },
                                onRestoreSamples = {
                                    pantryViewModel.restoreSampleRecipes()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Sample recipes restored")
                                    }
                                }
                            )
                        }

                        composable(
                            route = ROUTE_DETAIL,
                            arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
                        ) { entry ->
                            val recipeId = entry.arguments?.getString("recipeId")?.let { Uri.decode(it) }
                            val recipe = remember(recipeId) {
                                recipeId?.let { pantryViewModel.findRecipeById(it) }
                            }
                            if (recipe != null) {
                                RecipeDetailScreen(
                                    recipe = recipe,
                                    isSaved = recipe.id in savedRecipeIds,
                                    onBack = { navController.popBackStack() },
                                    onToggleSave = {
                                        val wasSaved = recipe.id in savedRecipeIds
                                        pantryViewModel.toggleSaveRecipe(recipe)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (wasSaved) "Removed from Saved Recipes" else "Saved to your cookbook"
                                            )
                                        }
                                    },
                                    onStartCookMode = {
                                        pantryViewModel.cacheOpenedRecipe(recipe)
                                        navController.navigate(cookRoute(recipe.id))
                                    }
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }

                        composable(
                            route = ROUTE_COOK,
                            arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
                        ) { entry ->
                            val recipeId = entry.arguments?.getString("recipeId")?.let { Uri.decode(it) }
                            val recipe = remember(recipeId) {
                                recipeId?.let { pantryViewModel.findRecipeById(it) }
                            }
                            if (recipe != null) {
                                CookModeScreen(
                                    recipe = recipe,
                                    viewModel = cookModeViewModel,
                                    onExit = { navController.popBackStack() }
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
