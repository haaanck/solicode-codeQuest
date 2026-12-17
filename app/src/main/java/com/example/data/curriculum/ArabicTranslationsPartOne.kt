package com.example.data.curriculum

import com.example.data.model.LearningUnit
import com.example.data.model.LessonStep
import com.example.data.model.QuickRule
import com.example.data.model.StageModule
import com.example.data.model.WorkshopTask

internal data class LessonTextAr(
    val title: String,
    val explanation: String,
    val keyPoints: List<String>,
    val commonMistake: String? = null,
)

internal data class UnitTextAr(
    val title: String,
    val goal: String,
    val lessons: List<LessonTextAr>,
)

internal data class WorkshopTextAr(
    val title: String,
    val steps: List<String>,
)

internal data class FlashcardTextAr(
    val title: String,
    val summary: String,
    val proTip: String,
)

internal data class ChallengeTextAr(
    val title: String,
    val scenario: String,
    val optionLabels: List<String>,
    val hint: String,
    val explanation: String,
)

internal data class QuizTextAr(
    val prompt: String,
    val options: List<String>,
    val explanation: String,
)

internal data class StageArabicTranslation(
    val title: String,
    val subtitle: String,
    val overview: String,
    val simpleSummary: String,
    val units: List<UnitTextAr>,
    val workshops: List<WorkshopTextAr>,
    val cheatSheet: List<QuickRule>,
    val flashcards: List<FlashcardTextAr>,
    val challenge: ChallengeTextAr,
    val quizzes: List<QuizTextAr>,
)

internal fun StageModule.applyArabic(ar: StageArabicTranslation): StageModule {
    val mappedUnits: List<LearningUnit> = learningUnits.mapIndexed { uIdx, unit ->
        val uAr = ar.units.getOrNull(uIdx) ?: return@mapIndexed unit
        val mappedLessons: List<LessonStep> = unit.lessons.mapIndexed { lIdx, lesson ->
            val lAr = uAr.lessons.getOrNull(lIdx) ?: return@mapIndexed lesson
            lesson.copy(
                title = lAr.title,
                simpleExplanation = lAr.explanation,
                keyPoints = lAr.keyPoints,
                commonMistake = lAr.commonMistake ?: lesson.commonMistake,
            )
        }
        unit.copy(title = uAr.title, plainEnglishGoal = uAr.goal, lessons = mappedLessons)
    }

    val mappedWorkshops: List<WorkshopTask> = workshopTasks.mapIndexed { idx, w ->
        val wAr = ar.workshops.getOrNull(idx) ?: return@mapIndexed w
        w.copy(title = wAr.title, steps = wAr.steps)
    }

    val mappedCards = flashcards.mapIndexed { idx, c ->
        val cAr = ar.flashcards.getOrNull(idx) ?: return@mapIndexed c
        c.copy(title = cAr.title, conceptSummary = cAr.summary, proTip = cAr.proTip)
    }

    val mappedOptions = challenge.options.mapIndexed { idx, opt ->
        val label = ar.challenge.optionLabels.getOrNull(idx) ?: opt.label
        opt.copy(label = label)
    }

    val mappedChallenge = challenge.copy(
        title = ar.challenge.title,
        scenario = ar.challenge.scenario,
        options = mappedOptions,
        hint = ar.challenge.hint,
        explanation = ar.challenge.explanation,
    )

    val mappedQuizzes = quizQuestions.mapIndexed { idx, q ->
        val qAr = ar.quizzes.getOrNull(idx) ?: return@mapIndexed q
        q.copy(prompt = qAr.prompt, options = qAr.options, explanation = qAr.explanation)
    }

    return copy(
        title = ar.title,
        subtitle = ar.subtitle,
        overview = ar.overview,
        simpleSummary = ar.simpleSummary,
        learningUnits = mappedUnits,
        workshopTasks = mappedWorkshops,
        cheatSheet = ar.cheatSheet.ifEmpty { cheatSheet },
        flashcards = mappedCards,
        challenge = mappedChallenge,
        quizQuestions = mappedQuizzes,
    )
}

internal object ArabicTranslationsPartOne {
    fun forStage(stageId: Int): StageArabicTranslation? = when (stageId) {
        1 -> s1()
        2 -> s2()
        3 -> s3()
        4 -> s4()
        5 -> s5()
        6 -> s6()
        else -> null
    }

