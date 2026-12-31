package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MindLensRepository
import com.example.data.ProjectAuditData
import com.example.data.local.MindLensDatabase
import com.example.data.local.TestSessionEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CompatibilityReport
import com.example.data.model.MbtiQuestion
import com.example.data.model.MbtiTypeProfile
import com.example.data.model.Temperament
import com.example.data.model.TestLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    STUDIO, TYPES, COMPARE, AUDIT
}

sealed interface SubRoute {
    data object None : SubRoute
    data class Quiz(val level: TestLevel) : SubRoute
    data class Result(val session: TestSessionEntity) : SubRoute
    data class TypeDetail(val code: String) : SubRoute
}

data class QuizState(
    val level: TestLevel = TestLevel.QUICK,
    val questions: List<MbtiQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val answers: Map<Int, Int> = emptyMap()
) {
    val currentQuestion: MbtiQuestion? get() = questions.getOrNull(currentIndex)
    val isLastQuestion: Boolean get() = questions.isNotEmpty() && currentIndex == questions.lastIndex
    val progress: Float get() = if (questions.isEmpty()) 0f else (currentIndex + 1).toFloat() / questions.size
}

data class MindLensUiState(
    val language: AppLanguage = AppLanguage.EN,
    val activeTab: MainTab = MainTab.STUDIO,
    val subRoute: SubRoute = SubRoute.None,
    val quizState: QuizState = QuizState(),
    val selectedTemperament: Temperament? = null,
    val compareCodeA: String = "INFJ",
    val compareCodeB: String = "ENTP",
    val expandedFindingIds: Set<String> = setOf("db_missing_email_col")
)

class MindLensViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MindLensRepository(
        MindLensDatabase.getInstance(application).mindLensDao()
    )

    private val _uiState = MutableStateFlow(MindLensUiState())
    val uiState: StateFlow<MindLensUiState> = _uiState.asStateFlow()

    val savedSessions: StateFlow<List<TestSessionEntity>> = repository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val resolvedFindingIds: StateFlow<Set<String>> = repository.resolvedFindingIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allTypes: List<MbtiTypeProfile> = repository.allTypes

    fun getTypeProfile(code: String): MbtiTypeProfile = repository.getType(code)

    fun computeComparison(codeA: String, codeB: String): CompatibilityReport =
        repository.compare(codeA, codeB)

    fun toggleLanguage() {
        _uiState.update { state ->
            state.copy(language = if (state.language == AppLanguage.EN) AppLanguage.ZH else AppLanguage.EN)
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab, subRoute = SubRoute.None) }
    }

    fun startQuiz(level: TestLevel) {
        val qs = repository.getQuestions(level)
        _uiState.update {
            it.copy(
                subRoute = SubRoute.Quiz(level),
                quizState = QuizState(level = level, questions = qs, currentIndex = 0, answers = emptyMap())
            )
        }
    }

    fun selectAnswer(questionId: Int, value: Int) {
        _uiState.update { state ->
            val updated = state.quizState.answers + (questionId to value)
            state.copy(quizState = state.quizState.copy(answers = updated))
        }
    }

    fun nextQuestionOrFinish() {
        val current = _uiState.value.quizState
        val currentQ = current.currentQuestion ?: return
        // Ensure answer recorded (defaults to neutral 0 if skipped)
        val answers = if (current.answers.containsKey(currentQ.id)) current.answers
        else current.answers + (currentQ.id to 0)

        if (current.currentIndex < current.questions.lastIndex) {
            _uiState.update {
                it.copy(
                    quizState = current.copy(
                        answers = answers,
                        currentIndex = current.currentIndex + 1
                    )
                )
            }
        } else {
            val (code, scores) = repository.scoreAnswers(current.questions, answers)
            viewModelScope.launch {
                val saved = repository.saveSession(
                    mbtiCode = code,
                    levelNumber = current.level.levelNumber,
                    answeredCount = current.questions.size,
                    ePercent = scores[com.example.data.model.MbtiDimension.EI] ?: 50,
                    sPercent = scores[com.example.data.model.MbtiDimension.SN] ?: 50,
                    tPercent = scores[com.example.data.model.MbtiDimension.TF] ?: 50,
                    jPercent = scores[com.example.data.model.MbtiDimension.JP] ?: 50
                )
                _uiState.update { it.copy(subRoute = SubRoute.Result(saved)) }
            }
        }
    }

    fun previousQuestion() {
        _uiState.update { state ->
            if (state.quizState.currentIndex > 0) {
                state.copy(quizState = state.quizState.copy(currentIndex = state.quizState.currentIndex - 1))
            } else {
                state.copy(subRoute = SubRoute.None)
            }
        }
    }

    fun openSessionResult(session: TestSessionEntity) {
        _uiState.update { it.copy(subRoute = SubRoute.Result(session)) }
    }

    fun openTypeDetail(code: String) {
        _uiState.update { it.copy(subRoute = SubRoute.TypeDetail(code)) }
    }

    fun closeSubRoute() {
        _uiState.update { it.copy(subRoute = SubRoute.None) }
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            repository.deleteSession(id)
        }
    }

    fun filterTemperament(temperament: Temperament?) {
        _uiState.update { it.copy(selectedTemperament = temperament) }
    }

    fun setCompareTypeA(code: String) {
        _uiState.update { it.copy(compareCodeA = code) }
    }

    fun setCompareTypeB(code: String) {
        _uiState.update { it.copy(compareCodeB = code) }
    }

    fun openCompareWith(codeA: String, codeB: String? = null) {
        _uiState.update { state ->
            state.copy(
                activeTab = MainTab.COMPARE,
                subRoute = SubRoute.None,
                compareCodeA = codeA,
                compareCodeB = codeB ?: state.compareCodeB
            )
        }
    }

    fun toggleFindingExpanded(id: String) {
        _uiState.update { state ->
            val next = if (id in state.expandedFindingIds) {
                state.expandedFindingIds - id
            } else {
                state.expandedFindingIds + id
            }
            state.copy(expandedFindingIds = next)
        }
    }

    fun toggleFindingResolved(id: String, currentlyResolved: Boolean) {
        viewModelScope.launch {
            repository.setFindingResolved(id, !currentlyResolved)
        }
    }

    fun auditCountSummary(): Pair<Int, Int> {
        val total = ProjectAuditData.findings.size
        val critical = ProjectAuditData.findings.count { it.severity == com.example.data.model.AuditSeverity.CRITICAL }
        return critical to total
    }
}
