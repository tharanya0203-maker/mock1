package com.foodprep.app.di

import android.content.Context
import com.foodprep.app.data.local.FoodPrepLocalDataSource
import com.foodprep.app.data.repository.FoodPrepRepositoryImpl
import com.foodprep.app.domain.repository.FoodPrepRepository
import com.foodprep.app.domain.usecase.CalculateReadinessUseCase
import com.foodprep.app.domain.usecase.CalculateSupplyPlanUseCase

class AppContainer(context: Context) {
    private val localDataSource = FoodPrepLocalDataSource(context.applicationContext)

    val repository: FoodPrepRepository = FoodPrepRepositoryImpl(localDataSource)
    val calculateReadinessUseCase: CalculateReadinessUseCase = CalculateReadinessUseCase()
    val calculateSupplyPlanUseCase: CalculateSupplyPlanUseCase = CalculateSupplyPlanUseCase()
}