    private fun s1() = StageArabicTranslation(
        title = "HTML5 الدلالي وهيكلة الصفحة",
        subtitle = "ابنِ صفحات ويب واضحة ومتاحة من الصفر",
        overview = "تعلّم هيكل المستند الأساسي، الوسوم الدلالية (<header>، <main>، <article>، <footer>)، خصائص الصور والوسائط، وتصميم النماذج المتاحة.",
        simpleSummary = "تمنح HTML5 صفحتك بنية مفهومة. بدلاً من وضع كل شيء داخل <div>، استخدم وسوماً تصف دور كل جزء (<header>، <main>، <footer>) ليفهمها المتصفح والهاتف وقارئات الشاشة.",
        units = listOf(
            UnitTextAr(
                title = "هيكل HTML5 والمعالم الدلالية",
                goal = "تهيئة رأس الصفحة وتنظيم المحتوى بوسوم دلالية واضحة.",
                lessons = listOf(
                    LessonTextAr(
                        title = "رأس المستند وإعداد Viewport للهاتف",
                        explanation = "تبدأ كل صفحة بـ <!DOCTYPE html> وقسم <head> الذي يضم البيانات الوصفية، وأهمها وسم viewport لمنع تصغير الصفحة على الهواتف.",
                        keyPoints = listOf(
                            "ضع <!DOCTYPE html> في السطر الأول لتفعيل الوضع الحديث.",
                            "حدّد لغة الصفحة <html lang=\"ar\"> أو \"en\" لقارئات الشاشة.",
                            "أضف width=device-width في وسم viewport لتناسب الصفحة عرض الهاتف.",
                        ),
                        commonMistake = "نسيان وسم viewport يجعل متصفح الهاتف يصغّر الصفحة كشاشة حاسوب بعرض 980px.",
                    ),
                    LessonTextAr(
                        title = "المعالم الدلالية (<header>، <main>، <footer>)",
                        explanation = "الوسوم الدلالية تصف وظيفة المحتوى لا شكله. يضم <main> المحتوى الرئيسي الوحيد، و<nav> الروابط، و<article> البطاقات أو المقالات المستقلة.",
                        keyPoints = listOf(
                            "استخدم وسماً واحداً ظاهراً لـ <main> في كل صفحة.",
                            "التزم بتسلسل العناوين: h1 ثم h2 ثم h3 دون قفز.",
                            "استخدم <button> للإجراءات و<a href> للتنقل بين الصفحات.",
                        ),
                        commonMistake = "القفز من h1 إلى h4 مباشرة يربك مستخدمي قارئات الشاشة.",
                    ),
                ),
            ),
            UnitTextAr(
                title = "النماذج المتاحة والوسائط",
                goal = "تصميم حقول إدخال وصور مريحة للمس وقابلة للقراءة.",
                lessons = listOf(
                    LessonTextAr(
                        title = "التسميات وأنواع الحقول والتحقق",
                        explanation = "اربط كل <label for=\"id\"> بحقل <input id=\"id\"> المقابل له. اختيار type=\"email\" أو \"tel\" يفتح لوحة المفاتيح المناسبة تلقائياً.",
                        keyPoints = listOf(
                            "طابق قيمة `for` في التسمية مع `id` في الحقل.",
                            "استخدم `required` للحقول الإلزامية، واجعل placeholder كمثال فقط.",
                            "أضف نص `alt` مختصر وواضح للصور المهمة.",
                        ),
                        commonMistake = "استبدال <label> بـ placeholder يختفي بمجرد بدء المستخدم بالكتابة.",
                    ),
                ),
            ),
        ),
        workshops = listOf(
            WorkshopTextAr(
                title = "تدقيق صفحة ملف شخصي دلالية",
                steps = listOf(
                    "افحص ملف index.html في الطرفية عبر `cat index.html`.",
                    "تحقق من وجود وسم `<meta name=\"viewport\">` داخل `<head>`.",
                    "تأكد أن المحتوى الرئيسي داخل `<main>` مع وجود `alt` للصور.",
                ),
            ),
        ),
        cheatSheet = listOf(
            QuickRule("<main>", "يحتوي المحتوى الأساسي الفريد في الصفحة (مرة واحدة فقط)."),
            QuickRule("<label for=\"x\">", "يربط التسمية بالحقل لسهولة اللمس وقراءة الشاشة."),
            QuickRule("alt=\"...\"", "وصف بديل للصورة يظهر عند التعذر أو للقارئ الصوتي."),
            QuickRule("viewport meta", "يمنع تصغير شاشة الهاتف ويضبط العرض تلقائياً."),
        ),
        flashcards = listOf(
            FlashcardTextAr("المعالم الدلالية", "استخدم <header> و<nav> و<main> و<footer> بدلاً من تكرار <div> ليفهم المتصفح ومحركات البحث بنية صفحتك.", "لا تضع أكثر من <main> واحد في الصفحة، وحافظ على ترتيب العناوين."),
            FlashcardTextAr("نماذج متاحة وتسميات", "اربط <label for=\"...\"> دائماً بـ id مطابق ليتم التركيز على الحقل عند النقر على التسمية.", "استخدم type=\"email\" وtel لإظهار لوحة المفاتيح المناسبة على الهاتف."),
            FlashcardTextAr("عرض الهاتف viewport", "أضف وسم viewport داخل <head> لتعرض الصفحة بعرض شاشة الهاتف الحقيقي.", "صف الصور بوضوح عبر alt، واستخدم alt=\"\" للصور الزخرفية فقط."),
        ),
        challenge = ChallengeTextAr(
            title = "إصلاح فحص إمكانية الوصول",
            scenario = "نموذج تسجيل فشل في اختبار الوصول لأن قارئ الشاشة لا يربط التسمية بالحقل، والنص يظهر صغيراً جداً على الهاتف.",
            optionLabels = listOf(
                "استخدام <label for> مع id وإضافة وسم viewport",
                "تغليف الحقل بـ <div> مع placeholder فقط",
                "تبديل <span> إلى <b> لتغميق النص",
            ),
            hint = "ربط خاصية for في <label> مع id في الحقل ينشئ علاقة برمجية واضحة.",
            explanation = "إضافة وسم viewport يصلح القياس على الهاتف، وربط <label for=\"user\"> بـ id=\"user\" يضمن عمل قارئات الشاشة والنقر باللمس.",
        ),
        quizzes = listOf(
            QuizTextAr("أي عنصر HTML5 يجب أن يغلف المحتوى الرئيسي الفريد في المستند؟", listOf("<section>", "<main>", "<div id=\"content\">", "<aside>"), "<main> يحدد المحتوى الأساسي الفريد ويساعد تقنيات الوصول على تخطي القوائم المكررة."),
            QuizTextAr("لماذا يجب إضافة خاصية alt لكل صورة معلوماتية <img>؟", listOf("لتسريع تحليل CSS", "لتوفير نص لقارئات الشاشة وعند فشل تحميل الصورة", "لتصغير حجم الصورة تلقائياً", "لتحويل PNG إلى WebP"), "توفر alt وصفاً للمكفوفين وتظهر كنص بديل إذا تعذر تحميل الصورة."),
            QuizTextAr("أي خاصية في حقل الإدخال تفرض تعبئته قبل إرسال النموذج؟", listOf("needed", "validate", "required", "mandatory"), "الخاصية المنطقية required تجبر المتصفح على التحقق من وجود قيمة قبل الإرسال."),
            QuizTextAr("ماذا يحدث إذا نسيت إضافة وسم <meta> للـ viewport في صفحة هاتف؟", listOf("تتعطل جافاسكريبت", "يصغّر المتصفح الصفحة لمحاكاة شاشة حاسوب عريضة", "تنعكس ألوان CSS", "تتوقف وسوم HTML5"), "دون width=device-width يفترض متصفح الهاتف عرضاً يقارب 980px ويصغّر الصفحة."),
        ),
    )

