package com.example.finacc

import android.app.Application
import com.example.finacc.data.AppDatabase
import com.example.finacc.di.AppContainer

class FinAccApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}