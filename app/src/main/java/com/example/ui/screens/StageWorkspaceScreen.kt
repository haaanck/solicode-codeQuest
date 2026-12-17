package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.AppStrings
import com.example.data.curriculum.appCopy
import com.example.data.local.AppLanguage
import com.example.data.local.ComfortSettings
import com.example.data.local.StageProgressEntity
import com.example.data.model.FlashcardItem
import com.example.data.model.PracticeChallenge
import com.example.data.model.QuizQuestion
import com.example.data.model.StageModule
import com.example.data.model.SyncedMobileSession
import com.example.ui.components.CourseVectorDiagramCard
import com.example.ui.components.MobileLessonReader
import com.example.ui.components.MobileVsCodeIde
import com.example.util.TerminalSessionState
import com.example.util.defaultActiveFileForStage

enum class LearningStep(val index: Int, val icon: ImageVector) {
    STUDY(0, Icons.Rounded.AutoStories),
    CARDS(1, Icons.Rounded.Style),
    CHALLENGE(2, Icons.Rounded.Code),
    QUIZ(3, Icons.Rounded.Quiz),
}

private fun stepLabel(step: LearningStep, strings: AppStrings): String = when (step) {
    LearningStep.STUDY -> strings.stepTabLesson
    LearningStep.CARDS -> strings.stepTabCards
    LearningStep.CHALLENGE -> strings.stepTabPractice
    LearningStep.QUIZ -> strings.stepTabQuiz
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StageWorkspaceScreen(
    stage: StageModule,
    progress: StageProgressEntity?,
    syncedSession: SyncedMobileSession?,
    isOnline: Boolean,
    isSyncingThisStage: Boolean,
    comfortSettings: ComfortSettings,
    hasNextStage: Boolean,
    terminalState: TerminalSessionState,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onUpdateFileContent: (String, String) -> Unit,
    onCreateFile: (String) -> Unit,
    onRunActiveFile: () -> Unit,
    onResetActiveFile: () -> Unit,
    onLoadChallengeInEditor: (Int, String, String) -> Unit,
    onRunTerminalCommand: (String) -> Unit,
    onResetTerminal: () -> Unit,
    onSyncStageFromSite: (Int) -> Unit,
    onMarkLessonRead: (Int) -> Unit,
    onMarkFlashcardsDone: (Int) -> Unit,
    onMarkChallengeSolved: (Int) -> Unit,
    onRecordQuizResult: (stageId: Int, score: Int, total: Int) -> Unit,
    onNavigateBack: () -> Unit,
    onGoToNextStage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArabic = comfortSettings.language == AppLanguage.ARABIC
    val strings = appCopy(isArabic)
    var currentStep by rememberSaveable(stage.id) { mutableStateOf(LearningStep.STUDY) }
    var openInlineTerminalOnChallenge by rememberSaveable(stage.id) { mutableStateOf(false) }

    BackHandler(enabled = currentStep != LearningStep.STUDY) {
        currentStep = LearningStep.STUDY
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "${stage.code} • ${stage.title}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${progress?.xpEarned ?: 0}/${stage.totalPossibleXp} ${strings.xpEarnedSuffix}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.testTag("stage_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backToRoadmap,
                            )
                        }
                    },
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val quizPassThreshold = ((stage.quizQuestions.size * 3) / 4).coerceAtLeast(1)
                    LearningStep.entries.forEach { step ->
                        val label = stepLabel(step, strings)
                        val isSelected = currentStep == step
                        val isDone = when (step) {
                            LearningStep.STUDY -> progress?.lessonRead == true
                            LearningStep.CARDS -> progress?.flashcardsDone == true
                            LearningStep.CHALLENGE -> progress?.challengeSolved == true
                            LearningStep.QUIZ -> (progress?.quizBestScore ?: 0) >= quizPassThreshold
                        }
                        Surface(
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isDone -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { currentStep = step }
                                .testTag("step_tab_${step.name.lowercase()}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Icon(
                                    imageVector = if (isDone && !isSelected) Icons.Rounded.CheckCircle else step.icon,
                                    contentDescription = label,
                                    tint = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        isDone -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        isDone -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentStep,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "stage_step_transition",
        ) { step ->
            when (step) {
                LearningStep.STUDY -> {
                    MobileLessonReader(
                        stage = stage,
                        syncedSession = syncedSession,
                        isOnline = isOnline,
                        isSyncingThisStage = isSyncingThisStage,
                        comfortSettings = comfortSettings,
                        isLessonMarkedRead = progress?.lessonRead == true,
                        onSyncStageFromSite = onSyncStageFromSite,
                        onMarkLessonRead = onMarkLessonRead,
                        onTryInTerminal = { command ->
                            onRunTerminalCommand(command)
                            openInlineTerminalOnChallenge = true
                            currentStep = LearningStep.CHALLENGE
                        },
                    )
                }

                LearningStep.CARDS -> {
                    FlashcardsStepContent(
                        stage = stage,
                        isArabic = isArabic,
                        strings = strings,
                        isCompleted = progress?.flashcardsDone == true,
                        onCompleteFlashcards = {
                            onMarkFlashcardsDone(stage.id)
                            currentStep = LearningStep.CHALLENGE
                        },
                    )
                }

                LearningStep.CHALLENGE -> {
                    PracticeChallengeStepContent(
                        stage = stage,
                        challenge = stage.challenge,
                        isArabic = isArabic,
                        strings = strings,
                        alreadySolved = progress?.challengeSolved == true,
                        initialShowTerminal = openInlineTerminalOnChallenge,
                        terminalState = terminalState,
                        onSelectTab = onSelectTab,
                        onCloseTab = onCloseTab,
                        onUpdateFileContent = onUpdateFileContent,
                        onCreateFile = onCreateFile,
                        onRunActiveFile = onRunActiveFile,
                        onResetActiveFile = onResetActiveFile,
                        onLoadStarterInEditor = {
                            onLoadChallengeInEditor(
                                stage.id,
                                defaultActiveFileForStage(stage.id),
                                stage.challenge.starterCode,
                            )
                        },
                        onRunTerminalCommand = onRunTerminalCommand,
                        onResetTerminal = onResetTerminal,
                        onSolved = { onMarkChallengeSolved(stage.id) },
                        onNextToQuiz = { currentStep = LearningStep.QUIZ },
                    )
                }

                LearningStep.QUIZ -> {
                    GamifiedQuizStepContent(
                        stage = stage,
                        questions = stage.quizQuestions,
                        isArabic = isArabic,
                        strings = strings,
                        hasNextStage = hasNextStage,
                        onQuizCompleted = { score ->
                            onRecordQuizResult(stage.id, score, stage.quizQuestions.size)
                        },
                        onGoToNextStage = { onGoToNextStage(stage.id + 1) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashcardsStepContent(
    stage: StageModule,
    isArabic: Boolean,
    strings: AppStrings,
    isCompleted: Boolean,
    onCompleteFlashcards: () -> Unit,
) {
    var expandedTipIds by remember(stage.id) { mutableStateOf(setOf<String>()) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                CourseVectorDiagramCard(stageId = stage.id, isArabic = isArabic)
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${stage.code} ${strings.keyTakeawaysTitle}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = stage.overview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            itemsIndexed(stage.flashcards, key = { _, item -> item.id }) { idx, card ->
                FlashcardItemCard(
                    index = idx + 1,
                    card = card,
                    strings = strings,
                    showTip = expandedTipIds.contains(card.id),
                    onToggleTip = {
                        expandedTipIds = if (expandedTipIds.contains(card.id)) {
                            expandedTipIds - card.id
                        } else {
                            expandedTipIds + card.id
                        }
                    },
                )
            }

            item {
                Button(
                    onClick = onCompleteFlashcards,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complete_flashcards_button"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        if (isCompleted) strings.completeCardsNext else strings.completeCardsXp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun FlashcardItemCard(
    index: Int,
    card: FlashcardItem,
    strings: AppStrings,
    showTip: Boolean,
    onToggleTip: () -> Unit,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = "${strings.cardLabel} $index",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                text = card.conceptSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = card.codeSnippet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            FilledTonalButton(
                onClick = onToggleTip,
                modifier = Modifier.testTag("flashcard_tip_toggle_${card.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (showTip) strings.hideProTip else strings.revealProTip)
            }

            AnimatedVisibility(visible = showTip) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = card.proTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeChallengeStepContent(
    stage: StageModule,
    challenge: PracticeChallenge,
    isArabic: Boolean,
    strings: AppStrings,
    alreadySolved: Boolean,
    initialShowTerminal: Boolean,
    terminalState: TerminalSessionState,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onUpdateFileContent: (String, String) -> Unit,
    onCreateFile: (String) -> Unit,
    onRunActiveFile: () -> Unit,
    onResetActiveFile: () -> Unit,
    onLoadStarterInEditor: () -> Unit,
    onRunTerminalCommand: (String) -> Unit,
    onResetTerminal: () -> Unit,
    onSolved: () -> Unit,
    onNextToQuiz: () -> Unit,
) {
    var selectedOption by rememberSaveable(challenge.title) { mutableIntStateOf(-1) }
    var submitted by rememberSaveable(challenge.title) { mutableStateOf(alreadySolved) }
    var showHint by rememberSaveable(challenge.title) { mutableStateOf(false) }
    var showTerminal by rememberSaveable(stage.id, initialShowTerminal) { mutableStateOf(initialShowTerminal) }

    val isCorrect = submitted && (selectedOption == challenge.correctOptionIndex || alreadySolved && selectedOption == -1)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                FilledTonalButton(
                    onClick = { showTerminal = !showTerminal },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("toggle_inline_terminal_button"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (showTerminal) strings.toggleInlineIdeClose
                        else strings.toggleInlineIdeOpen
                    )
                }
            }

            if (showTerminal) {
                item {
                    MobileVsCodeIde(
                        terminalState = terminalState,
                        isArabic = isArabic,
                        onSelectTab = onSelectTab,
                        onCloseTab = onCloseTab,
                        onUpdateFileContent = onUpdateFileContent,
                        onCreateFile = onCreateFile,
                        onRunActiveFile = onRunActiveFile,
                        onResetActiveFile = onResetActiveFile,
                        onRunCommand = onRunTerminalCommand,
                        onResetTerminal = onResetTerminal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(440.dp),
                    )
                }
            }

            item {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "${strings.practiceLabPrefix} ${challenge.title}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Text(
                                    text = "+${challenge.xpReward} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Text(
                            text = challenge.scenario,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = challenge.starterCode,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                onClick = { showHint = !showHint },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("challenge_hint_button"),
                            ) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showHint) strings.hideHint else strings.needHint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            FilledTonalButton(
                                onClick = {
                                    onLoadStarterInEditor()
                                    showTerminal = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("load_starter_in_vscode_button"),
                            ) {
                                Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.loadStarterInEditor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        AnimatedVisibility(visible = showHint) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = challenge.hint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = strings.selectBestFix,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            itemsIndexed(challenge.options) { index, option ->
                val isSelected = selectedOption == index
                val cardColor = when {
                    submitted && index == challenge.correctOptionIndex -> MaterialTheme.colorScheme.primaryContainer
                    submitted && isSelected && index != challenge.correctOptionIndex -> MaterialTheme.colorScheme.errorContainer
                    isSelected -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                }
                Surface(
                    color = cardColor,
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable {
                            selectedOption = index
                            submitted = false
                        }
                        .testTag("challenge_option_$index"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = option.codePatch,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                    }
                }
            }

            item {
                if (!isCorrect) {
                    Button(
                        onClick = {
                            if (selectedOption >= 0) {
                                submitted = true
                                if (selectedOption == challenge.correctOptionIndex) {
                                    onSolved()
                                }
                            }
                        },
                        enabled = selectedOption >= 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_challenge_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text(strings.runVerifyFix)
                    }
                }

                AnimatedVisibility(visible = submitted) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color = if (isCorrect) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = if (isCorrect) {
                                        "${strings.labPassedPrefix} (+${challenge.xpReward} XP)"
                                    } else {
                                        strings.labWrongTryAgain
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isCorrect) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    },
                                )
                                if (isCorrect) {
                                    Text(
                                        text = challenge.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }

                        if (isCorrect) {
                            Button(
                                onClick = onNextToQuiz,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("proceed_to_quiz_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Text(strings.unlockBossQuiz)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GamifiedQuizStepContent(
    stage: StageModule,
    questions: List<QuizQuestion>,
    isArabic: Boolean,
    strings: AppStrings,
    hasNextStage: Boolean,
    onQuizCompleted: (Int) -> Unit,
    onGoToNextStage: () -> Unit,
) {
    if (questions.isEmpty()) return

    var currentQuestionIdx by rememberSaveable(stage.id) { mutableIntStateOf(0) }
    var selectedAnswerIdx by rememberSaveable(stage.id) { mutableIntStateOf(-1) }
    var answerLocked by rememberSaveable(stage.id) { mutableStateOf(false) }
    var correctCount by rememberSaveable(stage.id) { mutableIntStateOf(0) }
    var streak by rememberSaveable(stage.id) { mutableIntStateOf(0) }
    var hearts by rememberSaveable(stage.id) { mutableIntStateOf(3) }
    var quizFinished by rememberSaveable(stage.id) { mutableStateOf(false) }

    if (quizFinished) {
        QuizVictoryView(
            stage = stage,
            score = correctCount,
            total = questions.size,
            strings = strings,
            hasNextStage = hasNextStage,
            onRetry = {
                currentQuestionIdx = 0
                selectedAnswerIdx = -1
                answerLocked = false
                correctCount = 0
                streak = 0
                hearts = 3
                quizFinished = false
            },
            onNextStage = onGoToNextStage,
        )
        return
    }

    val safeIndex = currentQuestionIdx.coerceIn(0, questions.lastIndex)
    val question = questions[safeIndex]

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${strings.questionOf} ${safeIndex + 1} / ${questions.size}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (streak > 0) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = MaterialTheme.shapes.small,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = if (isArabic) "${streak}${strings.streakSuffix}" else "$streak${strings.streakSuffix}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        )
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(3) { idx ->
                                    Icon(
                                        imageVector = if (idx < hearts) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = null,
                                        tint = if (idx < hearts) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (safeIndex + 1).toFloat() / questions.size },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(MaterialTheme.shapes.extraSmall),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )

                    if (hearts == 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = strings.outOfHeartsNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            item {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        question.codeContext?.let { snippet ->
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = snippet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(question.options) { index, optionText ->
                val isSelected = selectedAnswerIdx == index
                val bgColor = when {
                    answerLocked && index == question.correctIndex -> MaterialTheme.colorScheme.primaryContainer
                    answerLocked && isSelected && index != question.correctIndex -> MaterialTheme.colorScheme.errorContainer
                    isSelected -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                }
                val fgColor = when {
                    answerLocked && index == question.correctIndex -> MaterialTheme.colorScheme.onPrimaryContainer
                    answerLocked && isSelected && index != question.correctIndex -> MaterialTheme.colorScheme.onErrorContainer
                    isSelected -> MaterialTheme.colorScheme.onSecondaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Surface(
                    color = bgColor,
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(enabled = !answerLocked) {
                            selectedAnswerIdx = index
                            answerLocked = true
                            if (index == question.correctIndex) {
                                correctCount++
                                streak++
                            } else {
                                streak = 0
                                if (hearts > 0) hearts--
                            }
                        }
                        .testTag("quiz_option_$index"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(
                                text = ('A' + index).toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = fgColor,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                AnimatedVisibility(visible = answerLocked) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val wasRight = selectedAnswerIdx == question.correctIndex
                        Surface(
                            color = if (wasRight) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = if (wasRight) strings.spotOn else strings.goodCatch,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (safeIndex < questions.lastIndex) {
                                    currentQuestionIdx = safeIndex + 1
                                    selectedAnswerIdx = -1
                                    answerLocked = false
                                } else {
                                    quizFinished = true
                                    onQuizCompleted(correctCount)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_next_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text(
                                if (safeIndex < questions.lastIndex) strings.nextQuestion else strings.finishQuiz
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizVictoryView(
    stage: StageModule,
    score: Int,
    total: Int,
    strings: AppStrings,
    hasNextStage: Boolean,
    onRetry: () -> Unit,
    onNextStage: () -> Unit,
) {
    val percent = if (total > 0) (score * 100) / total else 0
    val earnedStars = when {
        percent >= 100 -> 3
        percent >= 75 -> 2
        percent >= 50 -> 1
        else -> 0
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_quiz_victory_1797426435136),
                            contentDescription = strings.stageMastered,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.medium),
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            repeat(3) { idx ->
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (idx < earnedStars) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }

                        Text(
                            text = if (percent >= 75) {
                                "${stage.code} ${strings.stageMastered}"
                            } else {
                                "${stage.code} ${strings.quizComplete}"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Text(
                            text = strings.quizScoreLine(score, total, percent),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (hasNextStage) {
                        Button(
                            onClick = onNextStage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("next_stage_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.continueToStage(stage.id + 1))
                        }
                    }

                    OutlinedButton(
                        onClick = onRetry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("retry_quiz_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.retakeQuiz)
                    }
                }
            }
        }
    }
}