    private fun s2() = StageArabicTranslation(
        title = "CSS3 الحديثة ونموذج الصندوق",
        subtitle = "إتقان المحددات والأولوية والهوامش ومتغيرات الألوان",
        overview = "تحكم في تناسق التصميم عبر box-sizing: border-box، والوحدات النسبية (rem، %)، ومتغيرات الجذر (:root)، وأولوية المحددات.",
        simpleSummary = "تتحكم CSS3 بالمسافات والألوان والخطوط. أتقن ثلاث ركائز: box-sizing: border-box لحساب العرض بدقة، وrem لتكبير الخط بمرونة، ومتغيرات :root لتوحيد الألوان.",
        units = listOf(
            UnitTextAr(
                title = "المحددات والأولوية ومتغيرات التصميم",
                goal = "تنسيق العناصر بوضوح دون تعارض أولويات أو تكرار للألوان.",
                lessons = listOf(
                    LessonTextAr(
                        title = "متغيرات CSS داخل :root",
                        explanation = "احفظ ألوانك ومسافاتك مرة واحدة داخل :root باستخدام `--name`. تعديل متغير واحد يحدّث الموقع بالكامل فوراً.",
                        keyPoints = listOf(
                            "عرّف المتغيرات في `:root { --primary: #0f766e; }`.",
                            "اقرأ القيم عبر `var(--primary)` في أي عنصر.",
                            "اعتمد محددات الأصناف `.card` وتجنب `#id` للتنسيق.",
                        ),
                        commonMistake = "استخدام `!important` بكثرة لحل تعارضات كان يمكن تجنبها بأصناف بسيطة.",
                    ),
                ),
            ),
            UnitTextAr(
                title = "نموذج الصندوق والوحدات النسبية",
                goal = "منع التمرير الأفقي والحفاظ على وضوح النصوص في كل الشاشات.",
                lessons = listOf(
                    LessonTextAr(
                        title = "المحتوى -> الحشو Padding -> الإطار Border -> الهامش Margin",
                        explanation = "كل عنصر عبارة عن صندوق. padding مسافة داخلية وmargin مسافة خارجية. إضافة `box-sizing: border-box` تدمج الحشو والإطار داخل العرض المعلن.",
                        keyPoints = listOf(
                            "ضع `*, *::before, *::after { box-sizing: border-box; }` بداية الملف.",
                            "استخدم `rem` (1rem = 16px افتراضياً) ليحترم النص إعدادات تكبير الهاتف.",
                            "حافظ على ارتفاع السطر line-height بين 1.5 و1.7 لراحة القراءة.",
                        ),
                        commonMistake = "إعطاء `width: 100%` مع `padding` دون `border-box` يسبب خروج الصندوق عن الشاشة أفقياً.",
                    ),
                ),
            ),
        ),
        workshops = listOf(
            WorkshopTextAr(
                title = "فحص وتجربة قواعد نموذج الصندوق",
                steps = listOf(
                    "شاهد محتوى `styles.css` عبر `cat styles.css` أو زر التشغيل.",
                    "اطبع قاعدة border-box السريعة بالأمر `css box-sizing`.",
                    "تأكد من استخدام `rem` للمسافات بدلاً من قيم px الكبيرة الثابتة.",
                ),
            ),
        ),
        cheatSheet = listOf(
            QuickRule("border-box", "يدخل الحشو والإطار ضمن العرض المحدد ويمنع التمرير الأفقي."),
            QuickRule("Padding مقابل Margin", "Padding مسافة داخل الإطار؛ Margin مسافة خارج الإطار."),
            QuickRule("وحدة rem", "تتناسب مع حجم خط الجذر <html> لدعم إمكانية الوصول."),
            QuickRule("الأولوية Specificity", "Inline > #id > .class > element."),
        ),
        flashcards = listOf(
            FlashcardTextAr("تحجيم صندوق متوقع", "فعّل box-sizing: border-box عالمياً لتدخل الهوامش الداخلية والإطارات ضمن العرض الكلي للعنصر.", "هذه القاعدة البسيطة تمنع التمرير الجانبي المزعج على الهواتف."),
            FlashcardTextAr("متغيرات CSS المخصصة", "عرّف رموز التصميم داخل :root لتبقى الألوان موحدة وسهلة التبديل بين الوضع النهاري والليلي.", "تجنب تكرار أكواد الألوان الثابتة واستخدم var(--token) دائماً."),
            FlashcardTextAr("الوحدات النسبية (rem مقابل em)", "تعتمد rem على حجم خط الجذر <html>، بينما تعتمد em على حجم خط العنصر الأب.", "استخدم rem للخطوط والمسافات لتحترم تفضيلات تكبير النص."),
        ),
        challenge = ChallengeTextAr(
            title = "إيقاف تجاوز البطاقة لحدود الشاشة",
            scenario = "بطاقة بعرض width: 100% مع padding: 24px تتجاوز عرض حاوية الهاتف وتُظهر شريط تمرير أفقي.",
            optionLabels = listOf(
                "إضافة box-sizing: border-box",
                "تبديل padding إلى margin",
                "استخدام display: inline",
            ),
            hint = "في الوضع الافتراضي content-box يضاف الحشو والإطار فوق 100%.",
            explanation = "box-sizing: border-box يضم الحشو والإطار داخل ميزانية الـ 100% فتبقى البطاقة داخل الشاشة.",
        ),
        quizzes = listOf(
            QuizTextAr("أي محدد CSS يمتلك أعلى أولوية (Specificity)؟", listOf(".card .title", "header h1", "#hero-title", "article > p"), "محدد المعرف (#hero-title) يمتلك أولوية (1,0,0) متفوقاً على الأصناف والوسوم."),
            QuizTextAr("إذا كان حجم خط الجذر <html> هو 16px، فكم يساوي 1.5rem؟", listOf("18px", "20px", "24px", "32px"), "1.5 × 16px = 24px لأن وحدة rem تضرب دائماً في حجم خط الجذر."),
            QuizTextAr("ما الصيغة الصحيحة لتعريف متغير CSS مخصص؟", listOf("\$primary: teal;", "--primary: teal;", "@primary: teal;", "var(primary): teal;"), "تبدأ متغيرات CSS بشرطتين (--name) وتُقرأ عبر الدالة var(--name)."),
            QuizTextAr("أي طبقة من نموذج الصندوق تقع بين المحتوى والإطار (Border)؟", listOf("Margin", "Padding", "Outline", "Shadow"), "الترتيب من الداخل للخارج: المحتوى -> Padding -> Border -> Margin."),
        ),
    )

