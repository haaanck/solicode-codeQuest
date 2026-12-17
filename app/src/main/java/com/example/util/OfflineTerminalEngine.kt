package com.example.util

import com.example.data.curriculum.CurriculumCatalog
import com.example.data.model.StageModule

data class TerminalEntry(
    val id: Long,
    val prompt: String,
    val command: String,
    val output: String,
    val isError: Boolean = false,
)

data class StageWorkspaceSnapshot(
    val stageId: Int,
    val files: Map<String, String>,
    val openTabs: List<String>,
    val activeFile: String,
    val currentBranch: String,
    val branches: List<String>,
    val stagedFiles: Set<String>,
    val modifiedFiles: Set<String>,
    val commits: List<String>,
    val jsVars: Map<String, String>,
)

data class TerminalSessionState(
    val stageId: Int = 1,
    val currentDir: String = "~/codequest/s1",
    val gitInitialized: Boolean = true,
    val currentBranch: String = "main",
    val branches: List<String> = listOf("main"),
    val stagedFiles: Set<String> = emptySet(),
    val modifiedFiles: Set<String> = setOf("index.html", "app.js"),
    val commits: List<String> = listOf("a1b2c3d chore: initialize stage workspace"),
    val files: Map<String, String> = defaultFilesForStage(CurriculumCatalog.getStage(1)),
    val openTabs: List<String> = listOf("app.js", "index.html", "styles.css", "schema.sql", "README.md"),
    val activeFile: String = defaultActiveFileForStage(1),
    val jsVars: Map<String, String> = mapOf("stage" to "1", "learner" to "\"Apprentice\""),
    val workspacesByStage: Map<Int, StageWorkspaceSnapshot> = emptyMap(),
    val entries: List<TerminalEntry> = listOf(
        TerminalEntry(
            id = 1L,
            prompt = "~/codequest/s1 (main)",
            command = "welcome",
            output = "VS Code Mobile Terminal ready! Edit code above and run `run`, `node app.js`, `sql schema.sql`, `git status`, or `help`.",
        )
    ),
)

fun defaultActiveFileForStage(stageId: Int): String = when (stageId) {
    1 -> "index.html"
    2, 3, 8 -> "styles.css"
    11 -> "schema.sql"
    4 -> "README.md"
    else -> "app.js"
}

fun defaultFilesForStage(stage: StageModule): Map<String, String> {
    val jsContent = buildString {
        appendLine("// ${stage.code}: ${stage.title}")
        appendLine("const xp = ${stage.totalPossibleXp};")
        appendLine("const scores = [10, 25, 40];")
        appendLine("console.log(\"Running ${stage.code} offline!\");")
        val snippet = stage.flashcards.firstOrNull()?.codeSnippet
        if (snippet != null && !snippet.trimStart().startsWith("<") && !snippet.contains("{") && snippet.length < 180) {
            appendLine(snippet)
        }
    }.trimEnd()

    return linkedMapOf(
        "index.html" to "<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />\n  <title>${stage.code} - ${stage.title}</title>\n</head>\n<body>\n  <main>\n    <h1>${stage.title}</h1>\n    <p>${stage.subtitle}</p>\n  </main>\n</body>\n</html>",
        "styles.css" to "*, *::before, *::after { box-sizing: border-box; }\n:root { --accent: #0f766e; }\nbody { margin: 0; line-height: 1.65; }\n.grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 1rem; }",
        "app.js" to jsContent,
        "schema.sql" to "-- ${stage.code} Offline Query\nSELECT code, title, estimated_min FROM stages WHERE id <= ${stage.id};",
        "README.md" to "# ${stage.code}: ${stage.title}\n\n${stage.overview}",
    )
}

object OfflineTerminalEngine {

    fun quickCommandsForStage(stageId: Int): List<String> = when (stageId) {
        1 -> listOf("run index.html", "ls", "git status", "help")
        2, 3, 8 -> listOf("run styles.css", "css box-sizing", "css grid", "git status")
        4 -> listOf("git status", "git switch -c feat/hero", "git add .", "git commit -m \"feat: mobile nav\"", "git log")
        5, 11 -> listOf("run schema.sql", "sql SELECT code, title FROM stages WHERE id <= 5;", "sql DESCRIBE stages;", "js calc(4, 4)")
        6, 7, 9, 10, 12 -> listOf("run app.js", "js [10, 25, 40].filter(n => n > 15)", "js [1, 2, 3].map(x => x * 2)", "git status")
        else -> listOf("run", "help", "ls", "git status")
    }

