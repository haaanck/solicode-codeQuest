package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.appCopy
import com.example.data.local.AppLanguage
import com.example.data.local.ComfortSettings
import com.example.data.local.StageProgressEntity
import com.example.data.local.ThemeMode
import com.example.data.local.WebThemeStyle
import com.example.data.model.StageCategory
import com.example.data.model.StageModule
import com.example.data.model.SyncedMobileSession
import com.example.data.repository.LearningRepository
import com.example.util.NetworkStatusObserver
import com.example.util.OfflineTerminalEngine
import com.example.util.TerminalSessionState
import com.example.util.defaultFilesForStage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OfflineSyncState(
    val isSyncing: Boolean = false,
    val completed: Int = 0,
    val total: Int = 12,
    val statusMessage: String? = null,
)

data class AppUiState(
    val stages: List<StageModule> = CurriculumCatalog.stages,
    val progressMap: Map<Int, StageProgressEntity> = emptyMap(),
    val syncedSessionsMap: Map<Int, SyncedMobileSession> = emptyMap(),
    val syncingStageId: Int? = null,
    val comfortSettings: ComfortSettings = ComfortSettings(),
    val selectedCategory: StageCategory? = null,
    val searchQuery: String = "",
    val isOnline: Boolean = true,
    val offlineSync: OfflineSyncState = OfflineSyncState(),
    val terminalState: TerminalSessionState = TerminalSessionState(),
) {
    val isArabic: Boolean
        get() = comfortSettings.language == AppLanguage.ARABIC

    val totalXp: Int
        get() = progressMap.values.sumOf { it.xpEarned }

    val maxPossibleXp: Int
        get() = stages.sumOf { it.totalPossibleXp }.coerceAtLeast(1)

    val completedStagesCount: Int
        get() = progressMap.values.count { it.isCompleted }

    val totalStars: Int
        get() = progressMap.values.sumOf { it.stars }

    val learnerRank: String
        get() = appCopy(isArabic).rankTitle(completedStagesCount, totalXp, isArabic)

    val filteredStages: List<StageModule>
        get() = stages.filter { stage ->
            val matchesCategory = selectedCategory == null || stage.category == selectedCategory
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                stage.title.contains(q, ignoreCase = true) ||
                stage.code.contains(q, ignoreCase = true) ||
                stage.subtitle.contains(q, ignoreCase = true) ||
                stage.simpleSummary.contains(q, ignoreCase = true) ||
                (syncedSessionsMap[stage.id]?.sourceTitle?.contains(q, ignoreCase = true) == true)
            matchesCategory && matchesSearch
        }
}

