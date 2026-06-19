package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.Receipt
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class GenerateReceiptUseCase @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val rentalRepository: RentalRepository,
    private val propertyRepository: PropertyRepository,
    private val customerRepository: CustomerRepository
) {
    suspend operator fun invoke(paymentId: Long): Receipt? {
        val payment = paymentRepository.getByIdSync(paymentId) ?: return null
        val mapping = rentalRepository.getByIdSync(payment.rentalMappingId) ?: return null
        val property = propertyRepository.getByIdSync(mapping.propertyIdRef) ?: return null
        val customer = customerRepository.getByIdSync(mapping.customerId) ?: return null

        return Receipt(
            receiptId = "REC-${payment.transactionId}",
            transactionId = payment.transactionId,
            customerName = customer.name,
            customerMobile = customer.mobile,
            propertyName = property.name,
            propertyAddress = property.address,
            rentMonth = payment.rentMonth,
            rentAmount = payment.rentAmount,
            fineAmount = payment.fineAmount,
            totalPaid = payment.totalPaid,
            paymentMethod = payment.paymentMethod,
            paymentDate = payment.paymentDate
        )
    }
}
