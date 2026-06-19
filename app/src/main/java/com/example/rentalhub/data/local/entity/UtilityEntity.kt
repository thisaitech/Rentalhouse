package com.example.rentalhub.data.local.entity

import androidx.room.*

@Entity(
    tableName = "eb_utilities",
    foreignKeys = [
        ForeignKey(entity = PropertyEntity::class, parentColumns = ["id"], childColumns = ["property_id_ref"])
    ],
    indices = [Index("property_id_ref")]
)
data class EbUtilityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "property_id_ref") val propertyIdRef: Long,
    @ColumnInfo(name = "eb_service_number") val ebServiceNumber: String,
    @ColumnInfo(name = "consumer_name") val consumerName: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "water_utilities",
    foreignKeys = [
        ForeignKey(entity = PropertyEntity::class, parentColumns = ["id"], childColumns = ["property_id_ref"])
    ],
    indices = [Index("property_id_ref")]
)
data class WaterUtilityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "property_id_ref") val propertyIdRef: Long,
    @ColumnInfo(name = "water_connection_number") val waterConnectionNumber: String,
    @ColumnInfo(name = "consumer_name") val consumerName: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