    fun switchStage(state: TerminalSessionState, targetStageId: Int): TerminalSessionState {
        if (state.stageId == targetStageId) return state
        val saved = state.workspacesByStage.toMutableMap()
        saved[state.stageId] = StageWorkspaceSnapshot(
            stageId = state.stageId,
            files = state.files,
            openTabs = state.openTabs,
            activeFile = state.activeFile,
            currentBranch = state.currentBranch,
            branches = state.branches,
            stagedFiles = state.stagedFiles,
            modifiedFiles = state.modifiedFiles,
            commits = state.commits,
            jsVars = state.jsVars,
        )

        val restored = saved[targetStageId]
        val stage = CurriculumCatalog.getStage(targetStageId)
        val nextFiles = restored?.files ?: defaultFilesForStage(stage)
        val nextTabs = restored?.openTabs ?: nextFiles.keys.toList()
        val nextActive = restored?.activeFile ?: defaultActiveFileForStage(stage.id)

        return state.copy(
            stageId = stage.id,
            currentDir = "~/codequest/s${stage.id}",
            files = nextFiles,
            openTabs = nextTabs,
            activeFile = nextActive,
            currentBranch = restored?.currentBranch ?: "main",
            branches = restored?.branches ?: listOf("main"),
            stagedFiles = restored?.stagedFiles ?: emptySet(),
            modifiedFiles = restored?.modifiedFiles ?: setOf("index.html", "app.js"),
            commits = restored?.commits ?: listOf("a1b2c3d chore: initialize ${stage.code} workspace"),
            jsVars = restored?.jsVars ?: mapOf("stage" to stage.id.toString(), "learner" to "\"Apprentice\""),
            workspacesByStage = saved,
        )
    }

    fun selectFileTab(state: TerminalSessionState, fileName: String): TerminalSessionState {
        if (!state.files.containsKey(fileName)) return state
        val updatedTabs = if (state.openTabs.contains(fileName)) state.openTabs else state.openTabs + fileName
        return state.copy(activeFile = fileName, openTabs = updatedTabs)
    }

    fun updateFileContent(state: TerminalSessionState, fileName: String, content: String): TerminalSessionState {
        val updatedFiles = state.files.toMutableMap().apply { put(fileName, content) }
        val updatedTabs = if (state.openTabs.contains(fileName)) state.openTabs else state.openTabs + fileName
        return state.copy(
            files = updatedFiles,
            openTabs = updatedTabs,
            activeFile = fileName,
            modifiedFiles = state.modifiedFiles + fileName,
            stagedFiles = state.stagedFiles - fileName,
        )
    }

    fun createFile(state: TerminalSessionState, rawName: String, initialContent: String? = null): TerminalSessionState {
        val cleanName = rawName.trim().replace(" ", "_")
        if (cleanName.isBlank()) return state
        val stage = CurriculumCatalog.getStage(state.stageId)
        val content = initialContent ?: when {
            cleanName.endsWith(".html") -> "<!DOCTYPE html>\n<html>\n<head>\n  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />\n</head>\n<body>\n  <main><h1>$cleanName</h1></main>\n</body>\n</html>"
            cleanName.endsWith(".css") -> "*, *::before, *::after { box-sizing: border-box; }\n"
            cleanName.endsWith(".sql") -> "SELECT code, title FROM stages WHERE id <= ${stage.id};"
            else -> "// $cleanName (${stage.code})\nconsole.log(\"Hello from $cleanName\");"
        }
        val updatedFiles = state.files.toMutableMap().apply { putIfAbsent(cleanName, content) }
        val updatedTabs = if (state.openTabs.contains(cleanName)) state.openTabs else state.openTabs + cleanName
        return state.copy(
            files = updatedFiles,
            openTabs = updatedTabs,
            activeFile = cleanName,
            modifiedFiles = state.modifiedFiles + cleanName,
        )
    }

