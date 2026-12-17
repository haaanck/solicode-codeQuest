package com.example.util

import com.example.data.local.AppLanguage
import com.example.data.model.StageModule
import com.example.data.model.SyncedLessonItem
import com.example.data.model.SyncedMobileSession
import com.example.data.model.SyncedResourceLink
import com.example.data.model.SyncedUnitItem
import java.net.URI

/**
 * Extracts raw HTML from SoliCode session pages (S1..S12 and their internal module sub-pages)
 * in memory and remakes them into simplified, plain-English or Arabic, mobile-native lesson units.
 * Raw HTML is never stored.
 */
object SiteContentExtractor {

    private val FRENCH_TO_ENGLISH_PHRASES = listOf(
        "données fichiers & fonctions" to "File Data & Functions",
        "données fichiers et fonctions" to "File Data & Functions",
        "construire le mld" to "Build the Logical Data Model (MLD)",
        "transformer les entités en tables" to "Turn Entities into Tables",
        "transformer les relations en clés étrangères" to "Turn Relationships into Foreign Keys",
        "transformer le mcd complet en mld" to "Convert Full MCD into MLD",
        "créer et utiliser des fonctions" to "Create & Use Functions",
        "comprendre les fonctions" to "Understand Functions",
        "créer et appeler une fonction" to "Create & Call a Function",
        "utiliser les paramètres et le retour" to "Use Parameters & Return Values",
        "organiser un traitement avec des fonctions" to "Organize Logic with Functions",
        "apprentissage (uas)" to "Learning Units",
        "apprentissage" to "Learning",
        "mise en pratique" to "Hands-on Practice",
        "travaux pratiques" to "Practical Lab",
        "étude de cas" to "Case Study",
        "résumé" to "Quick Summary",
        "synthèse" to "Summary",
        "objectifs pédagogiques" to "Learning Goals",
        "objectifs" to "Goals",
        "prérequis" to "Prerequisites",
        "ressources complémentaires" to "Extra Resources",
        "ressources" to "Resources",
        "exercice" to "Exercise",
        "exercices" to "Exercises",
        "atelier" to "Workshop",
        "évaluation" to "Assessment",
        "introduction" to "Introduction",
        "conclusion" to "Key Takeaway",
        "exemple" to "Example",
        "exemples" to "Examples",
        "remarque" to "Note",
        "attention" to "Watch Out",
        "astuce" to "Pro Tip",
        "définition" to "Definition",
        "syntaxe" to "Syntax",
        "clé primaire" to "Primary Key",
        "clés primaires" to "Primary Keys",
        "clé étrangère" to "Foreign Key",
        "clés étrangères" to "Foreign Keys",
        "entité" to "entity",
        "entités" to "entities",
        "cardinalité" to "cardinality",
        "cardinalités" to "cardinalities",
        "association" to "relationship",
        "associations" to "relationships",
        "paramètre" to "parameter",
        "paramètres" to "parameters",
        "valeur de retour" to "return value",
        "fonction" to "function",
        "fonctions" to "functions",
        "variable" to "variable",
        "variables" to "variables",
        "tableau" to "array",
        "tableaux" to "arrays",
        "boucle" to "loop",
        "boucles" to "loops",
        "condition" to "condition",
        "conditions" to "conditions",
        "formulaire" to "form",
        "formulaires" to "forms",
        "balise" to "tag",
        "balises" to "tags",
        "sémantique" to "semantic",
        "sélecteur" to "selector",
        "sélecteurs" to "selectors",
        "modèle de boîte" to "box model",
        "événement" to "event",
        "événements" to "events",
        "requête" to "query",
        "requêtes" to "queries",
        "base de données" to "database",
        "bases de données" to "databases",
        "dépôt" to "repository",
        "branche" to "branch",
        "branches" to "branches",
        "composant" to "component",
        "composants" to "components",
        "fichier" to "file",
        "fichiers" to "files",
        "données" to "data",
        "utiliser" to "use",
        "créer" to "create",
        "comprendre" to "understand",
        "afficher" to "display",
        "ajouter" to "add",
        "modifier" to "update",
        "supprimer" to "delete",
        "valider" to "validate",
        "installer" to "install",
        "configurer" to "configure",
        "déployer" to "deploy",
    )

