package com.example.rentalhub.data.local.entity

import androidx.room.*

@Entity(
    tableName = "rental_mappings",
    foreignKeys = [
        ForeignKey(entity = CustomerEntity::class, parentColumns = ["id"], childColumns = ["customer_id"]),
        ForeignKey(entity = PropertyEntity::class, parentColumns = ["id"], childColumns = ["property_id_ref"])
    ],
    indices = [Index("customer_id"), Index("property_id_ref")]
)
data class RentalMappingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "customer_id") val customerId: Long,
    @ColumnInfo(name = "property_id_ref") val propertyIdRef: Long,
    @ColumnInfo(name = "rent_start_date") val rentStartDate: Long,
    @ColumnInfo(name = "monthly_rent") val monthlyRent: Double,
    @ColumnInfo(name = "due_day") val dueDay: Int = 31, // end of month; 31 clamps to last day
    @ColumnInfo(name = "grace_period_days") val gracePeriodDays: Int = 0,
    @ColumnInfo(name = "fine_per_day") val finePerDay: Double = 50.0,
    @ColumnInfo(name = "deposit_amount") val depositAmount: Double = 0.0,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "lease_end_date") val leaseEndDate: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
