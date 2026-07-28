package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.DashboardStats
import com.example.rentalhub.domain.model.PropertyStatus
import com.example.rentalhub.domain.model.PropertyType
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.util.Formatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetDashboardStatsUseCase @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val paymentRepository: PaymentRepository,
    private val customerRepository: CustomerRepository,
    private val rentalRepository: RentalRepository,
    private val getRentDueAlertsUseCase: GetRentDueAlertsUseCase
) {
    operator fun invoke(): Flow<DashboardStats> {
        val now = System.currentTimeMillis()
        val monthStart = Formatters.startOfMonth(now)
        val monthEnd = Formatters.endOfMonth(now)

        val propertyCounts = combine(
            propertyRepository.getTotalCount(),
            propertyRepository.getCountByType(PropertyType.HOUSE),
            propertyRepository.getCountByType(PropertyType.SHOP),
            propertyRepository.getCountByStatus(PropertyStatus.OCCUPIED),
            propertyRepository.getCountByStatus(PropertyStatus.VACANT)
        ) { total, houses, shops, occupied, vacant ->
            PropertyCounts(total, houses, shops, occupied, vacant)
        }

        val money = combine(
            paymentRepository.getTotalCollectionsByDateRange(monthStart, monthEnd),
            paymentRepository.getFineCollectionsByDateRange(monthStart, monthEnd)
        ) { collections, fines ->
            collections to fines
        }

        val people = combine(
            customerRepository.getAll(),
            rentalRepository.getActiveWithDetails()
        ) { customers, rentals ->
            customers.size to rentals.size
        }

        return combine(
            propertyCounts,
            money,
            people,
            getRentDueAlertsUseCase()
        ) { counts, (collections, fines), (customers, rentals), (overdue, upcoming) ->
            DashboardStats(
                totalProperties = counts.total,
                totalHouses = counts.houses,
                totalShops = counts.shops,
                occupied = counts.occupied,
                vacant = counts.vacant,
                maintenance = (counts.total - counts.occupied - counts.vacant).coerceAtLeast(0),
                totalCustomers = customers,
                activeRentals = rentals,
                monthlyCollections = collections,
                dueAmounts = (overdue + upcoming).sumOf { it.amountDue + it.lateFineAmount },
                fineCollections = fines,
                overdueAccounts = overdue.size
            )
        }
    }

    private data class PropertyCounts(
        val total: Int,
        val houses: Int,
        val shops: Int,
        val occupied: Int,
        val vacant: Int
    )
}
