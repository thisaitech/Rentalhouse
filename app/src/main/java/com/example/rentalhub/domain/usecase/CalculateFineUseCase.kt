package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.RentalMapping
import java.util.Calendar
import javax.inject.Inject

class CalculateFineUseCase @Inject constructor() {
    operator fun invoke(mapping: RentalMapping, currentDateMs: Long = System.currentTimeMillis()): Double {
        if (!mapping.isActive) return 0.0

        val calendar = Calendar.getInstance()
        calendar.timeInMillis = currentDateMs
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)

        val dueDay = mapping.dueDay
        val gracePeriod = mapping.gracePeriodDays

        // Simplistic logic for demo: if current day > dueDay + gracePeriod, calculate fine
        if (currentDay > dueDay + gracePeriod) {
            val lateDays = currentDay - (dueDay + gracePeriod)
            return lateDays * mapping.finePerDay
        }
        return 0.0
    }
}
