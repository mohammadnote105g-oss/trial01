package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Assessment
import com.example.data.AuditLog
import com.example.data.ChatMessage
import com.example.data.ClinicalObserverRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ClinicalObserverViewModel(
    private val repository: ClinicalObserverRepository
) : ViewModel() {

    // Exposure of core flows
    val assessments: StateFlow<List<Assessment>> = repository.allAssessments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.allChatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Input states (Temporary holders for local state so view is simple, or use local State in Screen)
    // We can compute dynamic patient status from the latest assessment state!
    val patientStatus: StateFlow<PatientState> = assessments.map { list ->
        if (list.isEmpty()) {
            PatientState("Stable Comfort", "No records", ComfortColor.EMERALD)
        } else {
            val latest = list.maxByOrNull { it.timestamp } ?: list.first()
            val timeAgoStr = formatTimeAgo(latest.timestamp)
            when {
                latest.painIntensity >= 7 -> PatientState("Severe Crisis", "Last: $timeAgoStr", ComfortColor.RED)
                latest.painIntensity >= 4 -> PatientState("Moderate Distress", "Last: $timeAgoStr", ComfortColor.AMBER)
                else -> PatientState("Stable Comfort", "Last: $timeAgoStr", ComfortColor.EMERALD)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PatientState("Stable Comfort", "Sync Active", ComfortColor.EMERALD))

    // Interactive functions
    fun commitAssessment(
        pain: Int,
        dyspnea: String,
        rr: Int,
        accessory: String,
        notes: String
    ) {
        viewModelScope.launch {
            val assessment = Assessment(
                painIntensity = pain,
                dyspneaStatus = dyspnea,
                respiratoryRate = rr,
                accessoryMuscle = accessory,
                clinicalNotes = notes.ifEmpty { "Clinical observation recorded." }
            )
            repository.insertAssessment(assessment)

            // Auto-generate audit log for this commitment
            val logMessage = "Pain: $pain/10 | Resp: ${dyspnea} (RR: $rr, Accessory: $accessory) | Assessment saved."
            repository.insertAuditLog(
                AuditLog(
                    actorName = "M. Alnaimat (Specialist Nurse)",
                    actionDescription = logMessage,
                    isAlert = pain >= 7
                )
            )
            
            // Auto response if pain is extremely high (Simulation of alert/action)
            if (pain >= 7) {
                repository.insertChatMessage(
                    ChatMessage(
                        senderName = "System Alert Room",
                        messageText = "[CRITICAL ALERT] Local pain index registered at $pain/10. Physicians contacted.",
                        isPhysician = true
                    )
                )
            }
        }
    }

    fun logProtocol(protocolName: String) {
        viewModelScope.launch {
            val description = "Logged standard protocol: $protocolName."
            repository.insertAuditLog(
                AuditLog(
                    actorName = "M. Alnaimat (Specialist Nurse)",
                    actionDescription = description,
                    isAlert = false
                )
            )
        }
    }

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.insertChatMessage(
                ChatMessage(
                    senderName = "M. Alnaimat",
                    messageText = text.trim(),
                    isPhysician = false
                )
            )

            // Simple interactive mock system triggers to make the app incredibly responsive and alive!
            val lowerText = text.lowercase()
            if (lowerText.contains("pain") || lowerText.contains("morphine") || lowerText.contains("dose")) {
                repository.insertChatMessage(
                    ChatMessage(
                        senderName = "Dr. Al-Hussain",
                        messageText = "Acknowledged. Continue charting every 2 hours and maintain standard infusion protocol.",
                        isPhysician = true,
                        // Short delay to simulate real team response
                        timestamp = System.currentTimeMillis() + 500
                    )
                )
            } else if (lowerText.contains("rate") || lowerText.contains("resp") || lowerText.contains("breath")) {
                repository.insertChatMessage(
                    ChatMessage(
                        senderName = "Dr. Al-Hussain",
                        messageText = "Ensure auxiliary oxygen lines are checked if respiratory rate goes past 20 breaths per min.",
                        isPhysician = true,
                        timestamp = System.currentTimeMillis() + 600
                    )
                )
            }
        }
    }

    fun escalateAlert() {
        viewModelScope.launch {
            // Log alarm
            repository.insertAuditLog(
                AuditLog(
                    actorName = "M. Alnaimat (Specialist Nurse)",
                    actionDescription = "Emergency Telemetry and Palliative Crisis Support Escalated to On-Call Physician.",
                    isAlert = true
                )
            )
            // Generate chat warning
            repository.insertChatMessage(
                ChatMessage(
                    senderName = "System Alarm Coordinator",
                    messageText = "[EMERGENCY CALL OUT] Escalation alert issued by resident staff.",
                    isPhysician = true
                )
            )
        }
    }

    // Helper formatting function
    private fun formatTimeAgo(timeMs: Long): String {
        val diffSec = (System.currentTimeMillis() - timeMs) / 1000L
        return when {
            diffSec < 60 -> "Just now"
            diffSec < 3600 -> "${diffSec / 60}m ago"
            diffSec < 86400 -> "${diffSec / 3600}h ago"
            else -> "${diffSec / 86400}d ago"
        }
    }
}

enum class ComfortColor {
    EMERALD, AMBER, RED
}

data class PatientState(
    val comfortLabel: String,
    val timeLabel: String,
    val color: ComfortColor
)

// Factory
class ClinicalObserverViewModelFactory(
    private val repository: ClinicalObserverRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClinicalObserverViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClinicalObserverViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
