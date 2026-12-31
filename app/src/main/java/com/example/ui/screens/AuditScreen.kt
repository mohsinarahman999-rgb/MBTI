package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProjectAuditData
import com.example.data.model.AppLanguage
import com.example.data.model.AuditFinding
import com.example.data.model.AuditSeverity
import com.example.data.model.TierBankMetric
import com.example.ui.components.EditorialCard
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.severityColors
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityHealthy
import com.example.ui.theme.SeverityWarning

@Composable
fun AuditScreen(
    language: AppLanguage,
    expandedIds: Set<String>,
    resolvedIds: Set<String>,
    onToggleLanguage: () -> Unit,
    onToggleExpanded: (String) -> Unit,
    onToggleResolved: (String, Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isZh = language == AppLanguage.ZH
    val context = LocalContext.current
    val findings = ProjectAuditData.findings
    val resolvedCount = findings.count { it.id in resolvedIds }
    val criticalCount = findings.count { it.severity == AuditSeverity.CRITICAL }
    val warningCount = findings.count { it.severity == AuditSeverity.WARNING }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isZh) "项目诊断报告" else "Project Audit",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isZh) "基于你上传的 9 份 mbti-h5 配置文件" else "Analysis of 9 uploaded mbti-h5 files",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LanguageToggleChip(language = language, onToggle = onToggleLanguage)
            }
        }

        // KPI Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuditStatTile(
                    value = "$criticalCount",
                    label = if (isZh) "严重" else "Critical",
                    accent = SeverityCritical,
                    modifier = Modifier.weight(1f)
                )
                AuditStatTile(
                    value = "$warningCount",
                    label = if (isZh) "警告" else "Warnings",
                    accent = SeverityWarning,
                    modifier = Modifier.weight(1f)
                )
                AuditStatTile(
                    value = "277",
                    label = if (isZh) "已导入题目" else "Questions",
                    accent = SeverityHealthy,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Remediation Progress Card
        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isZh) "修复清单进度" else "Remediation Checklist",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "$resolvedCount / ${findings.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { resolvedCount.toFloat() / findings.size.coerceAtLeast(1) },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = if (isZh) "勾选进度自动保存在本机，方便逐项上线排查。" else "Progress saves locally as you resolve each item on your server.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Findings List
        item {
            SectionHeader(
                title = if (isZh) "发现与修复建议" else "Findings & Fixes",
                subtitle = if (isZh) "点击展开日志证据与修复命令" else "Tap any card for log evidence & commands"
            )
        }

        items(findings, key = { it.id }) { finding ->
            val isExpanded = finding.id in expandedIds
            val isResolved = finding.id in resolvedIds
            AuditFindingCard(
                finding = finding,
                language = language,
                expanded = isExpanded,
                resolved = isResolved,
                onToggleExpand = { onToggleExpanded(finding.id) },
                onToggleResolved = { onToggleResolved(finding.id, isResolved) },
                onCopyFix = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("fix_cmd", finding.fixCommand))
                    onShowMessage(if (isZh) "已复制修复命令" else "Remediation command copied")
                }
            )
        }

        // Question Bank Distribution Card
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(
                title = if (isZh) "277 题库分布核验" else "Verified 277-Question Bank",
                subtitle = if (isZh) "源自 deploy_log_tail 与 task_plan.md" else "From deploy log & task_plan.md"
            )
        }

        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProjectAuditData.questionBankMetrics.forEach { tier ->
                        TierDistributionRow(tier = tier, isZh = isZh)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LegendChip("EI", Color(0xFF1F5E5B))
                        LegendChip("SN", Color(0xFFC26243))
                        LegendChip("TF", Color(0xFF3F517D))
                        LegendChip("JP", Color(0xFF9A6B2F))
                    }
                }
            }
        }

        // Architecture Inventory
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(
                title = if (isZh) "系统架构清单" else "Architecture Inventory",
                subtitle = if (isZh) "从部署日志与 README 识别出的模块" else "Modules identified across uploaded files"
            )
        }

        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    ProjectAuditData.stackModules.forEachIndexed { index, mod ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Layers,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isZh) mod.layerZh else mod.layerEn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = mod.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = mod.sourceFile,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                )
                            }
                        }
                        if (index < ProjectAuditData.stackModules.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun AuditStatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    EditorialCard(
        borderColor = accent.copy(alpha = 0.25f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AuditFindingCard(
    finding: AuditFinding,
    language: AppLanguage,
    expanded: Boolean,
    resolved: Boolean,
    onToggleExpand: () -> Unit,
    onToggleResolved: () -> Unit,
    onCopyFix: () -> Unit
) {
    val isZh = language == AppLanguage.ZH
    val (fg, bg) = severityColors(finding.severity)

    EditorialCard(
        borderColor = if (resolved) MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        else fg.copy(alpha = 0.35f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_finding_${finding.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(start = 6.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleResolved,
                    modifier = Modifier.testTag("audit_check_${finding.id}")
                ) {
                    Icon(
                        imageVector = if (resolved) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = stringResource(R.string.cd_toggle_check),
                        tint = if (resolved) SeverityHealthy else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillBadge(
                            text = if (isZh) finding.severity.labelZh else finding.severity.labelEn,
                            textColor = fg,
                            containerColor = bg
                        )
                        Text(
                            text = if (isZh) finding.categoryZh else finding.categoryEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (isZh) finding.titleZh else finding.titleEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (resolved) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = finding.sourceFile,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Text(
                        text = if (isZh) finding.summaryZh else finding.summaryEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1D2221),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = finding.evidence,
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE7EAE8),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        text = (if (isZh) "建议操作：" else "Recommended fix: ") +
                            (if (isZh) finding.remediationZh else finding.remediationEn),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = finding.fixCommand,
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onCopyFix,
                                modifier = Modifier.testTag("copy_fix_${finding.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy_fix),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TierDistributionRow(
    tier: TierBankMetric,
    isZh: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isZh) "${tier.labelZh} (L${tier.level})" else tier.labelEn,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = "${tier.total} Q  (EI:${tier.ei} SN:${tier.sn} TF:${tier.tf} JP:${tier.jp})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(Modifier.weight(tier.ei.toFloat()).height(10.dp).background(Color(0xFF1F5E5B)))
            Box(Modifier.weight(tier.sn.toFloat()).height(10.dp).background(Color(0xFFC26243)))
            Box(Modifier.weight(tier.tf.toFloat()).height(10.dp).background(Color(0xFF3F517D)))
            Box(Modifier.weight(tier.jp.toFloat()).height(10.dp).background(Color(0xFF9A6B2F)))
        }
    }
}

@Composable
private fun LegendChip(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
