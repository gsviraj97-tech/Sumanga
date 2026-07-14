package com.example.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.RadarBaselineEntity
import com.example.data.database.RadarSessionEntity
import com.example.data.repository.RadarRepository
import com.example.util.PdfGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RadarViewModel(private val repository: RadarRepository) : ViewModel() {

    // Database Flows
    val sessions: StateFlow<List<RadarSessionEntity>> = repository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val baseline: StateFlow<RadarBaselineEntity?> = repository.baseline
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Form / dialog states
    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog.asStateFlow()

    private val _showSettingsDialog = MutableStateFlow(false)
    val showSettingsDialog: StateFlow<Boolean> = _showSettingsDialog.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    // Form inputs for current session entry
    val formDate = MutableStateFlow("")
    val formOnTime = MutableStateFlow("")
    val formOffTime = MutableStateFlow("")
    val formNotes = MutableStateFlow("")

    // Manual overrides or typed Day values for subsystems
    val formOpsDay = MutableStateFlow("0.0")
    val formAntennaDay = MutableStateFlow("0.0")
    val formMfc01Day = MutableStateFlow("0.0")
    val formMfc02Day = MutableStateFlow("0.0")
    val formSsdDay = MutableStateFlow("0.0")
    val formCfaDay = MutableStateFlow("0.0")
    
    // Day additions for the single cumulative fields
    val formModulatorDay = MutableStateFlow("0.0")
    val formThyratronDay = MutableStateFlow("0.0")
    val formFilamentDay = MutableStateFlow("0.0")
    val formMaintenanceDay = MutableStateFlow("0.0")
    val formTbdDay = MutableStateFlow("0.0")
    val formEhtDay = MutableStateFlow("0.0")

    // For editing an existing record (0 means adding new)
    private val _editingSessionId = MutableStateFlow(0)
    val editingSessionId: StateFlow<Int> = _editingSessionId.asStateFlow()

    // Baseline configuration form states
    val baseOps = MutableStateFlow("0.0")
    val baseAntenna = MutableStateFlow("0.0")
    val baseGenCool = MutableStateFlow("0.0")
    val baseMfc01 = MutableStateFlow("0.0")
    val baseMfc02 = MutableStateFlow("0.0")
    val baseSsd = MutableStateFlow("0.0")
    val baseLBand = MutableStateFlow("0.0")
    val baseCfa = MutableStateFlow("0.0")
    val baseModulator = MutableStateFlow("0.0")
    val baseThyratron = MutableStateFlow("0.0")
    val baseFilament = MutableStateFlow("0.0")
    val baseMaintenance = MutableStateFlow("0.0")
    val baseTbd = MutableStateFlow("0.0")
    val baseEht = MutableStateFlow("0.0")

    // Selected Language state: "en" or "si"
    val selectedLanguage = MutableStateFlow("en")

    fun setLanguage(lang: String) {
        selectedLanguage.value = lang
    }

    init {
        resetForm()
    }

    fun openAddDialog(sessionToEdit: RadarSessionEntity? = null) {
        if (sessionToEdit != null) {
            _editingSessionId.value = sessionToEdit.id
            formDate.value = sessionToEdit.date
            formOnTime.value = sessionToEdit.onTime
            formOffTime.value = sessionToEdit.offTime
            formNotes.value = sessionToEdit.notes
            
            formOpsDay.value = formatVal(sessionToEdit.opsDay)
            formAntennaDay.value = formatVal(sessionToEdit.antennaDay)
            formMfc01Day.value = formatVal(sessionToEdit.mfc01Day)
            formMfc02Day.value = formatVal(sessionToEdit.mfc02Day)
            formSsdDay.value = formatVal(sessionToEdit.ssdDay)
            formCfaDay.value = formatVal(sessionToEdit.cfaDay)
            
            formModulatorDay.value = formatVal(sessionToEdit.modulatorDay)
            formThyratronDay.value = formatVal(sessionToEdit.thyratronDay)
            formFilamentDay.value = formatVal(sessionToEdit.filamentDay)
            formMaintenanceDay.value = formatVal(sessionToEdit.maintenanceDay)
            formTbdDay.value = formatVal(sessionToEdit.tbdDay)
            formEhtDay.value = formatVal(sessionToEdit.ehtDay)
        } else {
            resetForm()
        }
        _showAddDialog.value = true
    }

    fun closeAddDialog() {
        _showAddDialog.value = false
    }

    fun openSettingsDialog() {
        viewModelScope.launch {
            val base = repository.getBaseline()
            baseOps.value = formatVal(base.opsTotal)
            baseAntenna.value = formatVal(base.antennaTotal)
            baseGenCool.value = formatVal(base.genCool)
            baseMfc01.value = formatVal(base.mfc01Total)
            baseMfc02.value = formatVal(base.mfc02Total)
            baseSsd.value = formatVal(base.ssdTotal)
            baseLBand.value = formatVal(base.lBandDuplexer)
            baseCfa.value = formatVal(base.cfaTotal)
            baseModulator.value = formatVal(base.modulatorTotal)
            baseThyratron.value = formatVal(base.thyratronTotal)
            baseFilament.value = formatVal(base.filamentTotal)
            baseMaintenance.value = formatVal(base.maintenanceTotal)
            baseTbd.value = formatVal(base.tbdTotal)
            baseEht.value = formatVal(base.ehtTotal)
            _showSettingsDialog.value = true
        }
    }

    fun closeSettingsDialog() {
        _showSettingsDialog.value = false
    }

    private fun formatVal(v: Double): String {
        return String.format(Locale.US, "%.2f", v)
    }

    fun resetForm() {
        _editingSessionId.value = 0
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        formDate.value = sdfDate.format(Calendar.getInstance().time)
        formOnTime.value = "08:00"
        formOffTime.value = "12:00"
        formNotes.value = ""
        
        // Trigger default calculations for 08:00 to 12:00 (4.0 hrs)
        recalculateFormValues()
    }

    /**
     * Re-calculates and fills the subsystem Day hours based on ON and OFF times.
     */
    fun recalculateFormValues() {
        val hrs = repository.calculateHoursDifference(formOnTime.value, formOffTime.value)
        val autos = repository.calculateAutomaticSubsystemDayHours(hrs)
        
        formOpsDay.value = formatVal(autos.opsDay)
        formAntennaDay.value = formatVal(autos.antennaDay)
        formMfc01Day.value = formatVal(autos.mfc01Day)
        formMfc02Day.value = formatVal(autos.mfc02Day)
        formSsdDay.value = formatVal(autos.ssdDay)
        // CFA, Modulator, etc. are manual-input only, defaulting to 0.0 for new runs
        formCfaDay.value = "0.00"
        formModulatorDay.value = "0.00"
        formThyratronDay.value = "0.00"
        formFilamentDay.value = "0.00"
        formMaintenanceDay.value = "0.00"
        formTbdDay.value = "0.00"
        formEhtDay.value = "0.00"
    }

    fun saveSession(onComplete: () -> Unit) {
        viewModelScope.launch {
            val session = RadarSessionEntity(
                id = _editingSessionId.value,
                date = formDate.value.trim(),
                onTime = formOnTime.value.trim(),
                offTime = formOffTime.value.trim(),
                opsDay = formOpsDay.value.toDoubleOrNull() ?: 0.0,
                antennaDay = formAntennaDay.value.toDoubleOrNull() ?: 0.0,
                mfc01Day = formMfc01Day.value.toDoubleOrNull() ?: 0.0,
                mfc02Day = formMfc02Day.value.toDoubleOrNull() ?: 0.0,
                ssdDay = formSsdDay.value.toDoubleOrNull() ?: 0.0,
                cfaDay = formCfaDay.value.toDoubleOrNull() ?: 0.0,
                modulatorDay = formModulatorDay.value.toDoubleOrNull() ?: 0.0,
                thyratronDay = formThyratronDay.value.toDoubleOrNull() ?: 0.0,
                filamentDay = formFilamentDay.value.toDoubleOrNull() ?: 0.0,
                maintenanceDay = formMaintenanceDay.value.toDoubleOrNull() ?: 0.0,
                tbdDay = formTbdDay.value.toDoubleOrNull() ?: 0.0,
                ehtDay = formEhtDay.value.toDoubleOrNull() ?: 0.0,
                notes = formNotes.value.trim()
            )
            repository.saveSession(session)
            closeAddDialog()
            onComplete()
        }
    }

    fun deleteSession(sessionId: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            onComplete()
        }
    }

    fun saveBaselineSettings(onComplete: () -> Unit) {
        viewModelScope.launch {
            val baseEntity = RadarBaselineEntity(
                id = 1,
                opsTotal = baseOps.value.toDoubleOrNull() ?: 0.0,
                antennaTotal = baseAntenna.value.toDoubleOrNull() ?: 0.0,
                genCool = baseGenCool.value.toDoubleOrNull() ?: 0.0,
                mfc01Total = baseMfc01.value.toDoubleOrNull() ?: 0.0,
                mfc02Total = baseMfc02.value.toDoubleOrNull() ?: 0.0,
                ssdTotal = baseSsd.value.toDoubleOrNull() ?: 0.0,
                lBandDuplexer = baseLBand.value.toDoubleOrNull() ?: 0.0,
                cfaTotal = baseCfa.value.toDoubleOrNull() ?: 0.0,
                modulatorTotal = baseModulator.value.toDoubleOrNull() ?: 0.0,
                thyratronTotal = baseThyratron.value.toDoubleOrNull() ?: 0.0,
                filamentTotal = baseFilament.value.toDoubleOrNull() ?: 0.0,
                maintenanceTotal = baseMaintenance.value.toDoubleOrNull() ?: 0.0,
                tbdTotal = baseTbd.value.toDoubleOrNull() ?: 0.0,
                ehtTotal = baseEht.value.toDoubleOrNull() ?: 0.0
            )
            repository.saveBaseline(baseEntity)
            closeSettingsDialog()
            onComplete()
        }
    }

    fun exportAndSharePdf(context: Context) {
        viewModelScope.launch {
            _isExporting.value = true
            val sessionsList = sessions.value
            val baselineData = repository.getBaseline()
            
            val pdfFile = PdfGenerator.generateReport(context, sessionsList, baselineData)
            _isExporting.value = false
            
            if (pdfFile != null && pdfFile.exists()) {
                try {
                    val authority = "${context.packageName}.fileprovider"
                    val fileUri = FileProvider.getUriForFile(context, authority, pdfFile)
                    
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, fileUri)
                        putExtra(Intent.EXTRA_SUBJECT, "Radar Operational Hours Report")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    
                    val chooser = Intent.createChooser(shareIntent, "Save or Share PDF Report").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(chooser)
                } catch (e: Exception) {
                    Toast.makeText(context, "Error sharing PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(context, "Failed to generate PDF Report", Toast.LENGTH_LONG).show()
            }
        }
    }
}

class RadarViewModelFactory(private val repository: RadarRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RadarViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RadarViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
