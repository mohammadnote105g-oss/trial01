package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Assessment::class, ChatMessage::class, AuditLog::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun assessmentDao(): AssessmentDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "clinical_observer_db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database)
                }
            }
        }

        private suspend fun populateDatabase(db: AppDatabase) {
            val assessmentDao = db.assessmentDao()
            val chatMessageDao = db.chatMessageDao()
            val auditLogDao = db.auditLogDao()

            // 1. Seed 7 days of assessments with historical timestamps
            val now = System.currentTimeMillis()
            val oneDayMs = 24 * 60 * 60 * 1000L
            val historicalPains = listOf(6, 5, 4, 6, 3, 4, 3)
            historicalPains.forEachIndexed { index, pain ->
                val daysAgo = 6 - index
                assessmentDao.insertAssessment(
                    Assessment(
                        painIntensity = pain,
                        dyspneaStatus = when (pain) {
                            6 -> "Moderate"
                            5 -> "Mild"
                            4 -> "Mild"
                            3 -> "Absent"
                            else -> "Absent"
                        },
                        respiratoryRate = 16 + (pain % 3),
                        accessoryMuscle = "Negative",
                        clinicalNotes = "Historical comfort record ($daysAgo days ago)",
                        timestamp = now - (daysAgo * oneDayMs)
                    )
                )
            }

            // 2. Seed initial chat stream
            chatMessageDao.insertChatMessage(
                ChatMessage(
                    senderName = "Dr. Al-Hussain",
                    messageText = "Execute subcutaneous intervention if pain breaks past 5.",
                    isPhysician = true,
                    timestamp = now - (35 * 60 * 1000L) // 35m ago
                )
            )
            chatMessageDao.insertChatMessage(
                ChatMessage(
                    senderName = "M. Alnaimat",
                    messageText = "PRN dosage sequence validated and monitored.",
                    isPhysician = false,
                    timestamp = now - (20 * 60 * 1000L) // 20m ago
                )
            )

            // 3. Seed initial logs
            auditLogDao.insertAuditLog(
                AuditLog(
                    actorName = "M. Alnaimat (Specialist Nurse)",
                    actionDescription = "Subcutaneous morphine administered per Ward 4 PRN protocol.",
                    isAlert = false,
                    timestamp = now - (2 * 60 * 60 * 1000L) // 2h ago
                )
            )
            auditLogDao.insertAuditLog(
                AuditLog(
                    actorName = "System",
                    actionDescription = "Observer connection established. Reference Patient #PAL-9942.",
                    isAlert = false,
                    timestamp = now - (5 * 60 * 60 * 1000L) // 5h ago
                )
            )
        }
    }
}
