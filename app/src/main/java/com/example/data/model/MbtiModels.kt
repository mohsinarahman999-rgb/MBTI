package com.example.data.model

enum class AppLanguage {
    EN, ZH
}

enum class Temperament(
    val code: String,
    val labelEn: String,
    val labelZh: String,
    val subtitleEn: String,
    val subtitleZh: String
) {
    ANALYST("NT", "Analysts", "分析家", "Strategic & Conceptual", "理性与战略"),
    DIPLOMAT("NF", "Diplomats", "外交家", "Empathetic & Idealistic", "共情与理想"),
    SENTINEL("SJ", "Sentinels", "守护者", "Steady & Structured", "稳重与秩序"),
    EXPLORER("SP", "Explorers", "探险家", "Adaptive & Spontaneous", "灵活与体验")
}

enum class MbtiDimension(
    val code: String,
    val leftLetter: Char,
    val rightLetter: Char,
    val leftEn: String,
    val rightEn: String,
    val leftZh: String,
    val rightZh: String
) {
    EI("EI", 'E', 'I', "Extraverted", "Introverted", "外向 E", "内向 I"),
    SN("SN", 'S', 'N', "Observant", "Intuitive", "实感 S", "直觉 N"),
    TF("TF", 'T', 'F', "Thinking", "Feeling", "思考 T", "情感 F"),
    JP("JP", 'J', 'P', "Judging", "Perceiving", "判断 J", "感知 P")
}

enum class TestLevel(
    val levelNumber: Int,
    val titleEn: String,
    val titleZh: String,
    val benchmarkEn: String,
    val benchmarkZh: String,
    val serverTotalQuestions: Int,
    val serverBreakdown: String,
    val estimatedMinutes: Int
) {
    QUICK(
        levelNumber = 1,
        titleEn = "Quick Scan",
        titleZh = "初级速测",
        benchmarkEn = "Industry Express",
        benchmarkZh = "行业速测版",
        serverTotalQuestions = 40,
        serverBreakdown = "EI:10 · SN:10 · TF:10 · JP:10",
        estimatedMinutes = 3
    ),
    STANDARD(
        levelNumber = 2,
        titleEn = "Standard",
        titleZh = "中级标准",
        benchmarkEn = "Form M · Step I",
        benchmarkZh = "MBTI Form M 国际标准",
        serverTotalQuestions = 93,
        serverBreakdown = "EI:23 · SN:23 · TF:23 · JP:24",
        estimatedMinutes = 6
    ),
    DEEP(
        levelNumber = 3,
        titleEn = "Deep Profile",
        titleZh = "高级深度",
        benchmarkEn = "Form Q · Step II",
        benchmarkZh = "MBTI Form Q 深度版",
        serverTotalQuestions = 144,
        serverBreakdown = "EI:36 · SN:36 · TF:36 · JP:36",
        estimatedMinutes = 10
    )
}

data class MbtiTypeProfile(
    val code: String,
    val temperament: Temperament,
    val nameEn: String,
    val nameZh: String,
    val taglineEn: String,
    val taglineZh: String,
    val descriptionEn: String,
    val descriptionZh: String,
    val cognitiveStack: List<String>,
    val strengthsEn: List<String>,
    val strengthsZh: List<String>,
    val blindSpotsEn: List<String>,
    val blindSpotsZh: List<String>,
    val careersEn: List<String>,
    val careersZh: List<String>,
    val idealMatches: List<String>
)

data class MbtiQuestion(
    val id: Int,
    val level: Int,
    val dimension: MbtiDimension,
    val promptEn: String,
    val promptZh: String,
    val optionLeftEn: String,
    val optionLeftZh: String,
    val optionRightEn: String,
    val optionRightZh: String
)

data class DimensionScore(
    val dimension: MbtiDimension,
    val leftPercent: Int, // e.g., E, S, T, J percentage (0..100)
    val dominantLetter: Char
)

data class CompatibilityReport(
    val typeA: MbtiTypeProfile,
    val typeB: MbtiTypeProfile,
    val overallScore: Int,
    val chemistryLabelEn: String,
    val chemistryLabelZh: String,
    val communicationScore: Int,
    val emotionalScore: Int,
    val teamworkScore: Int,
    val sharedStrengthsEn: List<String>,
    val sharedStrengthsZh: List<String>,
    val frictionPointsEn: List<String>,
    val frictionPointsZh: List<String>,
    val adviceEn: String,
    val adviceZh: String
)

enum class AuditSeverity(val labelEn: String, val labelZh: String) {
    CRITICAL("Critical", "严重"),
    WARNING("Warning", "警告"),
    HEALTHY("Verified", "已验证"),
    INFO("Note", "建议")
}

data class AuditFinding(
    val id: String,
    val severity: AuditSeverity,
    val categoryEn: String,
    val categoryZh: String,
    val titleEn: String,
    val titleZh: String,
    val sourceFile: String,
    val summaryEn: String,
    val summaryZh: String,
    val evidence: String,
    val remediationEn: String,
    val remediationZh: String,
    val fixCommand: String
)

data class TierBankMetric(
    val level: Int,
    val labelEn: String,
    val labelZh: String,
    val total: Int,
    val ei: Int,
    val sn: Int,
    val tf: Int,
    val jp: Int
)

data class StackModule(
    val layerEn: String,
    val layerZh: String,
    val detail: String,
    val sourceFile: String
)
