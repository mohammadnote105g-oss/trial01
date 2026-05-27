package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. Assessment Entity
@Entity(tableName = "assessments")
data class Assessment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val painIntensity: Int,
    val dyspneaStatus: String,
    val respiratoryRate: Int,
    val accessoryMuscle: String,
    val clinicalNotes: String,
    val timestamp: Long = System.currentTimeMillis()
)

// 2. ChatMessage Entity
@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isPhysician: Boolean
)

// 3. AuditLog Entity
@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actorName: String,
    val actionDescription: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isAlert: Boolean = false
)

// DAOs
@Dao
interface AssessmentDao {
    @Query("SELECT * FROM assessments ORDER BY timestamp DESC")
    fun getAllAssessments(): Flow<List<Assessment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(assessment: Assessment)
    
    @Query("SELECT * FROM assessments ORDER BY timestamp ASC")
    suspend fun getAllAssessmentsList(): List<Assessment>
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllChatMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)
    
    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun getMessageCount(): Int
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLog)
    
    @Query("SELECT COUNT(*) FROM audit_logs")
    suspend fun getLogCount(): Int
}
