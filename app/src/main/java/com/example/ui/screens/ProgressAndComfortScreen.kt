package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.appCopy
import com.example.data.local.AppLanguage
import com.example.data.local.ThemeMode
import com.example.data.local.WebThemeStyle
import com.example.ui.components.CourseVectorDiagramCard
import com.example.ui.viewmodel.AppUiState
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    uiState: AppUiState,
    onOpenStage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArabic = uiState.isArabic
    val strings = appCopy(isArabic)

    val badges = if (isArabic) {
        listOf(
            Triple("الخطوة الأولى", "اكسب أول نقاط XP في أي مرحلة", uiState.totalXp > 0),
            Triple("مصمم CSS", "أكمل المراحل S1 إلى S3", (1..3).all { uiState.progressMap[it]?.isCompleted == true }),
            Triple("نينجا MLD وJS", "أكمل المراحل S5 إلى S7", (5..7).all { uiState.progressMap[it]?.isCompleted == true }),
            Triple("مستكشف الويب المتكامل", "أتقن جميع المراحل الـ 12 (S1–S12)", uiState.completedStagesCount >= 12),
        )
    } else {
        listOf(
            Triple("First Step", "Earn your first XP in any stage", uiState.totalXp > 0),
            Triple("CSS Crafter", "Complete Stages S1 to S3", (1..3).all { uiState.progressMap[it]?.isCompleted == true }),
            Triple("MLD & JS Ninja", "Complete Stages S5 to S7", (5..7).all { uiState.progressMap[it]?.isCompleted == true }),
            Triple("Full-Stack Voyager", "Master all 12 stages (S1–S12)", uiState.completedStagesCount >= 12),
        )
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(32.dp),
                            )
                            Column {
                                Text(
                                    text = uiState.learnerRank,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = if (isArabic) {
                                        "${uiState.totalXp} / ${uiState.maxPossibleXp} XP • ${uiState.totalStars}/36 ★"
                                    } else {
                                        "${uiState.totalXp} / ${uiState.maxPossibleXp} Total XP • ${uiState.totalStars}/36 Stars"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { uiState.totalXp.toFloat() / uiState.maxPossibleXp },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(MaterialTheme.shapes.extraSmall),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                        )
                    }
                }
            }

            item {
                CourseVectorDiagramCard(stageId = 12, isArabic = isArabic)
            }

            item {
                Text(
                    text = strings.achievementsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            items(badges) { (title, desc, unlocked) ->
                Surface(
                    color = if (unlocked) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Code,
                            contentDescription = null,
                            tint = if (unlocked) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = if (unlocked) strings.unlockedLabel else strings.lockedLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Text(
                    text = strings.stageBreakdownTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            items(uiState.stages, key = { it.id }) { stage ->
                val prog = uiState.progressMap[stage.id]
                val xp = prog?.xpEarned ?: 0
                val stars = prog?.stars ?: 0

                ElevatedCard(
                    onClick = { onOpenStage(stage.id) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("progress_stage_s${stage.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${stage.code}: ${stage.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${strings.quizBestLabel} ${prog?.quizBestScore ?: 0}/${stage.quizQuestions.size} • $xp XP",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$stars/3",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComfortSettingsScreen(
    uiState: AppUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onWebThemeStyleChange: (WebThemeStyle) -> Unit,
    onWebTextScaleChange: (Float) -> Unit,
    onWebLineHeightChange: (Float) -> Unit,
    onWebPaddingChange: (Int) -> Unit,
    onShowCodeExamplesChange: (Boolean) -> Unit,
    onWarmEyeCareChange: (Boolean) -> Unit,
    onShowBeginnerTipsChange: (Boolean) -> Unit,
    onAutoCacheChange: (Boolean) -> Unit,
    onSyncAllOffline: () -> Unit,
    onClearSyncedSessions: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArabic = uiState.isArabic
    val strings = appCopy(isArabic)
    var showResetDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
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
                    Column(modifier = Modifier.padding(14.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_vec_layout_1797429304643),
                            contentDescription = strings.comfortStudioTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(125.dp)
                                .clip(MaterialTheme.shapes.medium),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = strings.comfortStudioTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.comfortStudioSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Language Switcher (English / العربية RTL)
            item {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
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
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = strings.languageSectionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = uiState.comfortSettings.language == lang,
                                    onClick = { onLanguageChange(lang) },
                                    label = { Text(lang.nativeLabel) },
                                    modifier = Modifier.testTag("lang_chip_${lang.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }

            // App Theme & Dynamic Colors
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = strings.appearanceModeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = uiState.comfortSettings.themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    label = { Text(strings.themeLabel(mode, isArabic)) },
                                    modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}"),
                                )
                            }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            ComfortToggleRow(
                                title = strings.dynamicColorsTitle,
                                subtitle = strings.dynamicColorsDesc,
                                checked = uiState.comfortSettings.dynamicColor,
                                onCheckedChange = onDynamicColorChange,
                                testTag = "dynamic_color_switch",
                            )
                        }
                    }
                }
            }

            // Mobile Lesson Reader Comfort Customization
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
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = strings.readerThemeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            WebThemeStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = uiState.comfortSettings.webThemeStyle == style,
                                    onClick = { onWebThemeStyleChange(style) },
                                    label = { Text(strings.webStyleLabel(style, isArabic)) },
                                    modifier = Modifier.testTag("web_theme_chip_${style.name.lowercase()}"),
                                )
                            }
                        }

                        val percent = (uiState.comfortSettings.webTextScale * 100).roundToInt()
                        Text(
                            text = "${strings.textSizeLabel} ($percent%)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Slider(
                            value = uiState.comfortSettings.webTextScale,
                            onValueChange = onWebTextScaleChange,
                            valueRange = 0.85f..1.4f,
                            steps = 10,
                            modifier = Modifier.testTag("web_text_scale_slider"),
                        )

                        Text(
                            text = strings.lineSpacingTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            listOf(
                                1.45f to strings.spacingCompact,
                                1.65f to strings.spacingBalanced,
                                1.9f to strings.spacingRelaxed,
                            ).forEach { (value, label) ->
                                FilterChip(
                                    selected = kotlin.math.abs(uiState.comfortSettings.webLineHeight - value) < 0.08f,
                                    onClick = { onWebLineHeightChange(value) },
                                    label = { Text(label) },
                                )
                            }
                        }

                        Text(
                            text = strings.marginsTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            listOf(
                                6 to strings.marginNarrow,
                                12 to strings.marginBalanced,
                                20 to strings.marginFocused,
                            ).forEach { (pad, label) ->
                                FilterChip(
                                    selected = uiState.comfortSettings.webHorizontalPadding == pad,
                                    onClick = { onWebPaddingChange(pad) },
                                    label = { Text(label) },
                                )
                            }
                        }

                        ComfortToggleRow(
                            title = strings.eyeCareTitle,
                            subtitle = strings.eyeCareDesc,
                            checked = uiState.comfortSettings.warmEyeCareOverlay,
                            onCheckedChange = onWarmEyeCareChange,
                            testTag = "warm_eye_care_switch",
                        )

                        ComfortToggleRow(
                            title = strings.showCodeTitle,
                            subtitle = strings.showCodeDesc,
                            checked = uiState.comfortSettings.showCodeExamples,
                            onCheckedChange = onShowCodeExamplesChange,
                            testTag = "show_code_examples_switch",
                        )

                        ComfortToggleRow(
                            title = strings.showTipsTitle,
                            subtitle = strings.showTipsDesc,
                            checked = uiState.comfortSettings.showBeginnerTips,
                            onCheckedChange = onShowBeginnerTipsChange,
                            testTag = "show_beginner_tips_switch",
                        )
                    }
                }
            }

            // Web-to-Mobile Remaker Sync (All S1-S12)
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = strings.webSyncSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        val syncCountDesc = if (isArabic) {
                            "تم استخراج وتبسيط ${uiState.syncedSessionsMap.size} من 12 جلسة في بطاقات للهاتف"
                        } else {
                            "${uiState.syncedSessionsMap.size} of 12 sessions extracted & simplified into mobile cards"
                        }

                        ComfortToggleRow(
                            title = strings.autoSyncTitle,
                            subtitle = syncCountDesc,
                            checked = uiState.comfortSettings.autoCacheOffline,
                            onCheckedChange = onAutoCacheChange,
                            testTag = "auto_cache_switch",
                        )

                        if (uiState.offlineSync.isSyncing) {
                            LinearProgressIndicator(
                                progress = {
                                    uiState.offlineSync.completed.toFloat() / uiState.offlineSync.total.coerceAtLeast(1)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(MaterialTheme.shapes.extraSmall),
                            )
                        }

                        uiState.offlineSync.statusMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Button(
                            onClick = onSyncAllOffline,
                            enabled = !uiState.offlineSync.isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sync_all_offline_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (uiState.offlineSync.isSyncing) {
                                    "${strings.syncingBtn} ${uiState.offlineSync.completed}/${uiState.offlineSync.total}"
                                } else {
                                    strings.syncAllButton
                                }
                            )
                        }

                        OutlinedButton(
                            onClick = onClearSyncedSessions,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("clear_offline_cache_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${strings.clearCacheButton} (${uiState.syncedSessionsMap.size})")
                        }

                        OutlinedButton(
                            onClick = { showResetDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_progress_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.resetProgressButton)
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.resetDialogTitle) },
            text = { Text(strings.resetDialogText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    }
                ) {
                    Text(strings.resetBtn, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(strings.cancelBtn)
                }
            },
        )
    }
}

@Composable
private fun ComfortToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
