package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MbtiTypesData
import com.example.data.local.TestSessionEntity
import com.example.data.model.AppLanguage
import com.example.data.model.TestLevel
import com.example.ui.components.EditorialCard
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.temperamentColor
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityCriticalContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudioScreen(
    language: AppLanguage,
    sessions: List<TestSessionEntity>,
    criticalAuditCount: Int,
    onToggleLanguage: () -> Unit,
    onStartLevel: (TestLevel) -> Unit,
    onOpenSession: (TestSessionEntity) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onJumpToAudit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isZh = language == AppLanguage.ZH
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_mindlens)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isZh) "MindLens 性格图谱" else "MindLens",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isZh) "双语 MBTI 测评与 mbti-h5 诊断工作室" else "MBTI Studio · mbti-h5 Analysis",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LanguageToggleChip(language = language, onToggle = onToggleLanguage)
            }
        }

        // Hero Banner Card with generated editorial artwork
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_hero_mindlens,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to Color(0xF5FAF7F2),
                                    0.58f to Color(0xC8FAF7F2),
                                    1f to Color(0x22FAF7F2)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.68f)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PillBadge(
                            text = if (isZh) "3 级国际标准" else "3-TIER BENCHMARK",
                            textColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                        Text(
                            text = if (isZh) "看清你的认知\n底层与天赋" else "Map how you\nperceive & decide",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color(0xFF1C1B19)
                        )
                        Text(
                            text = if (isZh) "对接 277 题库结构 · 离线即测" else "Aligned to 277-item bank · Offline ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4C4841)
                        )
                    }
                }
            }
        }

        // Critical Deploy Audit Banner linking straight to Audit tab
        if (criticalAuditCount > 0) {
            item {
                EditorialCard(
                    containerColor = SeverityCriticalContainer,
                    borderColor = SeverityCritical.copy(alpha = 0.35f),
                    onClick = onJumpToAudit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deploy_alert_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SeverityCritical.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = SeverityCritical,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isZh) "部署日志发现 $criticalAuditCount 项严重问题" else "$criticalAuditCount critical issues in mbti-h5 audit",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SeverityCritical
                            )
                            Text(
                                text = if (isZh) "MySQL 缺失 users.email 字段 · 点击查看修复" else "Unknown column 'users.email' · Tap to inspect fix",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF5A2622)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = SeverityCritical,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Assessment Tiers Section
        item {
            SectionHeader(
                title = if (isZh) "选择测评难度" else "Choose Assessment Tier",
                subtitle = if (isZh) "严格对标 task_plan.md 中 EI / SN / TF / JP 配比" else "Structured after your task_plan.md benchmarks"
            )
        }

        items(TestLevel.entries) { level ->
            LevelSelectionCard(
                level = level,
                language = language,
                onStart = { onStartLevel(level) }
            )
        }

        // Saved History Section
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(
                title = if (isZh) "历史测评记录" else "Saved Sessions",
                subtitle = if (isZh) "本地安全存储 · 点击回看四维图谱" else "Stored offline on device · Tap to revisit"
            )
        }

        if (sessions.isEmpty()) {
            item {
                EditorialCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = if (isZh) "暂无测评记录" else "No saved results yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isZh) "完成任意难度测评后，你的四维百分比与认知栈会自动保存在这里。" else "Complete any tier above to record your type profile and dimension percentages.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(sessions, key = { it.id }) { session ->
                SessionHistoryCard(
                    session = session,
                    language = language,
                    onClick = { onOpenSession(session) },
                    onDelete = { onDeleteSession(session.id) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun LevelSelectionCard(
    level: TestLevel,
    language: AppLanguage,
    onStart: () -> Unit
) {
    val isZh = language == AppLanguage.ZH
    val (accent, container, icon) = when (level) {
        TestLevel.QUICK -> Triple(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer,
            Icons.Outlined.Speed
        )
        TestLevel.STANDARD -> Triple(
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.secondaryContainer,
            Icons.Outlined.Timeline
        )
        TestLevel.DEEP -> Triple(
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.tertiaryContainer,
            Icons.Outlined.Psychology
        )
    }

    val previewCount = when (level) {
        TestLevel.QUICK -> 12
        TestLevel.STANDARD -> 20
        TestLevel.DEEP -> 28
    }

    EditorialCard(
        onClick = onStart,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("start_level_${level.levelNumber}_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isZh) level.titleZh else level.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    PillBadge(
                        text = "L${level.levelNumber} · $previewCount Q",
                        textColor = accent,
                        containerColor = container
                    )
                }
                Text(
                    text = if (isZh) {
                        "${level.benchmarkZh} · 服务端满库 ${level.serverTotalQuestions} 题"
                    } else {
                        "${level.benchmarkEn} · Server bank: ${level.serverTotalQuestions} Q"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isZh) "约 ${level.estimatedMinutes} 分钟  ·  ${level.serverBreakdown}" else "~${level.estimatedMinutes} min  ·  ${level.serverBreakdown}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SessionHistoryCard(
    session: TestSessionEntity,
    language: AppLanguage,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val isZh = language == AppLanguage.ZH
    val profile = remember(session.mbtiCode) { MbtiTypesData.findByCode(session.mbtiCode) }
    val color = temperamentColor(profile.temperament)
    val dateLabel = remember(session.timestamp) {
        SimpleDateFormat("MMM d · HH:mm", Locale.getDefault()).format(Date(session.timestamp))
    }

    EditorialCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("session_card_${session.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile.code,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = color
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isZh) "${profile.nameZh} · Level ${session.levelNumber}" else "${profile.nameEn} · Level ${session.levelNumber}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$dateLabel  ·  ${session.answeredCount} Q",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_session_${session.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_session),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
