package com.hunarnama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import com.hunarnama.app.ui.theme.HunarNamaColors
import kotlinx.coroutines.delay

private const val ONBOARDING_SLIDE_COUNT = 3
private const val AUTO_ADVANCE_MS = 3200L
private const val NAV_TAG = "HunarNamaNav"

/**
 * First-run intro slide. Auto-advances after a few seconds; tapping anywhere skips ahead too,
 * since there's no "Next" affordance drawn in the design for this single slide.
 */
@Composable
fun SplashScreen(onEnter: () -> Unit) {
    // Guards against onEnter() firing more than once — NavHost can recompose this
    // destination (e.g. while settling window insets right after launch), which
    // would otherwise restart LaunchedEffect(Unit) and double-call navigate().
    var hasNavigated by remember { mutableStateOf(false) }
    fun enterOnce() {
        if (!hasNavigated) {
            hasNavigated = true
            onEnter()
        }
    }

    LaunchedEffect(Unit) {
        delay(AUTO_ADVANCE_MS)
        enterOnce()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.OnboardingLime)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { enterOnce() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .padding(top = 72.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            HunarNamaLogoMark(size = 76.dp)

            Spacer(Modifier.height(14.dp))

            Text(
                text = "HunarNama",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = HunarNamaColors.JungleInk
            )
            Text(
                text = "ہنرنامہ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = HunarNamaColors.JungleInk
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Har Hunar Ki Qadr",
                fontSize = 13.sp,
                color = HunarNamaColors.JungleInk.copy(alpha = 0.75f)
            )

            Spacer(Modifier.weight(1f))

            MohallaSkylineIllustration(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Aap ka hunar, aap ki pehchaan\naap ki kamai.",
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp,
                color = HunarNamaColors.JungleInk.copy(alpha = 0.85f)
            )

            Spacer(Modifier.height(20.dp))

            OnboardingDots(total = ONBOARDING_SLIDE_COUNT, activeIndex = 0)
        }
    }
}

/** Document-with-quill wordmark. Drawn from primitives — swap for a real vector asset when one exists. */
@Composable
private fun HunarNamaLogoMark(size: Dp, color: Color = HunarNamaColors.JungleInk) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.045f, cap = StrokeCap.Round)

        // Folded-corner document
        val docLeft = w * 0.10f
        val docTop = h * 0.14f
        val docRight = w * 0.62f
        val docBottom = h * 0.86f
        val fold = w * 0.14f

        val docPath = Path().apply {
            moveTo(docLeft, docTop)
            lineTo(docRight - fold, docTop)
            lineTo(docRight, docTop + fold)
            lineTo(docRight, docBottom)
            lineTo(docLeft, docBottom)
            close()
        }
        drawPath(docPath, color = color, style = stroke)

        // Folded corner triangle
        val foldPath = Path().apply {
            moveTo(docRight - fold, docTop)
            lineTo(docRight - fold, docTop + fold)
            lineTo(docRight, docTop + fold)
        }
        drawPath(foldPath, color = color, style = stroke)

        // Text lines inside the document
        val lineStroke = Stroke(width = w * 0.03f, cap = StrokeCap.Round)
        listOf(0.40f, 0.55f, 0.70f).forEach { fy ->
            drawLine(
                color = color,
                start = Offset(docLeft + w * 0.08f, h * fy),
                end = Offset(docRight - w * 0.10f, h * fy),
                strokeWidth = lineStroke.width,
                cap = StrokeCap.Round
            )
        }

        // Quill feather crossing the document diagonally
        val quillPath = Path().apply {
            moveTo(w * 0.38f, h * 0.92f)
            quadraticBezierTo(w * 0.55f, h * 0.55f, w * 0.90f, h * 0.10f)
        }
        drawPath(quillPath, color = color, style = stroke)

        // Feather barbs
        val barbStroke = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
        listOf(0.30f to 0.75f, 0.45f to 0.60f, 0.60f to 0.45f).forEach { (fx, fy) ->
            drawLine(
                color = color,
                start = Offset(w * fx, h * fy),
                end = Offset(w * fx - w * 0.10f, h * fy + h * 0.06f),
                strokeWidth = barbStroke.width,
                cap = StrokeCap.Round
            )
        }

        // Quill nib
        drawCircle(color = color, radius = w * 0.035f, center = Offset(w * 0.90f, h * 0.10f))
    }
}

