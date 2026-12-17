package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.appCopy
import com.example.ui.components.MobileVsCodeIde
import com.example.ui.components.diagramDrawableForStage
import com.example.ui.viewmodel.AppUiState

@Composable
fun TerminalSandboxScreen(
    uiState: AppUiState,
    onSelectStage: (Int) -> Unit,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onUpdateFileContent: (String, String) -> Unit,
    onCreateFile: (String) -> Unit,
    onRunActiveFile: () -> Unit,
    onResetActiveFile: () -> Unit,
    onRunCommand: (String) -> Unit,
    onResetTerminal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = appCopy(uiState.isArabic)
    val activeStage = uiState.stages.firstOrNull { it.id == uiState.terminalState.stageId }
        ?: uiState.stages.first()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // VS Code Workspace Banner with unique S1..S12 illustration
            ElevatedCard(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp),
                ) {
                    Image(
                        painter = painterResource(id = diagramDrawableForStage(activeStage.id)),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.24f,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
                                        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f),
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${strings.vscodeTitle} • ${activeStage.code}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.vscodeSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Stage Workspace Selector Strip (S1..S12)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                uiState.stages.forEach { stage ->
                    FilterChip(
                        selected = stage.id == uiState.terminalState.stageId,
                        onClick = { onSelectStage(stage.id) },
                        label = { Text(stage.code) },
                        modifier = Modifier.testTag("terminal_stage_chip_s${stage.id}"),
                    )
                }
            }

            MobileVsCodeIde(
                terminalState = uiState.terminalState,
                isArabic = uiState.isArabic,
                onSelectTab = onSelectTab,
                onCloseTab = onCloseTab,
                onUpdateFileContent = onUpdateFileContent,
                onCreateFile = onCreateFile,
                onRunActiveFile = onRunActiveFile,
                onResetActiveFile = onResetActiveFile,
                onRunCommand = onRunCommand,
                onResetTerminal = onResetTerminal,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        }
    }
}
