package com.example.data.curriculum

import com.example.data.model.ChallengeOption
import com.example.data.model.FlashcardItem
import com.example.data.model.PracticeChallenge
import com.example.data.model.QuizQuestion
import com.example.data.model.StageCategory
import com.example.data.model.StageModule

internal object CurriculumPartOne {
    fun stages(): List<StageModule> = listOf(
        StageModule(
            id = 1,
            code = "S1",
            title = "Semantic HTML5 & Structure",
            subtitle = "Build accessible, meaningful web pages from scratch",
            category = StageCategory.FOUNDATIONS,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s1/",
            estimatedMinutes = 25,
            overview = "Learn the core document skeleton, semantic landmarks (<header>, <main>, <article>, <footer>), accessible media attributes, and clean form structure.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s1_f1",
                    title = "Semantic Landmarks",
                    conceptSummary = "Use <header>, <nav>, <main>, <section>, and <footer> instead of generic <div> wrappers so screen readers and search engines understand your layout.",
                    codeSnippet = "<main>\n  <article>\n    <h1>Welcome</h1>\n    <p>Semantic content.</p>\n  </article>\n</main>",
                    proTip = "Only use one <main> element per page and keep headings in logical order (h1 -> h2 -> h3)."
                ),
                FlashcardItem(
                    id = "s1_f2",
                    title = "Accessible Forms & Labels",
                    conceptSummary = "Always pair <label for=\"...\"> with matching input id attributes so tapping a label focuses the input and assistive tools announce it clearly.",
                    codeSnippet = "<label for=\"email\">Email</label>\n<input id=\"email\" type=\"email\" required />",
                    proTip = "Use native input types like email, tel, and url to give mobile users optimized keyboards automatically."
                ),
                FlashcardItem(
                    id = "s1_f3",
                    title = "Responsive Viewport & Meta",
                    conceptSummary = "Include the viewport meta tag inside <head> so mobile browsers render pages at device width rather than zooming out to a desktop width.",
                    codeSnippet = "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />",
                    proTip = "Always describe images concisely with the alt attribute; use alt=\"\" for purely decorative graphics."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Fix the Accessibility Audit",
                scenario = "A landing page form fails an accessibility check because screen readers cannot link the label to the input, and mobile screens render tiny text.",
                starterCode = "<head>\n  <title>Signup</title>\n</head>\n<body>\n  <span>Username</span>\n  <input type=\"text\" name=\"user\" />\n</body>",
                options = listOf(
                    ChallengeOption(
                        label = "Use <label for> + id + viewport meta",
                        codePatch = "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />\n<label for=\"user\">Username</label>\n<input id=\"user\" type=\"text\" name=\"user\" />"
                    ),
                    ChallengeOption(
                        label = "Wrap input in a <div> with placeholder only",
                        codePatch = "<div><input type=\"text\" placeholder=\"Username\" /></div>"
                    ),
                    ChallengeOption(
                        label = "Change <span> to <b> for bold emphasis",
                        codePatch = "<b>Username</b><input type=\"text\" />"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "Pairing a <label>'s 'for' attribute with an input's 'id' creates a programmatic link.",
                explanation = "Adding the viewport meta tag fixes mobile scaling, and <label for=\"user\"> bound to id=\"user\" ensures screen readers and tap targets work reliably."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s1_q1",
                    prompt = "Which HTML5 element should wrap the primary unique content of a document?",
                    options = listOf("<section>", "<main>", "<div id=\"content\">", "<aside>"),
                    correctIndex = 1,
                    explanation = "<main> identifies the dominant, unique content of the <body> and helps assistive tech skip repetitive navigation."
                ),
                QuizQuestion(
                    id = "s1_q2",
                    prompt = "Why should every informative <img> tag include an alt attribute?",
                    options = listOf(
                        "It speeds up CSS parsing",
                        "It provides text for screen readers and fallback when loading fails",
                        "It automatically resizes images on mobile",
                        "It converts PNGs to WebP"
                    ),
                    correctIndex = 1,
                    explanation = "The alt attribute describes the image for visually impaired users and displays when the image cannot be fetched."
                ),
                QuizQuestion(
                    id = "s1_q3",
                    prompt = "Which input attribute enforces client-side validation before form submission?",
                    codeContext = "<input id=\"email\" type=\"email\" ____ />",
                    options = listOf("needed", "validate", "required", "mandatory"),
                    correctIndex = 2,
                    explanation = "The boolean 'required' attribute tells the browser the field must have a value before submitting."
                ),
                QuizQuestion(
                    id = "s1_q4",
                    prompt = "What happens if you omit the viewport <meta> tag on a mobile web page?",
                    options = listOf(
                        "JavaScript is disabled",
                        "The browser zooms out to simulate a wide desktop viewport",
                        "CSS colors invert",
                        "HTML5 tags stop rendering"
                    ),
                    correctIndex = 1,
                    explanation = "Without width=device-width, mobile browsers assume a ~980px desktop layout and shrink the page."
                ),
            )
        ),
        StageModule(
            id = 2,
            code = "S2",
            title = "Modern CSS3 & The Box Model",
            subtitle = "Master selectors, specificity, spacing, and CSS variables",
            category = StageCategory.LAYOUT_DESIGN,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s2/",
            estimatedMinutes = 30,
            overview = "Control visual rhythm with box-sizing: border-box, relative units (rem, %, vh), custom properties (--accent), and predictable selector specificity.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s2_f1",
                    title = "Predictable Box Sizing",
                    conceptSummary = "Set box-sizing: border-box globally so padding and border are included inside an element's declared width instead of expanding it unexpectedly.",
                    codeSnippet = "*, *::before, *::after {\n  box-sizing: border-box;\n}",
                    proTip = "This single rule prevents horizontal scrollbars caused by 100% width elements with padding."
                ),
                FlashcardItem(
                    id = "s2_f2",
                    title = "CSS Custom Properties",
                    conceptSummary = "Define reusable theme tokens on :root so colors and spacing stay consistent across components and adapt cleanly to dark mode.",
                    codeSnippet = ":root {\n  --surface: #f8fafc;\n  --accent: #0f766e;\n}\n.btn { background: var(--accent); }",
                    proTip = "Avoid hardcoding hex colors inside dozens of selectors; reference var(--token) everywhere."
                ),
                FlashcardItem(
                    id = "s2_f3",
                    title = "Relative Units (rem vs em)",
                    conceptSummary = "rem scales relative to the root <html> font size, while em scales relative to the parent element's font size.",
                    codeSnippet = "html { font-size: 16px; }\nh1 { font-size: 2rem; } /* 32px */",
                    proTip = "Use rem for typography and layout spacing so user accessibility font preferences are respected."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Stop the Card Overflow",
                scenario = "A card set to width: 100% with 24px padding overflows its mobile container horizontally.",
                starterCode = ".card {\n  width: 100%;\n  padding: 24px;\n  border: 2px solid var(--border);\n}",
                options = listOf(
                    ChallengeOption(
                        label = "Add box-sizing: border-box",
                        codePatch = ".card {\n  box-sizing: border-box;\n  width: 100%;\n  padding: 24px;\n}"
                    ),
                    ChallengeOption(
                        label = "Change padding to margin",
                        codePatch = ".card { width: 100%; margin: 24px; }"
                    ),
                    ChallengeOption(
                        label = "Use display: inline",
                        codePatch = ".card { display: inline; width: 100%; }"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "By default, content-box adds padding and border on top of 100% width.",
                explanation = "box-sizing: border-box folds padding and borders inside the 100% width budget so the card fits cleanly."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s2_q1",
                    prompt = "Which CSS selector has the highest specificity?",
                    options = listOf(".card .title", "header h1", "#hero-title", "article > p"),
                    correctIndex = 2,
                    explanation = "An ID selector (#hero-title) has specificity (1,0,0), outranking class and element selectors."
                ),
                QuizQuestion(
                    id = "s2_q2",
                    prompt = "If root <html> font-size is 16px, what is 1.5rem?",
                    options = listOf("18px", "20px", "24px", "32px"),
                    correctIndex = 2,
                    explanation = "1.5 * 16px = 24px because rem always multiplies the root element's font size."
                ),
                QuizQuestion(
                    id = "s2_q3",
                    prompt = "Which syntax defines a CSS custom property?",
                    options = listOf("\$primary: teal;", "--primary: teal;", "@primary: teal;", "var(primary): teal;"),
                    correctIndex = 1,
                    explanation = "CSS custom properties begin with a double dash (--name) and are read using var(--name)."
                ),
                QuizQuestion(
                    id = "s2_q4",
                    prompt = "Which part of the CSS Box Model sits between the content and the border?",
                    options = listOf("Margin", "Padding", "Outline", "Shadow"),
                    correctIndex = 1,
                    explanation = "From inside out, the box model layers are: Content -> Padding -> Border -> Margin."
                ),
            )
        ),
        StageModule(
            id = 3,
            code = "S3",
            title = "Flexbox, Grid & Responsive Design",
            subtitle = "Craft fluid mobile-first layouts that adapt to any screen",
            category = StageCategory.LAYOUT_DESIGN,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s3/",
            estimatedMinutes = 35,
            overview = "Combine 1D Flexbox alignment with 2D CSS Grid auto-fit tracks and mobile-first media queries to build adaptive interfaces without layout breaks.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s3_f1",
                    title = "Flexbox Alignment Axes",
                    conceptSummary = "justify-content aligns items along the main axis, while align-items aligns along the cross axis.",
                    codeSnippet = ".toolbar {\n  display: flex;\n  justify-content: space-between;\n  align-items: center;\n  gap: 1rem;\n}",
                    proTip = "Prefer gap over item margins inside Flex and Grid containers for clean, predictable spacing."
                ),
                FlashcardItem(
                    id = "s3_f2",
                    title = "Auto-Responsive CSS Grid",
                    conceptSummary = "repeat(auto-fit, minmax(260px, 1fr)) creates cards that automatically wrap from 1 column on phones to multiple columns on tablets.",
                    codeSnippet = ".grid {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));\n  gap: 1.25rem;\n}",
                    proTip = "This pattern gives you responsive multi-column cards often without writing a single @media query!"
                ),
                FlashcardItem(
                    id = "s3_f3",
                    title = "Mobile-First Media Queries",
                    conceptSummary = "Write compact single-column styles by default, then progressively enhance with @media (min-width: 768px).",
                    codeSnippet = ".layout { display: block; }\n@media (min-width: 768px) {\n  .layout { display: grid; grid-template-columns: 280px 1fr; }\n}",
                    proTip = "Avoid fixed pixel widths on containers; use max-width with width: 100% instead."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Fix the Cramped Mobile Grid",
                scenario = "A 3-column grid squeezes cards into unreadable 90px strips on smartphones.",
                starterCode = ".cards {\n  display: grid;\n  grid-template-columns: repeat(3, 1fr);\n  gap: 16px;\n}",
                options = listOf(
                    ChallengeOption(
                        label = "Use repeat(auto-fit, minmax(250px, 1fr))",
                        codePatch = ".cards {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));\n  gap: 16px;\n}"
                    ),
                    ChallengeOption(
                        label = "Set min-width: 900px on .cards",
                        codePatch = ".cards { min-width: 900px; }"
                    ),
                    ChallengeOption(
                        label = "Remove gap: 16px",
                        codePatch = ".cards { display: grid; grid-template-columns: repeat(3, 1fr); }"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "CSS Grid can enforce a minimum track width before wrapping into a new row.",
                explanation = "minmax(250px, 1fr) with auto-fit guarantees each card stays at least 250px wide and stacks cleanly on small phones."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s3_q1",
                    prompt = "In Flexbox with flex-direction: row, which property centers items vertically?",
                    options = listOf("justify-content: center", "align-items: center", "flex-wrap: wrap", "place-self: stretch"),
                    correctIndex = 1,
                    explanation = "When flex-direction is row, the cross axis is vertical, controlled by align-items."
                ),
                QuizQuestion(
                    id = "s3_q2",
                    prompt = "What does the 'fr' unit represent in CSS Grid?",
                    options = listOf("Fixed ratio pixels", "A fraction of available free space", "Frame rate", "Font root size"),
                    correctIndex = 1,
                    explanation = "1fr allocates a proportional share of the remaining free space in the grid container."
                ),
                QuizQuestion(
                    id = "s3_q3",
                    prompt = "Which CSS rule lets flex items wrap onto multiple lines on narrow screens?",
                    options = listOf("flex-flow: nowrap", "flex-wrap: wrap", "grid-auto-flow: dense", "overflow: visible"),
                    correctIndex = 1,
                    explanation = "flex-wrap: wrap allows children to move to the next line instead of shrinking or overflowing."
                ),
                QuizQuestion(
                    id = "s3_q4",
                    prompt = "Why do mobile-first stylesheets use min-width media queries?",
                    options = listOf(
                        "To block desktop browsers",
                        "To start with simple mobile styles and layer enhancements for larger viewports",
                        "Because max-width is deprecated",
                        "To disable CSS Grid on phones"
                    ),
                    correctIndex = 1,
                    explanation = "Mobile-first starts lean for small viewports and progressively adds multi-column layouts as width grows."
                ),
            )
        ),
        StageModule(
            id = 4,
            code = "S4",
            title = "Git, GitHub & Team Workflow",
            subtitle = "Version control, feature branches, and clean pull requests",
            category = StageCategory.FOUNDATIONS,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s4/",
            estimatedMinutes = 25,
            overview = "Master daily Git commands (status, add, commit, switch, merge), branching strategies, resolving merge conflicts, and collaborating cleanly on GitHub.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s4_f1",
                    title = "The Staging Area Cycle",
                    conceptSummary = "Git tracks changes in three places: Working Directory -> Staging Area (git add) -> Local Repository (git commit).",
                    codeSnippet = "git status\ngit add src/index.html\ngit commit -m \"feat: add responsive hero\"",
                    proTip = "Use conventional commit prefixes like feat:, fix:, and docs: so project history stays scannable."
                ),
                FlashcardItem(
                    id = "s4_f2",
                    title = "Safe Feature Branching",
                    conceptSummary = "Never commit experimental work directly to main; create a focused branch for each task or bug fix.",
                    codeSnippet = "git switch -c feat/quiz-timer\n# work & commit\ngit push -u origin feat/quiz-timer",
                    proTip = "Pull main before branching so your feature starts from the latest team code."
                ),
                FlashcardItem(
                    id = "s4_f3",
                    title = "Undo Without Panic",
                    conceptSummary = "Use git restore to discard local edits safely, or git revert to create a safe undo commit on shared branches.",
                    codeSnippet = "git restore styles.css\ngit revert HEAD",
                    proTip = "Avoid git push --force on shared branches; git revert preserves history safely."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Save Work Before Switching Tasks",
                scenario = "You are halfway through a header redesign on main and need to isolate your changes into a new feature branch called feat/nav-bar.",
                starterCode = "$ git status\nOn branch main\nmodified: header.html",
                options = listOf(
                    ChallengeOption(
                        label = "Create and switch to feat/nav-bar, then stage & commit",
                        codePatch = "git switch -c feat/nav-bar\ngit add header.html\ngit commit -m \"feat: redesign nav bar\""
                    ),
                    ChallengeOption(
                        label = "Run git reset --hard HEAD",
                        codePatch = "git reset --hard HEAD"
                    ),
                    ChallengeOption(
                        label = "Delete .git folder and re-init",
                        codePatch = "rm -rf .git && git init"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "git switch -c creates a new branch while carrying over uncommitted working changes.",
                explanation = "Creating the branch first moves your uncommitted work off main cleanly so you can commit and open a Pull Request."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s4_q1",
                    prompt = "Which command creates a new branch and immediately switches to it?",
                    options = listOf("git branch -d", "git switch -c feature-x", "git merge feature-x", "git clone feature-x"),
                    correctIndex = 1,
                    explanation = "git switch -c <name> creates and checks out the branch in one step."
                ),
                QuizQuestion(
                    id = "s4_q2",
                    prompt = "What is the purpose of a .gitignore file?",
                    options = listOf(
                        "To encrypt secrets",
                        "To prevent build artifacts, node_modules, and local keys from being tracked",
                        "To delete remote branches",
                        "To auto-merge pull requests"
                    ),
                    correctIndex = 1,
                    explanation = ".gitignore keeps generated folders, dependencies, and sensitive local env files out of Git commits."
                ),
                QuizQuestion(
                    id = "s4_q3",
                    prompt = "Which command downloads remote commits AND merges them into your current branch?",
                    options = listOf("git fetch", "git pull", "git status", "git stash"),
                    correctIndex = 1,
                    explanation = "git fetch only downloads remote updates; git pull runs fetch followed by merge (or rebase)."
                ),
                QuizQuestion(
                    id = "s4_q4",
                    prompt = "How should you undo a commit that has already been pushed to a shared main branch?",
                    options = listOf("git revert <hash>", "git commit --amend", "Delete the repo", "git reset --hard HEAD~1 && git push --force"),
                    correctIndex = 0,
                    explanation = "git revert records a new inverse commit, preserving shared history without breaking teammates."
                ),
            )
        ),
        StageModule(
            id = 5,
            code = "S5",
            title = "Data Modeling (MLD) & Functions",
            subtitle = "Transform MCD entities to relational tables & reusable functions",
            category = StageCategory.JAVASCRIPT,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s5/",
            estimatedMinutes = 35,
            overview = "Convert conceptual models (MCD) into Logical Data Models (MLD) with primary and foreign keys, and organize clean reusable functions with parameters and return values.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s5_f1",
                    title = "Entities to Tables (MCD -> MLD)",
                    conceptSummary = "Every MCD entity becomes a relational table: its attributes become columns and its identifier becomes the Primary Key (PK).",
                    codeSnippet = "Student(id PK, full_name, email)\nSession(id PK, code, title)",
                    proTip = "For 1,1 <-> 1,N relationships, the '1,1' table receives the Primary Key of the '1,N' table as a Foreign Key (FK)."
                ),
                FlashcardItem(
                    id = "s5_f2",
                    title = "N,N Relationships -> Join Tables",
                    conceptSummary = "A many-to-many (N,N) association turns into an intermediate join table holding Foreign Keys to both linked tables.",
                    codeSnippet = "Enrollment(#student_id FK, #session_id FK, completed_at)",
                    proTip = "Any attribute belonging to the N,N association itself lives inside the new join table."
                ),
                FlashcardItem(
                    id = "s5_f3",
                    title = "Functions, Parameters & Return",
                    conceptSummary = "Encapsulate reusable logic inside focused functions that accept parameters, avoid side effects, and return a clear result.",
                    codeSnippet = "function calcScore(correct, total) {\n  if (total <= 0) return 0;\n  return Math.round((correct / total) * 100);\n}",
                    proTip = "Prefer returning values from functions rather than printing inside them so the caller decides how to display or store the result."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Transform a 1,N Relationship to MLD",
                scenario = "In an MCD, one Cohort (1,N) contains many Learners (1,1). Where must the Foreign Key be placed in the MLD?",
                starterCode = "Cohort(id_cohort, label)\nLearner(id_learner, name)\n// Where does the foreign key go?",
                options = listOf(
                    ChallengeOption(
                        label = "Add #id_cohort as Foreign Key inside Learner",
                        codePatch = "Cohort(id_cohort PK, label)\nLearner(id_learner PK, name, #id_cohort FK)"
                    ),
                    ChallengeOption(
                        label = "Add #id_learner inside Cohort",
                        codePatch = "Cohort(id_cohort PK, label, #id_learner FK)\nLearner(id_learner PK, name)"
                    ),
                    ChallengeOption(
                        label = "Merge both into one column",
                        codePatch = "CohortLearner(data)"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "In a 1,N to 1,1 association, the key travels to the '1,1' side (each learner belongs to one cohort).",
                explanation = "Putting #id_cohort FK in Learner links every learner cleanly to their cohort without duplicating cohort rows."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s5_q1",
                    prompt = "When converting an MCD entity into an MLD table, what does the entity identifier become?",
                    options = listOf("A Foreign Key", "The Primary Key", "An Index only", "A Join Table"),
                    correctIndex = 1,
                    explanation = "Every entity's unique identifier becomes the Primary Key (PK) of its relational table."
                ),
                QuizQuestion(
                    id = "s5_q2",
                    prompt = "How is a many-to-many (N,N) association represented in an MLD?",
                    options = listOf(
                        "It is deleted",
                        "As a new intermediate table containing Foreign Keys from both entities",
                        "By duplicating rows in the first table",
                        "Using a CSS Grid"
                    ),
                    correctIndex = 1,
                    explanation = "An N,N relationship becomes an associative join table referencing both parent Primary Keys."
                ),
                QuizQuestion(
                    id = "s5_q3",
                    prompt = "What happens immediately when a `return` statement executes inside a function?",
                    options = listOf(
                        "The function pauses for 1 second",
                        "The function exits and passes the value back to its caller",
                        "It loops back to the first line",
                        "It deletes local parameters"
                    ),
                    correctIndex = 1,
                    explanation = "return ends function execution right away and delivers the computed value to the call site."
                ),
                QuizQuestion(
                    id = "s5_q4",
                    prompt = "Why do we pass parameters to a function instead of relying on global variables?",
                    options = listOf(
                        "Global variables cannot store numbers",
                        "Parameters make functions predictable, reusable, and easier to test",
                        "Parameters disable return statements",
                        "Functions only run once without parameters"
                    ),
                    correctIndex = 1,
                    explanation = "Explicit inputs and return outputs isolate logic from hidden global state."
                ),
            )
        ),
        StageModule(
            id = 6,
            code = "S6",
            title = "DOM Manipulation & Interactive Events",
            subtitle = "Bring static pages alive with events, delegation & storage",
            category = StageCategory.JAVASCRIPT,
            sessionUrl = "https://solicode-web-mobile.github.io/autoformations-web/sessions/s6/",
            estimatedMinutes = 35,
            overview = "Query elements cleanly with querySelector, handle user clicks and form submissions safely, use event delegation, and persist state in localStorage.",
            flashcards = listOf(
                FlashcardItem(
                    id = "s6_f1",
                    title = "Safe Text Rendering",
                    conceptSummary = "Prefer textContent over innerHTML when inserting user input to prevent XSS script injection bugs.",
                    codeSnippet = "const badge = document.querySelector('#status');\nbadge.textContent = userInput;",
                    proTip = "When rendering lists dynamically, build elements with document.createElement or sanitize strictly."
                ),
                FlashcardItem(
                    id = "s6_f2",
                    title = "Event Delegation",
                    conceptSummary = "Attach one click listener to a parent list instead of 100 individual buttons, then inspect event.target.closest('button').",
                    codeSnippet = "list.addEventListener('click', (e) => {\n  const btn = e.target.closest('[data-id]');\n  if (!btn) return;\n  completeTask(btn.dataset.id);\n});",
                    proTip = "Delegation uses less memory and automatically works for items added dynamically later!"
                ),
                FlashcardItem(
                    id = "s6_f3",
                    title = "Preventing Form Reloads",
                    conceptSummary = "Call event.preventDefault() inside a submit listener so the browser doesn't reload the page before your JS runs.",
                    codeSnippet = "form.addEventListener('submit', (e) => {\n  e.preventDefault();\n  saveTodo();\n});",
                    proTip = "Persist simple JSON state across refreshes using JSON.stringify + localStorage.setItem."
                ),
            ),
            challenge = PracticeChallenge(
                title = "Fix the Disappearing Todo Input",
                scenario = "Submitting a task form flashes the new item for a split second and then wipes the screen because the page reloads.",
                starterCode = "form.addEventListener('submit', () => {\n  addTask(input.value);\n  input.value = '';\n});",
                options = listOf(
                    ChallengeOption(
                        label = "Accept event parameter and call e.preventDefault()",
                        codePatch = "form.addEventListener('submit', (e) => {\n  e.preventDefault();\n  addTask(input.value);\n});"
                    ),
                    ChallengeOption(
                        label = "Use onclick on the input field",
                        codePatch = "input.addEventListener('click', () => addTask(input.value));"
                    ),
                    ChallengeOption(
                        label = "Call e.stopPropagation() only",
                        codePatch = "form.addEventListener('submit', (e) => { e.stopPropagation(); });"
                    ),
                ),
                correctOptionIndex = 0,
                hint = "Default browser behavior for a <form> submit is navigating/reloading the page.",
                explanation = "e.preventDefault() cancels the browser's default HTTP form submission so your JavaScript updates the DOM smoothly."
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "s6_q1",
                    prompt = "Why is textContent safer than innerHTML for displaying user-entered text?",
                    options = listOf(
                        "It runs faster on Safari only",
                        "It treats the string as plain text, preventing HTML/JS injection (XSS)",
                        "It translates text automatically",
                        "It adds CSS styling automatically"
                    ),
                    correctIndex = 1,
                    explanation = "textContent escapes markup characters so injected <script> tags cannot execute."
                ),
                QuizQuestion(
                    id = "s6_q2",
                    prompt = "Which method reads a custom `data-stage=\"6\"` HTML attribute in JavaScript?",
                    options = listOf("el.data.stage", "el.dataset.stage", "el.attr('stage')", "el.getData('stage')"),
                    correctIndex = 1,
                    explanation = "All data-* attributes are exposed cleanly on the element's dataset object."
                ),
                QuizQuestion(
                    id = "s6_q3",
                    prompt = "What does localStorage store natively?",
                    options = listOf("Live JavaScript Functions", "String key-value pairs", "Binary SQLite tables", "DOM Nodes"),
                    correctIndex = 1,
                    explanation = "localStorage only stores strings, so objects/arrays must be serialized with JSON.stringify()."
                ),
                QuizQuestion(
                    id = "s6_q4",
                    prompt = "What is the main benefit of event delegation?",
                    options = listOf(
                        "One parent listener handles events for existing and future child elements",
                        "It disables keyboard navigation",
                        "It prevents CSS transitions",
                        "It forces synchronous network calls"
                    ),
                    correctIndex = 0,
                    explanation = "Listening on a stable parent container simplifies dynamic UIs and reduces listener overhead."
                ),
            )
        ),
    )
}
