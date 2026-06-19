package com.example.rentalhub.data.di

import android.content.Context
import androidx.room.Room
import com.example.rentalhub.data.local.RentalDatabase
import com.example.rentalhub.data.local.dao.*
import com.example.rentalhub.data.local.entity.UserEntity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideRentalDatabase(
        @ApplicationContext context: Context
    ): RentalDatabase {
        return Room.databaseBuilder(
            context,
            RentalDatabase::class.java,
            "rental_hub_db"
        )
            .fallbackToDestructiveMigration()
            .addCallback(RentalDatabase.buildDatabaseCallback())
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: RentalDatabase): UserDao = database.userDao()

    @Provides
    @Singleton
    fun providePropertyDao(database: RentalDatabase): PropertyDao = database.propertyDao()

    @Provides
    @Singleton
    fun provideCustomerDao(database: RentalDatabase): CustomerDao = database.customerDao()

    @Provides
    @Singleton
    fun provideRentalMappingDao(database: RentalDatabase): RentalMappingDao = database.rentalMappingDao()

    @Provides
    @Singleton
    fun providePaymentDao(database: RentalDatabase): PaymentDao = database.paymentDao()

    @Provides
    @Singleton
    fun provideUtilityDao(database: RentalDatabase): UtilityDao = database.utilityDao()
}
