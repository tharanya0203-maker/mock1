package com.foodprep.app

import android.app.Application
import com.foodprep.app.di.AppContainer

class FoodPrepApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
