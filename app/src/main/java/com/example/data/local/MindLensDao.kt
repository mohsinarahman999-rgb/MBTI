package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MindLensDao {
    @Query("SELECT * FROM test_sessions ORDER BY timestamp DESC")
    fun observeSessions(): Flow<List<TestSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: TestSessionEntity): Long

    @Query("DELETE FROM test_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    @Query("SELECT * FROM audit_checklist")
    fun observeAuditChecklist(): Flow<List<AuditChecklistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAuditCheck(entity: AuditChecklistEntity)
}
