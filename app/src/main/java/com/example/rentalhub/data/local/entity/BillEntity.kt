package com.example.rentalhub.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bills",
    foreignKeys = [
        ForeignKey(
            entity = RentalMappingEntity::class,
            parentColumns = ["id"],
            childColumns = ["rental_mapping_id"]
        )
    ],
    indices = [
        Index("rental_mapping_id"),
        Index(value = ["rental_mapping_id", "billing_month"], unique = true),
        Index("bill_number", unique = true)
    ]
)
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "bill_number") val billNumber: String,
    @ColumnInfo(name = "bill_date") val billDate: Long,
    @ColumnInfo(name = "due_date") val dueDate: Long,
    @ColumnInfo(name = "billing_month") val billingMonth: String,
    @ColumnInfo(name = "rental_mapping_id") val rentalMappingId: Long,
    @ColumnInfo(name = "tenant_name") val tenantName: String,
    @ColumnInfo(name = "property_name") val propertyName: String,
    @ColumnInfo(name = "property_ref") val propertyRef: String,
    @ColumnInfo(name = "rent_amount") val rentAmount: Double,
    @ColumnInfo(name = "electricity_charge") val electricityCharge: Double = 0.0,
    @ColumnInfo(name = "water_charge") val waterCharge: Double = 0.0,
    @ColumnInfo(name = "maintenance_charge") val maintenanceCharge: Double = 0.0,
    @ColumnInfo(name = "other_charges") val otherCharges: Double = 0.0,
    @ColumnInfo(name = "total_amount") val totalAmount: Double,
    @ColumnInfo(name = "status") val status: String = "UNPAID",
    @ColumnInfo(name = "sent_at") val sentAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
