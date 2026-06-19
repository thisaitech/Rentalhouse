package com.example.rentalhub.data.local.entity

import androidx.room.*

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "property_id") val propertyId: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "address") val address: String,
    @ColumnInfo(name = "description") val description: String = "",
    @ColumnInfo(name = "type") val type: String, // HOUSE, APARTMENT, VILLA, SHOP, COMMERCIAL
    @ColumnInfo(name = "monthly_rent") val monthlyRent: Double,
    @ColumnInfo(name = "security_deposit") val securityDeposit: Double,
    @ColumnInfo(name = "status") val status: String = "VACANT", // VACANT, OCCUPIED, MAINTENANCE
    @ColumnInfo(name = "image_paths") val imagePaths: String = "", // comma-separated paths
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)
