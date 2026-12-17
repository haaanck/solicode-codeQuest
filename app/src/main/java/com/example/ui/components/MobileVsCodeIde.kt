package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.appCopy
import com.example.util.OfflineTerminalEngine
import com.example.util.TerminalSessionState

private enum class IdePaneMode {
    SPLIT,
    EDITOR,
    TERMINAL,
}

@Composable
fun MobileVsCodeIde(
    terminalState: TerminalSessionState,
    isArabic: Boolean,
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
    val strings = appCopy(isArabic)
    var paneMode by rememberSaveable { mutableStateOf(IdePaneMode.SPLIT) }
    var inputCommand by rememberSaveable { mutableStateOf("") }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var newFileNameInput by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    val quickCommands = remember(terminalState.stageId) {
        OfflineTerminalEngine.quickCommandsForStage(terminalState.stageId)
    }

    val activeFileName = terminalState.activeFile
    val activeFileContent = terminalState.files[activeFileName] ?: ""
    val lineCount = remember(activeFileContent) { activeFileContent.lines().size.coerceAtLeast(1) }

    LaunchedEffect(terminalState.entries.size) {
        if (terminalState.entries.isNotEmpty()) {
            listState.animateScrollToItem(terminalState.entries.lastIndex)
        }
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // VS Code Top Action & Branch Bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "${terminalState.currentDir} (${terminalState.currentBranch})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            IconButton(
                                onClick = { showNewFileDialog = true },
                                modifier = Modifier.testTag("vscode_new_file_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = strings.newFileBtn,
                                )
                            }
                            IconButton(
                                onClick = onResetActiveFile,
                                modifier = Modifier.testTag("vscode_reset_file_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = strings.resetFileBtn,
                                )
                            }
                            FilledTonalButton(
                                onClick = onRunActiveFile,
                                modifier = Modifier.testTag("vscode_run_file_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.runFileBtn)
                            }
                        }
                    }

                    // View Switcher (Split | Editor | Terminal)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        IdePaneMode.entries.forEach { mode ->
                            val label = when (mode) {
                                IdePaneMode.SPLIT -> strings.layoutSplit
                                IdePaneMode.EDITOR -> strings.layoutEditor
                                IdePaneMode.TERMINAL -> strings.layoutTerminal
                            }
                            FilterChip(
                                selected = paneMode == mode,
                                onClick = { paneMode = mode },
                                label = { Text(label) },
                                modifier = Modifier.testTag("vscode_mode_${mode.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // VS Code Explorer / File Tabs Bar (always LTR for filenames)
            if (paneMode != IdePaneMode.TERMINAL) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            terminalState.openTabs.forEach { tabName ->
                                val isSelected = tabName == activeFileName
                                val isDirty = terminalState.modifiedFiles.contains(tabName)
                                Surface(
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable { onSelectTab(tabName) }
                                        .testTag("vscode_tab_$tabName"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Description,
                                            contentDescription = null,
                                            tint = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = if (isDirty) "$tabName •" else tabName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            maxLines = 1,
                                        )
                                        if (terminalState.openTabs.size > 1 && isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Close $tabName",
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(14.dp)
                                                    .clickable { onCloseTab(tabName) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Code Editor Pane with Line Numbers Gutter & Quick Snippet Bar
                val editorWeight = if (paneMode == IdePaneMode.EDITOR) 1f else 0.48f
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .weight(editorWeight)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                    ) {
                        val editorVerticalScroll = rememberScrollState()
                        val editorHorizontalScroll = rememberScrollState()

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(editorVerticalScroll)
                                .padding(vertical = 8.dp),
                        ) {
                            // Line numbers column
                            Column(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.End,
                            ) {
                                for (line in 1..lineCount) {
                                    Text(
                                        text = line.toString(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(editorHorizontalScroll)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                BasicTextField(
                                    value = activeFileContent,
                                    onValueChange = { updated ->
                                        onUpdateFileContent(activeFileName, updated)
                                    },
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 120.dp)
                                        .testTag("vscode_editor_input"),
                                )
                            }
                        }

                        // Mobile Quick Symbol Helper Bar for Comfortable Coding on Phone
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                "{ }" to "{}",
                                "( )" to "()",
                                "=>" to " => ",
                                ";" to ";",
                                "log" to "\nconsole.log();",
                                "SELECT" to "\nSELECT code, title FROM stages WHERE id <= 5;",
                            ).forEach { (label, snippet) ->
                                AssistChip(
                                    onClick = {
                                        onUpdateFileContent(activeFileName, activeFileContent + snippet)
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }

            if (paneMode == IdePaneMode.SPLIT) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            // Integrated Terminal Pane (always LTR for shell logs/commands)
            if (paneMode != IdePaneMode.EDITOR) {
                val termWeight = if (paneMode == IdePaneMode.TERMINAL) 1f else 0.52f
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .weight(termWeight)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "TERMINAL • ${terminalState.activeFile}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        val lastCmd = terminalState.entries.lastOrNull()?.command
                                        if (!lastCmd.isNullOrBlank() && lastCmd != "welcome") {
                                            inputCommand = lastCmd
                                        }
                                    },
                                    modifier = Modifier.testTag("terminal_recall_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = "Recall last command",
                                    )
                                }
                                IconButton(
                                    onClick = onResetTerminal,
                                    modifier = Modifier.testTag("terminal_clear_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteSweep,
                                        contentDescription = "Reset terminal",
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(terminalState.entries, key = { it.id }) { entry ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${entry.prompt} \$ ${entry.command}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Surface(
                                        color = if (entry.isError) {
                                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        },
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = entry.output,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (entry.isError) {
                                                MaterialTheme.colorScheme.onErrorContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            modifier = Modifier.padding(10.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Quick Terminal Commands
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            quickCommands.forEach { cmd ->
                                AssistChip(
                                    onClick = { onRunCommand(cmd) },
                                    label = {
                                        Text(
                                            text = cmd,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                )
                            }
                        }

                        // Command Prompt Input
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedTextField(
                                    value = inputCommand,
                                    onValueChange = { inputCommand = it },
                                    placeholder = {
                                        Text(
                                            text = strings.terminalInputHint,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    textStyle = MaterialTheme.typography.bodySmall,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(
                                        onSend = {
                                            if (inputCommand.isNotBlank()) {
                                                onRunCommand(inputCommand)
                                                inputCommand = ""
                                            }
                                        }
                                    ),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("terminal_command_input"),
                                )

                                FilledIconButton(
                                    onClick = {
                                        if (inputCommand.isNotBlank()) {
                                            onRunCommand(inputCommand)
                                            inputCommand = ""
                                        }
                                    },
                                    modifier = Modifier.testTag("terminal_run_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "Execute command",
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewFileDialog) {
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false },
            title = { Text(strings.newFileDialogTitle) },
            text = {
                OutlinedTextField(
                    value = newFileNameInput,
                    onValueChange = { newFileNameInput = it },
                    placeholder = { Text(strings.newFileHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newFileNameInput.isNotBlank()) {
                            onCreateFile(newFileNameInput.trim())
                            newFileNameInput = ""
                        }
                        showNewFileDialog = false
                    }
                ) {
                    Text(strings.createBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFileDialog = false }) {
                    Text(strings.cancelBtn)
                }
            },
        )
    }
}
