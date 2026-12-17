package com.example.data.curriculum

import com.example.data.model.LearningUnit
import com.example.data.model.LessonStep
import com.example.data.model.QuickRule
import com.example.data.model.WorkshopTask

internal object MobileLessonsPartTwo {
    fun forStage(stageId: Int): StageMobileContent = when (stageId) {
        7 -> s7()
        8 -> s8()
        9 -> s9()
        10 -> s10()
        11 -> s11()
        else -> s12()
    }

    private fun s7() = StageMobileContent(
        simpleSummary = "Modern apps talk to APIs asynchronously so the UI never freezes. Use `async/await` with `fetch()`, always check `if (!res.ok)` before parsing JSON, and handle loading and error states cleanly.",
        learningUnits = listOf(
            LearningUnit(
                id = "s7_u1",
                unitNumber = 1,
                title = "Promises, async/await & Error Handling",
                plainEnglishGoal = "Fetch remote JSON safely without silent 404 bugs or stuck spinners.",
                lessons = listOf(
                    LessonStep(
                        id = "s7_u1_l1",
                        number = 1,
                        title = "Safe fetch() Pattern with response.ok",
                        simpleExplanation = "Every `async` function returns a Promise. Remember: `fetch()` does NOT reject on HTTP 404 or 500! Always verify `if (!res.ok)` and wrap calls in `try / catch / finally`.",
                        keyPoints = listOf(
                            "Check `if (!res.ok) throw new Error(res.status)` before `res.json()`.",
                            "Stop your loading spinner inside `finally {}` so it clears on both success and failure.",
                            "Run independent requests in parallel with `Promise.all([a(), b()])`.",
                        ),
                        codeExample = "async function loadCourse(id) {\n  try {\n    const res = await fetch(`/api/courses/\${id}`);\n    if (!res.ok) throw new Error(`HTTP \${res.status}`);\n    return await res.json();\n  } finally {\n    hideSpinner();\n  }\n}",
                        commonMistake = "Assuming `catch` catches 404 responses—without `if (!res.ok)`, `res.json()` tries to parse an error page.",
                    ),
                ),
            ),
            LearningUnit(
                id = "s7_u2",
                unitNumber = 2,
                title = "Sending JSON Data with POST",
                plainEnglishGoal = "Send user input cleanly to REST APIs.",
                lessons = listOf(
                    LessonStep(
                        id = "s7_u2_l1",
                        number = 1,
                        title = "Method, Headers & JSON Body",
                        simpleExplanation = "When sending data to a server, specify `method: 'POST'`, tell the server it is JSON via `Content-Type: application/json`, and stringify your object.",
                        keyPoints = listOf(
                            "Include `'Content-Type': 'application/json'` header.",
                            "Convert objects with `JSON.stringify(payload)` in `body`.",
                            "Always show user-friendly retry buttons when offline.",
                        ),
                        codeExample = "await fetch('/api/progress', {\n  method: 'POST',\n  headers: { 'Content-Type': 'application/json' },\n  body: JSON.stringify({ stage: 7, passed: true })\n});",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s7_w1",
                title = "Transform API Array Data Offline",
                steps = listOf(
                    "Store XP total: `js const xp = 40 + 60`.",
                    "Filter items above threshold: `js [10, 25, 40].filter(n => n > 15)`.",
                ),
                starterTerminalCommand = "js const xp = 40 + 60",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("async function", "Always wraps its return value inside a Promise."),
            QuickRule("if (!res.ok)", "Catches HTTP 404/500 errors that fetch() won't reject on."),
            QuickRule("Promise.all", "Runs independent API fetches concurrently to halve load time."),
            QuickRule("finally {}", "Guaranteed cleanup block for stopping loading indicators."),
        ),
    )

    private fun s8() = StageMobileContent(
        simpleSummary = "Great UI is calm, legible, and thumb-friendly. Use utility-first responsive classes (`grid-cols-1 md:grid-cols-3`), generous 8dp spacing, 4.5:1 text contrast, and 48dp minimum touch targets.",
        learningUnits = listOf(
            LearningUnit(
                id = "s8_u1",
                unitNumber = 1,
                title = "Design Hierarchy & Responsive Utilities",
                plainEnglishGoal = "Build interfaces from Figma wireframes that look crisp on phones first.",
                lessons = listOf(
                    LessonStep(
                        id = "s8_u1_l1",
                        number = 1,
                        title = "Mobile-First Tailwind Breakpoints",
                        simpleExplanation = "Unprefixed utilities (`p-4`, `grid-cols-1`) apply to phones immediately. Prefixes like `md:` and `lg:` layer multi-column upgrades only as the screen grows.",
                        keyPoints = listOf(
                            "Start with `grid-cols-1`, then expand with `md:grid-cols-2 lg:grid-cols-3`.",
                            "Use a steady 4px/8px spacing rhythm (`gap-4`, `p-6`) instead of heavy borders.",
                            "Group related items inside clean surface cards with subtle contrast.",
                        ),
                        codeExample = "<section class=\"grid grid-cols-1 md:grid-cols-3 gap-4 p-4\">\n  <article class=\"p-5 rounded-2xl bg-white shadow-sm\">S8</article>\n</section>",
                        commonMistake = "Writing `grid-cols-3 md:grid-cols-1` puts 3 cramped columns on tiny phones!",
                    ),
                ),
            ),
            LearningUnit(
                id = "s8_u2",
                unitNumber = 2,
                title = "Accessibility, Contrast & Ergonomics",
                plainEnglishGoal = "Design buttons and text everyone can read and tap comfortably.",
                lessons = listOf(
                    LessonStep(
                        id = "s8_u2_l1",
                        number = 1,
                        title = "WCAG Contrast & 48dp Touch Targets",
                        simpleExplanation = "Keep body text at least 4.5:1 contrast against its background and ensure every interactive button or chip has at least 44–48px/dp tap height.",
                        keyPoints = listOf(
                            "Normal body text needs >= 4.5:1 contrast; large headings >= 3:1.",
                            "Give mobile buttons generous height (`min-h-12`) and spacing so thumbs never mis-tap.",
                            "Keep clear `focus-visible` outlines for keyboard users.",
                        ),
                        codeExample = "<button class=\"min-h-12 px-5 rounded-xl bg-teal-700 text-white font-semibold\">\n  Start Lesson\n</button>",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s8_w1",
                title = "Verify Mobile-First Layout Utilities",
                steps = listOf(
                    "Open terminal and run `css flex` to verify wrapping button bar layout.",
                    "Try resizing text in the Comfort tab (85%–140%) to test layout legibility.",
                ),
                starterTerminalCommand = "css flex",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("Unprefixed classes", "Apply to mobile first (0px+); md:/lg: scale up."),
            QuickRule("4.5:1 Contrast", "WCAG AA minimum for comfortable reading."),
            QuickRule("48dp Tap Target", "Prevents accidental mis-taps on touchscreens."),
            QuickRule("8dp Spacing Grid", "Clean, consistent padding & gaps replace visual clutter."),
        ),
    )

    private fun s9() = StageMobileContent(
        simpleSummary = "React builds UI from reusable components. Data flows down via read-only `props`, actions flow up via callbacks, and state updates must create new arrays/objects instead of mutating old ones.",
        learningUnits = listOf(
            LearningUnit(
                id = "s9_u1",
                unitNumber = 1,
                title = "Components, Props & Immutable State",
                plainEnglishGoal = "Keep React UIs fast and bug-free with immutable state updates.",
                lessons = listOf(
                    LessonStep(
                        id = "s9_u1_l1",
                        number = 1,
                        title = "Props Down, Events Up & Immutable Arrays",
                        simpleExplanation = "Parents pass data to children through `props`. Never mutate state arrays with `.push()`; always create a new array with spread `[...prev, item]` so React knows to re-render.",
                        keyPoints = listOf(
                            "Pass functional updaters `setCount(prev => prev + 1)` when depending on prior state.",
                            "Lift shared state up to the closest common parent component.",
                            "Always provide a stable unique `key={item.id}` (not array index) in `.map()` lists.",
                        ),
                        codeExample = "const [tasks, setTasks] = useState(['HTML']);\nfunction addTask(item) {\n  setTasks(prev => [...prev, item]);\n}",
                        commonMistake = "Calling `tasks.push(item); setTasks(tasks);` keeps the same memory reference so React ignores the update.",
                    ),
                ),
            ),
            LearningUnit(
                id = "s9_u2",
                unitNumber = 2,
                title = "Side Effects with useEffect",
                plainEnglishGoal = "Run API calls or subscriptions cleanly without infinite loops.",
                lessons = listOf(
                    LessonStep(
                        id = "s9_u2_l1",
                        number = 1,
                        title = "Dependency Arrays & Cleanup",
                        simpleExplanation = "`useEffect(() => { ... }, [])` runs once after the component mounts. Listing `[stageId]` re-runs it only when `stageId` changes.",
                        keyPoints = listOf(
                            "Empty `[]` = run once on mount.",
                            "`[id]` = run whenever `id` changes.",
                            "Return a cleanup function to cancel timers or listeners on unmount.",
                        ),
                        codeExample = "useEffect(() => {\n  const timer = setInterval(tick, 1000);\n  return () => clearInterval(timer);\n}, []);",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s9_w1",
                title = "Practice Pure Array Maps Like React Lists",
                steps = listOf(
                    "Map stage numbers cleanly: `js [1, 2, 3].map(n => n * 10)`.",
                    "Filter active stages: `js [1, 5, 9, 12].filter(s => s >= 9)`.",
                ),
                starterTerminalCommand = "js [1, 5, 9, 12].filter(s => s >= 9)",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("[...prev, item]", "Immutable array update—triggers React re-render reliably."),
            QuickRule("key={item.id}", "Stable unique keys keep list state & animations intact."),
            QuickRule("useEffect(..., [])", "Runs once on mount; return cleanup for timers/sockets."),
            QuickRule("Lift State Up", "Store shared state in the nearest common parent."),
        ),
    )

    private fun s10() = StageMobileContent(
        simpleSummary = "A backend API listens for HTTP requests, validates every input on the server, applies business rules, protects secrets in `.env`, and replies with clean JSON and semantic HTTP status codes.",
        learningUnits = listOf(
            LearningUnit(
                id = "s10_u1",
                unitNumber = 1,
                title = "RESTful Routes, Verbs & Status Codes",
                plainEnglishGoal = "Design predictable endpoints that mobile and web clients love.",
                lessons = listOf(
                    LessonStep(
                        id = "s10_u1_l1",
                        number = 1,
                        title = "HTTP Verbs & Meaningful Status Codes",
                        simpleExplanation = "Use plural nouns in URLs (`/api/stages`) and let the HTTP method express the action: GET reads (200), POST creates (201), PATCH/PUT updates (200), DELETE removes (204).",
                        keyPoints = listOf(
                            "200 OK = success; 201 Created = new record saved; 204 No Content = deleted.",
                            "400 Bad Request = invalid client input; 401 = not logged in; 403 = forbidden; 404 = missing.",
                            "Use middleware for cross-cutting tasks like auth checks, logging, and JSON parsing.",
                        ),
                        codeExample = "app.post('/api/courses', (req, res) => {\n  if (!req.body?.title) return res.status(400).json({ error: 'Title required' });\n  const item = repo.save(req.body);\n  return res.status(201).json(item);\n});",
                        commonMistake = "Trusting client-side validation alone—attackers can send raw HTTP requests directly to your API.",
                    ),
                ),
            ),
            LearningUnit(
                id = "s10_u2",
                unitNumber = 2,
                title = "Server Security & Environment Variables",
                plainEnglishGoal = "Keep passwords, tokens, and database keys out of Git.",
                lessons = listOf(
                    LessonStep(
                        id = "s10_u2_l1",
                        number = 1,
                        title = "Keep Secrets in .env",
                        simpleExplanation = "Never hardcode API keys or DB passwords inside source code. Load them from `process.env` and commit only an empty `.env.example` template.",
                        keyPoints = listOf(
                            "Add `.env` to `.gitignore` before creating any keys.",
                            "Hash user passwords with bcrypt/argon2—never store plain text.",
                        ),
                        codeExample = "const dbUrl = process.env.DATABASE_URL;\nconst jwtSecret = process.env.JWT_SECRET;",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s10_w1",
                title = "Inspect API-Ready Stage Records",
                steps = listOf(
                    "Run `sql SELECT code, title, xp FROM stages WHERE id >= 9;` to inspect backend modules.",
                ),
                starterTerminalCommand = "sql SELECT code, title, xp FROM stages WHERE id >= 9;",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("201 Created", "Always return after a successful POST creation."),
            QuickRule("400 vs 401 vs 404", "400 = bad input; 401 = unauthenticated; 404 = not found."),
            QuickRule("Middleware", "Runs auth, CORS, and validation before route handlers."),
            QuickRule("process.env", "Keeps secrets out of Git and source code."),
        ),
    )

    private fun s11() = StageMobileContent(
        simpleSummary = "Relational databases store structured records safely across linked tables. Use Foreign Keys to keep links valid, `LEFT JOIN` to combine tables cleanly, and parameterized `?` queries to prevent SQL injection.",
        learningUnits = listOf(
            LearningUnit(
                id = "s11_u1",
                unitNumber = 1,
                title = "Schemas, Joins & Aggregation",
                plainEnglishGoal = "Turn your S5 MLD design into real SQL tables and readable queries.",
                lessons = listOf(
                    LessonStep(
                        id = "s11_u1_l1",
                        number = 1,
                        title = "Foreign Keys & INNER vs LEFT JOIN",
                        simpleExplanation = "Foreign Keys connect tables reliably. `INNER JOIN` returns rows matching in both tables, while `LEFT JOIN` keeps every row from the left table even when no child record exists yet.",
                        keyPoints = listOf(
                            "Use `LEFT JOIN` for progress dashboards so unstarted stages still appear.",
                            "`WHERE` filters individual rows before grouping; `HAVING` filters groups after `GROUP BY`.",
                            "Index Foreign Key columns used often in joins or filters.",
                        ),
                        codeExample = "SELECT s.code, COALESCE(p.score, 0) AS best_score\nFROM stages s\nLEFT JOIN progress p ON p.stage_id = s.id;",
                    ),
                ),
            ),
            LearningUnit(
                id = "s11_u2",
                unitNumber = 2,
                title = "Stop SQL Injection Forever",
                plainEnglishGoal = "Always bind user values with placeholders instead of string concatenation.",
                lessons = listOf(
                    LessonStep(
                        id = "s11_u2_l1",
                        number = 1,
                        title = "Prepared Statements (? Placeholders)",
                        simpleExplanation = "Never build SQL with `+` or template strings containing user input! Passing parameters separately (`?`) ensures the database treats user text strictly as data, never executable SQL.",
                        keyPoints = listOf(
                            "Parameterized queries completely block SQL Injection attacks.",
                            "Template literals (``SELECT ... '\${email}'``) are JUST as unsafe as string `+`.",
                        ),
                        codeExample = "// SAFE:\ndb.execute('SELECT * FROM users WHERE email = ?', [req.body.email]);",
                        commonMistake = "Thinking template backticks make SQL safe—they still concatenate raw text into SQL.",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s11_w1",
                title = "Run Live SQL Queries Against Offline DB",
                steps = listOf(
                    "Describe the stages schema: `sql DESCRIBE stages;`.",
                    "Query late-stage courses: `sql SELECT id, code, title FROM stages WHERE id >= 9;`.",
                ),
                starterTerminalCommand = "sql DESCRIBE stages;",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("LEFT JOIN", "Keeps all left-table rows even if right match is NULL."),
            QuickRule("? Placeholders", "Separates SQL syntax from user values—blocks SQL injection."),
            QuickRule("WHERE vs HAVING", "WHERE filters rows; HAVING filters grouped aggregates."),
            QuickRule("Foreign Key", "Guarantees child rows point to real parent records."),
        ),
    )

    private fun s12() = StageMobileContent(
        simpleSummary = "Finish strong by making your web/mobile app resilient offline, fast on 3G/4G, and visually stable. Measure LCP, INP, and CLS, reserve image dimensions, and pass every pre-launch quality check.",
        learningUnits = listOf(
            LearningUnit(
                id = "s12_u1",
                unitNumber = 1,
                title = "Offline-First Architecture & Core Web Vitals",
                plainEnglishGoal = "Deliver instant loads without jarring layout jumps or offline blank screens.",
                lessons = listOf(
                    LessonStep(
                        id = "s12_u1_l1",
                        number = 1,
                        title = "LCP, INP, CLS & Local Caching",
                        simpleExplanation = "Three metrics define mobile feel: LCP (how fast the hero appears), INP (how snappy taps feel), and CLS (making sure buttons never jump mid-tap while images load).",
                        keyPoints = listOf(
                            "Always set `width` and `height` on images so space is reserved immediately (zero CLS).",
                            "Add `loading=\"lazy\"` on below-the-fold images to save mobile data.",
                            "Provide built-in offline study content + local storage fallback so learning never stops.",
                        ),
                        codeExample = "<img src=\"hero.webp\" width=\"800\" height=\"450\" loading=\"lazy\" alt=\"Course banner\" />",
                        commonMistake = "Leaving image width/height unset causes buttons underneath to jump right as the user taps.",
                    ),
                ),
            ),
            LearningUnit(
                id = "s12_u2",
                unitNumber = 2,
                title = "Pre-Launch Quality & Deployment Checklist",
                plainEnglishGoal = "Ship clean, accessible, secure mobile & web builds.",
                lessons = listOf(
                    LessonStep(
                        id = "s12_u2_l1",
                        number = 1,
                        title = "Production Launch Readiness",
                        simpleExplanation = "Before shipping, verify HTTPS everywhere, accessible labels, 48dp touch targets, offline behavior, and zero console errors on real narrow phone screens.",
                        keyPoints = listOf(
                            "Verify responsive layout from 360dp phones up to tablets.",
                            "Audit accessibility: contrast >= 4.5:1, image alt/contentDescription, semantic landmarks.",
                            "Never leave hardcoded API keys in client code.",
                        ),
                        codeExample = "// Production Checklist:\n// 1. HTTPS + no secrets in code\n// 2. Offline study fallback tested\n// 3. Zero CLS & 48dp tap targets",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s12_w1",
                title = "Run Final Full-Curriculum Audit Query",
                steps = listOf(
                    "List all 12 stages in SQL: `sql SELECT code, title, estimated_min FROM stages LIMIT 12;`.",
                    "Confirm git status is clean with `git status`.",
                ),
                starterTerminalCommand = "sql SELECT code, title, estimated_min FROM stages LIMIT 12;",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("Zero CLS", "Set explicit width/height on images so UI never shifts."),
            QuickRule("loading=\"lazy\"", "Defers off-screen images until the user scrolls near them."),
            QuickRule("Offline-First", "Local DB + structured fallback prevents blank offline screens."),
            QuickRule("Pre-Launch", "HTTPS, accessible tap targets, fast LCP, zero hardcoded keys."),
        ),
    )
}
