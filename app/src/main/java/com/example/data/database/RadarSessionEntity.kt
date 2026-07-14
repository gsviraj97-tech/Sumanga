package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "radar_sessions")
data class RadarSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,            // YYYY-MM-DD
    val onTime: String,          // HH:MM
    val offTime: String,         // HH:MM
    
    // 1. Ops HRS (day, month, total)
    val opsDay: Double = 0.0,
    val opsMonth: Double = 0.0,
    val opsTotal: Double = 0.0,
    
    // 2. Antenna HRS (day, month, total)
    val antennaDay: Double = 0.0,
    val antennaMonth: Double = 0.0,
    val antennaTotal: Double = 0.0,
    
    // 3. Gen cool (running total)
    val genCool: Double = 0.0,
    
    // 4. MFC 01 HRS (day, month, total)
    val mfc01Day: Double = 0.0,
    val mfc01Month: Double = 0.0,
    val mfc01Total: Double = 0.0,
    
    // 5. MFC 02 HRS (day, month, total)
    val mfc02Day: Double = 0.0,
    val mfc02Month: Double = 0.0,
    val mfc02Total: Double = 0.0,
    
    // 6. SSD HRS (day, month, total)
    val ssdDay: Double = 0.0,
    val ssdMonth: Double = 0.0,
    val ssdTotal: Double = 0.0,
    
    // 7. L Band Duplexer (running total)
    val lBandDuplexer: Double = 0.0,
    
    // 8. CFA HRS (day, month, total)
    val cfaDay: Double = 0.0,
    val cfaMonth: Double = 0.0,
    val cfaTotal: Double = 0.0,
    
    // 9. Modulator (day entry, running total)
    val modulatorDay: Double = 0.0,
    val modulatorTotal: Double = 0.0,
    
    // 10. Thyratron (day entry, running total)
    val thyratronDay: Double = 0.0,
    val thyratronTotal: Double = 0.0,
    
    // 11. Filament (day entry, running total)
    val filamentDay: Double = 0.0,
    val filamentTotal: Double = 0.0,
    
    // 12. Maintenance HRS (day entry, running total)
    val maintenanceDay: Double = 0.0,
    val maintenanceTotal: Double = 0.0,
    
    // 13. TBD (day entry, running total)
    val tbdDay: Double = 0.0,
    val tbdTotal: Double = 0.0,
    
    // 14. EHT (day entry, running total)
    val ehtDay: Double = 0.0,
    val ehtTotal: Double = 0.0,
    
    // Optional description/remarks
    val notes: String = ""
)
