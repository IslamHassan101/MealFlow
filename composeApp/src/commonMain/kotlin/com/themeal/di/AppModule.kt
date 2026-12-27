package com.themeal.di

import com.themeal.core.network.createAppJson
import com.themeal.core.network.createHttpClient
import com.themeal.core.network.createHttpClientEngine
import com.themeal.data.local.AppDatabase
import com.themeal.data.local.buildAppDatabase
import com.themeal.data.remote.TheMealApi
import com.themeal.data.repository.MealRepositoryImpl
import com.themeal.domain.repository.MealRepository
import com.themeal.presentation.detail.DetailViewModel
import com.themeal.presentation.favorites.FavoritesViewModel
import com.themeal.presentation.home.HomeViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val networkModule = module {
    single { createAppJson() }
    single { createHttpClientEngine() }
    single { createHttpClient(engine = get(), json = get()) }
    singleOf(::TheMealApi)
}

/**
 * Provides `RoomDatabase.Builder<AppDatabase>`:
 * - Android needs a Context to locate the database file
 * - iOS stores it in the app's Documents directory
 */
expect val platformDatabaseModule: Module

val databaseModule = module {
    includes(platformDatabaseModule)
    single { buildAppDatabase(builder = get()) }
    single { get<AppDatabase>().mealDao() }
}

val repositoryModule = module {
    single<MealRepository> { MealRepositoryImpl(api = get(), dao = get()) }
}

val viewModelModule = module {
    viewModel { HomeViewModel(repository = get()) }
    viewModel { FavoritesViewModel(repository = get()) }
    viewModel { (mealId: String, initialTitle: String) ->
        DetailViewModel(
            mealId = mealId,
            initialTitle = initialTitle,
            repository = get(),
        )
    }
}

val appModules = listOf(
    networkModule,
    databaseModule,
    repositoryModule,
    viewModelModule,
)
