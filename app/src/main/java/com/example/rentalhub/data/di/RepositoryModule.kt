package com.example.rentalhub.data.di

import com.example.rentalhub.data.repository.*
import com.example.rentalhub.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPropertyRepository(
        propertyRepositoryImpl: PropertyRepositoryImpl
    ): PropertyRepository

    @Binds
    @Singleton
    abstract fun bindCustomerRepository(
        customerRepositoryImpl: CustomerRepositoryImpl
    ): CustomerRepository

    @Binds
    @Singleton
    abstract fun bindRentalRepository(
        rentalRepositoryImpl: RentalRepositoryImpl
    ): RentalRepository

    @Binds
    @Singleton
    abstract fun bindPaymentRepository(
        paymentRepositoryImpl: PaymentRepositoryImpl
    ): PaymentRepository

    @Binds
    @Singleton
    abstract fun bindUtilityRepository(
        utilityRepositoryImpl: UtilityRepositoryImpl
    ): UtilityRepository

    @Binds
    @Singleton
    abstract fun bindBillRepository(
        billRepositoryImpl: BillRepositoryImpl
    ): BillRepository

    @Binds
    @Singleton
    abstract fun bindAdminNotificationRepository(
        adminNotificationRepositoryImpl: AdminNotificationRepositoryImpl
    ): AdminNotificationRepository
}
