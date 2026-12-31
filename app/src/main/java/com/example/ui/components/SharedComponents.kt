package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AuditSeverity
import com.example.data.model.MbtiDimension
import com.example.data.model.Temperament
import com.example.ui.theme.AnalystColor
import com.example.ui.theme.DiplomatColor
import com.example.ui.theme.ExplorerColor
import com.example.ui.theme.SentinelColor
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityCriticalContainer
import com.example.ui.theme.SeverityHealthy
import com.example.ui.theme.SeverityHealthyContainer
import com.example.ui.theme.SeverityInfo
import com.example.ui.theme.SeverityInfoContainer
import com.example.ui.theme.SeverityWarning
import com.example.ui.theme.SeverityWarningContainer

fun temperamentColor(temperament: Temperament): Color = when (temperament) {
    Temperament.ANALYST -> AnalystColor
    Temperament.DIPLOMAT -> DiplomatColor
    Temperament.SENTINEL -> SentinelColor
    Temperament.EXPLORER -> ExplorerColor
}

fun severityColors(severity: AuditSeverity): Pair<Color, Color> = when (severity) {
    AuditSeverity.CRITICAL -> SeverityCritical to SeverityCriticalContainer
    AuditSeverity.WARNING -> SeverityWarning to SeverityWarningContainer
    AuditSeverity.HEALTHY -> SeverityHealthy to SeverityHealthyContainer
    AuditSeverity.INFO -> SeverityInfo to SeverityInfoContainer
}

@Composable
fun LanguageToggleChip(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onToggle,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("language_toggle_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Translate,
                contentDescription = stringResource(R.string.cd_language_toggle),
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (language == AppLanguage.EN) "EN / 中" else "中 / EN",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 1.dp,
            modifier = modifier
        ) {
            content()
        }
    } else {
        Surface(
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 1.dp,
            modifier = modifier
        ) {
            content()
        }
    }
}

@Composable
fun DimensionSpectrumBar(
    dimension: MbtiDimension,
    leftPercent: Int,
    language: AppLanguage,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val rightPercent = 100 - leftPercent
    val leftWins = leftPercent >= 50
    val leftLabel = if (language == AppLanguage.EN) dimension.leftEn else dimension.leftZh
    val rightLabel = if (language == AppLanguage.EN) dimension.rightEn else dimension.rightZh

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$leftLabel  $leftPercent%",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (leftWins) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (leftWins) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$rightPercent%  $rightLabel",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (!leftWins) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (!leftWins) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            val fraction = (leftPercent.coerceIn(5, 95)) / 100f
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (leftWins) fraction else (1f - fraction))
                    .height(10.dp)
                    .align(if (leftWins) Alignment.CenterStart else Alignment.CenterEnd)
                    .clip(CircleShape)
                    .background(accentColor)
            )
        }
    }
}

@Composable
fun PillBadge(
    text: String,
    textColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun SelectablePill(
    label: String,
    selected: Boolean,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = if (selected) accentColor else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            1.dp,
            if (selected) accentColor else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
