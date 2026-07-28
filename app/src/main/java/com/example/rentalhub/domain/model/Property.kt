package com.example.rentalhub.domain.model

/**
 * Domain model representing a rental property (house, shop, apartment, etc.).
 */
data class Property(
    val id: Long = 0,
    val propertyId: String,
    val name: String,
    val address: String,
    val description: String = "",
    val type: PropertyType,
    val monthlyRent: Double,
    val securityDeposit: Double,
    val status: PropertyStatus = PropertyStatus.VACANT,
    val imagePaths: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Enum representing the type of a property.
 */
enum class PropertyType {
    HOUSE,
    APARTMENT,
    VILLA,
    SHOP,
    COMMERCIAL;

    fun displayName(): String = when (this) {
        HOUSE -> "House"
        APARTMENT -> "Apartment"
        VILLA -> "Villa"
        SHOP -> "Shop"
        COMMERCIAL -> "Commercial Unit"
    }

    companion object {
        fun fromString(value: String): PropertyType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: HOUSE
        }
    }
}

/**
 * Enum representing the occupancy status of a property.
 */
enum class PropertyStatus {
    VACANT,
    OCCUPIED,
    MAINTENANCE;

    companion object {
        fun fromString(value: String): PropertyStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: VACANT
        }
    }
}