    fun closeFileTab(state: TerminalSessionState, fileName: String): TerminalSessionState {
        if (state.openTabs.size <= 1) return state
        val nextTabs = state.openTabs.filterNot { it == fileName }
        val nextActive = if (state.activeFile == fileName) nextTabs.first() else state.activeFile
        return state.copy(openTabs = nextTabs, activeFile = nextActive)
    }

    fun resetActiveFile(state: TerminalSessionState): TerminalSessionState {
        val stage = CurriculumCatalog.getStage(state.stageId)
        val defaults = defaultFilesForStage(stage)
        val fileName = state.activeFile
        val defaultContent = defaults[fileName] ?: "// Clean file\n"
        val updatedFiles = state.files.toMutableMap().apply { put(fileName, defaultContent) }
        return state.copy(
            files = updatedFiles,
            modifiedFiles = state.modifiedFiles - fileName,
            stagedFiles = state.stagedFiles - fileName,
        )
    }

    fun execute(state: TerminalSessionState, rawInput: String): TerminalSessionState {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return state

        val prompt = "${state.currentDir} (${state.currentBranch})"
        val nextId = (state.entries.maxOfOrNull { it.id } ?: 0L) + 1L

        if (trimmed == "clear" || trimmed == "cls") {
            return state.copy(entries = emptyList())
        }

        val (output, updatedState, isError) = evaluateCommand(state, trimmed)
        val entry = TerminalEntry(
            id = nextId,
            prompt = prompt,
            command = trimmed,
            output = output,
            isError = isError,
        )
        return updatedState.copy(entries = (updatedState.entries + entry).takeLast(60))
    }

    private fun evaluateCommand(
        state: TerminalSessionState,
        cmd: String,
    ): Triple<String, TerminalSessionState, Boolean> {
        val stage = CurriculumCatalog.getStage(state.stageId)
        val lower = cmd.lowercase()

        return when {
            lower == "help" -> Triple(
                """
                VS Code Offline Terminal Commands:
                  run | run <file>         Run or lint the open editor file (.js/.sql/.html/.css/.md)
                  node <file>              Execute a JS workspace file (e.g. `node app.js`)
                  ls | pwd | cat <file> | touch <file> | rm <file>
                  echo "<text>" > <file>   Write text to a workspace file
                  stage                    Show active stage info (${stage.code})
                  git status | branch | switch -c <name> | add <.|file> | commit -m "<msg>" | log
                  js <expr>                Run JS math, strings, const/let, map/filter/join
                  sql <query>              Query offline `stages` table (SELECT / DESCRIBE)
                  css <box-sizing|flex|grid>  Print CSS helper snippet
                  clear                    Clear terminal screen
                """.trimIndent(),
                state,
                false,
            )

            lower == "pwd" -> Triple(state.currentDir, state, false)

            lower == "whoami" -> Triple("learner@codequest-vscode", state, false)

            lower == "stage" || lower == "info" -> Triple(
                "${stage.code}: ${stage.title}\nCategory: ${stage.category.label}\nURL: ${stage.sessionUrl}\nOverview: ${stage.overview}",
                state,
                false,
            )

            lower == "ls" || lower == "dir" -> {
                val listing = state.files.keys.sorted().joinToString("   ") { name ->
                    when {
                        state.stagedFiles.contains(name) -> "$name [staged]"
                        state.modifiedFiles.contains(name) -> "$name *"
                        else -> name
                    }
                }
                Triple(listing.ifEmpty { "(empty workspace)" }, state, false)
            }

            lower == "run" -> handleRunFile(state, state.activeFile)

            lower.startsWith("run ") -> handleRunFile(state, cmd.substring(4).trim())

            lower.startsWith("node -e ") -> handleJs(
                state,
                cmd.substring(8).trim().removeSurrounding("\"").removeSurrounding("'"),
            )

            lower.startsWith("node ") -> handleRunFile(state, cmd.substring(5).trim())

            lower.startsWith("cat ") -> {
                val filename = cmd.substring(4).trim()
                val content = state.files[filename]
                if (content != null) {
                    Triple(content, state, false)
                } else {
                    Triple("cat: $filename: No such file in ${state.currentDir}", state, true)
                }
            }

            lower.startsWith("touch ") -> {
                val filename = cmd.substring(6).trim()
                if (filename.isBlank()) {
                    Triple("usage: touch <filename>", state, true)
                } else {
                    val next = createFile(state, filename)
                    Triple("Created & opened $filename in editor", next, false)
                }
            }

            lower.startsWith("rm ") -> {
                val filename = cmd.substring(3).trim()
                if (!state.files.containsKey(filename)) {
                    Triple("rm: $filename: File not found", state, true)
                } else {
                    val remaining = state.files - filename
                    val nextTabs = state.openTabs.filterNot { it == filename }.ifEmpty { remaining.keys.take(1).toList() }
                    val nextActive = if (state.activeFile == filename) nextTabs.firstOrNull() ?: "" else state.activeFile
                    Triple(
                        "Removed $filename",
                        state.copy(
                            files = remaining,
                            openTabs = nextTabs,
                            activeFile = nextActive,
                            modifiedFiles = state.modifiedFiles - filename,
                            stagedFiles = state.stagedFiles - filename,
                        ),
                        false,
                    )
                }
            }

            lower.startsWith("echo ") -> handleEcho(state, cmd)

            lower.startsWith("git ") -> handleGit(state, cmd.substring(4).trim())

            lower.startsWith("js ") -> handleJs(state, cmd.substring(3).trim())

            lower.startsWith("sql ") -> handleSql(state, cmd.substring(4).trim())

            lower.startsWith("css ") -> handleCssCheat(state, cmd.substring(4).trim())

            else -> Triple(
                "Unknown command: '$cmd'. Type `help` or try `run`, `node app.js`, `git status`, `sql SELECT code, title FROM stages;`.",
                state,
                true,
            )
        }
    }

