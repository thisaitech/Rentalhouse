package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.DashboardStats
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetDashboardStatsUseCase @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val paymentRepository: PaymentRepository
) {
    operator fun invoke(): Flow<DashboardStats> {
        val propertiesFlow = combine(
            propertyRepository.getTotalCount(),
            propertyRepository.getCountByType(com.example.rentalhub.domain.model.PropertyType.HOUSE),
            propertyRepository.getCountByType(com.example.rentalhub.domain.model.PropertyType.SHOP),
            propertyRepository.getCountByStatus(com.example.rentalhub.domain.model.PropertyStatus.OCCUPIED),
            propertyRepository.getCountByStatus(com.example.rentalhub.domain.model.PropertyStatus.VACANT)
        ) { total, houses, shops, occupied, vacant ->
            arrayOf(total, houses, shops, occupied, vacant)
        }
        val paymentFlow = combine(
            paymentRepository.getTotalCollections(),
            paymentRepository.getTotalFineCollections()
        ) { collections, fines ->
            arrayOf(collections ?: 0.0, fines ?: 0.0)
        }
        return combine(propertiesFlow, paymentFlow) { pArgs, payArgs ->
            DashboardStats(
                totalProperties = pArgs[0] as Int,
                totalHouses = pArgs[1] as Int,
                totalShops = pArgs[2] as Int,
                occupied = pArgs[3] as Int,
                vacant = pArgs[4] as Int,
                monthlyCollections = payArgs[0] as Double,
                fineCollections = payArgs[1] as Double
            )
        }
    }
}
