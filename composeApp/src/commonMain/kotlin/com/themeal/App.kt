package com.themeal

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.themeal.di.appModules
import com.themeal.presentation.detail.DetailScreen
import com.themeal.presentation.detail.DetailViewModel
import com.themeal.presentation.favorites.FavoritesScreen
import com.themeal.presentation.favorites.FavoritesViewModel
import com.themeal.presentation.home.HomeScreen
import com.themeal.presentation.home.HomeViewModel
import com.themeal.presentation.navigation.FavoritesRoute
import com.themeal.presentation.navigation.HomeRoute
import com.themeal.presentation.navigation.MealDetailRoute
import com.themeal.presentation.theme.TheMealTheme
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory())
            }
            .crossfade(true)
            .build()
    }

    KoinApplication(
        configuration = koinConfiguration {
            modules(appModules)
        },
    ) {
        TheMealTheme {
            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = HomeRoute,
            ) {
                composable<HomeRoute> {
                    val viewModel: HomeViewModel = koinViewModel()
                    HomeScreen(
                        viewModel = viewModel,
                        onMealClick = { mealId, mealTitle ->
                            navController.navigate(
                                MealDetailRoute(
                                    mealId = mealId,
                                    initialTitle = mealTitle,
                                ),
                            )
                        },
                        onFavoritesClick = {
                            navController.navigate(FavoritesRoute) { launchSingleTop = true }
                        },
                    )
                }

                composable<FavoritesRoute> {
                    val viewModel: FavoritesViewModel = koinViewModel()
                    FavoritesScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onMealClick = { mealId, mealTitle ->
                            navController.navigate(
                                MealDetailRoute(
                                    mealId = mealId,
                                    initialTitle = mealTitle,
                                ),
                            )
                        },
                    )
                }

                composable<MealDetailRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<MealDetailRoute>()
                    val viewModel: DetailViewModel = koinViewModel(
                        parameters = { parametersOf(route.mealId, route.initialTitle) },
                    )
                    DetailScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
