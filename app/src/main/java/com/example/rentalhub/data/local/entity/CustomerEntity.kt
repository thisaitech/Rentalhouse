package com.example.rentalhub.data.local.entity

import androidx.room.*

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "mobile") val mobile: String,
    @ColumnInfo(name = "email") val email: String = "",
    @ColumnInfo(name = "address") val address: String = "",
    @ColumnInfo(name = "aadhaar_number") val aadhaarNumber: String = "",
    @ColumnInfo(name = "occupation") val occupation: String = "",
    @ColumnInfo(name = "emergency_contact") val emergencyContact: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
