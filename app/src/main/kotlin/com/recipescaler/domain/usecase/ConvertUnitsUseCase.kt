package com.recipescaler.domain.usecase

import com.recipescaler.domain.converter.UnitConverter

class ConvertUnitsUseCase {
    operator fun invoke(
        amount: Double,
        fromUnit: String,
        toUnit: String
    ): Double {
        return UnitConverter.convertUnits(amount, fromUnit, toUnit)
    }
}