package dev.redfox.morsel.domain.model

data class UserProfile(
    val targetKcal: Int = 2155,
    val heightCm: Int = 186,
    val weightKg: Double = 117.0,
    val age: Int = 25,
    val startEpochDay: Long? = null,
    val onboardingComplete: Boolean = false,
)