    private fun s3() = StageArabicTranslation(
        title = "Flexbox وGrid والتصميم المتجاوب",
        subtitle = "صمم واجهات مرنة تتكيف تلقائياً مع كل الشاشات",
        overview = "اجمع بين محاذاة Flexbox أحادية البعد وشبكة CSS Grid ثنائية البعد مع استعلامات الوسائط المبدوءة بالهاتف (Mobile-First).",
        simpleSummary = "استخدم Flexbox للصفوف والأشرطة ذات الاتجاه الواحد، وCSS Grid لمعارض البطاقات المتجاوبة. ابدأ بعمود واحد للهاتف ثم وسّع التخطيط للشاشات الأكبر.",
        units = listOf(
            UnitTextAr(
                title = "تخطيطات Flexbox أحادية البعد",
                goal = "محاذاة الأشرطة والأزرار والبطاقات بمرونة والتفاف تلقائي.",
                lessons = listOf(
                    LessonTextAr(
                        title = "المحور الرئيسي والعمودي والالتفاف Wrap",
                        explanation = "يرتب Flexbox العناصر في صف أو عمود. `justify-content` للمحور الرئيسي و`align-items` للعمودي، و`flex-wrap: wrap` يمنع تكدس الأزرار.",
                        keyPoints = listOf(
                            "استخدم `gap: 1rem` بدلاً من هوامش اليمين واليسار اليدوية.",
                            "فعّل `flex-wrap: wrap` لمجموعات الأزرار على الشاشات الضيقة.",
                            "أعطِ العناصر المرنة `min-width: 0` لتلتف النصوص الطويلة بسلاسة.",
                        ),
                        commonMistake = "إبقاء صفوف Flex دون wrap على شاشة 360px يخرج العناصر خارج الشاشة.",
                    ),
                ),
            ),
            UnitTextAr(
                title = "شبكات Grid المتجاوبة واستعلامات min-width",
                goal = "بناء شبكات متعددة الأعمدة تنطوي بسلاسة على الهواتف.",
                lessons = listOf(
                    LessonTextAr(
                        title = "شبكة Auto-Fit ونقاط التوقف",
                        explanation = "باستخدام `repeat(auto-fit, minmax(250px, 1fr))` تنتقل الشبكة تلقائياً من عمود واحد بالهاتف إلى 2 أو 3 أعمدة في الأجهزة اللوحية.",
                        keyPoints = listOf(
                            "الوحدة `1fr` توزع المساحة المتبقية بالتساوي.",
                            "ابدأ بتنسيق الهاتف أولاً ثم أضف التحسينات عند `@media (min-width: 768px)`.",
                            "اضبط `max-width: 100%` للصور داخل الشبكة.",
                        ),
                        commonMistake = "تثبيت `repeat(3, 1fr)` يسحق البطاقات في الهواتف الصغيرة.",
                    ),
                ),
            ),
        ),
        workshops = listOf(
            WorkshopTextAr(
                title = "توليد وفحص قوالب Flex وGrid",
                steps = listOf(
                    "جرّب الأمر `css flex` لمشاهدة قواعد الشريط الملتف.",
                    "شغّل `css grid` لمعاينة قالب البطاقات التلقائي `auto-fit`.",
                ),
            ),
        ),
        cheatSheet = listOf(
            QuickRule("justify-content", "يحاذي العناصر على طول المحور الرئيسي (أفقياً في row)."),
            QuickRule("align-items", "يحاذي العناصر على المحور المتعامد (عمودياً في row)."),
            QuickRule("auto-fit + minmax", "ينشئ شبكة بطاقات متجاوبة دون الحاجة لاستعلامات كثيرة."),
            QuickRule("Mobile-First", "الافتراضي عمود واحد للهاتف؛ و@media (min-width) يضيف أعمدة."),
        ),
        flashcards = listOf(
            FlashcardTextAr("محاور المحاذاة في Flexbox", "justify-content يوزع العناصر على المحور الرئيسي بينما align-items يضبطها على المحور المتعامد.", "استخدم gap لتنظيم المسافات داخل Flex وGrid بدلاً من الهوامش المتفرقة."),
            FlashcardTextAr("شبكة CSS Grid الذكية", "القاعدة repeat(auto-fit, minmax(260px, 1fr)) تحول البطاقات تلقائياً من عمود واحد للهاتف إلى أعمدة متعددة للأجهزة اللوحية.", "غالباً يغنيك هذا النمط عن كتابة استعلامات @media معقدة."),
            FlashcardTextAr("استعلامات الهاتف أولاً", "اكتب تنسيقات العمود الواحد افتراضياً ثم أضف الأعمدة عبر @media (min-width: 768px).", "تجنب العرض الثابت بالبكسل واستخدم max-width مع width: 100%."),
        ),
        challenge = ChallengeTextAr(
            title = "إصلاح الشبكة المزدحمة على الهاتف",
            scenario = "شبكة من 3 أعمدة تضغط البطاقات في شرائط ضيقة جداً بعرض 90px على الهواتف الذكية.",
            optionLabels = listOf(
                "استخدام repeat(auto-fit, minmax(250px, 1fr))",
                "تثبيت min-width: 900px على .cards",
                "حذف gap: 16px فقط",
            ),
            hint = "تستطيع CSS Grid فرض حد أدنى لعرض العمود قبل الانتقال لسطر جديد.",
            explanation = "الجمع بين minmax(250px, 1fr) وauto-fit يضمن بقاء كل بطاقة بعرض مريح وتكديسها عمودياً في الهواتف.",
        ),
        quizzes = listOf(
            QuizTextAr("في Flexbox عند flex-direction: row، أي خاصية توسّط العناصر عمودياً؟", listOf("justify-content: center", "align-items: center", "flex-wrap: wrap", "place-self: stretch"), "في اتجاه row يكون المحور المتعامد عمودياً وتتحكم به align-items."),
            QuizTextAr("ماذا تعني وحدة 'fr' في CSS Grid؟", listOf("بكسل بنسبة ثابتة", "حصة نسبية من المساحة المتبقية", "معدل الإطارات", "حجم خط الجذر"), "1fr يخصص حصة متناسبة من المساحة الحرة المتبقية في حاوية الشبكة."),
            QuizTextAr("أي قاعدة تسمح لعناصر Flex بالالتفاف إلى سطر جديد في الشاشات الضيقة؟", listOf("flex-flow: nowrap", "flex-wrap: wrap", "grid-auto-flow: dense", "overflow: visible"), "flex-wrap: wrap يسمح بنزول العناصر للسطر التالي بدلاً من انكماشها أو خروجها."),
            QuizTextAr("لماذا تعتمد الأنماط المبدوءة بالهاتف (Mobile-First) على min-width؟", listOf("لحجب متصفحات الحاسوب", "للبدء بتنسيق هاتف خفيف ثم إضافة تحسينات للشاشات الأكبر", "لأن max-width محذوفة", "لتعطيل CSS Grid على الهواتف"), "يبدأ أسلوب Mobile-First ببساطة للشاشات الصغيرة ثم يوسع التخطيط تدريجياً."),
        ),
    )

