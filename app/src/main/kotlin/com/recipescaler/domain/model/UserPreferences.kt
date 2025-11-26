package com.recipescaler.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class UnitSystem {
    IMPERIAL, METRIC
}

@Serializable
data class UserPreferences(
    val defaultUnitSystem: UnitSystem = UnitSystem.IMPERIAL, // IMPERIAL or METRIC
    val theme: Int = 0, // 0=light, 1=dark, 2=system
    val isPremium: Boolean = false
)