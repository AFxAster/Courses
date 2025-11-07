package com.example.courses.ui.di

import com.example.domain.api.GetCoursesUseCase
import com.example.domain.interactor.GetCoursesUseCaseImpl
import org.koin.dsl.module

val interactorModule = module {
    factory<GetCoursesUseCase> {
        GetCoursesUseCaseImpl(coursesRepository = get())
    }
}