/** Simple mohalla skyline line-art: a few rooftops, a mosque dome + minaret, a tree, two birds. */
@Composable
private fun MohallaSkylineIllustration(
    modifier: Modifier = Modifier,
    color: Color = HunarNamaColors.JungleInk
) {
    Canvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        val groundY = h * 0.88f
        val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        val dashed = Stroke(
            width = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )

        // Ground line
        drawLine(color.copy(alpha = 0.4f), Offset(0f, groundY), Offset(w, groundY), 1.6.dp.toPx())

        // Generic building rooftops
        val buildingXs = listOf(0.04f, 0.16f, 0.62f, 0.78f, 0.90f)
        val buildingHeights = listOf(0.30f, 0.42f, 0.34f, 0.46f, 0.26f)
        buildingXs.forEachIndexed { i, fx ->
            val bx = w * fx
            val bw = w * 0.12f
            val bh = h * buildingHeights[i]
            val path = Path().apply {
                moveTo(bx, groundY)
                lineTo(bx, groundY - bh)
                lineTo(bx + bw, groundY - bh)
                lineTo(bx + bw, groundY)
            }
            drawPath(path, color = color.copy(alpha = 0.55f), style = stroke)
        }

        // Mosque: dome + minaret, centered
        val mosqueX = w * 0.38f
        val mosqueW = w * 0.18f
        val domeBaseY = groundY - h * 0.30f
        val domePath = Path().apply {
            moveTo(mosqueX, domeBaseY)
            lineTo(mosqueX, groundY)
            lineTo(mosqueX + mosqueW, groundY)
            lineTo(mosqueX + mosqueW, domeBaseY)
            quadraticBezierTo(mosqueX + mosqueW / 2f, domeBaseY - h * 0.20f, mosqueX, domeBaseY)
            close()
        }
        drawPath(domePath, color = color, style = stroke)
        // Minaret
        val minaretX = mosqueX + mosqueW + w * 0.03f
        drawLine(color, Offset(minaretX, groundY), Offset(minaretX, groundY - h * 0.50f), stroke.width)
        drawCircle(color, radius = w * 0.012f, center = Offset(minaretX, groundY - h * 0.53f))

        // Tree
        val treeX = w * 0.28f
        drawLine(color.copy(alpha = 0.6f), Offset(treeX, groundY), Offset(treeX, groundY - h * 0.18f), stroke.width)
        drawCircle(color.copy(alpha = 0.6f), radius = w * 0.035f, center = Offset(treeX, groundY - h * 0.24f))

        // Birds — simple "v" marks
        listOf(0.20f to 0.06f, 0.30f to 0.14f).forEach { (fx, fy) ->
            val bx = w * fx
            val by = h * fy
            val bird = Path().apply {
                moveTo(bx, by + h * 0.02f)
                quadraticBezierTo(bx + w * 0.015f, by, bx + w * 0.03f, by + h * 0.02f)
                moveTo(bx + w * 0.03f, by + h * 0.02f)
                quadraticBezierTo(bx + w * 0.045f, by, bx + w * 0.06f, by + h * 0.02f)
            }
            drawPath(bird, color = color.copy(alpha = 0.5f), style = dashed)
        }
    }
}

@Composable
private fun OnboardingDots(total: Int, activeIndex: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .size(if (index == activeIndex) 8.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == activeIndex) HunarNamaColors.JungleInk
                        else HunarNamaColors.JungleInk.copy(alpha = 0.25f)
                    )
            )
        }
    }
}
