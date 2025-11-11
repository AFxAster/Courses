package com.example.courses.ui.di

import com.example.domain.api.CoursesInteractor
import com.example.domain.interactor.CoursesInteractorImpl
import org.koin.dsl.module

val interactorModule = module {
    factory<CoursesInteractor> {
        CoursesInteractorImpl(remoteRepository = get(), localRepository = get())
    }
}