    private fun s4() = StageArabicTranslation(
        title = "Git وGitHub وسير العمل الجماعي",
        subtitle = "إدارة الإصدارات والفروع النظيفة وطلبات الدمج",
        overview = "أتقن أوامر Git اليومية (status، add، commit، switch، merge)، استراتيجيات الفروع، حل تعارضات الدمج، والتعاون عبر GitHub.",
        simpleSummary = "Git هو آلة الزمن الخاصة بكودك. اعمل دائماً على فرع مخصص للميزة، وجهّز التعديلات بـ git add، وسجّل لقطات واضحة بـ git commit دون العبث بسجل main المشترك.",
        units = listOf(
            UnitTextAr(
                title = "دورة Git الأساسية واللقطات النظيفة",
                goal = "تتبع وتجهيز وحفظ تغييرات الكود بثقة.",
                lessons = listOf(
                    LessonTextAr(
                        title = "مجلد العمل -> التجهيز Stage -> الحفظ Commit",
                        explanation = "يمر التعديل بثلاث محطات: فحص التغييرات (`git status`)، اختيار الملفات (`git add`)، ثم حفظ اللقطة برسالة واضحة (`git commit`).",
                        keyPoints = listOf(
                            "شغّل `git status` باستمرار لتجنب رفع ملفات غير مقصودة.",
                            "استخدم `.gitignore` لاستثناء مجلدات البناء و`node_modules` ومفاتيح `.env`.",
                            "اعتمد بادئات واضحة مثل `feat:` أو `fix:` في رسائل الحفظ.",
                        ),
                        commonMistake = "رفع node_modules أو مفاتيح سرية إلى GitHub بسبب إهمال .gitignore.",
                    ),
                ),
            ),
            UnitTextAr(
                title = "الفروع الآمنة والتراجع الذكي",
                goal = "التعاون عبر Pull Requests دون كسر الفرع الرئيسي.",
                lessons = listOf(
                    LessonTextAr(
                        title = "إنشاء الفروع والسحب والتراجع بأمان",
                        explanation = "أنشئ فرعاً لكل مهمة بـ `git switch -c`. وإذا احتاج حفظ منشور للتراجع، استخدم `git revert` لإضافة حفظ عكسي يحترم سجل الفريق.",
                        keyPoints = listOf(
                            "`git switch -c feat/name` ينشئ الفرع وينتقل إليه بخطوة واحدة.",
                            "`git pull` يجلب التحديثات ويدمجها؛ بينما `git fetch` يجلبها فقط دون دمج.",
                            "استخدم `git revert` على الفروع المشتركة وتجنب `push --force`.",
                        ),
                        commonMistake = "التعديل مباشرة على فرع `main` يعرقل عمل الفريق ومراجعة الكود.",
                    ),
                ),
            ),
        ),
        workshops = listOf(
            WorkshopTextAr(
                title = "تطبيق دورة فرع وحفظ كاملة في الطرفية",
                steps = listOf(
                    "افحص حالة المستودع بـ `git status`.",
                    "أنشئ فرعاً جديداً: `git switch -c feat/mobile-ui`.",
                    "جهّز واحفظ الملفات: `git add .` ثم `git commit -m \"feat: mobile cards\"`.",
                    "راجع السجل عبر `git log`.",
                ),
            ),
        ),
        cheatSheet = listOf(
            QuickRule("git switch -c <name>", "ينشئ فرعاً جديداً وينقلك إليه فوراً."),
            QuickRule("git add .", "يجهز الملفات المعدلة للحفظ في اللقطة التالية."),
            QuickRule("pull مقابل fetch", "fetch يجلب فقط؛ pull يجلب ويدمج مباشرة."),
            QuickRule("git revert", "يتراجع عن حفظ منشور بأمان دون مسح التاريخ."),
        ),
        flashcards = listOf(
            FlashcardTextAr("دورة منطقة التجهيز", "يتتبع Git الملفات عبر: مجلد العمل -> التجهيز (git add) -> المستودع المحلي (git commit).", "استخدم بادئات مثل feat: وfix: وdocs: ليبقى السجل مقروءاً."),
            FlashcardTextAr("التفرع الآمن للميزات", "لا تحفظ تجاربك مباشرة على main؛ أنشئ فرعاً مخصصاً لكل ميزة أو إصلاح.", "اسحب أحدث نسخة من main قبل بدء فرعك الجديد."),
            FlashcardTextAr("التراجع دون قلق", "استخدم git restore للتراجع عن تعديل محلي، وgit revert لإنشاء حفظ عكسي آمن على الفروع المشتركة.", "تجنب git push --force على الفروع المشتركة مع الفريق."),
        ),
        challenge = ChallengeTextAr(
            title = "حفظ العمل قبل تغيير المهمة",
            scenario = "بدأت تعديل header.html على فرع main وتحتاج لنقل تعديلاتك إلى فرع ميزة جديد باسم feat/nav-bar.",
            optionLabels = listOf(
                "إنشاء والانتقال إلى feat/nav-bar ثم التجهيز والحفظ",
                "تشغيل git reset --hard HEAD",
                "حذف مجلد .git وإعادة التهيئة",
            ),
            hint = "ينقل الأمر git switch -c التعديلات غير المحفوظة معك إلى الفرع الجديد.",
            explanation = "إنشاء الفرع أولاً يعزل عملك عن main لتتمكن من حفظه وفتح طلب دمج بأمان.",
        ),
        quizzes = listOf(
            QuizTextAr("أي أمر ينشئ فرعاً جديداً وينتقل إليه فوراً؟", listOf("git branch -d", "git switch -c feature-x", "git merge feature-x", "git clone feature-x"), "ينشئ git switch -c الفرع وينتقل إليه في خطوة واحدة."),
            QuizTextAr("ما وظيفة ملف .gitignore؟", listOf("تشفير الأسرار", "منع تتبع ملفات البناء وnode_modules والمفاتيح المحلية", "حذف الفروع البعيدة", "دمج الطلبات تلقائياً"), "يبقي .gitignore الحزم الثقيلة والملفات الحساسة خارج مستودع Git."),
            QuizTextAr("أي أمر يجلب التحديثات البعيدة ويدمجها في فرعك الحالي؟", listOf("git fetch", "git pull", "git status", "git stash"), "يجلب git fetch التغييرات فقط؛ أما git pull فيجلب ويدمج تلقائياً."),
            QuizTextAr("كيف تتراجع بأمان عن حفظ تم رفعه مسبقاً على فرع main المشترك؟", listOf("git revert <hash>", "git commit --amend", "حذف المستودع", "git reset --hard && push --force"), "يسجل git revert حفظاً عكسياً جديداً دون تخريب تاريخ زملائك."),
        ),
    )

