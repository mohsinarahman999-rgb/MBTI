package com.example.data

import com.example.data.local.AuditChecklistEntity
import com.example.data.local.MindLensDao
import com.example.data.local.TestSessionEntity
import com.example.data.model.CompatibilityReport
import com.example.data.model.MbtiDimension
import com.example.data.model.MbtiQuestion
import com.example.data.model.MbtiTypeProfile
import com.example.data.model.TestLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MindLensRepository(private val dao: MindLensDao) {
    val sessions: Flow<List<TestSessionEntity>> = dao.observeSessions()

    val resolvedFindingIds: Flow<Set<String>> = dao.observeAuditChecklist()
        .map { list -> list.filter { it.resolved }.map { it.findingId }.toSet() }

    val allTypes: List<MbtiTypeProfile> = MbtiTypesData.allTypes

    fun getType(code: String): MbtiTypeProfile = MbtiTypesData.findByCode(code)

    fun getQuestions(level: TestLevel): List<MbtiQuestion> = MbtiQuestionsData.questionsForLevel(level)

    fun compare(codeA: String, codeB: String): CompatibilityReport =
        CompatibilityEngine.analyze(getType(codeA), getType(codeB))

    suspend fun saveSession(
        mbtiCode: String,
        levelNumber: Int,
        answeredCount: Int,
        ePercent: Int,
        sPercent: Int,
        tPercent: Int,
        jPercent: Int
    ): TestSessionEntity {
        val entity = TestSessionEntity(
            mbtiCode = mbtiCode,
            levelNumber = levelNumber,
            answeredCount = answeredCount,
            ePercent = ePercent,
            sPercent = sPercent,
            tPercent = tPercent,
            jPercent = jPercent
        )
        val newId = dao.insertSession(entity)
        return entity.copy(id = newId)
    }

    suspend fun deleteSession(id: Long) {
        dao.deleteSession(id)
    }

    suspend fun setFindingResolved(findingId: String, resolved: Boolean) {
        dao.upsertAuditCheck(AuditChecklistEntity(findingId = findingId, resolved = resolved))
    }

    /**
     * Scores answers where value is -2 (strong left: E/S/T/J) .. +2 (strong right: I/N/F/P).
     * Returns left-side percentages (0..100) for each dimension and the 4-letter MBTI code.
     */
    fun scoreAnswers(
        questions: List<MbtiQuestion>,
        answers: Map<Int, Int>
    ): Pair<String, Map<MbtiDimension, Int>> {
        val leftPercentages = mutableMapOf<MbtiDimension, Int>()
        val codeBuilder = StringBuilder()

        for (dim in MbtiDimension.entries) {
            val dimQs = questions.filter { it.dimension == dim }
            if (dimQs.isEmpty()) {
                leftPercentages[dim] = 50
                codeBuilder.append(dim.leftLetter)
                continue
            }
            // Convert each answer (-2..2) to left affinity (0..4 where 4 = strongly left)
            val totalWeight = dimQs.sumOf { q -> (2 - (answers[q.id] ?: 0)).coerceIn(0, 4) }
            val maxWeight = dimQs.size * 4
            val leftPct = ((totalWeight.toFloat() / maxWeight) * 100f).toInt().coerceIn(5, 95)
            leftPercentages[dim] = leftPct
            codeBuilder.append(if (leftPct >= 50) dim.leftLetter else dim.rightLetter)
        }

        return codeBuilder.toString() to leftPercentages
    }
}
