package com.example.data

import kotlinx.coroutines.flow.Flow

class ClinicalObserverRepository(
    private val assessmentDao: AssessmentDao,
    private val chatMessageDao: ChatMessageDao,
    private val auditLogDao: AuditLogDao
) {
    val allAssessments: Flow<List<Assessment>> = assessmentDao.getAllAssessments()
    val allChatMessages: Flow<List<ChatMessage>> = chatMessageDao.getAllChatMessages()
    val allAuditLogs: Flow<List<AuditLog>> = auditLogDao.getAllAuditLogs()

    suspend fun insertAssessment(assessment: Assessment) {
        assessmentDao.insertAssessment(assessment)
    }

    suspend fun insertChatMessage(message: ChatMessage) {
        chatMessageDao.insertChatMessage(message)
    }

    suspend fun insertAuditLog(log: AuditLog) {
        auditLogDao.insertAuditLog(log)
    }
}