    private val FRENCH_TO_ARABIC_PHRASES = listOf(
        "données fichiers & fonctions" to "بيانات الملفات والدوال",
        "données fichiers et fonctions" to "بيانات الملفات والدوال",
        "construire le mld" to "بناء النموذج المنطقي للبيانات (MLD)",
        "transformer les entités en tables" to "تحويل الكيانات إلى جداول",
        "transformer les relations en clés étrangères" to "تحويل العلاقات إلى مفاتيح أجنبية",
        "transformer le mcd complet en mld" to "تحويل نموذج MCD كامل إلى MLD",
        "créer et utiliser des fonctions" to "إنشاء الدوال واستخدامها",
        "comprendre les fonctions" to "فهم الدوال",
        "créer et appeler une fonction" to "إنشاء دالة واستدعاؤها",
        "utiliser les paramètres et le retour" to "استخدام المعاملات وقيمة الإرجاع",
        "organiser un traitement avec des fonctions" to "تنظيم المعالجة باستخدام الدوال",
        "apprentissage (uas)" to "وحدات التعلم",
        "apprentissage" to "التعلم",
        "mise en pratique" to "التطبيق العملي",
        "travaux pratiques" to "أشغال تطبيقية",
        "étude de cas" to "دراسة حالة",
        "résumé" to "ملخص سريع",
        "synthèse" to "الخلاصة",
        "objectifs pédagogiques" to "الأهداف التعليمية",
        "objectifs" to "الأهداف",
        "prérequis" to "المتطلبات الأساسية",
        "ressources complémentaires" to "مصادر إضافية",
        "ressources" to "المصادر",
        "exercice" to "تمرين",
        "exercices" to "تمارين",
        "atelier" to "ورشة عمل",
        "évaluation" to "تقييم",
        "introduction" to "مقدمة",
        "conclusion" to "النتيجة",
        "exemple" to "مثال",
        "exemples" to "أمثلة",
        "remarque" to "ملاحظة",
        "attention" to "تنبيه",
        "astuce" to "نصيحة",
        "définition" to "تعريف",
        "syntaxe" to "الصياغة",
        "clé primaire" to "مفتاح أساسي",
        "clé étrangère" to "مفتاح أجنبي",
        "entité" to "كيان",
        "entités" to "كيانات",
        "fonction" to "دالة",
        "fonctions" to "دوال",
        "base de données" to "قاعدة بيانات",
    )

    private val IGNORED_UI_NOISE = setOf(
        "domaine",
        "session",
        "standard",
        "a-",
        "a+",
        ">>",
        "<<",
        "menu",
        "sommaire",
        "table des matières",
    )

    fun extractInternalSubLinks(html: String, stageSessionUrl: String): List<String> {
        val baseUri = runCatching { URI(stageSessionUrl) }.getOrNull() ?: return emptyList()
        val normalizedBasePath = baseUri.path.trimEnd('/') + "/"
        val links = linkedSetOf<String>()

        val hrefRegex = Regex("""<a\b[^>]*\bhref\s*=\s*["']([^"'#]+)["'][^>]*>""", RegexOption.IGNORE_CASE)
        hrefRegex.findAll(html).forEach { match ->
            val rawHref = decodeHtmlEntities(match.groupValues[1].trim())
            if (rawHref.isEmpty() ||
                rawHref.startsWith("mailto:", true) ||
                rawHref.startsWith("javascript:", true) ||
                rawHref.startsWith("tel:", true)
            ) return@forEach

            val resolved = runCatching { baseUri.resolve(rawHref).normalize() }.getOrNull() ?: return@forEach
            val path = resolved.path ?: return@forEach
            val isSameHost = resolved.host.equals(baseUri.host, ignoreCase = true)
            val isWithinSession = path.startsWith(normalizedBasePath, ignoreCase = true) &&
                path.trimEnd('/') != normalizedBasePath.trimEnd('/')
            val looksLikeWebPage = !path.endsWith(".png", true) &&
                !path.endsWith(".jpg", true) &&
                !path.endsWith(".jpeg", true) &&
                !path.endsWith(".webp", true) &&
                !path.endsWith(".svg", true) &&
                !path.endsWith(".css", true) &&
                !path.endsWith(".js", true) &&
                !path.endsWith(".pdf", true) &&
                !path.endsWith(".zip", true)

            if (isSameHost && isWithinSession && looksLikeWebPage) {
                links.add(resolved.toString().substringBefore("#"))
            }
        }
        return links.take(14)
    }

