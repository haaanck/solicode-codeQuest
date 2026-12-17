package com.example.data.model

enum class StageCategory(val label: String) {
    FOUNDATIONS("Web Foundations"),
    LAYOUT_DESIGN("Layout & Styling"),
    JAVASCRIPT("JavaScript & DOM"),
    MODERN_STACK("Modern Stack & APIs"),
}

data class LessonStep(
    val id: String,
    val number: Int,
    val title: String,
    val simpleExplanation: String,
    val keyPoints: List<String>,
    val codeExample: String? = null,
    val commonMistake: String? = null,
)

data class LearningUnit(
    val id: String,
    val unitNumber: Int,
    val title: String,
    val plainEnglishGoal: String,
    val lessons: List<LessonStep>,
)

data class WorkshopTask(
    val id: String,
    val title: String,
    val steps: List<String>,
    val starterTerminalCommand: String? = null,
)

data class QuickRule(
    val label: String,
    val summary: String,
)

data class SyncedLessonItem(
    val title: String,
    val summary: String,
    val bullets: List<String> = emptyList(),
    val codeSnippets: List<String> = emptyList(),
    val sourcePath: String = "",
)

data class SyncedUnitItem(
    val heading: String,
    val items: List<SyncedLessonItem>,
)

data class SyncedResourceLink(
    val label: String,
    val url: String,
)

data class SyncedMobileSession(
    val stageId: Int,
    val sourceTitle: String,
    val simplifiedSummary: String,
    val units: List<SyncedUnitItem>,
    val links: List<SyncedResourceLink>,
    val subPagesParsed: Int,
    val syncedAt: Long,
)

data class FlashcardItem(
    val id: String,
    val title: String,
    val conceptSummary: String,
    val codeSnippet: String,
    val proTip: String,
)

data class ChallengeOption(
    val label: String,
    val codePatch: String,
)

data class PracticeChallenge(
    val title: String,
    val scenario: String,
    val starterCode: String,
    val options: List<ChallengeOption>,
    val correctOptionIndex: Int,
    val hint: String,
    val explanation: String,
    val xpReward: Int = 60,
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val codeContext: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class StageModule(
    val id: Int,
    val code: String,
    val title: String,
    val subtitle: String,
    val category: StageCategory,
    val sessionUrl: String,
    val estimatedMinutes: Int,
    val overview: String,
    val simpleSummary: String = overview,
    val learningUnits: List<LearningUnit> = emptyList(),
    val workshopTasks: List<WorkshopTask> = emptyList(),
    val cheatSheet: List<QuickRule> = emptyList(),
    val flashcards: List<FlashcardItem>,
    val challenge: PracticeChallenge,
    val quizQuestions: List<QuizQuestion>,
) {
    val totalPossibleXp: Int
        get() = 40 + 40 + challenge.xpReward + 100
}
