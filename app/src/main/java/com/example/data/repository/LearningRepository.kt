package com.example.data.repository

import com.example.data.curriculum.CurriculumCatalog
import com.example.data.local.AppLanguage
import com.example.data.local.ComfortPreferences
import com.example.data.local.ComfortSettings
import com.example.data.local.ProgressDao
import com.example.data.local.StageProgressEntity
import com.example.data.local.SyncedMobileSessionEntity
import com.example.data.local.ThemeMode
import com.example.data.local.WebThemeStyle
import com.example.data.model.StageModule
import com.example.data.model.SyncedMobileSession
import com.example.util.SiteContentExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class OfflineBatchResult(
    val syncedCount: Int,
    val totalCount: Int,
)

class LearningRepository(
    private val progressDao: ProgressDao,
    private val comfortPreferences: ComfortPreferences,
) {
    val stages: List<StageModule> = CurriculumCatalog.stages

    val allProgressFlow: Flow<Map<Int, StageProgressEntity>> =
        progressDao.observeAllProgress().map { list -> list.associateBy { it.stageId } }

    val syncedSessionsFlow: Flow<Map<Int, SyncedMobileSession>> =
        progressDao.observeAllSyncedSessions().map { list ->
            list.associate { entity ->
                entity.stageId to SyncedMobileSession(
                    stageId = entity.stageId,
                    sourceTitle = entity.sourceTitle,
                    simplifiedSummary = entity.simplifiedSummary,
                    units = SiteContentExtractor.deserializeUnits(entity.unitsPayload),
                    links = SiteContentExtractor.deserializeLinks(entity.linksPayload),
                    subPagesParsed = entity.subPagesParsed,
                    syncedAt = entity.syncedAt,
                )
            }
        }

    val comfortSettingsFlow: Flow<ComfortSettings> = comfortPreferences.settingsFlow

    fun observeStageProgress(stageId: Int): Flow<StageProgressEntity?> =
        progressDao.observeStageProgress(stageId)

    suspend fun syncSingleSessionFromSite(
        stage: StageModule,
        language: AppLanguage? = null,
    ): SyncedMobileSession? = withContext(Dispatchers.IO) {
        val activeLang = language ?: comfortPreferences.settingsFlow.first().language
        val mainHtml = fetchHtmlString(stage.sessionUrl) ?: return@withContext null
        val subLinks = SiteContentExtractor.extractInternalSubLinks(mainHtml, stage.sessionUrl)
        val subPages = linkedMapOf<String, String>()
        subLinks.forEach { link ->
            fetchHtmlString(link)?.let { subHtml ->
                subPages[link] = subHtml
            }
        }

        val remade = SiteContentExtractor.remakeSessionFromPages(
            stage = stage,
            mainUrl = stage.sessionUrl,
            mainHtml = mainHtml,
            subPagesHtml = subPages,
            language = activeLang,
        )

        progressDao.upsertSyncedSession(
            SyncedMobileSessionEntity(
                stageId = stage.id,
                sourceTitle = remade.sourceTitle,
                simplifiedSummary = remade.simplifiedSummary,
                unitsPayload = SiteContentExtractor.serializeUnits(remade.units),
                linksPayload = SiteContentExtractor.serializeLinks(remade.links),
                subPagesParsed = remade.subPagesParsed,
                syncedAt = remade.syncedAt,
            )
        )
        remade
    }

    suspend fun syncAllSessionsFromSite(
        language: AppLanguage? = null,
        onProgress: (completed: Int, total: Int) -> Unit,
    ): OfflineBatchResult = withContext(Dispatchers.IO) {
        val activeLang = language ?: comfortPreferences.settingsFlow.first().language
        val localizedStages = CurriculumCatalog.stages(activeLang)
        var successCount = 0
        val total = localizedStages.size
        localizedStages.forEachIndexed { index, stage ->
            val synced = syncSingleSessionFromSite(stage, activeLang)
            if (synced != null) {
                successCount++
            }
            onProgress(index + 1, total)
        }
        OfflineBatchResult(syncedCount = successCount, totalCount = total)
    }

    private fun fetchHtmlString(targetUrl: String): String? {
        return try {
            val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 9_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "CodeQuest-MobileRemaker/3.0")
            }
            val code = conn.responseCode
            val text = if (code in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
            conn.disconnect()
            text?.takeIf { it.length > 100 }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun markLessonRead(stageId: Int) {
        val current = progressDao.getStageProgress(stageId) ?: StageProgressEntity(stageId = stageId)
        if (!current.lessonRead) {
            val updated = current.copy(
                lessonRead = true,
                xpEarned = recalculateXp(
                    lessonRead = true,
                    flashcardsDone = current.flashcardsDone,
                    challengeSolved = current.challengeSolved,
                    quizBestScore = current.quizBestScore,
                    quizTotal = current.quizTotalQuestions,
                ),
                lastAccessedAt = System.currentTimeMillis(),
            )
            progressDao.upsertProgress(updated)
        }
        comfortPreferences.setActiveStageId(stageId)
    }

    suspend fun markFlashcardsDone(stageId: Int) {
        val current = progressDao.getStageProgress(stageId) ?: StageProgressEntity(stageId = stageId)
        val updated = current.copy(
            flashcardsDone = true,
            xpEarned = recalculateXp(
                lessonRead = current.lessonRead,
                flashcardsDone = true,
                challengeSolved = current.challengeSolved,
                quizBestScore = current.quizBestScore,
                quizTotal = current.quizTotalQuestions,
            ),
            lastAccessedAt = System.currentTimeMillis(),
        )
        progressDao.upsertProgress(updated)
        comfortPreferences.setActiveStageId(stageId)
    }

    suspend fun markChallengeSolved(stageId: Int) {
        val current = progressDao.getStageProgress(stageId) ?: StageProgressEntity(stageId = stageId)
        val updated = current.copy(
            challengeSolved = true,
            xpEarned = recalculateXp(
                lessonRead = current.lessonRead,
                flashcardsDone = current.flashcardsDone,
                challengeSolved = true,
                quizBestScore = current.quizBestScore,
                quizTotal = current.quizTotalQuestions,
            ),
            lastAccessedAt = System.currentTimeMillis(),
        )
        progressDao.upsertProgress(updated)
        comfortPreferences.setActiveStageId(stageId)
    }

    suspend fun recordQuizResult(stageId: Int, score: Int, totalQuestions: Int) {
        val current = progressDao.getStageProgress(stageId) ?: StageProgressEntity(stageId = stageId)
        val best = maxOf(current.quizBestScore, score)
        val updated = current.copy(
            quizBestScore = best,
            quizTotalQuestions = totalQuestions.coerceAtLeast(1),
            quizAttempts = current.quizAttempts + 1,
            xpEarned = recalculateXp(
                lessonRead = current.lessonRead,
                flashcardsDone = current.flashcardsDone,
                challengeSolved = current.challengeSolved,
                quizBestScore = best,
                quizTotal = totalQuestions,
            ),
            lastAccessedAt = System.currentTimeMillis(),
        )
        progressDao.upsertProgress(updated)
        comfortPreferences.setActiveStageId(stageId)
    }

    suspend fun setAppLanguage(language: AppLanguage) = comfortPreferences.setAppLanguage(language)
    suspend fun setThemeMode(mode: ThemeMode) = comfortPreferences.setThemeMode(mode)
    suspend fun setDynamicColor(enabled: Boolean) = comfortPreferences.setDynamicColor(enabled)
    suspend fun setWebThemeStyle(style: WebThemeStyle) = comfortPreferences.setWebThemeStyle(style)
    suspend fun setWebTextScale(scale: Float) = comfortPreferences.setWebTextScale(scale)
    suspend fun setWebLineHeight(lineHeight: Float) = comfortPreferences.setWebLineHeight(lineHeight)
    suspend fun setWebHorizontalPadding(paddingDp: Int) = comfortPreferences.setWebHorizontalPadding(paddingDp)
    suspend fun setShowCodeExamples(show: Boolean) = comfortPreferences.setShowCodeExamples(show)
    suspend fun setWarmEyeCareOverlay(enabled: Boolean) = comfortPreferences.setWarmEyeCareOverlay(enabled)
    suspend fun setShowBeginnerTips(show: Boolean) = comfortPreferences.setShowBeginnerTips(show)
    suspend fun setAutoCacheOffline(enabled: Boolean) = comfortPreferences.setAutoCacheOffline(enabled)
    suspend fun setActiveStageId(stageId: Int) = comfortPreferences.setActiveStageId(stageId)

    suspend fun resetAllProgress() {
        progressDao.clearAllProgress()
        comfortPreferences.setActiveStageId(1)
    }

    suspend fun clearSyncedSessions() {
        progressDao.clearAllSyncedSessions()
    }

    private fun recalculateXp(
        lessonRead: Boolean,
        flashcardsDone: Boolean,
        challengeSolved: Boolean,
        quizBestScore: Int,
        quizTotal: Int,
    ): Int {
        var xp = 0
        if (lessonRead) xp += 40
        if (flashcardsDone) xp += 40
        if (challengeSolved) xp += 60
        if (quizTotal > 0) {
            xp += (quizBestScore * 100) / quizTotal
        }
        return xp
    }
}
