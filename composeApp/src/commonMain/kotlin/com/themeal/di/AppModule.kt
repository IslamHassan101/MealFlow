package com.themeal.di

import com.themeal.core.network.createAppJson
import com.themeal.core.network.createHttpClient
import com.themeal.core.network.createHttpClientEngine
import com.themeal.data.remote.TheMealApi
import com.themeal.data.repository.MealRepositoryImpl
import com.themeal.domain.repository.MealRepository
import com.themeal.presentation.detail.DetailViewModel
import com.themeal.presentation.home.HomeViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val networkModule = module {
    single { createAppJson() }
    single { createHttpClientEngine() }
    single { createHttpClient(engine = get(), json = get()) }
    singleOf(::TheMealApi)
}

val repositoryModule = module {
    singleOf(::MealRepositoryImpl) bind MealRepository::class
}

val viewModelModule = module {
    viewModel { HomeViewModel(repository = get()) }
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
    repositoryModule,
    viewModelModule,
)
