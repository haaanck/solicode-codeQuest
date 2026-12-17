package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.appCopy
import com.example.ui.components.MobileLessonReader
import com.example.ui.viewmodel.AppUiState

@Composable
fun ResourceHubScreen(
    uiState: AppUiState,
    onSelectStage: (Int) -> Unit,
    onSyncStageFromSite: (Int) -> Unit,
    onMarkLessonRead: (Int) -> Unit,
    onTryInTerminal: (Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = appCopy(uiState.isArabic)
    val activeStage = uiState.stages.firstOrNull { it.id == uiState.comfortSettings.activeStageId }
        ?: uiState.stages.first()
    val progress = uiState.progressMap[activeStage.id]
    val syncedSession = uiState.syncedSessionsMap[activeStage.id]

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.stages.forEach { stage ->
                    val isSelected = stage.id == activeStage.id
                    val isSynced = uiState.syncedSessionsMap.containsKey(stage.id)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectStage(stage.id) },
                        label = {
                            Text(if (isSynced) "${stage.code} • ${strings.siteRemadeBadge}" else stage.code)
                        },
                        modifier = Modifier.testTag("resource_chip_s${stage.id}"),
                    )
                }
            }
        }

        MobileLessonReader(
            stage = activeStage,
            syncedSession = syncedSession,
            isOnline = uiState.isOnline,
            isSyncingThisStage = uiState.syncingStageId == activeStage.id,
            comfortSettings = uiState.comfortSettings,
            isLessonMarkedRead = progress?.lessonRead == true,
            onSyncStageFromSite = onSyncStageFromSite,
            onMarkLessonRead = onMarkLessonRead,
            onTryInTerminal = { command -> onTryInTerminal(activeStage.id, command) },
            modifier = Modifier.weight(1f),
        )
    }
}
