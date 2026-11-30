package dev.redfox.morsel.domain.repository

import dev.redfox.morsel.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    val profile: Flow<UserProfile>
    suspend fun completeOnboarding(targetKcal: Int, heightCm: Int, weightKg: Double, age: Int)
    suspend fun updateTarget(targetKcal: Int)
    suspend fun updateProfile(heightCm: Int, weightKg: Double, age: Int)
}
