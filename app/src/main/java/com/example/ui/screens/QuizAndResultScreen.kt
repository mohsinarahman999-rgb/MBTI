package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MbtiTypesData
import com.example.data.local.TestSessionEntity
import com.example.data.model.AppLanguage
import com.example.data.model.MbtiDimension
import com.example.ui.QuizState
import com.example.ui.components.DimensionSpectrumBar
import com.example.ui.components.EditorialCard
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.PillBadge
import com.example.ui.components.temperamentColor

@Composable
fun QuizScreen(
    quizState: QuizState,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onSelectAnswer: (questionId: Int, value: Int) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isZh = language == AppLanguage.ZH
    val question = quizState.currentQuestion ?: return
    val selectedValue = quizState.answers[question.id]
    val animatedProgress by animateFloatAsState(
        targetValue = quizState.progress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "quiz_progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("quiz_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back)
                )
            }
            Text(
                text = "${quizState.currentIndex + 1} / ${quizState.questions.size}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            LanguageToggleChip(language = language, onToggle = onToggleLanguage)
        }

        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )

        Spacer(Modifier.height(20.dp))

        AnimatedContent(
            targetState = question,
            modifier = Modifier.weight(1f),
            label = "question_transition"
        ) { q ->
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillBadge(
                        text = "L${quizState.level.levelNumber}",
                        textColor = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                    PillBadge(
                        text = "${q.dimension.code} · ${if (isZh) q.dimension.leftZh else q.dimension.leftEn} vs ${if (isZh) q.dimension.rightZh else q.dimension.rightEn}",
                        textColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                }

                Text(
                    text = if (isZh) q.promptZh else q.promptEn,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Option A & Option B cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PoleOptionCard(
                        badge = q.dimension.leftLetter.toString(),
                        text = if (isZh) q.optionLeftZh else q.optionLeftEn,
                        active = (selectedValue ?: 0) < 0,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onSelectAnswer(q.id, -2) },
                        modifier = Modifier.weight(1f)
                    )
                    PoleOptionCard(
                        badge = q.dimension.rightLetter.toString(),
                        text = if (isZh) q.optionRightZh else q.optionRightEn,
                        active = (selectedValue ?: 0) > 0,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = { onSelectAnswer(q.id, 2) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // 5-Point Spectrum Selector
                EditorialCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isZh) "滑动选择你的倾向强度" else "Select your natural leaning",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(-2, -1, 0, 1, 2).forEach { value ->
                                val isSelected = selectedValue == value
                                val dotColor = when {
                                    value < 0 -> MaterialTheme.colorScheme.primary
                                    value > 0 -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                                val circleSize = when (kotlin.math.abs(value)) {
                                    2 -> 42.dp
                                    1 -> 34.dp
                                    else -> 28.dp
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable { onSelectAnswer(q.id, value) }
                                        .testTag("answer_dot_$value")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(circleSize)
                                            .clip(CircleShape)
                                            .background(if (isSelected) dotColor else Color.Transparent)
                                            .then(
                                                if (!isSelected) {
                                                    Modifier.background(dotColor.copy(alpha = 0.14f))
                                                } else Modifier
                                            )
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isZh) "非常偏 ${q.dimension.leftLetter}" else "Strong ${q.dimension.leftLetter}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isZh) "中立" else "Balanced",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isZh) "非常偏 ${q.dimension.rightLetter}" else "Strong ${q.dimension.rightLetter}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        // Bottom CTA
        Button(
            onClick = onNext,
            enabled = selectedValue != null,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("quiz_next_button")
        ) {
            Text(
                text = when {
                    quizState.isLastQuestion && isZh -> "生成性格报告"
                    quizState.isLastQuestion -> "Reveal My Type"
                    isZh -> "下一题"
                    else -> "Continue"
                },
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = if (quizState.isLastQuestion) Icons.Outlined.AutoAwesome else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun PoleOptionCard(
    badge: String,
    text: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (active) accent.copy(alpha = 0.11f) else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (active) 2.dp else 1.dp,
            color = if (active) accent else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (active) accent else MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ResultScreen(
    session: TestSessionEntity,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onCompareWithMatch: (codeA: String, codeB: String) -> Unit,
    onExploreType: (code: String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isZh = language == AppLanguage.ZH
    val profile = remember(session.mbtiCode) { MbtiTypesData.findByCode(session.mbtiCode) }
    val accent = temperamentColor(profile.temperament)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("result_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
                Text(
                    text = if (isZh) "性格测评报告" else "Personality Report",
                    style = MaterialTheme.typography.titleMedium
                )
                LanguageToggleChip(language = language, onToggle = onToggleLanguage)
            }
        }

        // Dramatic Editorial Type Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = accent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillBadge(
                            text = if (isZh) "${profile.temperament.labelZh} · ${profile.temperament.code}" else "${profile.temperament.labelEn} · ${profile.temperament.code}",
                            textColor = Color.White,
                            containerColor = Color.White.copy(alpha = 0.2f)
                        )
                        Text(
                            text = "L${session.levelNumber} · ${session.answeredCount} Q",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Text(
                        text = profile.code,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )
                    Text(
                        text = if (isZh) profile.nameZh else profile.nameEn,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White.copy(alpha = 0.95f)
                    )
                    Text(
                        text = if (isZh) profile.taglineZh else profile.taglineEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        profile.cognitiveStack.forEachIndexed { idx, fn ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "${idx + 1}. $fn",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Four-Dimension Spectrum Card
        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (isZh) "四维倾向分布" else "Dimension Spectrum",
                        style = MaterialTheme.typography.titleMedium
                    )
                    DimensionSpectrumBar(MbtiDimension.EI, session.ePercent, language, accent)
                    DimensionSpectrumBar(MbtiDimension.SN, session.sPercent, language, accent)
                    DimensionSpectrumBar(MbtiDimension.TF, session.tPercent, language, accent)
                    DimensionSpectrumBar(MbtiDimension.JP, session.jPercent, language, accent)
                }
            }
        }

        // Summary Description
        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isZh) "核心画像" else "Profile Portrait",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isZh) profile.descriptionZh else profile.descriptionEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Strengths & Growth Edges
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EditorialCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isZh) "优势" else "Strengths",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        (if (isZh) profile.strengthsZh else profile.strengthsEn).forEach {
                            Text(
                                text = "• $it",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                EditorialCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isZh) "成长盲区" else "Growth Edges",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        (if (isZh) profile.blindSpotsZh else profile.blindSpotsEn).forEach {
                            Text(
                                text = "• $it",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Careers & Ideal Matches
        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WorkOutline,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isZh) "适配方向" else "Thriving Paths",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (if (isZh) profile.careersZh else profile.careersEn).forEach { career ->
                            PillBadge(
                                text = career,
                                textColor = accent,
                                containerColor = accent.copy(alpha = 0.12f)
                            )
                        }
                    }
                }
            }
        }

        // Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onExploreType(profile.code) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(if (isZh) "档案详情" else "Full Atlas")
                }
                Button(
                    onClick = {
                        onCompareWithMatch(
                            profile.code,
                            profile.idealMatches.firstOrNull() ?: "ENFP"
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("result_compare_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CompareArrows,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isZh) "双人匹配" else "Compare")
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
