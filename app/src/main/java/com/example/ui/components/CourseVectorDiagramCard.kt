package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.StageCategory

fun diagramDrawableForStage(stageId: Int): Int = when (stageId) {
    1 -> R.drawable.img_vec_foundations_1797429303931
    2 -> R.drawable.img_s2_css_boxmodel_1797500068447
    3 -> R.drawable.img_vec_layout_1797429304643
    4 -> R.drawable.img_s4_git_branches_1797500065227
    5 -> R.drawable.img_s5_mld_functions_1797500064888
    6 -> R.drawable.img_s6_dom_events_1797500065118
    7 -> R.drawable.img_vec_javascript_1797429306200
    8 -> R.drawable.img_s8_tailwind_ui_1797500701352
    9 -> R.drawable.img_s9_react_components_1797500694064
    10 -> R.drawable.img_vec_fullstack_1797429302984
    11 -> R.drawable.img_s11_sql_joins_1797500692433
    12 -> R.drawable.img_s12_pwa_launch_1797500697326
    else -> R.drawable.img_vec_foundations_1797429303931
}

fun diagramDrawableForCategory(category: StageCategory): Int = when (category) {
    StageCategory.FOUNDATIONS -> R.drawable.img_vec_foundations_1797429303931
    StageCategory.LAYOUT_DESIGN -> R.drawable.img_vec_layout_1797429304643
    StageCategory.JAVASCRIPT -> R.drawable.img_vec_javascript_1797429306200
    StageCategory.MODERN_STACK -> R.drawable.img_vec_fullstack_1797429302984
}

fun diagramCaptionForStage(stageId: Int, isArabic: Boolean = false): String = if (isArabic) {
    when (stageId) {
        1 -> "هيكل مستند HTML5 الدلالي والوسوم الأساسية"
        2 -> "نموذج الصندوق في CSS ومتغيرات الجذر والوحدات النسبية"
        3 -> "محاذاة Flexbox وشبكة CSS Grid المتجاوبة"
        4 -> "دورة Git والفروع الآمنة وسجل التغييرات"
        5 -> "تحويل MCD إلى MLD والمفاتيح وتنظيم الدوال"
        6 -> "شجرة DOM وتفويض الأحداث والتخزين المحلي"
        7 -> "الجلب غير المتزامن Fetch API ومعالجة الأخطاء"
        8 -> "تصميم واجهات Tailwind المتجاوبة وتباين الألوان"
        9 -> "شجرة مكونات React وتدفق الخصائص والحالة"
        10 -> "بنية REST API والتحقق من الطلبات وحماية الأسرار"
        11 -> "الجداول العلائقية في SQL وعمليات JOIN والاستعلام الآمن"
        12 -> "تطبيقات الويب التقدمية PWA والعمل دون اتصال"
        else -> "نموذج المفاهيم المرئي للمسار"
    }
} else {
    when (stageId) {
        1 -> "Semantic HTML5 Document Tree & Landmarks"
        2 -> "CSS3 Box Model, :root Tokens & Fluid Sizing"
        3 -> "Flexbox Axes & Responsive Auto-Fit CSS Grid"
        4 -> "Git Branching, Staging Area & Clean Commit History"
        5 -> "MCD-to-MLD Foreign Keys & Modular Functions"
        6 -> "DOM Event Delegation, Forms & LocalStorage Flow"
        7 -> "Async JS Pipelines, Fetch API & response.ok Guard"
        8 -> "Mobile-First Tailwind Breakpoints & WCAG Contrast"
        9 -> "React Component Tree, Props Flow & useState Cycle"
        10 -> "REST API Routing, Validation & Server Architecture"
        11 -> "Relational Tables, SQL Joins & Parameterized Queries"
        12 -> "Offline PWA Cache Strategy & Core Web Vitals"
        else -> "Visual Concept Model"
    }
}

@Composable
fun CourseVectorDiagramCard(
    stageId: Int,
    isArabic: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var showZoomDialog by remember { mutableStateOf(false) }
    val drawableRes = diagramDrawableForStage(stageId)
    val caption = diagramCaptionForStage(stageId, isArabic)
    val badgeTitle = if (isArabic) "نموذج مرئي للمرحلة S$stageId" else "S$stageId Visual Model"
    val zoomLabel = if (isArabic) "تكبير" else "Zoom"
    val closeDesc = if (isArabic) "إغلاق المخطط" else "Close diagram"

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable { showZoomDialog = true }
            .testTag("vector_diagram_card"),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(MaterialTheme.shapes.medium),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = badgeTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = zoomLabel,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = zoomLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }

    if (showZoomDialog) {
        Dialog(
            onDismissRequest = { showZoomDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = caption,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { showZoomDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = closeDesc)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Image(
                        painter = painterResource(id = drawableRes),
                        contentDescription = caption,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                            .clip(MaterialTheme.shapes.medium),
                    )
                }
            }
        }
    }
}
