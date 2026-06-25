package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.util.RentFineCalculator
import javax.inject.Inject

class CalculateFineUseCase @Inject constructor() {
    operator fun invoke(
        mapping: RentalMapping,
        payments: List<Payment> = emptyList(),
        currentDateMs: Long = System.currentTimeMillis()
    ): Double {
        val now = RentFineCalculator.startOfDay(
            java.util.Calendar.getInstance().apply { timeInMillis = currentDateMs }
        )
        return RentFineCalculator.calculateTotalFine(mapping, payments, now)
    }
}
