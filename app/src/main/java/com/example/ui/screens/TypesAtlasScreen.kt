package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.model.MbtiTypeProfile
import com.example.data.model.Temperament
import com.example.ui.components.EditorialCard
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.PillBadge
import com.example.ui.components.SelectablePill
import com.example.ui.components.temperamentColor

@Composable
fun TypesAtlasScreen(
    language: AppLanguage,
    allTypes: List<MbtiTypeProfile>,
    selectedTemperament: Temperament?,
    onFilterTemperament: (Temperament?) -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectType: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isZh = language == AppLanguage.ZH
    val filtered = if (selectedTemperament == null) allTypes
    else allTypes.filter { it.temperament == selectedTemperament }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isZh) "16 型人格图鉴" else "16 Types Atlas",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isZh) "四大气质群 · 认知功能栈全览" else "Four temperaments · Cognitive stacks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LanguageToggleChip(language = language, onToggle = onToggleLanguage)
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    SelectablePill(
                        label = if (isZh) "全部 16" else "All 16",
                        selected = selectedTemperament == null,
                        onClick = { onFilterTemperament(null) },
                        modifier = Modifier.testTag("filter_all")
                    )
                }
                items(Temperament.entries) { temp ->
                    SelectablePill(
                        label = if (isZh) "${temp.labelZh} ${temp.code}" else "${temp.labelEn} ${temp.code}",
                        selected = selectedTemperament == temp,
                        accentColor = temperamentColor(temp),
                        onClick = { onFilterTemperament(temp) },
                        modifier = Modifier.testTag("filter_${temp.code}")
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.code }) { type ->
                TypeGridCard(
                    type = type,
                    language = language,
                    onClick = { onSelectType(type.code) }
                )
            }
        }
    }
}

@Composable
private fun TypeGridCard(
    type: MbtiTypeProfile,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val isZh = language == AppLanguage.ZH
    val accent = temperamentColor(type.temperament)

    EditorialCard(
        onClick = onClick,
        borderColor = accent.copy(alpha = 0.25f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("type_card_${type.code}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillBadge(
                    text = type.temperament.code,
                    textColor = accent,
                    containerColor = accent.copy(alpha = 0.12f)
                )
                Text(
                    text = type.cognitiveStack.take(2).joinToString("·"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = type.code,
                style = MaterialTheme.typography.headlineLarge,
                color = accent
            )
            Text(
                text = if (isZh) type.nameZh else type.nameEn,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isZh) type.taglineZh else type.taglineEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2
            )
        }
    }
}

@Composable
fun TypeDetailScreen(
    type: MbtiTypeProfile,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onCompareWith: (codeA: String, codeB: String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isZh = language == AppLanguage.ZH
    val accent = temperamentColor(type.temperament)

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
                    modifier = Modifier.testTag("type_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
                Text(
                    text = if (isZh) "人格档案" else "Type Profile",
                    style = MaterialTheme.typography.titleMedium
                )
                LanguageToggleChip(language = language, onToggle = onToggleLanguage)
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = accent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PillBadge(
                        text = if (isZh) "${type.temperament.labelZh} · ${type.temperament.subtitleZh}" else "${type.temperament.labelEn} · ${type.temperament.subtitleEn}",
                        textColor = Color.White,
                        containerColor = Color.White.copy(alpha = 0.2f)
                    )
                    Text(
                        text = type.code,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )
                    Text(
                        text = if (isZh) type.nameZh else type.nameEn,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = if (isZh) type.taglineZh else type.taglineEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isZh) "认知功能栈" else "Cognitive Function Stack",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val roles = if (isZh) listOf("主导", "辅助", "第三", "劣势")
                        else listOf("Dom", "Aux", "Tert", "Inf")
                        type.cognitiveStack.forEachIndexed { i, fn ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent.copy(alpha = 0.1f))
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = fn,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                                Text(
                                    text = roles[i],
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isZh) type.descriptionZh else type.descriptionEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EditorialCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isZh) "核心优势" else "Strengths",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                        (if (isZh) type.strengthsZh else type.strengthsEn).forEach {
                            Text("• $it", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                EditorialCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isZh) "易踩盲区" else "Blind Spots",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        (if (isZh) type.blindSpotsZh else type.blindSpotsEn).forEach {
                            Text("• $it", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isZh) "高契合组合" else "Best Synergy Pairs",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        type.idealMatches.forEach { matchCode ->
                            Surface(
                                onClick = { onCompareWith(type.code, matchCode) },
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = matchCode,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accent
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.CompareArrows,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { onCompareWith(type.code, type.idealMatches.firstOrNull() ?: "ENFP") },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isZh) "对比 ${type.code} 的匹配契合度" else "Compare ${type.code} Compatibility")
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
