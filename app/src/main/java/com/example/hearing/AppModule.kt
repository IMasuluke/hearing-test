package com.example.hearing

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.SavedStateHandle
import com.example.hearing.api.test.TestAPIImpl
import com.example.hearing.api.test.domain.TestAPI
import com.example.hearing.data.PassedTestsRepository
import com.example.hearing.data.PassedTestsRepositoryImpl
import com.example.hearing.navigation.AppNavigatorImpl
import com.example.hearing.navigation.domain.AppNavigator
import com.example.hearing.screens.details.DetailViewModel
import com.example.hearing.screens.start.StartViewModel
import com.example.hearing.screens.test.TestViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<SharedPreferences> {
        androidContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }
    single<AppNavigator> { AppNavigatorImpl() }
    factory<TestAPI>{ TestAPIImpl()}
    single<PassedTestsRepository>{ PassedTestsRepositoryImpl(get()) }
    viewModel { StartViewModel(get()) }
    viewModel { DetailViewModel(get()) }
    viewModel { TestViewModel(get(), get(), get()) }
}
