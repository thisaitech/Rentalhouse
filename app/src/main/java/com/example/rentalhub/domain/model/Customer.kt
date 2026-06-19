package com.example.rentalhub.domain.model

/**
 * Domain model representing a customer (tenant).
 */
data class Customer(
    val id: Long = 0,
    val name: String,
    val mobile: String,
    val email: String = "",
    val address: String = "",
    val aadhaarNumber: String = "",
    val occupation: String = "",
    val emergencyContact: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
