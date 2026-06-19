package com.example.rentalhub.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.rentalhub.data.local.dao.*
import com.example.rentalhub.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        PropertyEntity::class,
        CustomerEntity::class,
        RentalMappingEntity::class,
        PaymentEntity::class,
        EbUtilityEntity::class,
        WaterUtilityEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RentalDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun propertyDao(): PropertyDao
    abstract fun customerDao(): CustomerDao
    abstract fun rentalMappingDao(): RentalMappingDao
    abstract fun paymentDao(): PaymentDao
    abstract fun utilityDao(): UtilityDao

    companion object {
        fun buildDatabaseCallback() = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // We'll populate admin user here via DI provider
            }
        }
    }
}
