package com.example.data.repository

import com.example.data.database.RadarBaselineEntity
import com.example.data.database.RadarDao
import com.example.data.database.RadarSessionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class RadarRepository(private val radarDao: RadarDao) {

    val allSessions: Flow<List<RadarSessionEntity>> = radarDao.getAllSessionsFlow()
    val baseline: Flow<RadarBaselineEntity?> = radarDao.getBaselineFlow()

    suspend fun getBaseline(): RadarBaselineEntity {
        return radarDao.getBaseline() ?: RadarBaselineEntity()
    }

    /**
     * Calculates the time difference in hours between two times ("HH:MM").
     * Supports midnight-spanning (e.g., 22:00 to 02:00 -> 4.0 hours).
     */
    fun calculateHoursDifference(onTime: String, offTime: String): Double {
        try {
            val startParts = onTime.split(":").map { it.toInt() }
            val endParts = offTime.split(":").map { it.toInt() }
            
            if (startParts.size != 2 || endParts.size != 2) return 0.0
            
            val startMin = startParts[0] * 60 + startParts[1]
            val endMin = endParts[0] * 60 + endParts[1]
            
            val diffMin = if (endMin >= startMin) {
                endMin - startMin
            } else {
                (endMin - startMin) + (24 * 60)
            }
            
            return diffMin / 60.0
        } catch (e: Exception) {
            return 0.0
        }
    }

    /**
     * Calculates automatic sector day hours based on Ops Day hours.
     */
    fun calculateAutomaticSubsystemDayHours(opsDayHours: Double): AutomaticDayHours {
        // Antenna, MFC 01, MFC 02, SSD are all Ops + 5 mins
        val offsetHours = 5.0 / 60.0
        val withOffset = if (opsDayHours > 0.0) opsDayHours + offsetHours else 0.0
        
        return AutomaticDayHours(
            opsDay = opsDayHours,
            antennaDay = withOffset,
            mfc01Day = withOffset,
            mfc02Day = withOffset,
            ssdDay = withOffset
        )
    }

    /**
     * Saves a log session and triggers a complete recalculation of all session records
     * to keep day, month, and total values perfectly in sync with historical entries.
     */
    suspend fun saveSession(session: RadarSessionEntity) = withContext(Dispatchers.IO) {
        if (session.id == 0) {
            radarDao.insertSession(session)
        } else {
            radarDao.updateSession(session)
        }
        triggerRecompute()
    }

    /**
     * Deletes a log session and triggers a complete recalculation.
     */
    suspend fun deleteSession(id: Int) = withContext(Dispatchers.IO) {
        radarDao.deleteSessionById(id)
        triggerRecompute()
    }

    /**
     * Saves or updates the baseline settings and triggers a complete recalculation.
     */
    suspend fun saveBaseline(baseline: RadarBaselineEntity) = withContext(Dispatchers.IO) {
        radarDao.insertOrReplaceBaseline(baseline)
        triggerRecompute()
    }

    /**
     * Recompute all sessions chronologically, updating Month and Total aggregations.
     */
    suspend fun triggerRecompute() = withContext(Dispatchers.IO) {
        val sessions = radarDao.getAllSessions()
        val baselineData = getBaseline()
        
        // Sort chronologically (by Date, then by ON time)
        val sorted = sessions.sortedWith(
            compareBy<RadarSessionEntity> { it.date }
                .thenBy { it.onTime }
        )
        
        var runningOps = baselineData.opsTotal
        var runningAntenna = baselineData.antennaTotal
        var runningGenCool = baselineData.genCool
        var runningMfc01 = baselineData.mfc01Total
        var runningMfc02 = baselineData.mfc02Total
        var runningSsd = baselineData.ssdTotal
        var runningLBand = baselineData.lBandDuplexer
        var runningCfa = baselineData.cfaTotal
        var runningModulator = baselineData.modulatorTotal
        var runningThyratron = baselineData.thyratronTotal
        var runningFilament = baselineData.filamentTotal
        var runningMaintenance = baselineData.maintenanceTotal
        var runningTbd = baselineData.tbdTotal
        var runningEht = baselineData.ehtTotal
        
        val opsMonthMap = mutableMapOf<String, Double>()
        val antennaMonthMap = mutableMapOf<String, Double>()
        val mfc01MonthMap = mutableMapOf<String, Double>()
        val mfc02MonthMap = mutableMapOf<String, Double>()
        val ssdMonthMap = mutableMapOf<String, Double>()
        val cfaMonthMap = mutableMapOf<String, Double>()
        
        val updatedSessions = sorted.map { session ->
            // Extract "YYYY-MM" from date ("YYYY-MM-DD")
            val yearMonth = if (session.date.length >= 7) {
                session.date.substring(0, 7)
            } else {
                "0000-00"
            }
            
            // 1. Ops
            runningOps += session.opsDay
            val newOpsMonth = (opsMonthMap[yearMonth] ?: 0.0) + session.opsDay
            opsMonthMap[yearMonth] = newOpsMonth
            
            // 2. Antenna
            runningAntenna += session.antennaDay
            val newAntennaMonth = (antennaMonthMap[yearMonth] ?: 0.0) + session.antennaDay
            antennaMonthMap[yearMonth] = newAntennaMonth
            
            // 3. Gen Cool (accumulates antennaDay)
            runningGenCool += session.antennaDay
            
            // 4. MFC 01
            runningMfc01 += session.mfc01Day
            val newMfc01Month = (mfc01MonthMap[yearMonth] ?: 0.0) + session.mfc01Day
            mfc01MonthMap[yearMonth] = newMfc01Month
            
            // 5. MFC 02
            runningMfc02 += session.mfc02Day
            val newMfc02Month = (mfc02MonthMap[yearMonth] ?: 0.0) + session.mfc02Day
            mfc02MonthMap[yearMonth] = newMfc02Month
            
            // 6. SSD
            runningSsd += session.ssdDay
            val newSsdMonth = (ssdMonthMap[yearMonth] ?: 0.0) + session.ssdDay
            ssdMonthMap[yearMonth] = newSsdMonth
            
            // 7. L Band Duplexer (accumulates ssdDay)
            runningLBand += session.ssdDay
            
            // 8. CFA
            runningCfa += session.cfaDay
            val newCfaMonth = (cfaMonthMap[yearMonth] ?: 0.0) + session.cfaDay
            cfaMonthMap[yearMonth] = newCfaMonth
            
            // 9-14. Others (accumulate their manually entered day values)
            runningModulator += session.modulatorDay
            runningThyratron += session.thyratronDay
            runningFilament += session.filamentDay
            runningMaintenance += session.maintenanceDay
            runningTbd += session.tbdDay
            runningEht += session.ehtDay
            
            session.copy(
                opsMonth = newOpsMonth,
                opsTotal = runningOps,
                antennaMonth = newAntennaMonth,
                antennaTotal = runningAntenna,
                genCool = runningGenCool,
                mfc01Month = newMfc01Month,
                mfc01Total = runningMfc01,
                mfc02Month = newMfc02Month,
                mfc02Total = runningMfc02,
                ssdMonth = newSsdMonth,
                ssdTotal = runningSsd,
                lBandDuplexer = runningLBand,
                cfaMonth = newCfaMonth,
                cfaTotal = runningCfa,
                modulatorTotal = runningModulator,
                thyratronTotal = runningThyratron,
                filamentTotal = runningFilament,
                maintenanceTotal = runningMaintenance,
                tbdTotal = runningTbd,
                ehtTotal = runningEht
            )
        }
        
        // Write all updated sessions back
        updatedSessions.forEach {
            radarDao.updateSession(it)
        }
    }
}

data class AutomaticDayHours(
    val opsDay: Double,
    val antennaDay: Double,
    val mfc01Day: Double,
    val mfc02Day: Double,
    val ssdDay: Double
)