    private fun handleRunFile(
        state: TerminalSessionState,
        fileName: String,
    ): Triple<String, TerminalSessionState, Boolean> {
        val content = state.files[fileName]
            ?: return Triple("run: $fileName: File not found in ${state.currentDir}", state, true)

        return when {
            fileName.endsWith(".js", ignoreCase = true) || fileName.endsWith(".jsx", ignoreCase = true) -> {
                var runningState = state
                val logs = mutableListOf<String>()
                var hadError = false

                content.lines().forEachIndexed { idx, rawLine ->
                    val line = rawLine.trim()
                    if (line.isEmpty() || line.startsWith("//") || line.startsWith("#")) return@forEachIndexed
                    val (out, nextState, isErr) = handleJs(runningState, line)
                    runningState = nextState
                    if (isErr) {
                        hadError = true
                        logs.add("Line ${idx + 1}: $out")
                    } else if (out.isNotBlank() && !line.startsWith("const ") && !line.startsWith("let ") && !line.startsWith("var ")) {
                        logs.add(out)
                    }
                }
                val finalOutput = if (logs.isEmpty()) {
                    "Executed $fileName (${runningState.jsVars.size} variable(s) in scope)"
                } else {
                    logs.joinToString("\n")
                }
                Triple(finalOutput, runningState, hadError)
            }

            fileName.endsWith(".sql", ignoreCase = true) -> {
                val queries = content.lines()
                    .filter { it.isNotBlank() && !it.trimStart().startsWith("--") }
                    .joinToString(" ")
                    .split(";")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }

                if (queries.isEmpty()) {
                    return Triple("No SQL statements found in $fileName", state, true)
                }
                val outputs = mutableListOf<String>()
                var anyError = false
                var runningState = state
                queries.forEach { q ->
                    val (out, nextState, isErr) = handleSql(runningState, q)
                    runningState = nextState
                    if (isErr) anyError = true
                    outputs.add(out)
                }
                Triple(outputs.joinToString("\n\n"), runningState, anyError)
            }

            fileName.endsWith(".html", ignoreCase = true) -> {
                val checks = listOf(
                    "DOCTYPE" to content.contains("<!DOCTYPE", ignoreCase = true),
                    "Mobile viewport meta" to content.contains("viewport", ignoreCase = true),
                    "Semantic <main> landmark" to content.contains("<main", ignoreCase = true),
                    "Accessible <h1..h3> heading" to (content.contains("<h1", ignoreCase = true) || content.contains("<h2", ignoreCase = true)),
                )
                val report = checks.joinToString("\n") { (label, ok) ->
                    if (ok) "  [PASS] $label" else "  [WARN] Missing $label"
                }
                Triple("HTML5 Mobile Audit ($fileName):\n$report", state, false)
            }

            fileName.endsWith(".css", ignoreCase = true) -> {
                val checks = listOf(
                    "box-sizing: border-box" to content.contains("border-box", ignoreCase = true),
                    "Relative sizing (rem/fr/%)" to (content.contains("rem") || content.contains("fr") || content.contains("%")),
                    "Flexbox or Grid layout" to (content.contains("flex") || content.contains("grid")),
                )
                val report = checks.joinToString("\n") { (label, ok) ->
                    if (ok) "  [PASS] $label" else "  [INFO] Consider adding $label"
                }
                Triple("CSS Responsive Check ($fileName):\n$report", state, false)
            }

            else -> Triple("Preview ($fileName):\n${content.take(400)}", state, false)
        }
    }

    private fun handleEcho(
        state: TerminalSessionState,
        cmd: String,
    ): Triple<String, TerminalSessionState, Boolean> {
        val body = cmd.substring(5).trim()
        val redirectIdx = body.indexOf(">")
        return if (redirectIdx > 0) {
            val text = body.substring(0, redirectIdx).trim().removeSurrounding("\"").removeSurrounding("'")
            val file = body.substring(redirectIdx + 1).trim()
            if (file.isBlank()) {
                Triple("echo: missing target filename after '>'", state, true)
            } else {
                val updatedFiles = state.files.toMutableMap().apply { put(file, text) }
                val updatedTabs = if (state.openTabs.contains(file)) state.openTabs else state.openTabs + file
                Triple(
                    "Wrote ${text.length} chars to $file",
                    state.copy(
                        files = updatedFiles,
                        openTabs = updatedTabs,
                        modifiedFiles = state.modifiedFiles + file,
                    ),
                    false,
                )
            }
        } else {
            Triple(body.removeSurrounding("\"").removeSurrounding("'"), state, false)
        }
    }

    private fun handleGit(
        state: TerminalSessionState,
        sub: String,
    ): Triple<String, TerminalSessionState, Boolean> {
        return when {
            sub == "init" -> Triple(
                "Initialized Git repository in ${state.currentDir}/.git/",
                state.copy(gitInitialized = true),
                false,
            )

            sub == "status" -> {
                val staged = if (state.stagedFiles.isEmpty()) "  (none)" else state.stagedFiles.joinToString("\n") { "  staged:   $it" }
                val unstaged = if (state.modifiedFiles.isEmpty()) "  (clean)" else state.modifiedFiles.joinToString("\n") { "  modified: $it" }
                Triple(
                    "On branch ${state.currentBranch}\nChanges to be committed:\n$staged\nChanges not staged:\n$unstaged",
                    state,
                    false,
                )
            }

            sub == "branch" -> {
                val list = state.branches.joinToString("\n") { b ->
                    if (b == state.currentBranch) "* $b" else "  $b"
                }
                Triple(list, state, false)
            }

            sub.startsWith("switch -c ") || sub.startsWith("checkout -b ") -> {
                val branchName = sub.substringAfterLast(" ").trim()
                if (branchName.isBlank()) {
                    Triple("git: branch name cannot be empty", state, true)
                } else {
                    val updatedBranches = if (state.branches.contains(branchName)) state.branches else state.branches + branchName
                    Triple(
                        "Switched to a new branch '$branchName'",
                        state.copy(currentBranch = branchName, branches = updatedBranches),
                        false,
                    )
                }
            }

            sub.startsWith("switch ") || sub.startsWith("checkout ") -> {
                val branchName = sub.substringAfter(" ").trim()
                if (!state.branches.contains(branchName)) {
                    Triple("error: branch '$branchName' not found. Create it with `git switch -c $branchName`", state, true)
                } else {
                    Triple("Switched to branch '$branchName'", state.copy(currentBranch = branchName), false)
                }
            }

            sub.startsWith("add ") -> {
                val target = sub.substring(4).trim()
                if (target == ".") {
                    if (state.modifiedFiles.isEmpty()) {
                        Triple("Working tree clean — nothing new to stage.", state, false)
                    } else {
                        Triple(
                            "Staged ${state.modifiedFiles.size} file(s) for commit.",
                            state.copy(
                                stagedFiles = state.stagedFiles + state.modifiedFiles,
                                modifiedFiles = emptySet(),
                            ),
                            false,
                        )
                    }
                } else if (state.files.containsKey(target)) {
                    Triple(
                        "Staged $target",
                        state.copy(
                            stagedFiles = state.stagedFiles + target,
                            modifiedFiles = state.modifiedFiles - target,
                        ),
                        false,
                    )
                } else {
                    Triple("pathspec '$target' did not match any files", state, true)
                }
            }

            sub.startsWith("commit") -> {
                val msgMatch = Regex("""-m\s+["'](.+?)["']""").find(sub)
                val msg = msgMatch?.groupValues?.getOrNull(1)
                if (msg.isNullOrBlank()) {
                    Triple("error: please provide a commit message, e.g. git commit -m \"feat: add layout\"", state, true)
                } else if (state.stagedFiles.isEmpty()) {
                    Triple("nothing to commit (run `git add .` first)", state, true)
                } else {
                    val hash = Integer.toHexString((msg.hashCode() and 0xFFFFFFF) or 0x1000000).take(7)
                    Triple(
                        "[${state.currentBranch} $hash] $msg (${state.stagedFiles.size} file(s) committed)",
                        state.copy(
                            stagedFiles = emptySet(),
                            commits = listOf("$hash $msg [${state.currentBranch}]") + state.commits,
                        ),
                        false,
                    )
                }
            }

            sub == "log" -> Triple(state.commits.joinToString("\n"), state, false)

            else -> Triple("git: unsupported subcommand '$sub'. Try status, branch, switch -c, add ., commit -m \"...\", log.", state, true)
        }
    }

    private fun handleJs(
        state: TerminalSessionState,
        exprRaw: String,
    ): Triple<String, TerminalSessionState, Boolean> {
        val expr = exprRaw.trim().removeSuffix(";")
        if (expr.isBlank()) return Triple("usage: js <expression>", state, true)

        val assignMatch = Regex("""^(const|let|var)\s+([a-zA-Z_]\w*)\s*=\s*(.+)$""").find(expr)
        if (assignMatch != null) {
            val varName = assignMatch.groupValues[2]
            val rhs = assignMatch.groupValues[3]
            val (evalOut, isErr) = evalJsExpression(rhs, state.jsVars)
            return if (isErr) {
                Triple(evalOut, state, true)
            } else {
                Triple(
                    "$varName = $evalOut",
                    state.copy(jsVars = state.jsVars + (varName to evalOut)),
                    false,
                )
            }
        }

        val unwrapped = if (expr.startsWith("console.log(") && expr.endsWith(")")) {
            expr.removePrefix("console.log(").dropLast(1).trim()
        } else {
            expr
        }
        val (result, isErr) = evalJsExpression(unwrapped, state.jsVars)
        return Triple(result, state, isErr)
    }

    private fun evalJsExpression(expr: String, vars: Map<String, String>): Pair<String, Boolean> {
        // Skip replacing inside quoted string literals cleanly by evaluating simple string literals first
        val rawTrimmed = expr.trim()
        if ((rawTrimmed.startsWith("\"") && rawTrimmed.endsWith("\"") && rawTrimmed.count { it == '"' } == 2) ||
            (rawTrimmed.startsWith("'") && rawTrimmed.endsWith("'") && rawTrimmed.count { it == '\'' } == 2)
        ) {
            return rawTrimmed.drop(1).dropLast(1) to false
        }

        val substituted = vars.entries.fold(expr) { acc, (k, v) ->
            acc.replace(Regex("""\b$k\b"""), v)
        }.trim()

        Regex("""^calc\(\s*(-?\d+)\s*,\s*(-?\d+)\s*\)$""").find(substituted)?.let { m ->
            val a = m.groupValues[1].toInt()
            val b = m.groupValues[2].toInt()
            return if (b <= 0) "0%" to false else "${Math.round((a.toDouble() / b) * 100)}%" to false
        }

        if (substituted.startsWith("typeof ")) {
            val inner = substituted.removePrefix("typeof ").trim()
            val t = when {
                inner.startsWith("\"") || inner.startsWith("'") -> "string"
                inner == "true" || inner == "false" -> "boolean"
                inner.toDoubleOrNull() != null -> "number"
                inner.startsWith("[") -> "object"
                else -> "undefined"
            }
            return "\"$t\"" to false
        }

        Regex("""^["']([^"']*)["']\.(toUpperCase\(\)|toLowerCase\(\)|trim\(\)|length)$""").find(substituted)?.let { m ->
            val s = m.groupValues[1]
            return when (m.groupValues[2]) {
                "toUpperCase()" -> "\"${s.uppercase()}\"" to false
                "toLowerCase()" -> "\"${s.lowercase()}\"" to false
                "trim()" -> "\"${s.trim()}\"" to false
                "length" -> s.length.toString() to false
                else -> substituted to false
            }
        }

        Regex("""^\[([^\]]*)\]\.(map|filter|length|join)\(([^)]*)\)$""").find(substituted)?.let { m ->
            val nums = m.groupValues[1].split(",").mapNotNull { it.trim().toDoubleOrNull() }
            val op = m.groupValues[2]
            val arg = m.groupValues[3].trim()
            return when (op) {
                "map" -> {
                    val lambda = Regex("""([a-zA-Z_]\w*)\s*=>\s*(.+)""").find(arg)
                        ?: return "SyntaxError: expected arrow fn like x => x * 2" to true
                    val param = lambda.groupValues[1]
                    val body = lambda.groupValues[2]
                    val mapped = nums.map { n ->
                        val bodyExpr = body.replace(Regex("""\b$param\b"""), formatNum(n))
                        evalSimpleMath(bodyExpr) ?: return "SyntaxError in map body: $body" to true
                    }
                    "[${mapped.joinToString(", ") { formatNum(it) }}]" to false
                }
                "filter" -> {
                    val lambda = Regex("""([a-zA-Z_]\w*)\s*=>\s*(.+)""").find(arg)
                        ?: return "SyntaxError: expected predicate like x => x > 10" to true
                    val param = lambda.groupValues[1]
                    val body = lambda.groupValues[2]
                    val filtered = nums.filter { n ->
                        val cond = body.replace(Regex("""\b$param\b"""), formatNum(n))
                        evalComparison(cond) ?: return "SyntaxError in filter predicate: $body" to true
                    }
                    "[${filtered.joinToString(", ") { formatNum(it) }}]" to false
                }
                "join" -> {
                    val sep = arg.removeSurrounding("\"").removeSurrounding("'")
                    "\"${nums.joinToString(sep) { formatNum(it) }}\"" to false
                }
                else -> nums.size.toString() to false
            }
        }

        if (substituted.endsWith(".length") && substituted.startsWith("[")) {
            val items = substituted.substringAfter("[").substringBefore("]")
                .split(",").count { it.isNotBlank() }
            return items.toString() to false
        }

        if (substituted.contains("===") || substituted.contains("!==") ||
            substituted.contains(">=") || substituted.contains("<=") ||
            substituted.contains(">") || substituted.contains("<")
        ) {
            evalComparison(substituted)?.let { return it.toString() to false }
        }

        evalSimpleMath(substituted)?.let { return formatNum(it) to false }

        return if (substituted.startsWith("\"") || substituted.startsWith("'")) {
            substituted to false
        } else {
            "Evaluated: $substituted" to false
        }
    }

    private fun evalSimpleMath(input: String): Double? {
        val clean = input.replace(" ", "")
        if (clean.isEmpty()) return null
        clean.toDoubleOrNull()?.let { return it }
        val opMatch = Regex("""^(-?\d+(?:\.\d+)?)([+\-*/%])(-?\d+(?:\.\d+)?)$""").find(clean) ?: return null
        val a = opMatch.groupValues[1].toDoubleOrNull() ?: return null
        val b = opMatch.groupValues[3].toDoubleOrNull() ?: return null
        return when (opMatch.groupValues[2]) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if (b != 0.0) a / b else null
            "%" -> if (b != 0.0) a % b else null
            else -> null
        }
    }

    private fun evalComparison(input: String): Boolean? {
        val clean = input.trim()
        val ops = listOf("===", "!==", ">=", "<=", ">", "<")
        val op = ops.firstOrNull { clean.contains(it) } ?: return null
        val parts = clean.split(op, limit = 2)
        if (parts.size != 2) return null
        val lhs = parts[0].trim()
        val rhs = parts[1].trim()
        val lNum = lhs.toDoubleOrNull()
        val rNum = rhs.toDoubleOrNull()
        return if (lNum != null && rNum != null) {
            when (op) {
                "===" -> lNum == rNum
                "!==" -> lNum != rNum
                ">" -> lNum > rNum
                "<" -> lNum < rNum
                ">=" -> lNum >= rNum
                "<=" -> lNum <= rNum
                else -> null
            }
        } else {
            when (op) {
                "===" -> lhs == rhs
                "!==" -> lhs != rhs
                else -> null
            }
        }
    }

    private fun formatNum(d: Double): String =
        if (d % 1.0 == 0.0) d.toLong().toString() else String.format("%.2f", d)

    private fun handleSql(
        state: TerminalSessionState,
        rawQuery: String,
    ): Triple<String, TerminalSessionState, Boolean> {
        val q = rawQuery.trim().removeSuffix(";").trim()
        val lower = q.lowercase()

        if (lower == "show tables") {
            return Triple("Tables:\n- stages (id, code, title, category, estimated_min, xp)", state, false)
        }
        if (lower == "describe stages" || lower == "desc stages") {
            return Triple(
                "stages:\n  id INTEGER PRIMARY KEY\n  code TEXT (S1..S12)\n  title TEXT\n  category TEXT\n  estimated_min INTEGER\n  xp INTEGER",
                state,
                false,
            )
        }

        val selectMatch = Regex("""^select\s+(.+?)\s+from\s+stages(?:\s+where\s+(.+?))?(?:\s+limit\s+(\d+))?$""", RegexOption.IGNORE_CASE)
            .find(q) ?: return Triple(
            "SQL syntax hint: Try `sql SELECT code, title FROM stages WHERE id <= 5;` or `sql DESCRIBE stages;`",
            state,
            true,
        )

        val colsRaw = selectMatch.groupValues[1].trim()
        val whereRaw = selectMatch.groupValues[2].trim()
        val limit = selectMatch.groupValues[3].toIntOrNull() ?: 12

        var rows = CurriculumCatalog.stages
        if (whereRaw.isNotEmpty()) {
            val idCond = Regex("""id\s*(<=|>=|=|<|>)\s*(\d+)""", RegexOption.IGNORE_CASE).find(whereRaw)
            if (idCond != null) {
                val op = idCond.groupValues[1]
                val target = idCond.groupValues[2].toInt()
                rows = rows.filter { s ->
                    when (op) {
                        "<=" -> s.id <= target
                        ">=" -> s.id >= target
                        "=" -> s.id == target
                        "<" -> s.id < target
                        ">" -> s.id > target
                        else -> true
                    }
                }
            }
        }
        rows = rows.take(limit.coerceIn(1, 12))

        val cols = if (colsRaw == "*") {
            listOf("code", "title", "estimated_min", "xp")
        } else {
            colsRaw.split(",").map { it.trim().lowercase() }
        }

        val header = cols.joinToString(" | ")
        val lines = rows.map { s ->
            cols.joinToString(" | ") { col ->
                when (col) {
                    "id" -> s.id.toString()
                    "code" -> s.code
                    "title" -> s.title
                    "category" -> s.category.label
                    "estimated_min" -> "${s.estimatedMinutes}m"
                    "xp" -> s.totalPossibleXp.toString()
                    else -> "?"
                }
            }
        }
        val out = (listOf(header, "-".repeat(header.length.coerceAtMost(42))) + lines + "(${rows.size} row(s))")
            .joinToString("\n")
        return Triple(out, state, false)
    }

    private fun handleCssCheat(
        state: TerminalSessionState,
        topic: String,
    ): Triple<String, TerminalSessionState, Boolean> {
        val out = when (topic.lowercase()) {
            "box-sizing" -> "*, *::before, *::after { box-sizing: border-box; }"
            "flex" -> ".row { display: flex; justify-content: space-between; align-items: center; gap: 1rem; flex-wrap: wrap; }"
            "grid" -> ".grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 1rem; }"
            else -> "Try: css box-sizing | css flex | css grid"
        }
        return Triple(out, state, false)
    }
}