    private fun s5() = StageArabicTranslation(
        title = "نمذجة البيانات (MLD) والدوال",
        subtitle = "تحويل الكيانات MCD إلى جداول علائقية ودوال قابلة لإعادة الاستخدام",
        overview = "حوّل النماذج المفاهيمية (MCD) إلى نماذج منطقية (MLD) بالمفاتيح الأساسية والأجنبية، ونظّم منطق الكود في دوال نظيفة بمعاملات وقيم إرجاع.",
        simpleSummary = "تجمع الجلسة الخامسة ركيزتين: تحويل مخططات MCD إلى جداول قواعد بيانات (MLD) بمفاتيح أساسية وأجنبية، وبناء دوال جافاسكريبت منظمة تستقبل معاملات وتُرجع نتائج واضحة.",
        units = listOf(
            UnitTextAr(
                title = "بناء النموذج المنطقي للبيانات (MLD)",
                goal = "تحويل الكيانات وعلاقات MCD إلى جداول علائقية منضبطة.",
                lessons = listOf(
                    LessonTextAr(
                        title = "1. تحويل الكيانات إلى جداول",
                        explanation = "كل كيان في MCD يصبح جدولاً، وخصائصه تصبح أعمدة، ومُعرّفه الفريد يصبح المفتاح الأساسي (PK).",
                        keyPoints = listOf(
                            "اسم الكيان -> اسم الجدول (مثل Student وSession).",
                            "الخصائص -> أعمدة (مثل full_name وemail).",
                            "المُعرّف -> مفتاح أساسي (PK) فريد وغير فارغ دائماً.",
                        ),
                        commonMistake = "اختيار عمود قابل للتكرار كالاسم بدلاً من معرف ID فريد كمفتاح أساسي.",
                    ),
                    LessonTextAr(
                        title = "2. تحويل العلاقات إلى مفاتيح أجنبية",
                        explanation = "في علاقة واحد لمتعدد (1,N <-> 1,1) ينتقل مفتاح الأب إلى جدول الابن (جهة 1,1) كمفتاح أجنبي (FK). أما علاقة متعدد لمتعدد (N,N) فتتحول إلى جدول وسيط جديد.",
                        keyPoints = listOf(
                            "قاعدة 1,N <-> 1,1: يهاجر PK للأب كـ `#FK` داخل الابن (1,1).",
                            "قاعدة N,N: أنشئ جدول ربط وسيطاً يحمل المفتاحين الأجنبيين.",
                            "قاعدة 1,1 <-> 1,1: ادمج الجدولين أو ضع FK في الطرف الاختياري.",
                        ),
                        commonMistake = "وضع المفتاح الأجنبي في جدول الأب (1,N) يمنع ارتباط الفوج بأكثر من متدرب واحد!",
                    ),
                    LessonTextAr(
                        title = "3. تحويل نموذج MCD كامل إلى MLD",
                        explanation = "اتبع 3 خطوات ثابتة: (1) حوّل كل كيان لجدول مع PK، (2) حل علاقات 1,N بإضافة `#FK`، (3) حوّل كل علاقة N,N إلى جدول وسيط.",
                        keyPoints = listOf(
                            "ميّز المفاتيح الأجنبية بـ `#` أو `FK` لوضوح الروابط.",
                            "انقل أي خاصية مرفقة بعلاقة N,N إلى الجدول الوسيط.",
                            "تأكد أن كل جدول يمتلك PK واضحاً قبل كتابة SQL.",
                        ),
                    ),
                ),
            ),
            UnitTextAr(
                title = "إنشاء واستخدام الدوال وتنظيم المعالجة",
                goal = "تقسيم البرامج الكبيرة إلى دوال صغيرة واضحة المدخلات والمخرجات.",
                lessons = listOf(
                    LessonTextAr(
                        title = "1. فهم الدوال وإنشاؤها واستدعاؤها",
                        explanation = "الدالة وصفة برمجية مسماة تكتبها مرة وتستدعيها في أي مكان. تعريف الدالة يجهزها، واستدعاؤها عبر `myFunc()` ينفذها.",
                        keyPoints = listOf(
                            "اجعل كل دالة مسؤولة عن مهمة واحدة واضحة.",
                            "عرّفها بـ `function name(...)` أو الصيغة السهمية `const name = (...) => ...`.",
                            "استدعِ الدالة بأقواس `greet()`؛ نسيان الأقواس يمرر الدالة نفسها دون تشغيلها.",
                        ),
                    ),
                    LessonTextAr(
                        title = "2. المعاملات والإرجاع وتنظيم المعالجة",
                        explanation = "المعاملات هي المدخلات، و`return` ينهي الدالة فوراً ويعيد النتيجة لموضع الاستدعاء لتبني عليها بقية الدوال.",
                        keyPoints = listOf(
                            "مرّر المدخلات كمعاملات بدلاً من الاعتماد على متغيرات عامة مخفية.",
                            "`return` يُخرج الدالة فوراً — ممتاز للتحقق المبكر من الشروط!",
                            "اربط دوالاً صغيرة (`validate`، `calculate`، `format`) ليبقى الكود نظيفاً.",
                        ),
                        commonMistake = "كتابة `console.log(result)` بدل `return result` تترك المستدعي بقيمة `undefined`.",
                    ),
                ),
            ),
        ),
        workshops = listOf(
            WorkshopTextAr(
                title = "استعلام الجداول واختبار الدوال دون اتصال",
                steps = listOf(
                    "افحص بنية الجدول في الطرفية بالأمر `sql DESCRIBE stages;`.",
                    "استعلم عن الجلسات حتى S5: `sql SELECT code, title FROM stages WHERE id <= 5;`.",
                    "اختبر دالة حساب النسبة في الطرفية: `js calc(4, 4)`.",
                ),
            ),
        ),
        cheatSheet = listOf(
            QuickRule("كيان -> جدول", "الكيان يصبح جدولاً، والمُعرّف يصبح مفتاحاً أساسياً PK."),
            QuickRule("علاقة 1,N", "ينتقل مفتاح الأب إلى جدول الابن (1,1) كمفتاح أجنبي FK."),
            QuickRule("علاقة N,N", "تصبح جدولاً وسيطاً يحمل المفتاحين الأجنبيين معاً."),
            QuickRule("المعاملات وreturn", "مرّر المدخلات وأرجع النتيجة دون الاعتماد على متغيرات عامة."),
        ),
        flashcards = listOf(
            FlashcardTextAr("تحويل الكيانات إلى جداول (MCD -> MLD)", "كل كيان في MCD يصبح جدولاً علائقياً بخصائصه كأعمدة ومعرفه كمفتاح أساسي PK.", "في علاقات 1,1 <-> 1,N يستقبل جدول (1,1) مفتاح جدول (1,N) كمفتاح أجنبي FK."),
            FlashcardTextAr("علاقات N,N -> جداول ربط", "علاقة متعدد لمتعدد (N,N) تتحول إلى جدول وسيط يحوي المفاتيح الأجنبية للطرفين.", "أي خاصية مرتبطة بالعلاقة نفسها توضع داخل هذا الجدول الوسيط."),
            FlashcardTextAr("الدوال والمعاملات والإرجاع", "غلف المنطق المتكرر في دوال صغيرة تقبل معاملات وتُرجع قيمة واضحة عبر return.", "إرجاع القيمة يجعل الدالة مرنة لإعادة الاستخدام والاختبار."),
        ),
        challenge = ChallengeTextAr(
            title = "تحويل علاقة 1,N إلى MLD",
            scenario = "في نموذج MCD، الفوج Cohort (1,N) يضم عدة متدربين Learner (1,1). أين يجب وضع المفتاح الأجنبي في MLD؟",
            optionLabels = listOf(
                "إضافة #id_cohort كمفتاح أجنبي داخل جدول Learner",
                "إضافة #id_learner داخل جدول Cohort",
                "دمج الجدولين في عمود واحد",
            ),
            hint = "في علاقة 1,N إلى 1,1 ينتقل المفتاح إلى جهة (1,1) أي المتدرب الذي ينتمي لفوج واحد.",
            explanation = "وضع #id_cohort FK داخل Learner يربط كل متدرب بفوجه دون تكرار صفوف الأفواج.",
        ),
        quizzes = listOf(
            QuizTextAr("عند تحويل كيان MCD إلى جدول MLD، ماذا يصبح مُعرّف الكيان؟", listOf("مفتاحاً أجنبياً", "المفتاح الأساسي (Primary Key)", "فهرساً فقط", "جدول ربط"), "مُعرّف كل كيان يصبح المفتاح الأساسي الفريد لجدوله العلائقي."),
            QuizTextAr("كيف تُترجم علاقة متعدد لمتعدد (N,N) في نموذج MLD؟", listOf("تُحذف نهائياً", "بجدول وسيط جديد يحوي المفاتيح الأجنبية للكيانين", "بتكرار الصفوف في الجدول الأول", "باستخدام CSS Grid"), "تتحول علاقة N,N إلى جدول ربط وسيط يشير إلى المفتاحين الأساسيين للطرفين."),
            QuizTextAr("ماذا يحدث فور تنفيذ جملة `return` داخل دالة؟", listOf("تتوقف الدالة لثانية واحدة", "تنتهي الدالة فوراً وتعيد القيمة لموضع الاستدعاء", "تعود للسطر الأول", "تمسح المعاملات المحلية"), "تُنهي return تنفيذ الدالة مباشرة وتُمرّر النتيجة المحسوبة للمستدعي."),
            QuizTextAr("لماذا نمرر معاملات للدالة بدلاً من الاعتماد على متغيرات عامة؟", listOf("المتغيرات العامة لا تخزن أرقاماً", "المعاملات تجعل الدالة متوقعة وقابلة لإعادة الاستخدام والاختبار", "المعاملات تعطل return", "الدوال تعمل مرة واحدة بدونها"), "المدخلات الصريحة والمخرجات الواضحة تعزل منطق الدالة عن الحالة المخفية."),
        ),
    )

