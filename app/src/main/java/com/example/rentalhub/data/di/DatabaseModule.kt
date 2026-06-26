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
            .addCallback(object : androidx.room.RoomDatabase.Callback() {
                // SHA-256 hash of "admin123"
                private val adminPasswordHash =
                    "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"

                private fun seedDefaultAdminIfNeeded(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    val cursor = db.query("SELECT id FROM users WHERE username = 'admin' LIMIT 1")
                    val adminExists = cursor.moveToFirst()
                    cursor.close()
                    if (!adminExists) {
                        db.execSQL(
                            "INSERT INTO users (username, password_hash, role, customer_id, created_at) " +
                                "VALUES ('admin', '$adminPasswordHash', 'ADMIN', NULL, ${System.currentTimeMillis()})"
                        )
                    }
                }

                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    super.onCreate(db)
                    seedDefaultAdminIfNeeded(db)
                }

                override fun onOpen(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    super.onOpen(db)
                    seedDefaultAdminIfNeeded(db)
                }
            })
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

    @Provides
    @Singleton
    fun provideBillDao(database: RentalDatabase): BillDao = database.billDao()

    @Provides
    @Singleton
    fun provideAdminNotificationDao(database: RentalDatabase): AdminNotificationDao =
        database.adminNotificationDao()
}
