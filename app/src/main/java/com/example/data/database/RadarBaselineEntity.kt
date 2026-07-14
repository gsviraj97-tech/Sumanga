package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "radar_baseline")
data class RadarBaselineEntity(
    @PrimaryKey val id: Int = 1,
    
    val opsTotal: Double = 0.0,
    val antennaTotal: Double = 0.0,
    val genCool: Double = 0.0,
    val mfc01Total: Double = 0.0,
    val mfc02Total: Double = 0.0,
    val ssdTotal: Double = 0.0,
    val lBandDuplexer: Double = 0.0,
    val cfaTotal: Double = 0.0,
    val modulatorTotal: Double = 0.0,
    val thyratronTotal: Double = 0.0,
    val filamentTotal: Double = 0.0,
    val maintenanceTotal: Double = 0.0,
    val tbdTotal: Double = 0.0,
    val ehtTotal: Double = 0.0
)
