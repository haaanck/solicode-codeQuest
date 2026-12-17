package com.example.data.curriculum

import com.example.data.model.ChallengeOption
import com.example.data.model.FlashcardItem
import com.example.data.model.PracticeChallenge
import com.example.data.model.QuizQuestion
import com.example.data.model.StageCategory
import com.example.data.model.StageModule

internal object CurriculumPartTwo {
    fun stages(): List<StageModule> = listOf(
        StageModule(
            id = 7,
            code = "S7",
            title = "Async JS, Fetch & REST APIs",
            subtitle = "Master Promises, async/await, and resilient error handling",
            category = StageCategory.JAVASCRIPT,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s7/",
            estimatedMinutes = 40,
            overview = "Fetch live JSON data asynchronously with async/await, verify HTTP response.ok before parsing, and render loading, success, and error states cleanly.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s7_f1",
                    title = "Checking response.ok",
                    conceptSummary = "fetch() only rejects on network failure—not on HTTP 404 or 500! Always check if (!res.ok) before calling res.json().",
                    codeSnippet = "const res = await fetch(url);\nif (!res.ok) throw new Error(`HTTP \${res.status}`);\nconst data = await res.json();",
                    proTip = "Wrap async calls in try/catch/finally so your loading spinner always stops even when requests fail."
                ),
                FlashcardItem(
                    id = "s7_f2",
                    title = "Parallel Requests with Promise.all",
                    conceptSummary = "When two API calls don't depend on each other, run them concurrently with Promise.all instead of waiting sequentially.",
                    codeSnippet = "const [user, courses] = await Promise.all([\n  fetchUser(),\n  fetchCourses()\n]);",
                    proTip = "Concurrent fetching cuts page wait times roughly in half!"
                ),
                FlashcardItem(
                    id = "s7_f3",
                    title = "Sending JSON Payloads",
                    conceptSummary = "POST/PUT requests need method, Content-Type: application/json header, and a JSON.stringify(body) payload.",
                    codeSnippet = "await fetch('/api/progress', {\n  method: 'POST',\n  headers: { 'Content-Type': 'application/json' },\n  body: JSON.stringify({ stage: 7 })\n});",
                    proTip = "Always validate server errors and show friendly retry buttons to users."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Catch the Silent 404 Bug",
                scenario = "When a GitHub username doesn't exist (HTTP 404), the app crashes trying to read user.name instead of showing 'User not found'.",
                starterCode = "async function loadProfile(name) {\n  const res = await fetch(`https://api.github.com/users/\${name}`);\n  const data = await res.json();\n  render(data.name);\n}",
                options = listOf(
                    ChallengeOption(
                        label = "Guard with if (!res.ok) throw Error & try/catch",
                        codePatch = "if (!res.ok) throw new Error('User not found');\nconst data = await res.json();"
                    ),
                    ChallengeOption(
                        label = "Replace await with setTimeout",
                        codePatch = "setTimeout(() => res.json(), 500);"
                    ),
                    ChallengeOption(
                        label = "Change fetch method to POST",
                        codePatch = "fetch(url, { method: 'POST' });"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "fetch() resolves normally on 404 responses unless you inspect res.ok.",
                explanation = "Checking res.ok catches HTTP 4xx/5xx responses cleanly so your catch block can display a helpful fallback message."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s7_q1",
                    prompt = "What does an `async` function always return?",
                    options = listOf("A synchronous string", "A Promise", "An Array", "undefined"),
                    correctIndex = 1,
                    explanation = "Every async function wraps its return value inside a Promise automatically."
                ),
                QuizQuestion(
                    id = "s7_q2",
                    prompt = "When does `fetch()` reject its Promise automatically?",
                    options = listOf(
                        "On HTTP 404 Not Found",
                        "On HTTP 500 Server Error",
                        "On network failure or aborted request",
                        "Whenever JSON is empty"
                    ),
                    correctIndex = 2,
                    explanation = "fetch() only rejects on network/CORS/abort errors; HTTP error status codes set res.ok = false."
                ),
                QuizQuestion(
                    id = "s7_q3",
                    prompt = "Which block runs regardless of whether try succeeded or catch caught an error?",
                    options = listOf("then", "finally", "always", "else"),
                    correctIndex = 1,
                    explanation = "finally {} is ideal for hiding loading indicators after async work completes."
                ),
                QuizQuestion(
                    id = "s7_q4",
                    prompt = "Which HTTP header tells an API your POST body is JSON?",
                    options = listOf("Accept-Encoding: gzip", "Content-Type: application/json", "Cache-Control: no-store", "User-Agent: JSON"),
                    correctIndex = 1,
                    explanation = "Content-Type: application/json informs the server how to parse the request body."
                ),
            )
        ),
        StageModule(
            id = 8,
            code = "S8",
            title = "UI/UX Prototyping & Tailwind CSS",
            subtitle = "Design systems, utility-first styling, and hierarchy",
            category = StageCategory.LAYOUT_DESIGN,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s8/",
            estimatedMinutes = 30,
            overview = "Translate Figma wireframes into responsive utility-first interfaces, establish clear visual hierarchy, and guarantee WCAG color contrast and touch target comfort.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s8_f1",
                    title = "Visual Hierarchy & Whitespace",
                    conceptSummary = "Guide attention using scale, weight, and generous spacing rather than cramming borders and drop shadows around every element.",
                    codeSnippet = "<div class=\"p-6 rounded-2xl bg-white shadow-sm space-y-3\">\n  <h2 class=\"text-xl font-bold\">Stage 8</h2>\n</div>",
                    proTip = "Consistent 4px/8px spacing scales instantly make interfaces feel cohesive and calm."
                ),
                FlashcardItem(
                    id = "s8_f2",
                    title = "Responsive Utility Prefixes",
                    conceptSummary = "Tailwind prefixes like sm:, md:, and lg: apply styles at min-width breakpoints mobile-first.",
                    codeSnippet = "<div class=\"grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6\">",
                    proTip = "Unprefixed classes target mobile phones first; prefix only what changes on larger screens."
                ),
                FlashcardItem(
                    id = "s8_f3",
                    title = "Accessible Contrast & Tap Targets",
                    conceptSummary = "Keep body text contrast at least 4.5:1 against its background and make interactive buttons comfortable to tap (44–48px+).",
                    codeSnippet = "<button class=\"min-h-12 px-5 rounded-xl bg-teal-700 text-white\">Start</button>",
                    proTip = "Always include visible focus-visible rings for keyboard and assistive navigation."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Fix the Mobile-First Card Row",
                scenario = "Cards are forced into 3 narrow columns on phones and stack into 1 column on desktops—completely backwards!",
                starterCode = "<section class=\"grid grid-cols-3 md:grid-cols-1 gap-4\">",
                options = listOf(
                    ChallengeOption(
                        label = "Use grid-cols-1 md:grid-cols-3",
                        codePatch = "<section class=\"grid grid-cols-1 md:grid-cols-3 gap-4\">"
                    ),
                    ChallengeOption(
                        label = "Use flex-nowrap w-full",
                        codePatch = "<section class=\"flex flex-nowrap w-full\">"
                    ),
                    ChallengeOption(
                        label = "Add overflow-hidden",
                        codePatch = "<section class=\"grid grid-cols-3 overflow-hidden\">"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "Base classes apply to mobile; md: applies from 768px and up.",
                explanation = "Setting grid-cols-1 by default stacks cards cleanly on mobile, and md:grid-cols-3 expands to 3 columns on tablets/desktop."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s8_q1",
                    prompt = "In Tailwind CSS, which screen size does an unprefixed utility like `p-4` target?",
                    options = listOf("Desktop only", "All screens starting from mobile (0px+)", "Print media only", "Tablets only"),
                    correctIndex = 1,
                    explanation = "Tailwind is mobile-first: unprefixed utilities apply to all sizes unless overridden at larger breakpoints."
                ),
                QuizQuestion(
                    id = "s8_q2",
                    prompt = "What minimum contrast ratio does WCAG AA recommend for normal body text?",
                    options = listOf("1.5:1", "2.5:1", "4.5:1", "10:1"),
                    correctIndex = 2,
                    explanation = "4.5:1 ensures text remains comfortably legible for users with moderate visual impairments."
                ),
                QuizQuestion(
                    id = "s8_q3",
                    prompt = "Why should interactive mobile buttons be at least 44–48dp tall?",
                    options = listOf(
                        "To increase bundle size",
                        "To prevent accidental mis-taps and improve accessibility",
                        "Because browsers crash on smaller buttons",
                        "To hide text labels"
                    ),
                    correctIndex = 1,
                    explanation = "Ergonomic touch targets prevent frustration on touchscreens and meet mobile accessibility standards."
                ),
                QuizQuestion(
                    id = "s8_q4",
                    prompt = "Which Tailwind prefix applies styles only when the user hovers with a pointer?",
                    options = listOf("focus:", "hover:", "active:", "md:"),
                    correctIndex = 1,
                    explanation = "hover: triggers on pointer hover, while focus-visible: highlights keyboard navigation."
                ),
            )
        ),
        StageModule(
            id = 9,
            code = "S9",
            title = "Component Architecture & React",
            subtitle = "Declarative components, props, state, and effects",
            category = StageCategory.MODERN_STACK,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s9/",
            estimatedMinutes = 40,
            overview = "Think in reusable components, pass immutable props down, lift shared state up, use unique keys in lists, and manage side effects safely with useEffect.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s9_f1",
                    title = "Props Down, Events Up",
                    conceptSummary = "Parent components pass data via props and receive user actions via callback props without mutating props directly.",
                    codeSnippet = "function StageCard({ title, onSelect }) {\n  return <button onClick={onSelect}>{title}</button>;\n}",
                    proTip = "Keep components focused and pure; derive computed values during render instead of duplicating state."
                ),
                FlashcardItem(
                    id = "s9_f2",
                    title = "State Updates & Functional Setters",
                    conceptSummary = "When new state depends on previous state, pass an updater function to setCount(prev => prev + 1) to avoid stale closures.",
                    codeSnippet = "const [xp, setXp] = useState(0);\nconst addXp = (pts) => setXp(prev => prev + pts);",
                    proTip = "Never mutate state arrays with .push(); return a new array with [...prev, item]."
                ),
                FlashcardItem(
                    id = "s9_f3",
                    title = "Stable List Keys",
                    conceptSummary = "Always pass a stable unique ID as `key` when mapping arrays so React reconciles edits and animations accurately.",
                    codeSnippet = "{stages.map(stage => (\n  <StageRow key={stage.id} stage={stage} />\n))}",
                    proTip = "Avoid using array index as key whenever items can be reordered, filtered, or deleted."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Fix the Un-updating React List",
                scenario = "Clicking 'Add Task' pushes to the array directly, so React never detects a reference change and skips re-rendering.",
                starterCode = "const [tasks, setTasks] = useState(['HTML']);\nfunction addTask(item) {\n  tasks.push(item);\n  setTasks(tasks);\n}",
                options = listOf(
                    ChallengeOption(
                        label = "Create a new array: setTasks(prev => [...prev, item])",
                        codePatch = "setTasks(prev => [...prev, item]);"
                    ),
                    ChallengeOption(
                        label = "Use tasks.unshift(item)",
                        codePatch = "tasks.unshift(item); setTasks(tasks);"
                    ),
                    ChallengeOption(
                        label = "Reload the browser tab",
                        codePatch = "window.location.reload();"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "React compares state references with Object.is(); mutating the same array keeps the same reference.",
                explanation = "Spreading into a new array gives React a fresh reference, triggering a clean UI update."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s9_q1",
                    prompt = "Why shouldn't you mutate a React state array directly with `.push()`?",
                    options = listOf(
                        "push() is removed in ES6",
                        "React may skip re-rendering because the array reference did not change",
                        "It deletes localStorage",
                        "It triggers infinite loops"
                    ),
                    correctIndex = 1,
                    explanation = "Immutable state updates ensure React detects changes reliably and keeps renders predictable."
                ),
                QuizQuestion(
                    id = "s9_q2",
                    prompt = "When does `useEffect(() => { ... }, [])` with an empty dependency array run?",
                    options = listOf(
                        "On every keystroke",
                        "Once after initial mount (and cleanup on unmount)",
                        "Never",
                        "Only when props change"
                    ),
                    correctIndex = 1,
                    explanation = "An empty [] dependency list runs the effect once on mount."
                ),
                QuizQuestion(
                    id = "s9_q3",
                    prompt = "What is the best value to use for the `key` prop in a dynamic list?",
                    options = listOf("Math.random()", "Array index", "A stable unique item ID", "The item's CSS class"),
                    correctIndex = 2,
                    explanation = "Stable IDs let React preserve component state and animate additions/removals accurately."
                ),
                QuizQuestion(
                    id = "s9_q4",
                    prompt = "What does 'lifting state up' mean in React?",
                    options = listOf(
                        "Moving shared state to the closest common parent component",
                        "Storing state inside CSS variables",
                        "Converting functional components to HTML",
                        "Always placing state in window.global"
                    ),
                    correctIndex = 0,
                    explanation = "Moving shared state up lets sibling components stay synchronized via props."
                ),
            )
        ),
        StageModule(
            id = 10,
            code = "S10",
            title = "Backend Fundamentals & REST APIs",
            subtitle = "Routing, controllers, validation, and status codes",
            category = StageCategory.MODERN_STACK,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s10/",
            estimatedMinutes = 40,
            overview = "Design clean REST endpoints (GET/POST/PUT/DELETE), validate incoming request bodies, separate routes from business logic, and return semantic HTTP status codes.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s10_f1",
                    title = "RESTful Resource Verbs",
                    conceptSummary = "Use nouns for resource URLs (/api/courses) and HTTP methods for actions: GET reads, POST creates, PATCH/PUT updates, DELETE removes.",
                    codeSnippet = "GET    /api/modules     -> 200 OK\nPOST   /api/modules     -> 201 Created\nDELETE /api/modules/:id -> 204 No Content",
                    proTip = "Consistent resource naming makes APIs self-documenting for frontend and mobile teams."
                ),
                FlashcardItem(
                    id = "s10_f2",
                    title = "Never Trust Client Input",
                    conceptSummary = "Validate and sanitize every body, query param, and path ID on the server—even if the frontend already checked them.",
                    codeSnippet = "if (!title || title.trim().length < 3) {\n  return res.status(400).json({ error: 'Invalid title' });\n}",
                    proTip = "Return 400 Bad Request for validation failures and 401/403 for authentication/permission issues."
                ),
                FlashcardItem(
                    id = "s10_f3",
                    title = "Environment Secrets",
                    conceptSummary = "Keep database URLs, JWT secrets, and API keys in environment variables (.env), never hardcoded in source files.",
                    codeSnippet = "const jwtSecret = process.env.JWT_SECRET;",
                    proTip = "Commit a .env.example template without real values so teammates know which keys are required."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Choose the Right Status & Validation",
                scenario = "An endpoint creates a new course record even when `title` is empty and returns 200 OK instead of 201 Created.",
                starterCode = "app.post('/api/courses', (req, res) => {\n  const course = repo.save(req.body);\n  res.status(200).json(course);\n});",
                options = listOf(
                    ChallengeOption(
                        label = "Validate title (400 if invalid) and return 201 Created",
                        codePatch = "if (!req.body?.title) return res.status(400).json({ error: 'Title required' });\nconst course = repo.save(req.body);\nres.status(201).json(course);"
                    ),
                    ChallengeOption(
                        label = "Return 404 on success",
                        codePatch = "res.status(404).json(course);"
                    ),
                    ChallengeOption(
                        label = "Change app.post to app.get",
                        codePatch = "app.get('/api/courses', ...);"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "New resource creation corresponds to HTTP 201, and missing required fields correspond to HTTP 400.",
                explanation = "Validating on the server prevents corrupt records, and 201 Created clearly signals a new resource was persisted."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s10_q1",
                    prompt = "Which HTTP status code indicates a resource was successfully created?",
                    options = listOf("200 OK", "201 Created", "302 Found", "401 Unauthorized"),
                    correctIndex = 1,
                    explanation = "201 Created is the standard response code after a successful POST creation."
                ),
                QuizQuestion(
                    id = "s10_q2",
                    prompt = "Where should database passwords and API secrets live in a backend project?",
                    options = listOf(
                        "Directly inside Git-tracked controllers",
                        "In environment variables excluded from Git",
                        "Inside HTML comments",
                        "In public CSS files"
                    ),
                    correctIndex = 1,
                    explanation = "Environment variables keep sensitive credentials out of source control."
                ),
                QuizQuestion(
                    id = "s10_q3",
                    prompt = "Which status code means the client sent invalid request data?",
                    options = listOf("400 Bad Request", "204 No Content", "503 Service Unavailable", "200 OK"),
                    correctIndex = 0,
                    explanation = "400 Bad Request informs the client that input validation failed."
                ),
                QuizQuestion(
                    id = "s10_q4",
                    prompt = "What is the role of middleware in an Express/Laravel backend?",
                    options = listOf(
                        "To style HTML buttons",
                        "To run cross-cutting logic like auth, logging, or parsing before route handlers",
                        "To compile SQL into CSS",
                        "To replace the browser DOM"
                    ),
                    correctIndex = 1,
                    explanation = "Middleware intercepts requests cleanly for authentication, CORS, logging, and error handling."
                ),
            )
        ),
        StageModule(
            id = 11,
            code = "S11",
            title = "Databases, SQL Modeling & CRUD",
            subtitle = "Relational schemas, foreign keys, and safe queries",
            category = StageCategory.MODERN_STACK,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s11/",
            estimatedMinutes = 35,
            overview = "Design normalized relational tables with primary/foreign keys, write expressive JOIN queries, and prevent SQL injection using parameterized queries.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s11_f1",
                    title = "Primary & Foreign Keys",
                    conceptSummary = "Link related tables cleanly using foreign keys (e.g., enrollments.student_id -> students.id) to maintain referential integrity.",
                    codeSnippet = "CREATE TABLE progress (\n  id INTEGER PRIMARY KEY,\n  user_id INTEGER REFERENCES users(id),\n  score INTEGER NOT NULL\n);",
                    proTip = "Index foreign key columns that you frequently filter or join on for fast query performance."
                ),
                FlashcardItem(
                    id = "s11_f2",
                    title = "Parameterized Queries Stop SQLi",
                    conceptSummary = "Never concatenate user input into SQL strings! Always use placeholders (? or :param) so the database treats input purely as data.",
                    codeSnippet = "// SAFE:\ndb.query('SELECT * FROM users WHERE email = ?', [email]);",
                    proTip = "String interpolation inside SQL is the #1 cause of SQL injection vulnerabilities."
                ),
                FlashcardItem(
                    id = "s11_f3",
                    title = "INNER vs LEFT JOIN",
                    conceptSummary = "INNER JOIN returns only matching rows in both tables; LEFT JOIN keeps all rows from the left table even if no right match exists.",
                    codeSnippet = "SELECT s.title, COALESCE(p.score, 0)\nFROM stages s\nLEFT JOIN progress p ON p.stage_id = s.id;",
                    proTip = "LEFT JOIN is perfect for dashboards showing all 12 stages even before a student starts S12!"
                ),
            ),
            challenge = PracticeChallenge(
                title = "Patch the SQL Injection Vulnerability",
                scenario = "A login lookup builds SQL by string concatenation, allowing malicious input to bypass checks.",
                starterCode = "const sql = \"SELECT * FROM users WHERE email = '\" + req.body.email + \"'\";\ndb.execute(sql);",
                options = listOf(
                    ChallengeOption(
                        label = "Use a parameterized query with ? placeholder",
                        codePatch = "db.execute('SELECT * FROM users WHERE email = ?', [req.body.email]);"
                    ),
                    ChallengeOption(
                        label = "Use template literals instead of +",
                        codePatch = "db.execute(`SELECT * FROM users WHERE email = '\${req.body.email}'`);"
                    ),
                    ChallengeOption(
                        label = "Uppercase the SELECT keyword",
                        codePatch = "db.execute(\"SELECT * FROM USERS WHERE email = '\" + req.body.email + \"'\");"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "Template literals (`...`) still concatenate raw strings into SQL!",
                explanation = "Parameterized placeholders separate SQL syntax from user-supplied values, completely neutralizing SQL injection."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s11_q1",
                    prompt = "Which JOIN returns every row from the left table, even when there is no match in the right table?",
                    options = listOf("INNER JOIN", "LEFT JOIN", "CROSS JOIN", "UNION"),
                    correctIndex = 1,
                    explanation = "LEFT JOIN preserves all left-table rows and fills missing right columns with NULL."
                ),
                QuizQuestion(
                    id = "s11_q2",
                    prompt = "What is the most effective defense against SQL Injection?",
                    options = listOf(
                        "Using template literals",
                        "Parameterized queries / prepared statements",
                        "Hiding the database port",
                        "Encoding SQL in Base64"
                    ),
                    correctIndex = 1,
                    explanation = "Prepared statements bind parameters safely outside the SQL command parser."
                ),
                QuizQuestion(
                    id = "s11_q3",
                    prompt = "Which SQL clause filters grouped aggregate results (like COUNT(*) > 3)?",
                    options = listOf("WHERE", "HAVING", "ORDER BY", "DISTINCT"),
                    correctIndex = 1,
                    explanation = "WHERE filters rows before grouping; HAVING filters groups after GROUP BY."
                ),
                QuizQuestion(
                    id = "s11_q4",
                    prompt = "Why do relational databases use foreign keys?",
                    options = listOf(
                        "To encrypt passwords",
                        "To enforce valid relationships between linked tables",
                        "To style HTML tables",
                        "To remove primary keys"
                    ),
                    correctIndex = 1,
                    explanation = "Foreign keys guarantee child rows reference real parent records."
                ),
            )
        ),
        StageModule(
            id = 12,
            code = "S12",
            title = "Mobile & PWA Capstone Launch",
            subtitle = "Offline caching, performance audits & production deploy",
            category = StageCategory.MODERN_STACK,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s12/",
            estimatedMinutes = 45,
            overview = "Bring your full-stack & mobile skills together: configure offline caching, optimize Core Web Vitals, verify mobile responsiveness, and ship a production release.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s12_f1",
                    title = "Offline-First Caching Strategy",
                    conceptSummary = "Cache app shell assets locally and serve cached fallback data when connectivity drops so users never face a dead blank screen.",
                    codeSnippet = "// Network-first with cache fallback\ntry { return await fetch(req); }\ncatch { return await caches.match(req); }",
                    proTip = "Always show a subtle 'Offline Mode' indicator so learners know they are viewing cached resources."
                ),
                FlashcardItem(
                    id = "s12_f2",
                    title = "Core Web Vitals & Mobile Speed",
                    conceptSummary = "Optimize LCP (fast hero load), INP (snappy interaction), and CLS (zero layout shifts) by sizing images and deferring non-critical scripts.",
                    codeSnippet = "<img src=\"hero.webp\" width=\"800\" height=\"450\" loading=\"lazy\" alt=\"Course banner\" />",
                    proTip = "Declaring width and height reserves space immediately, eliminating jarring layout jumps."
                ),
                FlashcardItem(
                    id = "s12_f3",
                    title = "Pre-Launch Quality Checklist",
                    conceptSummary = "Verify HTTPS, accessibility labels, keyboard navigation, responsive breakpoints, and zero console errors before deploying.",
                    codeSnippet = "// Checklist:\n// 1. HTTPS + CSP\n// 2. Offline fallback\n// 3. 48dp touch targets",
                    proTip = "Run Lighthouse audits on mobile throttling to test how real students experience your app on 3G/4G."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Prevent Cumulative Layout Shift (CLS)",
                scenario = "Users tap a 'Start Quiz' button just as an un-sized banner image finishes downloading, pushing the button down and causing a mis-tap!",
                starterCode = "<img src=\"banner.jpg\" alt=\"Banner\" />\n<button>Start Quiz</button>",
                options = listOf(
                    ChallengeOption(
                        label = "Declare explicit width/height (or aspect-ratio) on the image",
                        codePatch = "<img src=\"banner.jpg\" width=\"800\" height=\"450\" class=\"w-full h-auto\" alt=\"Banner\" />"
                    ),
                    ChallengeOption(
                        label = "Remove the alt attribute",
                        codePatch = "<img src=\"banner.jpg\" />"
                    ),
                    ChallengeOption(
                        label = "Wrap the button in a <span>",
                        codePatch = "<span><button>Start Quiz</button></span>"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "The browser needs to know the image's aspect ratio before the pixels arrive.",
                explanation = "Setting width and height lets the browser reserve the exact space immediately, eliminating layout jump."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s12_q1",
                    prompt = "What does CLS (Cumulative Layout Shift) measure?",
                    options = listOf(
                        "Server CPU usage",
                        "Unexpected visual movement of page elements while loading",
                        "Database table size",
                        "CSS file count"
                    ),
                    correctIndex = 1,
                    explanation = "CLS quantifies how much visible content jumps around unexpectedly during page load."
                ),
                QuizQuestion(
                    id = "s12_q2",
                    prompt = "Why do Progressive Web Apps and mobile WebViews enable DOM Storage & local caching?",
                    options = listOf(
                        "To block HTTPS connections",
                        "To keep app state and lessons usable offline or on flaky networks",
                        "To disable JavaScript",
                        "To bypass mobile viewports"
                    ),
                    correctIndex = 1,
                    explanation = "Local caching and DOM storage let learning apps remain fast and resilient offline."
                ),
                QuizQuestion(
                    id = "s12_q3",
                    prompt = "Which attribute defers loading off-screen images until the user scrolls near them?",
                    options = listOf("async=\"true\"", "loading=\"lazy\"", "defer=\"image\"", "preload=\"none\""),
                    correctIndex = 1,
                    explanation = "loading=\"lazy\" saves bandwidth and speeds up initial page rendering."
                ),
                QuizQuestion(
                    id = "s12_q4",
                    prompt = "What makes an app truly 'mobile-first' and ready for production?",
                    options = listOf(
                        "Hardcoded pixel widths and tiny text",
                        "Responsive layout, accessible controls, offline resilience, and fast loading",
                        "Disabling back navigation",
                        "Requiring desktop hover menus"
                    ),
                    correctIndex = 1,
                    explanation = "Production mobile quality combines responsive layout, accessibility, speed, and offline resilience."
                ),
            )
        ),
    )
}
