package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppLanguage
import com.example.ui.MainTab
import com.example.ui.MindLensViewModel
import com.example.ui.SubRoute
import com.example.ui.screens.AuditScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TypeDetailScreen
import com.example.ui.screens.TypesAtlasScreen
import com.example.ui.theme.MindLensTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MindLensTheme {
                MindLensApp()
            }
        }
    }
}

private data class NavItem(
    val tab: MainTab,
    val labelEn: String,
    val labelZh: String,
    val iconOutlined: ImageVector,
    val iconFilled: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItem(MainTab.STUDIO, "Studio", "测评", Icons.Outlined.Psychology, Icons.Filled.Psychology, "nav_studio"),
    NavItem(MainTab.TYPES, "Types", "图鉴", Icons.Outlined.GridView, Icons.Filled.GridView, "nav_types"),
    NavItem(MainTab.COMPARE, "Compare", "匹配", Icons.Outlined.CompareArrows, Icons.Filled.CompareArrows, "nav_compare"),
    NavItem(MainTab.AUDIT, "Audit", "诊断", Icons.Outlined.VerifiedUser, Icons.Filled.VerifiedUser, "nav_audit")
)

@Composable
private fun MindLensApp(viewModel: MindLensViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessions by viewModel.savedSessions.collectAsStateWithLifecycle()
    val resolvedIds by viewModel.resolvedFindingIds.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val (criticalCount, _) = remember { viewModel.auditCountSummary() }
    val unresolvedCritical = if (resolvedIds.contains("db_missing_email_col") && resolvedIds.contains("sec_hardcoded_secrets")) 0 else criticalCount

    val isSubRouteActive = uiState.subRoute != SubRoute.None
    val isZh = uiState.language == AppLanguage.ZH

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail && !isSubRouteActive) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    NavTabIcon(
                                        item = item,
                                        selected = selected,
                                        badgeCount = if (item.tab == MainTab.AUDIT) unresolvedCritical else 0
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isZh) item.labelZh else item.labelEn,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isSubRouteActive) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    NavTabIcon(
                                        item = item,
                                        selected = selected,
                                        badgeCount = if (item.tab == MainTab.AUDIT) unresolvedCritical else 0
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isZh) item.labelZh else item.labelEn,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                    ) {
                        when (val route = uiState.subRoute) {
                            is SubRoute.Quiz -> {
                                QuizScreen(
                                    quizState = uiState.quizState,
                                    language = uiState.language,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onSelectAnswer = viewModel::selectAnswer,
                                    onNext = viewModel::nextQuestionOrFinish,
                                    onBack = viewModel::previousQuestion
                                )
                            }
                            is SubRoute.Result -> {
                                ResultScreen(
                                    session = route.session,
                                    language = uiState.language,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onBack = viewModel::closeSubRoute,
                                    onCompareWithMatch = { a, b -> viewModel.openCompareWith(a, b) },
                                    onExploreType = { code -> viewModel.openTypeDetail(code) }
                                )
                            }
                            is SubRoute.TypeDetail -> {
                                TypeDetailScreen(
                                    type = viewModel.getTypeProfile(route.code),
                                    language = uiState.language,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onBack = viewModel::closeSubRoute,
                                    onCompareWith = { a, b -> viewModel.openCompareWith(a, b) }
                                )
                            }
                            SubRoute.None -> {
                                when (uiState.activeTab) {
                                    MainTab.STUDIO -> StudioScreen(
                                        language = uiState.language,
                                        sessions = sessions,
                                        criticalAuditCount = unresolvedCritical,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onStartLevel = viewModel::startQuiz,
                                        onOpenSession = viewModel::openSessionResult,
                                        onDeleteSession = viewModel::deleteSession,
                                        onJumpToAudit = { viewModel.selectTab(MainTab.AUDIT) }
                                    )
                                    MainTab.TYPES -> TypesAtlasScreen(
                                        language = uiState.language,
                                        allTypes = viewModel.allTypes,
                                        selectedTemperament = uiState.selectedTemperament,
                                        onFilterTemperament = viewModel::filterTemperament,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onSelectType = viewModel::openTypeDetail
                                    )
                                    MainTab.COMPARE -> {
                                        val report = remember(uiState.compareCodeA, uiState.compareCodeB) {
                                            viewModel.computeComparison(uiState.compareCodeA, uiState.compareCodeB)
                                        }
                                        CompareScreen(
                                            language = uiState.language,
                                            allTypes = viewModel.allTypes,
                                            report = report,
                                            onToggleLanguage = viewModel::toggleLanguage,
                                            onSelectCodeA = viewModel::setCompareTypeA,
                                            onSelectCodeB = viewModel::setCompareTypeB
                                        )
                                    }
                                    MainTab.AUDIT -> AuditScreen(
                                        language = uiState.language,
                                        expandedIds = uiState.expandedFindingIds,
                                        resolvedIds = resolvedIds,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onToggleExpanded = viewModel::toggleFindingExpanded,
                                        onToggleResolved = viewModel::toggleFindingResolved,
                                        onShowMessage = { msg ->
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(msg)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(
    item: NavItem,
    selected: Boolean,
    badgeCount: Int
) {
    val icon = if (selected) item.iconFilled else item.iconOutlined
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = MaterialTheme.colorScheme.error) {
                    Text("$badgeCount")
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = item.labelEn)
        }
    } else {
        Icon(imageVector = icon, contentDescription = item.labelEn)
    }
}
