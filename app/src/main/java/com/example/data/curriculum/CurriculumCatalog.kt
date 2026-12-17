package com.example.data.curriculum

import com.example.data.local.AppLanguage
import com.example.data.model.StageModule

object CurriculumCatalog {
    val stages: List<StageModule> by lazy {
        (CurriculumPartOne.stages() + CurriculumPartTwo.stages()).map { stage ->
            val mobileContent = if (stage.id <= 6) {
                MobileLessonsPartOne.forStage(stage.id)
            } else {
                MobileLessonsPartTwo.forStage(stage.id)
            }
            stage.copy(
                simpleSummary = mobileContent.simpleSummary,
                learningUnits = mobileContent.learningUnits,
                workshopTasks = mobileContent.workshopTasks,
                cheatSheet = mobileContent.cheatSheet,
            )
        }
    }

    val arabicStages: List<StageModule> by lazy {
        stages.map { stage ->
            val ar = if (stage.id <= 6) {
                ArabicTranslationsPartOne.forStage(stage.id)
            } else {
                ArabicTranslationsPartTwo.forStage(stage.id)
            }
            if (ar != null) stage.applyArabic(ar) else stage
        }
    }

    fun stages(language: AppLanguage): List<StageModule> =
        if (language == AppLanguage.ARABIC) arabicStages else stages

    fun getStage(stageId: Int, language: AppLanguage = AppLanguage.ENGLISH): StageModule {
        val pool = stages(language)
        return pool.firstOrNull { it.id == stageId } ?: pool.first()
    }

    fun getStageByUrl(url: String, language: AppLanguage = AppLanguage.ENGLISH): StageModule? =
        stages(language).firstOrNull { url.contains("/sessions/s${it.id}", ignoreCase = true) }
}
