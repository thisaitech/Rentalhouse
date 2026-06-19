package com.example.rentalhub.data.local.entity

import androidx.room.*

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(entity = RentalMappingEntity::class, parentColumns = ["id"], childColumns = ["rental_mapping_id"])
    ],
    indices = [Index("rental_mapping_id")]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "transaction_id") val transactionId: String,
    @ColumnInfo(name = "rental_mapping_id") val rentalMappingId: Long,
    @ColumnInfo(name = "payment_date") val paymentDate: Long,
    @ColumnInfo(name = "rent_month") val rentMonth: String, // YYYY-MM
    @ColumnInfo(name = "rent_amount") val rentAmount: Double,
    @ColumnInfo(name = "fine_amount") val fineAmount: Double = 0.0,
    @ColumnInfo(name = "total_paid") val totalPaid: Double,
    @ColumnInfo(name = "payment_method") val paymentMethod: String = "",
    @ColumnInfo(name = "status") val status: String = "SUCCESS", // SUCCESS, FAILED, PENDING
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
