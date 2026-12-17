package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.AppStrings
import com.example.data.curriculum.appCopy
import com.example.data.local.AppLanguage
import com.example.data.local.ComfortSettings
import com.example.data.local.WebThemeStyle
import com.example.data.model.LearningUnit
import com.example.data.model.LessonStep
import com.example.data.model.StageModule
import com.example.data.model.SyncedMobileSession
import com.example.data.model.SyncedUnitItem
import com.example.data.model.WorkshopTask

private enum class ReaderSectionFilter {
    ALL,
    UNITS,
    SUMMARY,
    WEB_SYNCED,
}

private data class ReaderPalette(
    val background: Color,
    val card: Color,
    val highlightCard: Color,
    val codeBg: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
)

@Composable
fun MobileLessonReader(
    stage: StageModule,
    syncedSession: SyncedMobileSession?,
    isOnline: Boolean,
    isSyncingThisStage: Boolean,
    comfortSettings: ComfortSettings,
    isLessonMarkedRead: Boolean,
    onSyncStageFromSite: (Int) -> Unit,
    onMarkLessonRead: (Int) -> Unit,
    onTryInTerminal: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArabic = comfortSettings.language == AppLanguage.ARABIC
    val strings = appCopy(isArabic)
    val uriHandler = LocalUriHandler.current
    var activeFilter by rememberSaveable(stage.id) { mutableStateOf(ReaderSectionFilter.ALL) }
    var expandedUnitIds by remember(stage.id) {
        mutableStateOf(stage.learningUnits.map { it.id }.toSet())
    }
    var checkedLessons by remember(stage.id) { mutableStateOf(emptySet<String>()) }
    var checkedWorkshopSteps by remember(stage.id) { mutableStateOf(emptySet<String>()) }

    LaunchedEffect(stage.id, isOnline, comfortSettings.autoCacheOffline) {
        if (isOnline && comfortSettings.autoCacheOffline && syncedSession == null && !isSyncingThisStage) {
            onSyncStageFromSite(stage.id)
        }
    }

    val palette = when (comfortSettings.webThemeStyle) {
        WebThemeStyle.AUTO_MATCH -> ReaderPalette(
            background = Color.Transparent,
            card = MaterialTheme.colorScheme.surfaceContainerLow,
            highlightCard = MaterialTheme.colorScheme.secondaryContainer,
            codeBg = MaterialTheme.colorScheme.surfaceContainerLowest,
            primaryText = MaterialTheme.colorScheme.onSurface,
            secondaryText = MaterialTheme.colorScheme.onSurfaceVariant,
            accent = MaterialTheme.colorScheme.primary,
        )
        WebThemeStyle.SOFT_PAPER -> ReaderPalette(
            background = MaterialTheme.colorScheme.surfaceContainerLowest,
            card = MaterialTheme.colorScheme.surfaceContainerLow,
            highlightCard = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            codeBg = MaterialTheme.colorScheme.surfaceContainer,
            primaryText = MaterialTheme.colorScheme.onSurface,
            secondaryText = MaterialTheme.colorScheme.onSurfaceVariant,
            accent = MaterialTheme.colorScheme.primary,
        )
        WebThemeStyle.SEPIA -> ReaderPalette(
            background = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
            card = MaterialTheme.colorScheme.surface,
            highlightCard = MaterialTheme.colorScheme.tertiaryContainer,
            codeBg = MaterialTheme.colorScheme.surfaceContainerLow,
            primaryText = MaterialTheme.colorScheme.onTertiaryContainer,
            secondaryText = MaterialTheme.colorScheme.onSurfaceVariant,
            accent = MaterialTheme.colorScheme.tertiary,
        )
        WebThemeStyle.HIGH_CONTRAST -> ReaderPalette(
            background = MaterialTheme.colorScheme.surface,
            card = MaterialTheme.colorScheme.surfaceContainerHighest,
            highlightCard = MaterialTheme.colorScheme.primaryContainer,
            codeBg = MaterialTheme.colorScheme.surfaceContainerLowest,
            primaryText = MaterialTheme.colorScheme.onSurface,
            secondaryText = MaterialTheme.colorScheme.onSurface,
            accent = MaterialTheme.colorScheme.primary,
        )
    }

    val scale = comfortSettings.webTextScale
    val lineMult = comfortSettings.webLineHeight
    val bodyScaled = MaterialTheme.typography.bodyMedium.copy(
        fontSize = (14.5f * scale).sp,
        lineHeight = (14.5f * scale * lineMult).sp,
    )
    val titleScaled = MaterialTheme.typography.titleMedium.copy(
        fontSize = (17f * scale).sp,
        lineHeight = (22f * scale).sp,
    )
    val hPad = comfortSettings.webHorizontalPadding.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = if (syncedSession != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = if (syncedSession != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${stage.code}: ${stage.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val syncText = when {
                                isSyncingThisStage -> strings.extractingFromWeb
                                syncedSession != null -> "${strings.remadeFromLiveSite} (${syncedSession.subPagesParsed + 1})"
                                else -> strings.offlineReadyEdition
                            }
                            Text(
                                text = syncText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isSyncingThisStage) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .size(20.dp),
                                strokeWidth = 2.dp,
                            )
                        } else if (isOnline) {
                            IconButton(
                                onClick = { onSyncStageFromSite(stage.id) },
                                modifier = Modifier.testTag("sync_stage_from_site_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sync,
                                    contentDescription = strings.syncWebBtn,
                                )
                            }
                        }

                        if (isLessonMarkedRead) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = strings.markedRead,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        } else {
                            FilledTonalButton(
                                onClick = { onMarkLessonRead(stage.id) },
                                modifier = Modifier.testTag("mark_lesson_read_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdded,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.markRead)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReaderSectionFilter.entries.forEach { filter ->
                        val baseLabel = when (filter) {
                            ReaderSectionFilter.ALL -> strings.filterAll
                            ReaderSectionFilter.UNITS -> strings.filterSteps
                            ReaderSectionFilter.SUMMARY -> strings.filterSummaryLab
                            ReaderSectionFilter.WEB_SYNCED -> strings.filterLiveSync
                        }
                        val label = if (filter == ReaderSectionFilter.WEB_SYNCED && syncedSession != null) {
                            val totalItems = syncedSession.units.sumOf { it.items.size }
                            "$baseLabel ($totalItems)"
                        } else {
                            baseLabel
                        }
                        FilterChip(
                            selected = activeFilter == filter,
                            onClick = { activeFilter = filter },
                            label = { Text(label) },
                            modifier = Modifier.testTag("reader_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = hPad, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    CourseVectorDiagramCard(stageId = stage.id, isArabic = isArabic)
                }

                item {
                    ElevatedCard(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.elevatedCardColors(containerColor = palette.highlightCard),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${stage.code} ${strings.plainLangTag}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.accent,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = palette.secondaryText,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${stage.estimatedMinutes} ${strings.minSuffix}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.secondaryText,
                                    )
                                }
                            }
                            Text(
                                text = stage.title,
                                style = titleScaled,
                                color = palette.primaryText,
                            )
                            Text(
                                text = stage.simpleSummary,
                                style = bodyScaled,
                                color = palette.primaryText,
                            )
                        }
                    }
                }

                if (activeFilter == ReaderSectionFilter.ALL || activeFilter == ReaderSectionFilter.UNITS) {
                    items(stage.learningUnits, key = { it.id }) { unit ->
                        val expanded = expandedUnitIds.contains(unit.id)
                        LearningUnitAccordionCard(
                            unit = unit,
                            expanded = expanded,
                            checkedLessons = checkedLessons,
                            palette = palette,
                            strings = strings,
                            titleStyle = titleScaled,
                            bodyStyle = bodyScaled,
                            showCodeExamples = comfortSettings.showCodeExamples,
                            showBeginnerTips = comfortSettings.showBeginnerTips,
                            onToggleExpand = {
                                expandedUnitIds = if (expanded) {
                                    expandedUnitIds - unit.id
                                } else {
                                    expandedUnitIds + unit.id
                                }
                            },
                            onToggleLessonDone = { lessonId ->
                                checkedLessons = if (checkedLessons.contains(lessonId)) {
                                    checkedLessons - lessonId
                                } else {
                                    checkedLessons + lessonId
                                }
                            },
                        )
                    }
                }

                if (activeFilter == ReaderSectionFilter.ALL || activeFilter == ReaderSectionFilter.SUMMARY) {
                    items(stage.workshopTasks, key = { it.id }) { task ->
                        WorkshopChecklistCard(
                            task = task,
                            checkedSteps = checkedWorkshopSteps,
                            palette = palette,
                            strings = strings,
                            titleStyle = titleScaled,
                            bodyStyle = bodyScaled,
                            onToggleStep = { stepKey ->
                                checkedWorkshopSteps = if (checkedWorkshopSteps.contains(stepKey)) {
                                    checkedWorkshopSteps - stepKey
                                } else {
                                    checkedWorkshopSteps + stepKey
                                }
                            },
                            onTryInTerminal = onTryInTerminal,
                        )
                    }

                    if (stage.cheatSheet.isNotEmpty()) {
                        item {
                            ElevatedCard(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.elevatedCardColors(containerColor = palette.card),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = "${stage.code} ${strings.cheatSheetSuffix}",
                                        style = titleScaled,
                                        color = palette.primaryText,
                                    )
                                    stage.cheatSheet.forEach { rule ->
                                        Surface(
                                            color = palette.codeBg,
                                            shape = MaterialTheme.shapes.medium,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text = rule.label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = palette.accent,
                                                )
                                                Text(
                                                    text = rule.summary,
                                                    style = bodyScaled,
                                                    color = palette.primaryText,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (activeFilter == ReaderSectionFilter.ALL || activeFilter == ReaderSectionFilter.WEB_SYNCED) {
                    item {
                        SyncedWebContentHeaderCard(
                            stage = stage,
                            syncedSession = syncedSession,
                            isOnline = isOnline,
                            isSyncing = isSyncingThisStage,
                            palette = palette,
                            strings = strings,
                            titleStyle = titleScaled,
                            bodyStyle = bodyScaled,
                            onSyncNow = { onSyncStageFromSite(stage.id) },
                            onOpenSourceUrl = {
                                runCatching { uriHandler.openUri(stage.sessionUrl) }
                            },
                        )
                    }

                    if (syncedSession != null) {
                        items(syncedSession.units) { syncedUnit ->
                            SyncedUnitMobileCard(
                                unit = syncedUnit,
                                palette = palette,
                                titleStyle = titleScaled,
                                bodyStyle = bodyScaled,
                                showCodeExamples = comfortSettings.showCodeExamples,
                            )
                        }

                        if (syncedSession.links.isNotEmpty()) {
                            item {
                                ElevatedCard(
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.elevatedCardColors(containerColor = palette.card),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "${strings.extractedLinksTitle} (${syncedSession.links.size})",
                                            style = titleScaled,
                                            color = palette.primaryText,
                                        )
                                        syncedSession.links.forEach { link ->
                                            OutlinedButton(
                                                onClick = { runCatching { uriHandler.openUri(link.url) } },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = MaterialTheme.shapes.medium,
                                            ) {
                                                Text(
                                                    text = link.label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                    contentDescription = link.label,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }

            if (comfortSettings.warmEyeCareOverlay) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f)),
                )
            }
        }
    }
}

@Composable
private fun LearningUnitAccordionCard(
    unit: LearningUnit,
    expanded: Boolean,
    checkedLessons: Set<String>,
    palette: ReaderPalette,
    strings: AppStrings,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
    showCodeExamples: Boolean,
    showBeginnerTips: Boolean,
    onToggleExpand: () -> Unit,
    onToggleLessonDone: (String) -> Unit,
) {
    val completedCount = unit.lessons.count { checkedLessons.contains(it.id) }

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = palette.card),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(16.dp)
                    .testTag("unit_header_${unit.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = "${strings.unitBadge} ${unit.unitNumber} • $completedCount/${unit.lessons.size} ${strings.doneWord}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = unit.title,
                        style = titleStyle,
                        color = palette.primaryText,
                    )
                    Text(
                        text = unit.plainEnglishGoal,
                        style = bodyStyle,
                        color = palette.secondaryText,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = unit.title,
                    tint = palette.accent,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    unit.lessons.forEach { lesson ->
                        LessonStepCard(
                            lesson = lesson,
                            isDone = checkedLessons.contains(lesson.id),
                            palette = palette,
                            strings = strings,
                            titleStyle = titleStyle,
                            bodyStyle = bodyStyle,
                            showCodeExamples = showCodeExamples,
                            showBeginnerTips = showBeginnerTips,
                            onToggleDone = { onToggleLessonDone(lesson.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonStepCard(
    lesson: LessonStep,
    isDone: Boolean,
    palette: ReaderPalette,
    strings: AppStrings,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
    showCodeExamples: Boolean,
    showBeginnerTips: Boolean,
    onToggleDone: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Surface(
        color = palette.codeBg,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = lesson.title,
                    style = titleStyle,
                    color = palette.accent,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onToggleDone,
                    modifier = Modifier.testTag("lesson_done_${lesson.id}"),
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                        contentDescription = lesson.title,
                        tint = if (isDone) MaterialTheme.colorScheme.primary else palette.secondaryText,
                    )
                }
            }

            Text(
                text = lesson.simpleExplanation,
                style = bodyStyle,
                color = palette.primaryText,
            )

            if (lesson.keyPoints.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    lesson.keyPoints.forEach { bullet ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "•",
                                style = bodyStyle,
                                color = palette.accent,
                                modifier = Modifier.padding(end = 8.dp),
                            )
                            Text(
                                text = bullet,
                                style = bodyStyle,
                                color = palette.primaryText,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (showCodeExamples && !lesson.codeExample.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.exampleCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accent,
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(lesson.codeExample))
                                    copied = true
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = strings.copyCode,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = lesson.codeExample,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (copied) {
                            Text(
                                text = strings.copiedClipboard,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            if (showBeginnerTips && !lesson.commonMistake.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "${strings.watchOutPrefix} ${lesson.commonMistake}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkshopChecklistCard(
    task: WorkshopTask,
    checkedSteps: Set<String>,
    palette: ReaderPalette,
    strings: AppStrings,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
    onToggleStep: (String) -> Unit,
    onTryInTerminal: (String) -> Unit,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = palette.card),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${strings.workshopPrefix} ${task.title}",
                    style = titleStyle,
                    color = palette.primaryText,
                )
            }

            task.steps.forEachIndexed { idx, stepText ->
                val stepKey = "${task.id}_$idx"
                val checked = checkedSteps.contains(stepKey)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onToggleStep(stepKey) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { onToggleStep(stepKey) }) {
                        Icon(
                            imageVector = if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                            contentDescription = stepText,
                            tint = if (checked) MaterialTheme.colorScheme.primary else palette.secondaryText,
                        )
                    }
                    Text(
                        text = stepText,
                        style = bodyStyle,
                        color = palette.primaryText,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            task.starterTerminalCommand?.let { cmd ->
                FilledTonalButton(
                    onClick = { onTryInTerminal(cmd) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workshop_run_terminal_${task.id}"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.tryInVsCode} $cmd")
                }
            }
        }
    }
}

@Composable
private fun SyncedWebContentHeaderCard(
    stage: StageModule,
    syncedSession: SyncedMobileSession?,
    isOnline: Boolean,
    isSyncing: Boolean,
    palette: ReaderPalette,
    strings: AppStrings,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
    onSyncNow: () -> Unit,
    onOpenSourceUrl: () -> Unit,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = palette.card),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "${strings.liveSiteTitle} (${stage.code})",
                style = titleStyle,
                color = palette.primaryText,
            )
            Text(
                text = if (syncedSession != null) {
                    "${strings.liveSiteSyncedDesc} (${syncedSession.units.size})"
                } else {
                    strings.liveSiteIdleDesc
                },
                style = bodyStyle,
                color = palette.secondaryText,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onSyncNow,
                    enabled = isOnline && !isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("remake_stage_button"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(Icons.Rounded.Sync, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        when {
                            isSyncing -> strings.syncingBtn
                            syncedSession != null -> strings.refreshBtn
                            else -> strings.syncWebBtn
                        }
                    )
                }

                OutlinedButton(
                    onClick = onOpenSourceUrl,
                    enabled = isOnline,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.sourceUrlBtn)
                }
            }
        }
    }
}

@Composable
private fun SyncedUnitMobileCard(
    unit: SyncedUnitItem,
    palette: ReaderPalette,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
    showCodeExamples: Boolean,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = palette.card),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = unit.heading,
                style = titleStyle,
                color = palette.accent,
            )
            unit.items.forEach { item ->
                Surface(
                    color = palette.codeBg,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.primaryText,
                        )
                        Text(
                            text = item.summary,
                            style = bodyStyle,
                            color = palette.secondaryText,
                        )
                        item.bullets.forEach { bullet ->
                            Text(
                                text = "• $bullet",
                                style = bodyStyle,
                                color = palette.primaryText,
                            )
                        }
                        if (showCodeExamples) {
                            item.codeSnippets.forEach { code ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = code,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(10.dp),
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
}
