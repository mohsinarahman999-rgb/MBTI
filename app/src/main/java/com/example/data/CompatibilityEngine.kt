package com.example.data

import com.example.data.model.CompatibilityReport
import com.example.data.model.MbtiTypeProfile

object CompatibilityEngine {
    fun analyze(a: MbtiTypeProfile, b: MbtiTypeProfile): CompatibilityReport {
        val codeA = a.code
        val codeB = b.code

        val sameEI = codeA[0] == codeB[0]
        val sameSN = codeA[1] == codeB[1]
        val sameTF = codeA[2] == codeB[2]
        val sameJP = codeA[3] == codeB[3]

        val isGoldenMatch = b.code in a.idealMatches || a.code in b.idealMatches

        // Balanced MBTI cognitive synergy heuristic
        var overall = 64
        if (sameSN) overall += 12 else overall -= 2
        if (!sameEI) overall += 8 else overall += 4
        if (!sameTF) overall += 7 else overall += 5
        if (!sameJP) overall += 5 else overall += 6
        if (isGoldenMatch) overall += 11
        if (codeA == codeB) overall = 82
        overall = overall.coerceIn(58, 97)

        val communication = (68 + (if (sameSN) 18 else -6) + (if (sameEI) 4 else 6) + (if (sameTF) 4 else 0)).coerceIn(55, 98)
        val emotional = (64 + (if (sameTF) 14 else 6) + (if (sameSN) 10 else 0) + (if (isGoldenMatch) 8 else 0)).coerceIn(56, 97)
        val teamwork = (66 + (if (!sameJP) 10 else 8) + (if (!sameTF) 12 else 4) + (if (!sameEI) 8 else 2)).coerceIn(58, 98)

        val (labelEn, labelZh) = when {
            overall >= 90 -> "Rare Resonance" to "灵魂共振"
            overall >= 82 -> "Natural Synergy" to "高度契合"
            overall >= 74 -> "Growth Allies" to "互补拍档"
            else -> "Deliberate Bridge" to "磨合共进"
        }

        val sharedEn = buildList {
            if (sameSN) add("Shared mental lens (${codeA[1]}) makes ideas click effortlessly.")
            else add("Balancing grounded facts with big-picture imagination.")
            if (sameTF) add("Natural agreement on how tough choices should be weighed.")
            else add("One anchors clarity while the other protects human warmth.")
            if (sameJP) add("Aligned tempo around plans, deadlines, and daily closure.")
            else add("Flexible spontaneity paired with dependable structure.")
        }
        val sharedZh = buildList {
            if (sameSN) add("同频的感知方式（${codeA[1]}），让沟通往往一点就透。")
            else add("兼顾现实细节与宏观远景，彼此拓宽认知边界。")
            if (sameTF) add("面对关键抉择时，两人的判断准绳高度一致。")
            else add("理性拆解与情感温度互补，决策更全面。")
            if (sameJP) add("对节奏、规划与收尾方式有天然默契。")
            else add("秩序推进与灵活应变互补，兼顾效率与惊喜。")
        }

        val frictionEn = buildList {
            if (!sameEI) add("Energy recovery mismatch: honor solo quiet vs. social recharge.")
            if (!sameSN) add("Abstract metaphors may feel vague to a detail-first partner.")
            if (!sameTF) add("Direct problem-solving can sound cold during emotional vents.")
            if (!sameJP) add("Open-ended plans can trigger urgency for the structured partner.")
            if (codeA == codeB) add("Shared blind spots can go unchallenged without outside checks.")
        }.ifEmpty { listOf("Small habit gaps are best surfaced early with calm curiosity.") }

        val frictionZh = buildList {
            if (!sameEI) add("充电节奏不同：尊重一方独处放空与另一方社交回血。")
            if (!sameSN) add("宏大构想在偏实感一方看来可能略显抽象，宜举例说明。")
            if (!sameTF) add("倾诉情绪时，过早给方案可能会显得不够体贴。")
            if (!sameJP) add("临时变更计划容易让重规划的一方感到不安。")
            if (codeA == codeB) add("性格相似也意味着共同盲区容易被忽视。")
        }.ifEmpty { listOf("细微习惯差异适合在轻松沟通中提前对齐。") }

        val adviceEn = when {
            !sameSN && !sameTF -> "Lead with concrete outcomes when discussing ideas, and pause to ask whether your partner wants comfort or solutions first."
            !sameEI -> "Schedule both shared adventures and protected solo recharge time without taking either personally."
            !sameJP -> "Agree on the non-negotiable anchor points, then leave open pockets of spontaneous breathing room."
            else -> "Keep naming assumptions aloud — high harmony feels effortless until stress amplifies subtle blind spots."
        }
        val adviceZh = when {
            !sameSN && !sameTF -> "讨论想法时多配具体例子；面对情绪倾诉时，先问对方想要安慰还是建议。"
            !sameEI -> "为彼此预留“共同互动”与“各自独处”的边界，不把安静误读为冷淡。"
            !sameJP -> "只锁定核心关键节点，其余时间保留弹性空间，让双方都感到舒服。"
            else -> "即使默契很高，也要把期待明明白白说出来，避免压力放大细微盲区。"
        }

        return CompatibilityReport(
            typeA = a,
            typeB = b,
            overallScore = overall,
            chemistryLabelEn = labelEn,
            chemistryLabelZh = labelZh,
            communicationScore = communication,
            emotionalScore = emotional,
            teamworkScore = teamwork,
            sharedStrengthsEn = sharedEn,
            sharedStrengthsZh = sharedZh,
            frictionPointsEn = frictionEn,
            frictionPointsZh = frictionZh,
            adviceEn = adviceEn,
            adviceZh = adviceZh
        )
    }
}
