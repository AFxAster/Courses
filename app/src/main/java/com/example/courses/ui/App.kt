package com.example.courses.ui

import android.app.Application
import com.example.courses.ui.di.dataModule
import com.example.courses.ui.di.interactorModule
import com.example.courses.ui.di.repositoryModule
import com.example.courses.ui.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@App)
            modules(dataModule, repositoryModule, interactorModule, viewModelModule)
        }
    }
}