class MainViewModel(
    private val repository: LearningRepository,
    networkObserver: NetworkStatusObserver,
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<StageCategory?>(null)
    private val searchQuery = MutableStateFlow("")
    private val offlineSyncState = MutableStateFlow(OfflineSyncState())
    private val syncingStageId = MutableStateFlow<Int?>(null)
    private val terminalState = MutableStateFlow(TerminalSessionState())

    val uiState: StateFlow<AppUiState> = combine(
        repository.allProgressFlow,
        repository.syncedSessionsFlow,
        repository.comfortSettingsFlow,
        selectedCategory,
        searchQuery,
        networkObserver.isOnlineFlow,
        offlineSyncState,
        syncingStageId,
        terminalState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val progress = values[0] as Map<Int, StageProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val synced = values[1] as Map<Int, SyncedMobileSession>
        val comfort = values[2] as ComfortSettings
        val category = values[3] as StageCategory?
        val query = values[4] as String
        val online = values[5] as Boolean
        val sync = values[6] as OfflineSyncState
        val activeSyncId = values[7] as Int?
        val terminal = values[8] as TerminalSessionState

        AppUiState(
            stages = CurriculumCatalog.stages(comfort.language),
            progressMap = progress,
            syncedSessionsMap = synced,
            syncingStageId = activeSyncId,
            comfortSettings = comfort,
            selectedCategory = category,
            searchQuery = query,
            isOnline = online,
            offlineSync = sync,
            terminalState = terminal,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(
            stages = CurriculumCatalog.stages,
            isOnline = networkObserver.isCurrentlyOnline(),
        ),
    )

    fun selectCategory(category: StageCategory?) {
        selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setActiveStage(stageId: Int) {
        viewModelScope.launch {
            repository.setActiveStageId(stageId)
        }
        switchTerminalStage(stageId)
    }

    fun switchTerminalStage(stageId: Int) {
        terminalState.value = OfflineTerminalEngine.switchStage(terminalState.value, stageId)
    }

    fun selectTerminalTab(fileName: String) {
        terminalState.value = OfflineTerminalEngine.selectFileTab(terminalState.value, fileName)
    }

    fun updateTerminalFileContent(fileName: String, content: String) {
        terminalState.value = OfflineTerminalEngine.updateFileContent(terminalState.value, fileName, content)
    }

    fun createTerminalFile(fileName: String, initialContent: String? = null) {
        terminalState.value = OfflineTerminalEngine.createFile(terminalState.value, fileName, initialContent)
    }

    fun closeTerminalTab(fileName: String) {
        terminalState.value = OfflineTerminalEngine.closeFileTab(terminalState.value, fileName)
    }

    fun resetActiveTerminalFile() {
        terminalState.value = OfflineTerminalEngine.resetActiveFile(terminalState.value)
    }

    fun runActiveTerminalFile() {
        val active = terminalState.value.activeFile
        terminalState.value = OfflineTerminalEngine.execute(terminalState.value, "run $active")
    }

    fun loadCodeIntoEditor(stageId: Int, fileName: String, code: String) {
        val switched = OfflineTerminalEngine.switchStage(terminalState.value, stageId)
        terminalState.value = OfflineTerminalEngine.updateFileContent(switched, fileName, code)
    }

    fun runTerminalCommand(command: String) {
        terminalState.value = OfflineTerminalEngine.execute(terminalState.value, command)
    }

    fun runCommandInStageTerminal(stageId: Int, command: String) {
        switchTerminalStage(stageId)
        terminalState.value = OfflineTerminalEngine.execute(terminalState.value, command)
    }

    fun resetTerminal() {
        val current = terminalState.value
        val stage = CurriculumCatalog.getStage(current.stageId)
        terminalState.value = TerminalSessionState(
            stageId = stage.id,
            currentDir = "~/codequest/s${stage.id}",
            files = defaultFilesForStage(stage),
            workspacesByStage = current.workspacesByStage - stage.id,
        )
    }

    fun markLessonRead(stageId: Int) {
        viewModelScope.launch { repository.markLessonRead(stageId) }
    }

    fun markFlashcardsDone(stageId: Int) {
        viewModelScope.launch { repository.markFlashcardsDone(stageId) }
    }

    fun markChallengeSolved(stageId: Int) {
        viewModelScope.launch { repository.markChallengeSolved(stageId) }
    }

    fun recordQuizResult(stageId: Int, score: Int, totalQuestions: Int) {
        viewModelScope.launch { repository.recordQuizResult(stageId, score, totalQuestions) }
    }

    fun syncStageFromSite(stageId: Int) {
        if (syncingStageId.value == stageId) return
        viewModelScope.launch {
            syncingStageId.value = stageId
            val lang = uiState.value.comfortSettings.language
            val stage = CurriculumCatalog.getStage(stageId, lang)
            repository.syncSingleSessionFromSite(stage, lang)
            if (syncingStageId.value == stageId) {
                syncingStageId.value = null
            }
        }
    }

    fun syncAllSessionsFromSite() {
        if (offlineSyncState.value.isSyncing) return
        val isAr = uiState.value.isArabic
        val lang = uiState.value.comfortSettings.language
        viewModelScope.launch {
            offlineSyncState.value = OfflineSyncState(
                isSyncing = true,
                completed = 0,
                total = 12,
                statusMessage = if (isAr) {
                    "جارٍ استخراج وتبسيط المراحل S1–S12..."
                } else {
                    "Extracting & simplifying S1–S12 into mobile lessons..."
                },
            )
            val result = repository.syncAllSessionsFromSite(lang) { done, total ->
                offlineSyncState.value = OfflineSyncState(
                    isSyncing = true,
                    completed = done,
                    total = total,
                    statusMessage = if (isAr) {
                        "تمت معالجة $done من $total جلسة..."
                    } else {
                        "Remade $done of $total sessions for mobile..."
                    },
                )
            }
            offlineSyncState.value = OfflineSyncState(
                isSyncing = false,
                completed = result.totalCount,
                total = result.totalCount,
                statusMessage = if (result.syncedCount > 0) {
                    if (isAr) {
                        "تم تبسيط ${result.syncedCount}/${result.totalCount} جلسة بنجاح!"
                    } else {
                        "Remade ${result.syncedCount}/${result.totalCount} live sessions into simplified mobile cards!"
                    }
                } else {
                    if (isAr) {
                        "دون اتصال حالياً — جميع الدروس S1–S12 ومحرر الكود جاهزة 100%."
                    } else {
                        "Offline right now — built-in simplified S1–S12 lessons & VS Code Lab remain 100% ready."
                    }
                },
            )
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setAppLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.setDynamicColor(enabled) }
    }

    fun setWebThemeStyle(style: WebThemeStyle) {
        viewModelScope.launch { repository.setWebThemeStyle(style) }
    }

    fun setWebTextScale(scale: Float) {
        viewModelScope.launch { repository.setWebTextScale(scale) }
    }

    fun setWebLineHeight(lineHeight: Float) {
        viewModelScope.launch { repository.setWebLineHeight(lineHeight) }
    }

    fun setWebHorizontalPadding(paddingDp: Int) {
        viewModelScope.launch { repository.setWebHorizontalPadding(paddingDp) }
    }

    fun setShowCodeExamples(show: Boolean) {
        viewModelScope.launch { repository.setShowCodeExamples(show) }
    }

    fun setWarmEyeCareOverlay(enabled: Boolean) {
        viewModelScope.launch { repository.setWarmEyeCareOverlay(enabled) }
    }

    fun setShowBeginnerTips(show: Boolean) {
        viewModelScope.launch { repository.setShowBeginnerTips(show) }
    }

    fun setAutoCacheOffline(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoCacheOffline(enabled) }
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    fun clearSyncedSessions() {
        viewModelScope.launch { repository.clearSyncedSessions() }
    }
}

class MainViewModelFactory(
    private val repository: LearningRepository,
    private val networkObserver: NetworkStatusObserver,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository, networkObserver) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
