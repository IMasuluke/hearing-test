package com.example.hearing.screens.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hearing.navigation.domain.AppNavigator
import com.example.hearing.navigation.domain.Routes
import kotlinx.coroutines.launch

class StartViewModel(
    private val appNavigator: AppNavigator
) : ViewModel() {

    fun startTest() {
        viewModelScope.launch {
            appNavigator.navigate(Routes.Test.route)
        }
    }

    fun viewTestHistory() {
        viewModelScope.launch {
            appNavigator.navigate(Routes.Detail.route)
        }
    }
}