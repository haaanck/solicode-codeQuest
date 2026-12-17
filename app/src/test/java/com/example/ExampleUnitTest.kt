package com.example

import com.example.data.curriculum.CurriculumCatalog
import com.example.data.local.AppLanguage
import com.example.ui.components.diagramDrawableForStage
import com.example.util.OfflineTerminalEngine
import com.example.util.SiteContentExtractor
import com.example.util.TerminalSessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun curriculum_hasTwelveOrderedStagesInEnglishAndArabicWithDistinctIllustrations() {
        val enStages = CurriculumCatalog.stages(AppLanguage.ENGLISH)
        val arStages = CurriculumCatalog.stages(AppLanguage.ARABIC)
        assertEquals(12, enStages.size)
        assertEquals(12, arStages.size)

        val uniqueDrawables = (1..12).map { diagramDrawableForStage(it) }.toSet()
        assertEquals("Each stage S1..S12 must have a unique illustration", 12, uniqueDrawables.size)

        listOf(enStages, arStages).forEach { stages ->
            stages.forEachIndexed { index, stage ->
                val expectedId = index + 1
                assertEquals(expectedId, stage.id)
                assertEquals("S$expectedId", stage.code)
                assertEquals(
                    "https://solicode-web-mobile.github.io/autoformations-web/sessions/s$expectedId/",
                    stage.sessionUrl,
                )
                assertTrue("Stage ${stage.code} should have title", stage.title.isNotBlank())
                assertTrue("Stage ${stage.code} should have simpleSummary", stage.simpleSummary.isNotBlank())
                assertTrue("Stage ${stage.code} should have learningUnits", stage.learningUnits.isNotEmpty())
                assertTrue("Stage ${stage.code} should have workshopTasks", stage.workshopTasks.isNotEmpty())
                assertTrue("Stage ${stage.code} should have cheatSheet", stage.cheatSheet.size >= 3)
                assertTrue("Stage ${stage.code} should have flashcards", stage.flashcards.size >= 3)
                assertTrue(
                    "Stage ${stage.code} challenge answer index out of range",
                    stage.challenge.correctOptionIndex in stage.challenge.options.indices,
                )
                assertTrue("Stage ${stage.code} should have quiz questions", stage.quizQuestions.size >= 4)
                stage.quizQuestions.forEach { q ->
                    assertTrue(
                        "Stage ${stage.code} question ${q.id} correctIndex out of range",
                        q.correctIndex in q.options.indices,
                    )
                }
            }
        }

        val s5En = CurriculumCatalog.getStage(5, AppLanguage.ENGLISH)
        assertTrue(s5En.title.contains("MLD"))
        assertTrue(s5En.title.contains("Functions"))

        val s5Ar = CurriculumCatalog.getStage(5, AppLanguage.ARABIC)
        assertTrue(s5Ar.title.contains("MLD"))
        assertTrue(s5Ar.simpleSummary.any { it in '\u0600'..'\u06FF' })
    }

    @Test
    fun siteContentExtractor_stripsNavFooterAndRemakesEnglishAndArabicMobileUnits() {
        val s5 = CurriculumCatalog.getStage(5)
        val sampleMainHtml = """
            <!DOCTYPE html>
            <html>
            <head><title>S5 — DONNÉES FICHIERS & FONCTIONS</title></head>
            <body>
              <nav><a href="/">Home</a><a href="/about">About</a></nav>
              <main>
                <h1>S5 — DONNÉES FICHIERS & FONCTIONS</h1>
                <h2>Construire le MLD</h2>
                <p>Apprendre à transformer les entités et les relations en clés étrangères.</p>
                <ul>
                  <li>1. Transformer les entités en tables</li>
                  <li>2. Transformer les relations en clés étrangères</li>
                  <li>3. Transformer le MCD complet en MLD</li>
                </ul>
                <pre><code>Learner(id PK, name, #cohort_id FK)</code></pre>
                <a href="./uas2/fonctions.html">Créer et utiliser des fonctions</a>
                <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide/Functions">MDN Functions</a>
              </main>
              <footer><p>Copyright SoliCode</p></footer>
            </body>
            </html>
        """.trimIndent()

        val subLinks = SiteContentExtractor.extractInternalSubLinks(sampleMainHtml, s5.sessionUrl)
        assertEquals(1, subLinks.size)
        assertEquals(
            "https://solicode-web-mobile.github.io/autoformations-web/sessions/s5/uas2/fonctions.html",
            subLinks.first(),
        )

        val subHtml = """
            <html><body><main>
              <h1>Créer et utiliser des fonctions</h1>
              <p>Comprendre les paramètres et la valeur de retour.</p>
              <pre><code>function sum(a, b) { return a + b; }</code></pre>
            </main></body></html>
        """.trimIndent()

        val remadeEn = SiteContentExtractor.remakeSessionFromPages(
            stage = s5,
            mainUrl = s5.sessionUrl,
            mainHtml = sampleMainHtml,
            subPagesHtml = mapOf(subLinks.first() to subHtml),
            language = AppLanguage.ENGLISH,
        )

        assertTrue(remadeEn.sourceTitle.contains("File Data & Functions"))
        assertEquals(1, remadeEn.subPagesParsed)
        assertTrue(remadeEn.units.size >= 2)
        val allTextEn = remadeEn.units.flatMap { it.items }.joinToString(" ") {
            "${it.title} ${it.summary} ${it.bullets.joinToString()}"
        }
        assertTrue(allTextEn.contains("Build the Logical Data Model (MLD)"))
        assertTrue(allTextEn.contains("Turn Entities into Tables"))
        assertFalse(allTextEn.contains("Copyright SoliCode"))
        assertFalse(allTextEn.contains("<main>"))

        val remadeAr = SiteContentExtractor.remakeSessionFromPages(
            stage = CurriculumCatalog.getStage(5, AppLanguage.ARABIC),
            mainUrl = s5.sessionUrl,
            mainHtml = sampleMainHtml,
            subPagesHtml = mapOf(subLinks.first() to subHtml),
            language = AppLanguage.ARABIC,
        )
        val allTextAr = remadeAr.units.flatMap { it.items }.joinToString(" ") {
            "${it.title} ${it.summary} ${it.bullets.joinToString()}"
        }
        assertTrue(allTextAr.any { it in '\u0600'..'\u06FF' })

        val encodedUnits = SiteContentExtractor.serializeUnits(remadeEn.units)
        val decodedUnits = SiteContentExtractor.deserializeUnits(encodedUnits)
        assertEquals(remadeEn.units.size, decodedUnits.size)
        assertEquals(remadeEn.units.first().items.first().title, decodedUnits.first().items.first().title)

        val encodedLinks = SiteContentExtractor.serializeLinks(remadeEn.links)
        val decodedLinks = SiteContentExtractor.deserializeLinks(encodedLinks)
        assertEquals(remadeEn.links.size, decodedLinks.size)
    }

    @Test
    fun offlineTerminal_supportsGitBranchAddCommitAndLog() {
        var state = TerminalSessionState()
        state = OfflineTerminalEngine.execute(state, "git switch -c feat/mld")
        assertEquals("feat/mld", state.currentBranch)
        assertFalse(state.entries.last().isError)

        state = OfflineTerminalEngine.execute(state, "git add .")
        assertTrue(state.modifiedFiles.isEmpty())
        assertTrue(state.stagedFiles.contains("index.html"))

        state = OfflineTerminalEngine.execute(state, "git commit -m \"feat: add mld tables\"")
        assertTrue(state.stagedFiles.isEmpty())
        assertTrue(state.entries.last().output.contains("feat/mld"))

        state = OfflineTerminalEngine.execute(state, "git log")
        assertTrue(state.entries.last().output.contains("feat: add mld tables"))
    }

    @Test
    fun offlineTerminal_preservesStateAcrossSqlCssAndVsCodeEditsAndStageSwitches() {
        var state = OfflineTerminalEngine.switchStage(TerminalSessionState(), 5)
        state = OfflineTerminalEngine.execute(state, "git switch -c feat/queries")
        state = OfflineTerminalEngine.execute(state, "js const bonus = 10 + 15")
        state = OfflineTerminalEngine.createFile(state, "practice.js", "const a = 7;\nconsole.log(\"ResultReady\");")

        // Regression check: sql and css commands must NOT wipe stageId, branch, files, or jsVars
        state = OfflineTerminalEngine.execute(state, "sql SELECT code, title FROM stages WHERE id <= 5;")
        assertEquals(5, state.stageId)
        assertEquals("feat/queries", state.currentBranch)
        assertEquals("25", state.jsVars["bonus"])
        assertTrue(state.files.containsKey("practice.js"))
        assertTrue(state.entries.last().output.contains("5 row(s)"))

        state = OfflineTerminalEngine.execute(state, "css grid")
        assertEquals(5, state.stageId)
        assertEquals("feat/queries", state.currentBranch)

        // VS Code run file execution against edited workspace files
        state = OfflineTerminalEngine.execute(state, "run practice.js")
        assertTrue(state.entries.last().output.contains("ResultReady"))
        assertEquals("7", state.jsVars["a"])

        state = OfflineTerminalEngine.execute(state, "run schema.sql")
        assertTrue(state.entries.last().output.contains("S5"))

        // Switching to another stage and back must preserve edited files
        state = OfflineTerminalEngine.switchStage(state, 9)
        assertEquals(9, state.stageId)
        state = OfflineTerminalEngine.switchStage(state, 5)
        assertEquals(5, state.stageId)
        assertTrue(state.files.containsKey("practice.js"))
        assertEquals("feat/queries", state.currentBranch)

        // JS helpers check
        state = OfflineTerminalEngine.execute(state, "js [1, 2, 3].map(x => x * 2)")
        assertEquals("[2, 4, 6]", state.entries.last().output)

        state = OfflineTerminalEngine.execute(state, "js [5, 12, 20].filter(n => n > 10)")
        assertEquals("[12, 20]", state.entries.last().output)

        state = OfflineTerminalEngine.execute(state, "js calc(4, 4)")
        assertEquals("100%", state.entries.last().output)

        state = OfflineTerminalEngine.execute(state, "clear")
        assertTrue(state.entries.isEmpty())
    }
}
