package com.example.courses.ui.di

import com.example.presentation.viewmodel.FavoriteViewModel
import com.example.presentation.viewmodel.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel<HomeViewModel> {
        HomeViewModel(
            getCoursesUseCase = get()
        )
    }

    viewModel<FavoriteViewModel> {
        FavoriteViewModel(

        )
    }
}