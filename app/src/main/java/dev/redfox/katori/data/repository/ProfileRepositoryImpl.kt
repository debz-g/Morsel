package dev.redfox.katori.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.redfox.katori.data.local.DailyTargetDao
import dev.redfox.katori.data.local.DailyTargetEntity
import dev.redfox.katori.domain.model.UserProfile
import dev.redfox.katori.domain.repository.ProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "profile")

class ProfileRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val targetDao: DailyTargetDao,
) : ProfileRepository {

    override val profile: Flow<UserProfile> = context.profileDataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { preferences ->
            UserProfile(
                targetKcal = preferences[Keys.TargetKcal] ?: 2155,
                heightCm = preferences[Keys.HeightCm] ?: 186,
                weightKg = preferences[Keys.WeightKg] ?: 117.0,
                age = preferences[Keys.Age] ?: 25,
                startEpochDay = preferences[Keys.StartEpochDay],
                onboardingComplete = preferences[Keys.OnboardingComplete] ?: false,
            )
        }

    override suspend fun completeOnboarding(targetKcal: Int, heightCm: Int, weightKg: Double, age: Int) {
        context.profileDataStore.edit { preferences ->
            preferences[Keys.TargetKcal] = targetKcal.coerceIn(800, 6000)
            preferences[Keys.HeightCm] = heightCm.coerceIn(80, 250)
            preferences[Keys.WeightKg] = weightKg.coerceIn(25.0, 400.0)
            preferences[Keys.Age] = age.coerceIn(13, 120)
            if (preferences[Keys.StartEpochDay] == null) {
                preferences[Keys.StartEpochDay] = LocalDate.now().toEpochDay()
            }
            preferences[Keys.OnboardingComplete] = true
        }
        val start = context.profileDataStore.data.first()[Keys.StartEpochDay] ?: LocalDate.now().toEpochDay()
        targetDao.upsert(DailyTargetEntity(start, targetKcal.coerceIn(800, 6000)))
    }

    override suspend fun updateTarget(targetKcal: Int) {
        val safe = targetKcal.coerceIn(800, 6000)
        context.profileDataStore.edit { it[Keys.TargetKcal] = safe }
        targetDao.upsert(DailyTargetEntity(LocalDate.now().toEpochDay(), safe))
    }

    override suspend fun updateProfile(heightCm: Int, weightKg: Double, age: Int) {
        context.profileDataStore.edit {
            it[Keys.HeightCm] = heightCm.coerceIn(80, 250)
            it[Keys.WeightKg] = weightKg.coerceIn(25.0, 400.0)
            it[Keys.Age] = age.coerceIn(13, 120)
        }
    }

    private object Keys {
        val TargetKcal = intPreferencesKey("target_kcal")
        val HeightCm = intPreferencesKey("height_cm")
        val WeightKg = doublePreferencesKey("weight_kg")
        val Age = intPreferencesKey("age")
        val StartEpochDay = longPreferencesKey("start_epoch_day")
        val OnboardingComplete = booleanPreferencesKey("onboarding_complete")
    }
}
