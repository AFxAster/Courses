package com.example.courses.ui.di

import com.example.data.repository.CoursesLocalRepositoryImpl
import com.example.data.repository.CoursesRemoteRepositoryImpl
import com.example.domain.repository.CoursesLocalRepository
import com.example.domain.repository.CoursesRemoteRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<CoursesRemoteRepository> {
        CoursesRemoteRepositoryImpl(api = get(), connectivityManager = get())
    }

    single<CoursesLocalRepository> {
        CoursesLocalRepositoryImpl(courseDao = get())
    }
}