    private fun s6() = StageArabicTranslation(
        title = "معالجة DOM والأحداث التفاعلية",
        subtitle = "اجعل الصفحات حية عبر الأحداث والتفويض والتخزين المحلي",
        overview = "ابحث عن العناصر بـ querySelector، وتعامل مع النقرات والنماذج بأمان، وطبّق تفويض الأحداث (Event Delegation)، واحفظ الحالة في localStorage.",
        simpleSummary = "تتحكم جافاسكريبت بالصفحة الحية (DOM). التقط العناصر بأمان، امنع النماذج من إعادة تحميل الصفحة، استخدم تفويض الأحداث للقوائم، وخزّن البيانات محلياً مع JSON.",
        units = listOf(
            UnitTextAr(
                title = "قراءة وتحديث DOM بأمان",
                goal = "تعديل النصوص والأصناف دون ثغرات حقن XSS.",
                lessons = listOf(
                    LessonTextAr(
                        title = "querySelector وtextContent وclassList",
                        explanation = "استخدم `document.querySelector()` لاختيار عنصر، و`.textContent` لتحديث النص بأمان (لا تستخدم `innerHTML` مع مدخلات المستخدم)، و`.classList.toggle()` للتبديل.",
                        keyPoints = listOf(
                            "`textContent` يعامل النص كنص خام فيمنع هجمات XSS.",
                            "`el.dataset.id` يقرأ خصائص HTML مثل `data-id=\"...\"`.",
                            "بدّل الأصناف بـ `classList.toggle` بدلاً من كتابة أنماط inline.",
                        ),
                        commonMistake = "تمرير مدخلات المستخدم إلى `innerHTML` يفتح ثغرة لتنفيذ وسوم `<script>` خبيثة.",
                    ),
                ),
            ),
            UnitTextAr(
                title = "الأحداث والتفويض وLocalStorage",
                goal = "الاستجابة الفورية للنقرات والنماذج وحفظ البيانات دون اتصال.",
                lessons = listOf(
                    LessonTextAr(
                        title = "preventDefault() والتفويض وتخزين JSON",
                        explanation = "داخل حدث `submit` استدعِ دائماً `e.preventDefault()` لمنع تحديث الصفحة. وضع مستمعاً واحداً على القائمة الأب عبر `e.target.closest()`.",
                        keyPoints = listOf(
                            "`e.preventDefault()` يوقف السلوك الافتراضي لإرسال النموذج.",
                            "تفويض الأحداث يكتفي بمستمع واحد للأب بدلاً من 100 مستمع للأبناء.",
                            "`localStorage` يخزن النصوص فقط — حوّل المصفوفات عبر `JSON.stringify` و`JSON.parse`.",
                        ),
                        commonMistake = "تخزين مصفوفة مباشرة دون `JSON.stringify` يحولها إلى النص `\"[object Object]\"`.",
                    ),
                ),
            ),
        ),
        workshops = listOf(
            WorkshopTextAr(
                title = "تطبيق تحويلات المصفوفات والنصوص في JS",
                steps = listOf(
                    "صفِّ النتائج الأعلى من 15: `js [10, 25, 40].filter(n => n > 15)`.",
                    "ضاعف القيم: `js [1, 2, 3].map(x => x * 2)`.",
                    "حوّل النص لأحرف كبيرة: `js \"solicode\".toUpperCase()`.",
                ),
            ),
        ),
        cheatSheet = listOf(
            QuickRule("textContent", "تحديث نص آمن في DOM يمنع ثغرات XSS."),
            QuickRule("e.preventDefault()", "يمنع النماذج من تحديث وإعادة تحميل الصفحة."),
            QuickRule("e.target.closest()", "أساس تفويض الأحداث في القوائم الديناميكية."),
            QuickRule("localStorage + JSON", "حوّل الكائنات بـ JSON.stringify قبل الحفظ."),
        ),
        flashcards = listOf(
            FlashcardTextAr("عرض نصي آمن", "فضّل textContent على innerHTML عند عرض نصوص المستخدم لمنع حقن الأكواد الخبيثة (XSS).", "عند بناء قوائم ديناميكية أنشئ العناصر بـ document.createElement."),
            FlashcardTextAr("تفويض الأحداث", "اربط مستمع النقر بالقائمة الأب مرة واحدة وتحقق من الزر المضغوط عبر event.target.closest().", "يستهلك ذاكرة أقل ويعمل تلقائياً مع العناصر المضافة لاحقاً."),
            FlashcardTextAr("منع تحديث النموذج", "استدعِ event.preventDefault() داخل مستمع submit كي لا يعيد المتصفح تحميل الصفحة.", "احفظ القوائم البسيطة محلياً باستخدام JSON.stringify مع localStorage."),
        ),
        challenge = ChallengeTextAr(
            title = "إصلاح اختفاء المهمة الجديدة",
            scenario = "عند إرسال نموذج المهام تظهر المهمة للحظة ثم تختفي لأن الصفحة تعيد التحميل.",
            optionLabels = listOf(
                "استقبال معامل الحدث واستدعاء e.preventDefault()",
                "استخدام حدث click على حقل الإدخال",
                "استدعاء e.stopPropagation() فقط",
            ),
            hint = "السلوك الافتراضي لنموذج <form> عند الإرسال هو إعادة تحميل الصفحة.",
            explanation = "e.preventDefault() يلغي الإرسال الافتراضي للصفحة لتُحدّث جافاسكريبت DOM بسلاسة.",
        ),
        quizzes = listOf(
            QuizTextAr("لماذا يعد textContent أكثر أماناً من innerHTML لعرض نص أدخله المستخدم؟", listOf("يعمل أسرع على سفاري فقط", "يعامل النص كنص عادي فيمنع تنفيذ وسوم HTML/JS الضارة (XSS)", "يترجم النص تلقائياً", "يضيف تنسيق CSS تلقائياً"), "يقوم textContent بتحييد رموز الوسوم فلا يُنفَّذ أي كود <script> محقون."),
            QuizTextAr("أي طريقة تقرأ الخاصية المخصصة `data-stage=\"6\"` في جافاسكريبت؟", listOf("el.data.stage", "el.dataset.stage", "el.attr('stage')", "el.getData('stage')"), "تُجمع كل خصائص data-* تلقائياً داخل الكائن el.dataset."),
            QuizTextAr("ماذا يخزن localStorage بصيغته الأصلية؟", listOf("دوال جافاسكريبت حية", "أزواج مفاتيح وقيم نصية فقط (Strings)", "جداول SQLite ثنائية", "عقد DOM"), "لا يخزن localStorage سوى النصوص، لذا نستخدم JSON.stringify للكائنات."),
            QuizTextAr("ما الفائدة الرئيسية لتفويض الأحداث (Event Delegation)؟", listOf("مستمع واحد على العنصر الأب يعالج أحداث العناصر الحالية والمستقبلية", "يعطل التنقل بلوحة المفاتيح", "يمنع انتقالات CSS", "يجبر الشبكة على التزامن"), "الاستماع على الأب يبسّط القوائم الديناميكية ويقلل استهلاك الذاكرة."),
        ),
    )
}
