package dev.redfox.morsel.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.redfox.morsel.data.remote.OpenFoodFactsClient
import dev.redfox.morsel.data.repository.FoodRepositoryImpl
import dev.redfox.morsel.data.repository.LogRepositoryImpl
import dev.redfox.morsel.data.repository.ProfileRepositoryImpl
import dev.redfox.morsel.data.repository.TargetRepositoryImpl
import dev.redfox.morsel.data.repository.WorkoutRepositoryImpl
import dev.redfox.morsel.domain.repository.BarcodeSource
import dev.redfox.morsel.domain.repository.FoodRepository
import dev.redfox.morsel.domain.repository.LogRepository
import dev.redfox.morsel.domain.repository.ProfileRepository
import dev.redfox.morsel.domain.repository.TargetRepository
import dev.redfox.morsel.domain.repository.WorkoutRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun bindFoodRepository(impl: FoodRepositoryImpl): FoodRepository

    @Binds @Singleton
    abstract fun bindLogRepository(impl: LogRepositoryImpl): LogRepository

    @Binds @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds @Singleton
    abstract fun bindTargetRepository(impl: TargetRepositoryImpl): TargetRepository

    @Binds @Singleton
    abstract fun bindWorkoutRepository(impl: WorkoutRepositoryImpl): WorkoutRepository

    @Binds @Singleton
    abstract fun bindBarcodeSource(impl: OpenFoodFactsClient): BarcodeSource
}
