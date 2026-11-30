package dev.redfox.katori.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.redfox.katori.data.remote.OpenFoodFactsClient
import dev.redfox.katori.data.repository.FoodRepositoryImpl
import dev.redfox.katori.data.repository.LogRepositoryImpl
import dev.redfox.katori.data.repository.ProfileRepositoryImpl
import dev.redfox.katori.data.repository.TargetRepositoryImpl
import dev.redfox.katori.domain.repository.BarcodeSource
import dev.redfox.katori.domain.repository.FoodRepository
import dev.redfox.katori.domain.repository.LogRepository
import dev.redfox.katori.domain.repository.ProfileRepository
import dev.redfox.katori.domain.repository.TargetRepository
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
    abstract fun bindBarcodeSource(impl: OpenFoodFactsClient): BarcodeSource
}
