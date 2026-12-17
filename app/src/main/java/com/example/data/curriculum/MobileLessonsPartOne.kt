package com.example.data.curriculum

import com.example.data.model.LearningUnit
import com.example.data.model.LessonStep
import com.example.data.model.QuickRule
import com.example.data.model.WorkshopTask

internal data class StageMobileContent(
    val simpleSummary: String,
    val learningUnits: List<LearningUnit>,
    val workshopTasks: List<WorkshopTask>,
    val cheatSheet: List<QuickRule>,
)

internal object MobileLessonsPartOne {
    fun forStage(stageId: Int): StageMobileContent = when (stageId) {
        1 -> s1()
        2 -> s2()
        3 -> s3()
        4 -> s4()
        5 -> s5()
        else -> s6()
    }

    private fun s1() = StageMobileContent(
        simpleSummary = "HTML5 gives your web page clear structure. Instead of wrapping everything in <div>, use tags that explain what each part is (<header>, <main>, <article>, <footer>) so browsers, phones, and screen readers understand it right away.",
        learningUnits = listOf(
            LearningUnit(
                id = "s1_u1",
                unitNumber = 1,
                title = "HTML5 Page Skeleton & Landmarks",
                plainEnglishGoal = "Set up a clean document head and organize the body with semantic landmarks.",
                lessons = listOf(
                    LessonStep(
                        id = "s1_u1_l1",
                        number = 1,
                        title = "Document Head & Mobile Viewport",
                        simpleExplanation = "Every page starts with <!DOCTYPE html> and a <head> section holding metadata users don't see directly, especially the viewport rule that stops phones from zooming out.",
                        keyPoints = listOf(
                            "Declare <!DOCTYPE html> on line 1 to trigger modern browser rendering.",
                            "Set <html lang=\"en\"> so screen readers pronounce words properly.",
                            "Include width=device-width in the viewport meta tag for true mobile sizing.",
                        ),
                        codeExample = "<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n  <meta charset=\"UTF-8\" />\n  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />\n  <title>My Mobile Page</title>\n</head>",
                        commonMistake = "Forgetting the viewport tag makes mobile browsers shrink the page to a tiny 980px desktop view.",
                    ),
                    LessonStep(
                        id = "s1_u1_l2",
                        number = 2,
                        title = "Semantic Landmarks (<header>, <main>, <footer>)",
                        simpleExplanation = "Semantic tags name what content does instead of how it looks. One <main> holds the core story, <nav> holds links, and <article> wraps standalone posts or cards.",
                        keyPoints = listOf(
                            "Use only one visible <main> tag per page.",
                            "Follow strict heading order: one <h1>, then <h2> sections, then <h3> subsections.",
                            "Prefer <button> for actions and <a href> for navigation links.",
                        ),
                        codeExample = "<header><nav><a href=\"#home\">Home</a></nav></header>\n<main>\n  <article>\n    <h1>Welcome</h1>\n    <p>Clear, accessible text.</p>\n  </article>\n</main>\n<footer><p>© 2026 CodeQuest</p></footer>",
                        commonMistake = "Skipping heading levels (jumping from h1 straight to h4) confuses screen-reader navigation.",
                    ),
                ),
            ),
            LearningUnit(
                id = "s1_u2",
                unitNumber = 2,
                title = "Accessible Forms, Links & Media",
                plainEnglishGoal = "Build inputs and images that work smoothly on touchscreens and assistive tools.",
                lessons = listOf(
                    LessonStep(
                        id = "s1_u2_l1",
                        number = 1,
                        title = "Labels, Input Types & Validation",
                        simpleExplanation = "Always connect a visible <label for=\"id\"> to its <input id=\"id\">. Choosing type=\"email\" or type=\"tel\" opens the right mobile keyboard automatically.",
                        keyPoints = listOf(
                            "Match label's `for` attribute with the input's `id`.",
                            "Use `required` for must-fill fields and meaningful placeholders as examples only.",
                            "Add concise `alt` text on informative <img> elements.",
                        ),
                        codeExample = "<form>\n  <label for=\"email\">Email Address</label>\n  <input id=\"email\" type=\"email\" required placeholder=\"you@site.com\" />\n  <button type=\"submit\">Join</button>\n</form>",
                        commonMistake = "Using placeholder text instead of a <label>—placeholders vanish as soon as the user types.",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s1_w1",
                title = "Build a Semantic Profile Card",
                steps = listOf(
                    "Inspect index.html in the Practice Terminal (`cat index.html`).",
                    "Verify the <meta name=\"viewport\"> tag is inside <head>.",
                    "Wrap the main bio inside <main> and add an <img alt=\"...\"> description.",
                ),
                starterTerminalCommand = "cat index.html",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("<main>", "Wraps the primary unique content of the page (once per page)."),
            QuickRule("<label for=\"x\">", "Links text cleanly to <input id=\"x\"> for tap + accessibility."),
            QuickRule("alt=\"...\"", "Describes images for screen readers and offline broken-image fallback."),
            QuickRule("viewport meta", "Prevents desktop zoom-out on smartphones."),
        ),
    )

    private fun s2() = StageMobileContent(
        simpleSummary = "CSS3 controls spacing, colors, and typography. Master three essentials first: predictable box-sizing: border-box, relative units (rem), and reusable CSS custom properties (--tokens).",
        learningUnits = listOf(
            LearningUnit(
                id = "s2_u1",
                unitNumber = 1,
                title = "Selectors, Specificity & Theme Tokens",
                plainEnglishGoal = "Style elements cleanly without specificity wars or duplicated colors.",
                lessons = listOf(
                    LessonStep(
                        id = "s2_u1_l1",
                        number = 1,
                        title = "CSS Variables (:root Tokens)",
                        simpleExplanation = "Store your colors and spacing once in :root with --variable names. Changing one token updates the whole site consistently.",
                        keyPoints = listOf(
                            "Define tokens inside `:root { --primary: #0f766e; }`.",
                            "Apply tokens anywhere via `var(--primary)`.",
                            "Class selectors (.card) are ideal for reusable components; avoid ID selectors (#box) for styling.",
                        ),
                        codeExample = ":root {\n  --bg: #f8fafc;\n  --accent: #0f766e;\n}\n.btn {\n  background: var(--accent);\n  color: white;\n}",
                        commonMistake = "Using !important to override messy selectors instead of keeping specificity low with classes.",
                    ),
                ),
            ),
            LearningUnit(
                id = "s2_u2",
                unitNumber = 2,
                title = "The CSS Box Model & Relative Units",
                plainEnglishGoal = "Stop horizontal overflow and keep typography readable on every screen.",
                lessons = listOf(
                    LessonStep(
                        id = "s2_u2_l1",
                        number = 1,
                        title = "Content -> Padding -> Border -> Margin",
                        simpleExplanation = "Every HTML element is a rectangular box. Padding is inner breathing room; margin pushes neighboring boxes away. Adding box-sizing: border-box keeps widths predictable.",
                        keyPoints = listOf(
                            "Put `*, *::before, *::after { box-sizing: border-box; }` at the top of your stylesheet.",
                            "Use `rem` (1rem = 16px default) so text scales cleanly with user phone settings.",
                            "Keep readable paragraph line-height around 1.5 to 1.7.",
                        ),
                        codeExample = "*, *::before, *::after { box-sizing: border-box; }\n.card {\n  width: 100%;\n  padding: 1.25rem;\n  margin-bottom: 1rem;\n}",
                        commonMistake = "Setting width: 100% plus padding without border-box causes sideways scrolling on mobile.",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s2_w1",
                title = "Inspect & Test Box-Sizing Rules",
                steps = listOf(
                    "Run `cat styles.css` in the terminal to inspect base reset rules.",
                    "Print the universal border-box snippet with `css box-sizing`.",
                    "Verify card padding uses `rem` instead of fixed huge pixel margins.",
                ),
                starterTerminalCommand = "css box-sizing",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("border-box", "Includes padding & border inside declared width—stops horizontal overflow."),
            QuickRule("Padding vs Margin", "Padding = space inside the border; Margin = space outside the border."),
            QuickRule("rem unit", "Scales relative to root <html> font size for accessible typography."),
            QuickRule("Specificity", "Inline > #id (1,0,0) > .class (0,1,0) > element (0,0,1)."),
        ),
    )

    private fun s3() = StageMobileContent(
        simpleSummary = "Use Flexbox for one-direction rows/toolbars and CSS Grid for responsive 2D card galleries. Design for a single mobile column first, then let cards expand naturally on wider screens.",
        learningUnits = listOf(
            LearningUnit(
                id = "s3_u1",
                unitNumber = 1,
                title = "1D Layouts with Flexbox",
                plainEnglishGoal = "Align navbars, chips, and buttons cleanly with wrap and gap.",
                lessons = listOf(
                    LessonStep(
                        id = "s3_u1_l1",
                        number = 1,
                        title = "Main Axis vs Cross Axis & Wrapping",
                        simpleExplanation = "Flexbox arranges children in a row or column. `justify-content` spaces items along the main axis, `align-items` aligns across the perpendicular axis, and `flex-wrap: wrap` stops squeezing.",
                        keyPoints = listOf(
                            "Use `gap: 1rem` instead of fragile left/right margins.",
                            "Always allow `flex-wrap: wrap` on button groups or nav items on narrow phones.",
                            "Give flex children `min-width: 0` so long words wrap instead of stretching the row.",
                        ),
                        codeExample = ".nav {\n  display: flex;\n  flex-wrap: wrap;\n  justify-content: space-between;\n  align-items: center;\n  gap: 0.75rem;\n}",
                        commonMistake = "Leaving flex rows as nowrap on a 360px phone forces content off the right edge.",
                    ),
                ),
            ),
            LearningUnit(
                id = "s3_u2",
                unitNumber = 2,
                title = "2D Responsive Grids & Mobile-First Queries",
                plainEnglishGoal = "Build multi-column grids that collapse gracefully on smartphones.",
                lessons = listOf(
                    LessonStep(
                        id = "s3_u2_l1",
                        number = 1,
                        title = "Auto-Fit Grid & min-width Breakpoints",
                        simpleExplanation = "With `repeat(auto-fit, minmax(250px, 1fr))`, CSS Grid automatically switches between 1 column on phones and 2–3 columns on tablets without extra media queries.",
                        keyPoints = listOf(
                            "`1fr` shares remaining container space proportionally.",
                            "Start mobile styles first (1 column), then enhance at `@media (min-width: 768px)`.",
                            "Use `max-width: 100%` on images inside grid/flex tracks.",
                        ),
                        codeExample = ".cards {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));\n  gap: 1rem;\n}",
                        commonMistake = "Hardcoding `grid-template-columns: repeat(3, 1fr)` squeezes cards on mobile phones.",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s3_w1",
                title = "Generate Responsive Flex & Grid Snippets",
                steps = listOf(
                    "Run `css flex` in the terminal to inspect safe wrapping toolbar rules.",
                    "Run `css grid` to see the mobile-safe `auto-fit` card template.",
                ),
                starterTerminalCommand = "css grid",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("justify-content", "Aligns items along the main axis (horizontal in row mode)."),
            QuickRule("align-items", "Aligns items along the cross axis (vertical in row mode)."),
            QuickRule("auto-fit + minmax", "Creates zero-breakpoint responsive card grids."),
            QuickRule("Mobile-First", "Default = single phone column; `@media (min-width)` adds columns."),
        ),
    )

    private fun s4() = StageMobileContent(
        simpleSummary = "Git is your time machine for code. Always work on a dedicated feature branch, stage intentional edits with `git add`, record clear commits, and never rewrite shared main history.",
        learningUnits = listOf(
            LearningUnit(
                id = "s4_u1",
                unitNumber = 1,
                title = "The Core Git Cycle & Clean Commits",
                plainEnglishGoal = "Track, stage, and commit code changes with confidence.",
                lessons = listOf(
                    LessonStep(
                        id = "s4_u1_l1",
                        number = 1,
                        title = "Working Directory -> Stage -> Commit",
                        simpleExplanation = "Git gives you two checkpoints before saving history: check what changed (`git status`), pick what belongs together (`git add`), and snapshot it with a clear message (`git commit`).",
                        keyPoints = listOf(
                            "Run `git status` frequently to avoid committing unwanted files.",
                            "Use `.gitignore` to exclude build folders, node_modules, and `.env` secrets.",
                            "Write conventional commit messages like `feat: add quiz` or `fix: nav spacing`.",
                        ),
                        codeExample = "git status\ngit add index.html styles.css\ngit commit -m \"feat: mobile header layout\"\ngit log",
                        commonMistake = "Committing node_modules or API keys to GitHub because `.gitignore` wasn't created first.",
                    ),
                ),
            ),
            LearningUnit(
                id = "s4_u2",
                unitNumber = 2,
                title = "Feature Branches & Safe Undo",
                plainEnglishGoal = "Collaborate via Pull Requests without breaking the main branch.",
                lessons = listOf(
                    LessonStep(
                        id = "s4_u2_l1",
                        number = 1,
                        title = "Branch, Pull, and Revert Safely",
                        simpleExplanation = "Create a branch per feature with `git switch -c`. If a pushed commit has a bug, use `git revert` to add a clean undo commit rather than rewriting team history.",
                        keyPoints = listOf(
                            "`git switch -c feat/name` creates and switches branches in one step.",
                            "`git pull` downloads remote changes AND merges them; `git fetch` downloads only.",
                            "Use `git revert <hash>` on shared branches; never force-push main.",
                        ),
                        codeExample = "git switch -c feat/hero-section\ngit add .\ngit commit -m \"feat: responsive hero\"\ngit branch",
                        commonMistake = "Editing straight on `main` makes parallel teamwork and code reviews messy.",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s4_w1",
                title = "Practice a Full Branch & Commit Flow",
                steps = listOf(
                    "Inspect the workspace with `git status`.",
                    "Create a branch: `git switch -c feat/mobile-ui`.",
                    "Stage and commit changes: `git add .` then `git commit -m \"feat: mobile cards\"`.",
                    "Verify your history with `git log`.",
                ),
                starterTerminalCommand = "git status",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("git switch -c <name>", "Creates a new branch and moves you onto it."),
            QuickRule("git add .", "Stages modified files for the next commit snapshot."),
            QuickRule("git pull vs fetch", "fetch = download only; pull = download + merge."),
            QuickRule("git revert", "Safely undoes a shared commit without rewriting history."),
        ),
    )

    private fun s5() = StageMobileContent(
        simpleSummary = "Session 5 combines two pillars: turning conceptual diagrams (MCD) into real relational database tables (MLD with Primary & Foreign Keys), and organizing logic into clean JavaScript functions with parameters and return values.",
        learningUnits = listOf(
            LearningUnit(
                id = "s5_u1",
                unitNumber = 1,
                title = "Build the Logical Data Model (MLD)",
                plainEnglishGoal = "Convert entities and MCD relationships into normalized database tables.",
                lessons = listOf(
                    LessonStep(
                        id = "s5_u1_l1",
                        number = 1,
                        title = "1. Turn Entities into Tables",
                        simpleExplanation = "Each MCD box (entity) becomes a table. Its attributes become columns, and its unique identifier becomes the Primary Key (PK).",
                        keyPoints = listOf(
                            "Entity Name -> Table Name (e.g., Student, Session).",
                            "Attributes -> Columns (e.g., full_name, email).",
                            "Identifier -> Primary Key (PK), never null and unique for every row.",
                        ),
                        codeExample = "// MCD Entity: Student(id_student, name, email)\n// MLD Table:\nStudent(id_student PK, name, email)",
                        commonMistake = "Forgetting to pick a stable unique Primary Key (names can duplicate; IDs cannot).",
                    ),
                    LessonStep(
                        id = "s5_u1_l2",
                        number = 2,
                        title = "2. Turn Relationships into Foreign Keys",
                        simpleExplanation = "How tables connect depends on cardinality. In a 1-to-Many (1,N <-> 1,1) link, the '1,1' child table receives the parent's Primary Key as a Foreign Key (FK). In Many-to-Many (N,N), create a brand-new join table.",
                        keyPoints = listOf(
                            "Rule 1,N <-> 1,1: Parent PK migrates as `#parent_id FK` into the child (1,1) side.",
                            "Rule N,N: Create an intermediate join table holding both Foreign Keys + link attributes.",
                            "Rule 1,1 <-> 1,1: Merge tables or place FK on the optional side.",
                        ),
                        codeExample = "// 1 Cohort has N Learners:\nCohort(id_cohort PK, title)\nLearner(id_learner PK, name, #id_cohort FK)\n\n// N Students enroll in N Sessions:\nEnrollment(#id_student FK, #id_session FK, score)",
                        commonMistake = "Putting the Foreign Key on the '1,N' parent table—that would only let a Cohort hold one Learner!",
                    ),
                    LessonStep(
                        id = "s5_u1_l3",
                        number = 3,
                        title = "3. Convert a Complete MCD into MLD",
                        simpleExplanation = "Follow a 3-step checklist every time: (1) List all entities as tables with PKs, (2) Resolve 1,N links by adding `#FK` columns, (3) Convert every N,N link into a bridge table.",
                        keyPoints = listOf(
                            "Prefix Foreign Keys with `#` or label `FK` so links stay unmistakable.",
                            "Move attributes attached to an N,N diamond into the bridge table.",
                            "Check every table has a clean Primary Key before writing SQL.",
                        ),
                        codeExample = "Category(id_cat PK, name)\nCourse(id_course PK, title, #id_cat FK)\nTag(id_tag PK, label)\nCourseTag(#id_course FK, #id_tag FK)",
                    ),
                ),
            ),
            LearningUnit(
                id = "s5_u2",
                unitNumber = 2,
                title = "Create & Use Functions + Organize Logic",
                plainEnglishGoal = "Break big programs into small, reusable functions using parameters and return values.",
                lessons = listOf(
                    LessonStep(
                        id = "s5_u2_l1",
                        number = 1,
                        title = "1. Understanding, Defining & Calling Functions",
                        simpleExplanation = "A function is a named recipe you write once and reuse anywhere. Defining a function prepares the recipe; calling `myFunc()` runs it.",
                        keyPoints = listOf(
                            "Keep each function focused on ONE clear job (Single Responsibility).",
                            "Declare with `function name(...)` or arrow syntax `const name = (...) => ...`.",
                            "Call a function by writing parentheses `greet();`—omitting `()` passes the function itself without running it.",
                        ),
                        codeExample = "function greetLearner(name) {\n  return `Welcome to S5, \${name}!`;\n}\nconsole.log(greetLearner('Amina'));",
                    ),
                    LessonStep(
                        id = "s5_u2_l2",
                        number = 2,
                        title = "2. Parameters, Return & Organizing Processing",
                        simpleExplanation = "Parameters are inputs passed into the function; `return` immediately exits the function and hands back the result so other functions can build on it.",
                        keyPoints = listOf(
                            "Pass inputs as parameters instead of relying on hidden global variables.",
                            "`return` exits the function right away—great for early guard checks!",
                            "Chain small helper functions (`validate`, `calculate`, `format`) to keep code tidy.",
                        ),
                        codeExample = "function calcScore(correct, total) {\n  if (total <= 0) return '0%';\n  return Math.round((correct / total) * 100) + '%';\n}",
                        commonMistake = "Writing `console.log(result)` instead of `return result` leaves callers with `undefined`.",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s5_w1",
                title = "Query Relational Tables & Test Functions Offline",
                steps = listOf(
                    "Inspect the schema in terminal with `sql DESCRIBE stages;`.",
                    "Run a query for sessions up to S5: `sql SELECT code, title FROM stages WHERE id <= 5;`.",
                    "Test the score function right in the terminal: `js calc(4, 4)`.",
                ),
                starterTerminalCommand = "sql SELECT code, title FROM stages WHERE id <= 5;",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("Entity -> Table", "Entity becomes table; identifier becomes Primary Key (PK)."),
            QuickRule("1,N Relationship", "Parent PK migrates into the child (1,1) table as Foreign Key (FK)."),
            QuickRule("N,N Relationship", "Becomes a bridge table holding both FKs."),
            QuickRule("Parameters & Return", "Pass inputs in, return output out—never rely on globals."),
        ),
    )

    private fun s6() = StageMobileContent(
        simpleSummary = "JavaScript controls the live web page (DOM). Select elements safely, prevent forms from reloading the page, handle clicks cleanly with event delegation, and save data in localStorage.",
        learningUnits = listOf(
            LearningUnit(
                id = "s6_u1",
                unitNumber = 1,
                title = "Safe DOM Reading & Updating",
                plainEnglishGoal = "Find elements and update text/classes without security bugs.",
                lessons = listOf(
                    LessonStep(
                        id = "s6_u1_l1",
                        number = 1,
                        title = "querySelector, textContent & classList",
                        simpleExplanation = "Use `document.querySelector()` to grab an element, `.textContent` to update text safely (never `innerHTML` with user text!), and `.classList.toggle()` for styles.",
                        keyPoints = listOf(
                            "`textContent` treats input as plain text—blocking XSS script injection.",
                            "`el.dataset.id` reads HTML `data-id=\"...\"` attributes cleanly.",
                            "Toggle CSS classes with `el.classList.toggle('active')` instead of inline styles.",
                        ),
                        codeExample = "const title = document.querySelector('#status');\ntitle.textContent = 'Lesson Completed!';\ntitle.classList.add('badge-done');",
                        commonMistake = "Assigning user input to `innerHTML` allows malicious `<script>` injection.",
                    ),
                ),
            ),
            LearningUnit(
                id = "s6_u2",
                unitNumber = 2,
                title = "Events, Delegation & LocalStorage",
                plainEnglishGoal = "React to taps and form submits smoothly and remember state offline.",
                lessons = listOf(
                    LessonStep(
                        id = "s6_u2_l1",
                        number = 1,
                        title = "preventDefault(), Delegation & JSON Storage",
                        simpleExplanation = "Inside form `submit`, always call `e.preventDefault()` so the page doesn't reload. Attach one listener to a parent list (`e.target.closest()`) to handle dynamic buttons effortlessly.",
                        keyPoints = listOf(
                            "`e.preventDefault()` stops default form page reloads.",
                            "Event delegation uses 1 listener on a parent `<ul>` instead of 100 listeners on buttons.",
                            "`localStorage` stores strings only—wrap arrays/objects in `JSON.stringify` / `JSON.parse`.",
                        ),
                        codeExample = "form.addEventListener('submit', (e) => {\n  e.preventDefault();\n  localStorage.setItem('tasks', JSON.stringify(tasks));\n});",
                        commonMistake = "Saving an array directly to localStorage turns it into `\"[object Object]\"` without `JSON.stringify`.",
                    ),
                ),
            ),
        ),
        workshopTasks = listOf(
            WorkshopTask(
                id = "s6_w1",
                title = "Practice Array & String Transforms in JS Terminal",
                steps = listOf(
                    "Filter completed scores: `js [10, 25, 40].filter(n => n > 15)`.",
                    "Double XP values: `js [1, 2, 3].map(x => x * 2)`.",
                    "Format a heading string: `js \"solicode\".toUpperCase()`.",
                ),
                starterTerminalCommand = "js [10, 25, 40].filter(n => n > 15)",
            ),
        ),
        cheatSheet = listOf(
            QuickRule("textContent", "Safe plain-text DOM update; stops XSS."),
            QuickRule("e.preventDefault()", "Prevents <form> submissions from refreshing the page."),
            QuickRule("e.target.closest()", "Powers event delegation on dynamic lists."),
            QuickRule("localStorage + JSON", "Serialize objects with JSON.stringify before saving."),
        ),
    )
}
