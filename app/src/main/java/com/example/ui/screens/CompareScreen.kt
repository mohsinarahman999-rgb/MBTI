package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.CompatibilityReport
import com.example.data.model.MbtiTypeProfile
import com.example.ui.components.EditorialCard
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.PillBadge
import com.example.ui.components.temperamentColor

@Composable
fun CompareScreen(
    language: AppLanguage,
    allTypes: List<MbtiTypeProfile>,
    report: CompatibilityReport,
    onToggleLanguage: () -> Unit,
    onSelectCodeA: (String) -> Unit,
    onSelectCodeB: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isZh = language == AppLanguage.ZH
    var pickingSlot by remember { mutableStateOf<Int?>(null) }

    val colorA = temperamentColor(report.typeA.temperament)
    val colorB = temperamentColor(report.typeB.temperament)
    val sweepFraction by animateFloatAsState(
        targetValue = report.overallScore / 100f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "compare_score"
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_compare_banner)
    } else null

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
                        text = if (isZh) "双人契合度分析" else "Compatibility",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isZh) "对应后端 compare_service.py 模型" else "Cognitive synergy & friction map",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LanguageToggleChip(language = language, onToggle = onToggleLanguage)
            }
        }

        // Visual overlapping glass lenses banner + pickers
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_compare_banner,
                        contentDescription = stringResource(R.string.cd_compare_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color(0x66FAF7F2),
                                    1f to Color(0xCCFAF7F2)
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TypePickerPill(
                            profile = report.typeA,
                            color = colorA,
                            isZh = isZh,
                            onClick = { pickingSlot = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("compare_pick_a")
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 10.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.9f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CompareArrows,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        TypePickerPill(
                            profile = report.typeB,
                            color = colorB,
                            isZh = isZh,
                            onClick = { pickingSlot = 2 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("compare_pick_b")
                        )
                    }
                }
            }
        }

        // Harmony Score Ring Card
        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 11.dp.toPx()
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(colorA, colorB, colorA)),
                                startAngle = -90f,
                                sweepAngle = 360f * sweepFraction,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${report.overallScore}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PillBadge(
                            text = if (isZh) report.chemistryLabelZh else report.chemistryLabelEn,
                            textColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                        SubScoreRow(
                            label = if (isZh) "沟通同频" else "Communication",
                            score = report.communicationScore,
                            color = colorA
                        )
                        SubScoreRow(
                            label = if (isZh) "情感共振" else "Emotional",
                            score = report.emotionalScore,
                            color = colorB
                        )
                        SubScoreRow(
                            label = if (isZh) "协作互补" else "Teamwork",
                            score = report.teamworkScore,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Strengths
        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isZh) "关系亮点" else "Shared Synergy",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    (if (isZh) report.sharedStrengthsZh else report.sharedStrengthsEn).forEach {
                        Text(
                            text = "• $it",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Friction
        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isZh) "潜在摩擦" else "Watch Outs",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    (if (isZh) report.frictionPointsZh else report.frictionPointsEn).forEach {
                        Text(
                            text = "• $it",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Advice
        item {
            EditorialCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isZh) "相处建议" else "Practical Guidance",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isZh) report.adviceZh else report.adviceEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (pickingSlot != null) {
        val currentCode = if (pickingSlot == 1) report.typeA.code else report.typeB.code
        AlertDialog(
            onDismissRequest = { pickingSlot = null },
            title = {
                Text(
                    text = if (isZh) "选择人格类型 ${if (pickingSlot == 1) "A" else "B"}" else "Select Type ${if (pickingSlot == 1) "A" else "B"}"
                )
            },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(230.dp)
                ) {
                    items(allTypes, key = { it.code }) { type ->
                        val c = temperamentColor(type.temperament)
                        val selected = type.code == currentCode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) c else c.copy(alpha = 0.1f),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable {
                                    if (pickingSlot == 1) onSelectCodeA(type.code)
                                    else onSelectCodeB(type.code)
                                    pickingSlot = null
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = type.code,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else c
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingSlot = null }) {
                    Text(if (isZh) "关闭" else "Close")
                }
            }
        )
    }
}

@Composable
private fun TypePickerPill(
    profile: MbtiTypeProfile,
    color: Color,
    isZh: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, color),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = profile.code,
                style = MaterialTheme.typography.headlineMedium,
                color = color
            )
            Text(
                text = if (isZh) profile.nameZh else profile.nameEn,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF47443E)
            )
            Text(
                text = if (isZh) "点击切换" else "Tap to change",
                style = MaterialTheme.typography.labelSmall,
                color = color.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun SubScoreRow(
    label: String,
    score: Int,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$score%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { score / 100f },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )
    }
}
