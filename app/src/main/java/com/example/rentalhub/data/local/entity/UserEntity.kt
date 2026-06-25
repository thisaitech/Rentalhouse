package com.example.rentalhub.data.local.entity

import androidx.room.*

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "username") val username: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    @ColumnInfo(name = "role") val role: String,
    @ColumnInfo(name = "customer_id") val customerId: Long? = null,
    @ColumnInfo(name = "display_name", defaultValue = "") val displayName: String = "",
    @ColumnInfo(name = "email", defaultValue = "") val email: String = "",
    @ColumnInfo(name = "phone", defaultValue = "") val phone: String = "",
    @ColumnInfo(name = "profile_image_path") val profileImagePath: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
