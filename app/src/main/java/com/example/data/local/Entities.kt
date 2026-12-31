package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_sessions")
data class TestSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mbtiCode: String,
    val levelNumber: Int,
    val answeredCount: Int,
    val ePercent: Int,
    val sPercent: Int,
    val tPercent: Int,
    val jPercent: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_checklist")
data class AuditChecklistEntity(
    @PrimaryKey val findingId: String,
    val resolved: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)