    fun extractExternalResourceLinks(html: String, baseUrl: String): List<SyncedResourceLink> {
        val baseUri = runCatching { URI(baseUrl) }.getOrNull() ?: return emptyList()
        val results = linkedMapOf<String, SyncedResourceLink>()
        val aRegex = Regex(
            """<a\b[^>]*\bhref\s*=\s*["']([^"'#]+)["'][^>]*>(.*?)</a>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
        )
        aRegex.findAll(html).forEach { match ->
            val rawHref = decodeHtmlEntities(match.groupValues[1].trim())
            if (rawHref.startsWith("javascript:", true) || rawHref.startsWith("mailto:", true)) return@forEach
            val label = simplifyAndTranslateToEnglish(stripTags(match.groupValues[2]))
            if (label.length < 3 || label.lowercase() in IGNORED_UI_NOISE) return@forEach
            val resolved = runCatching { baseUri.resolve(rawHref).normalize().toString() }.getOrNull() ?: return@forEach
            if (!results.containsKey(resolved) && (resolved.startsWith("https://") || resolved.startsWith("http://"))) {
                results[resolved] = SyncedResourceLink(label = label.take(64), url = resolved)
            }
        }
        return results.values.take(12)
    }

    fun remakeSessionFromPages(
        stage: StageModule,
        mainUrl: String,
        mainHtml: String,
        subPagesHtml: Map<String, String> = emptyMap(),
        language: AppLanguage = AppLanguage.ENGLISH,
    ): SyncedMobileSession {
        val rawTitle = extractMainTitle(mainHtml)
        val cleanTitle = rawTitle
            ?.let { simplifyAndTranslate(it, language) }
            ?.takeIf { it.isNotBlank() }
            ?: "${stage.code}: ${stage.title}"

        val parsedUnits = mutableListOf<SyncedUnitItem>()
        val mainBlocks = parseHtmlIntoLessonItems(mainHtml, sourcePath = mainUrl, language = language)
        if (mainBlocks.isNotEmpty()) {
            parsedUnits.add(
                SyncedUnitItem(
                    heading = if (language == AppLanguage.ARABIC) {
                        "نظرة عامة على الجلسة (${stage.code})"
                    } else {
                        "Core Session Overview (${stage.code})"
                    },
                    items = mainBlocks,
                )
            )
        }

        subPagesHtml.entries.forEachIndexed { idx, (subUrl, subHtml) ->
            val subTitle = extractMainTitle(subHtml)
                ?.let { simplifyAndTranslate(it, language) }
                ?.takeIf { it.isNotBlank() }
                ?: if (language == AppLanguage.ARABIC) "الجزء ${idx + 1}" else "Module Part ${idx + 1}"
            val items = parseHtmlIntoLessonItems(subHtml, sourcePath = subUrl, language = language)
            if (items.isNotEmpty()) {
                parsedUnits.add(
                    SyncedUnitItem(
                        heading = subTitle,
                        items = items,
                    )
                )
            }
        }

        val allLinks = linkedMapOf<String, SyncedResourceLink>()
        extractExternalResourceLinks(mainHtml, mainUrl).forEach { allLinks[it.url] = it }
        subPagesHtml.forEach { (u, h) ->
            extractExternalResourceLinks(h, u).forEach { allLinks.putIfAbsent(it.url, it) }
        }

        val firstSummary = parsedUnits
            .flatMap { it.items }
            .firstOrNull { it.summary.isNotBlank() }
            ?.summary
            ?: stage.simpleSummary

        return SyncedMobileSession(
            stageId = stage.id,
            sourceTitle = cleanTitle,
            simplifiedSummary = resumeText(firstSummary, 240),
            units = parsedUnits.take(16),
            links = allLinks.values.take(12),
            subPagesParsed = subPagesHtml.size,
            syncedAt = System.currentTimeMillis(),
        )
    }

    internal fun parseHtmlIntoLessonItems(
        html: String,
        sourcePath: String,
        language: AppLanguage = AppLanguage.ENGLISH,
    ): List<SyncedLessonItem> {
        val contentHtml = extractContentBody(html)
        val blockRegex = Regex(
            """<(h[1-4]|p|ul|ol|pre)\b[^>]*>(.*?)</\1>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
        )

        val items = mutableListOf<SyncedLessonItem>()
        var currentTitle = if (language == AppLanguage.ARABIC) "ملاحظات الدرس" else "Session Notes"
        val currentParagraphs = mutableListOf<String>()
        val currentBullets = mutableListOf<String>()
        val currentCode = mutableListOf<String>()

        fun flushSection() {
            val summary = resumeText(currentParagraphs.joinToString(" "), 260)
            if (summary.isNotBlank() || currentBullets.isNotEmpty() || currentCode.isNotEmpty()) {
                items.add(
                    SyncedLessonItem(
                        title = currentTitle,
                        summary = summary.ifBlank {
                            if (language == AppLanguage.ARABIC) {
                                "نقاط رئيسية مبسطة للدراسة على الهاتف."
                            } else {
                                "Key points extracted and simplified for mobile study."
                            }
                        },
                        bullets = currentBullets.distinct().take(6),
                        codeSnippets = currentCode.distinct().take(3),
                        sourcePath = sourcePath,
                    )
                )
            }
            currentParagraphs.clear()
            currentBullets.clear()
            currentCode.clear()
        }

        blockRegex.findAll(contentHtml).forEach { match ->
            val tag = match.groupValues[1].lowercase()
            val inner = match.groupValues[2]

            when {
                tag.startsWith("h") -> {
                    val headingText = simplifyAndTranslate(stripTags(inner), language)
                    if (headingText.length >= 2 && headingText.lowercase() !in IGNORED_UI_NOISE) {
                        flushSection()
                        currentTitle = headingText.take(90)
                    }
                }
                tag == "p" -> {
                    val text = simplifyAndTranslate(stripTags(inner), language)
                    if (text.length >= 8 && text.lowercase() !in IGNORED_UI_NOISE) {
                        currentParagraphs.add(text)
                    }
                }
                tag == "ul" || tag == "ol" -> {
                    val liRegex = Regex("""<li\b[^>]*>(.*?)</li>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                    liRegex.findAll(inner).forEach { li ->
                        val bullet = simplifyAndTranslate(stripTags(li.groupValues[1]), language)
                        if (bullet.length >= 4 && bullet.lowercase() !in IGNORED_UI_NOISE) {
                            currentBullets.add(resumeText(bullet, 140))
                        }
                    }
                }
                tag == "pre" -> {
                    val code = decodeHtmlEntities(stripTags(inner, preserveLineBreaks = true)).trim()
                    if (code.length >= 4) {
                        currentCode.add(code.take(600))
                    }
                }
            }
        }
        flushSection()

        return items.take(12)
    }

    internal fun simplifyAndTranslate(raw: String, language: AppLanguage): String =
        if (language == AppLanguage.ARABIC) {
            simplifyAndTranslateToArabic(raw)
        } else {
            simplifyAndTranslateToEnglish(raw)
        }

    internal fun simplifyAndTranslateToEnglish(raw: String): String {
        var text = decodeHtmlEntities(raw)
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (text.isEmpty()) return ""

        FRENCH_TO_ENGLISH_PHRASES.forEach { (fr, en) ->
            val escaped = Regex.escape(fr)
            val pattern = if (fr.contains(" ")) {
                Regex("""(?iu)$escaped""")
            } else {
                Regex("""(?iu)\b$escaped\b""")
            }
            text = text.replace(pattern, en)
        }
        return text.replace(Regex("""\s+"""), " ").trim()
    }

    internal fun simplifyAndTranslateToArabic(raw: String): String {
        var text = decodeHtmlEntities(raw)
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (text.isEmpty()) return ""

        FRENCH_TO_ARABIC_PHRASES.forEach { (fr, ar) ->
            val escaped = Regex.escape(fr)
            val pattern = if (fr.contains(" ")) {
                Regex("""(?iu)$escaped""")
            } else {
                Regex("""(?iu)\b$escaped\b""")
            }
            text = text.replace(pattern, ar)
        }
        return text.replace(Regex("""\s+"""), " ").trim()
    }

    private fun resumeText(text: String, maxLen: Int): String {
        val cleaned = text.replace(Regex("""\s+"""), " ").trim()
        if (cleaned.length <= maxLen) return cleaned
        val cut = cleaned.take(maxLen)
        val lastSpace = cut.lastIndexOf(' ')
        return (if (lastSpace > maxLen / 2) cut.substring(0, lastSpace) else cut).trimEnd('.', ',') + "..."
    }

    private fun extractMainTitle(html: String): String? {
        val h1 = Regex("""<h1[^>]*>(.*?)</h1>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(html)?.groupValues?.getOrNull(1)?.let { stripTags(it) }
        if (!h1.isNullOrBlank()) return h1
        val title = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(html)?.groupValues?.getOrNull(1)?.let { stripTags(it) }
        return title?.takeIf { it.isNotBlank() }
    }

    private fun extractContentBody(html: String): String {
        var cleaned = html
            .replace(Regex("""<script\b[^>]*>.*?</script>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("""<style\b[^>]*>.*?</style>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("""<noscript\b[^>]*>.*?</noscript>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("""<svg\b[^>]*>.*?</svg>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")

        val mainMatch = Regex("""<main\b[^>]*>(.*?)</main>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(cleaned)?.groupValues?.getOrNull(1)
        if (!mainMatch.isNullOrBlank() && mainMatch.length > 100) {
            cleaned = mainMatch
        } else {
            val bodyMatch = Regex("""<body\b[^>]*>(.*?)</body>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                .find(cleaned)?.groupValues?.getOrNull(1)
            if (!bodyMatch.isNullOrBlank()) cleaned = bodyMatch
        }

        // Strip repetitive chrome (<nav>, <aside>, <footer>) so navigation links don't pollute lessons
        return cleaned
            .replace(Regex("""<nav\b[^>]*>.*?</nav>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("""<aside\b[^>]*>.*?</aside>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("""<footer\b[^>]*>.*?</footer>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
    }

    private fun stripTags(input: String, preserveLineBreaks: Boolean = false): String {
        var s = input
        if (preserveLineBreaks) {
            s = s.replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
        }
        return s.replace(Regex("""<[^>]+>"""), if (preserveLineBreaks) "" else " ")
            .let { decodeHtmlEntities(it) }
            .let { if (preserveLineBreaks) it else it.replace(Regex("""\s+"""), " ") }
            .trim()
    }

    private fun decodeHtmlEntities(text: String): String = text
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&nbsp;", " ")
        .replace("&mdash;", "—")
        .replace("&ndash;", "–")
        .replace("&rarr;", "->")
        .replace("&eacute;", "é")
        .replace("&egrave;", "è")
        .replace("&ecirc;", "ê")
        .replace("&agrave;", "à")
        .replace("&ccedil;", "ç")

    // Pure Kotlin delimiter-safe serialization (no org.json dependency so JVM unit tests work cleanly)
    private const val UNIT_SEP = "\u001D"
    private const val ITEM_SEP = "\u001E"
    private const val FIELD_SEP = "\u001F"
    private const val SUB_SEP = "\u001C"

    private fun cleanToken(s: String): String =
        s.replace(UNIT_SEP, " ").replace(ITEM_SEP, " ").replace(FIELD_SEP, " ").replace(SUB_SEP, " ")

    fun serializeUnits(units: List<SyncedUnitItem>): String =
        units.joinToString(UNIT_SEP) { unit ->
            val itemsStr = unit.items.joinToString(ITEM_SEP) { item ->
                listOf(
                    cleanToken(item.title),
                    cleanToken(item.summary),
                    item.bullets.joinToString(SUB_SEP) { cleanToken(it) },
                    item.codeSnippets.joinToString(SUB_SEP) { cleanToken(it) },
                    cleanToken(item.sourcePath),
                ).joinToString(FIELD_SEP)
            }
            cleanToken(unit.heading) + ITEM_SEP + itemsStr
        }

    fun deserializeUnits(payload: String): List<SyncedUnitItem> {
        if (payload.isBlank()) return emptyList()
        return payload.split(UNIT_SEP).mapNotNull { unitChunk ->
            val parts = unitChunk.split(ITEM_SEP)
            val heading = parts.firstOrNull()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val items = parts.drop(1).mapNotNull { itemStr ->
                val f = itemStr.split(FIELD_SEP)
                if (f.size < 5) null
                else SyncedLessonItem(
                    title = f[0],
                    summary = f[1],
                    bullets = f[2].split(SUB_SEP).filter { it.isNotBlank() },
                    codeSnippets = f[3].split(SUB_SEP).filter { it.isNotBlank() },
                    sourcePath = f[4],
                )
            }
            SyncedUnitItem(heading = heading, items = items)
        }
    }

    fun serializeLinks(links: List<SyncedResourceLink>): String =
        links.joinToString(UNIT_SEP) { "${cleanToken(it.label)}$FIELD_SEP${cleanToken(it.url)}" }

    fun deserializeLinks(payload: String): List<SyncedResourceLink> {
        if (payload.isBlank()) return emptyList()
        return payload.split(UNIT_SEP).mapNotNull { chunk ->
            val parts = chunk.split(FIELD_SEP)
            if (parts.size >= 2 && parts[1].isNotBlank()) {
                SyncedResourceLink(label = parts[0], url = parts[1])
            } else {
                null
            }
        }
    }
}
