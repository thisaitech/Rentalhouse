package com.example.rentalhub.domain.model

/**
 * Domain model for EB (Electricity Board) utility connection.
 */
data class EbUtility(
    val id: Long = 0,
    val propertyIdRef: Long,
    val ebServiceNumber: String,
    val consumerName: String,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Domain model for Water utility connection.
 */
data class WaterUtility(
    val id: Long = 0,
    val propertyIdRef: Long,
    val waterConnectionNumber: String,
    val consumerName: String,
    val createdAt: Long = System.currentTimeMillis()
)
