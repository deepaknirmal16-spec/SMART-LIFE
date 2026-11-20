package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LessonDiagramType
import com.example.ui.theme.LocalSmartLifeColors

@Composable
fun LessonDiagramCard(
    diagramType: LessonDiagramType,
    headerLabel: String,
    conceptTitle: String,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val secondary = MaterialTheme.colorScheme.secondary
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val tertiary = MaterialTheme.colorScheme.tertiary
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val outline = MaterialTheme.colorScheme.outline
    val semantic = LocalSmartLifeColors.current
    val meta = diagramMetadata(diagramType)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("lesson_diagram_card"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountTree,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "$headerLabel • $conceptTitle",
                    style = MaterialTheme.typography.titleSmall,
                    color = primary
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    when (diagramType) {
                        LessonDiagramType.PYTHON_FLOW,
                        LessonDiagramType.AI_PIPELINE,
                        LessonDiagramType.CAREER_STAR -> drawFlowNodes(
                            primary = primary,
                            primaryContainer = primaryContainer,
                            secondary = secondary,
                            secondaryContainer = secondaryContainer,
                            tertiary = tertiary,
                            tertiaryContainer = tertiaryContainer
                        )
                        LessonDiagramType.FINANCE_BUDGET,
                        LessonDiagramType.BUSINESS_PROFIT -> drawSplitProportionBar(
                            primary = primary,
                            secondary = secondary,
                            success = semantic.success
                        )
                        LessonDiagramType.MATH_PERCENT_BAR -> drawTenPercentBlocks(
                            filledColor = primary,
                            highlightColor = secondary,
                            emptyColor = outline.copy(alpha = 0.25f)
                        )
                        LessonDiagramType.WEB_BOX_MODEL,
                        LessonDiagramType.DATA_TABLES,
                        LessonDiagramType.COMPUTER_SAFETY -> drawNestedLayers(
                            outer = tertiaryContainer,
                            middle = secondaryContainer,
                            inner = primaryContainer,
                            stroke = primary
                        )
                        LessonDiagramType.SCIENCE_CYCLE,
                        LessonDiagramType.LIFE_WELLNESS -> drawLoopCycle(
                            primary = primary,
                            secondary = secondary,
                            tertiary = tertiary
                        )
                        LessonDiagramType.ENGLISH_SENTENCE,
                        LessonDiagramType.CREATIVE_SHAPES,
                        LessonDiagramType.HISTORY_GEO_MAP -> drawStructuredGrid(
                            primary = primary,
                            secondary = secondary,
                            outline = outline.copy(alpha = 0.45f),
                            accentFill = primaryContainer
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                meta.steps.forEachIndexed { idx, step ->
                    val pillColor = when (idx % 3) {
                        0 -> primaryContainer
                        1 -> secondaryContainer
                        else -> tertiaryContainer
                    }
                    Surface(
                        color = pillColor,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = step,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Text(
                text = meta.caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun DrawScope.drawFlowNodes(
    primary: Color,
    primaryContainer: Color,
    secondary: Color,
    secondaryContainer: Color,
    tertiary: Color,
    tertiaryContainer: Color
) {
    val nodeW = size.width * 0.24f
    val nodeH = size.height * 0.56f
    val top = (size.height - nodeH) / 2f
    val centers = listOf(size.width * 0.14f, size.width * 0.50f, size.width * 0.86f)
    val fills = listOf(primaryContainer, secondaryContainer, tertiaryContainer)
    val strokes = listOf(primary, secondary, tertiary)

    // Connecting lines
    drawLine(
        color = primary,
        start = Offset(centers[0] + nodeW / 2f, size.height / 2f),
        end = Offset(centers[1] - nodeW / 2f, size.height / 2f),
        strokeWidth = 5f
    )
    drawLine(
        color = secondary,
        start = Offset(centers[1] + nodeW / 2f, size.height / 2f),
        end = Offset(centers[2] - nodeW / 2f, size.height / 2f),
        strokeWidth = 5f
    )

    centers.forEachIndexed { i, cx ->
        val left = cx - nodeW / 2f
        drawRoundRect(
            color = fills[i],
            topLeft = Offset(left, top),
            size = Size(nodeW, nodeH),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawRoundRect(
            color = strokes[i],
            topLeft = Offset(left, top),
            size = Size(nodeW, nodeH),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = 4f)
        )
    }
}

private fun DrawScope.drawSplitProportionBar(
    primary: Color,
    secondary: Color,
    success: Color
) {
    val barH = size.height * 0.48f
    val top = (size.height - barH) / 2f
    val gap = 8f
    val usableW = size.width - gap * 2f
    val w1 = usableW * 0.50f
    val w2 = usableW * 0.30f
    val w3 = usableW * 0.20f

    drawRoundRect(primary, Offset(0f, top), Size(w1, barH), CornerRadius(14f, 14f))
    drawRoundRect(secondary, Offset(w1 + gap, top), Size(w2, barH), CornerRadius(14f, 14f))
    drawRoundRect(success, Offset(w1 + gap + w2 + gap, top), Size(w3, barH), CornerRadius(14f, 14f))
}

private fun DrawScope.drawTenPercentBlocks(
    filledColor: Color,
    highlightColor: Color,
    emptyColor: Color
) {
    val cols = 10
    val gap = 6f
    val blockW = (size.width - gap * (cols - 1)) / cols
    val blockH = size.height * 0.56f
    val top = (size.height - blockH) / 2f
    for (i in 0 until cols) {
        val color = when {
            i < 5 -> filledColor
            i < 7 -> highlightColor
            else -> emptyColor
        }
        drawRoundRect(
            color = color,
            topLeft = Offset(i * (blockW + gap), top),
            size = Size(blockW, blockH),
            cornerRadius = CornerRadius(10f, 10f)
        )
    }
}

private fun DrawScope.drawNestedLayers(
    outer: Color,
    middle: Color,
    inner: Color,
    stroke: Color
) {
    drawRoundRect(outer, Offset(0f, 0f), size, CornerRadius(20f, 20f))
    drawRoundRect(
        color = stroke.copy(alpha = 0.45f),
        topLeft = Offset(0f, 0f),
        size = size,
        cornerRadius = CornerRadius(20f, 20f),
        style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    )
    val inset1 = 18f
    drawRoundRect(
        color = middle,
        topLeft = Offset(inset1, inset1 * 0.7f),
        size = Size(size.width - inset1 * 2f, size.height - inset1 * 1.4f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    val inset2 = 38f
    drawRoundRect(
        color = inner,
        topLeft = Offset(inset2, inset2 * 0.7f),
        size = Size(size.width - inset2 * 2f, size.height - inset2 * 1.4f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(inset2, inset2 * 0.7f),
        size = Size(size.width - inset2 * 2f, size.height - inset2 * 1.4f),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = 3f)
    )
}

private fun DrawScope.drawLoopCycle(
    primary: Color,
    secondary: Color,
    tertiary: Color
) {
    val r = (minOf(size.width, size.height) * 0.36f)
    val center = Offset(size.width / 2f, size.height / 2f)
    drawCircle(
        color = primary.copy(alpha = 0.35f),
        radius = r,
        center = center,
        style = Stroke(width = 6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
    )
    val nodes = listOf(
        Offset(center.x - size.width * 0.22f, center.y),
        Offset(center.x, center.y - r * 0.9f),
        Offset(center.x + size.width * 0.22f, center.y)
    )
    val colors = listOf(primary, secondary, tertiary)
    nodes.forEachIndexed { idx, pt ->
        drawCircle(color = colors[idx], radius = 16f, center = pt)
    }
}

private fun DrawScope.drawStructuredGrid(
    primary: Color,
    secondary: Color,
    outline: Color,
    accentFill: Color
) {
    val thirdsX = listOf(size.width / 3f, (size.width * 2f) / 3f)
    thirdsX.forEach { x ->
        drawLine(outline, Offset(x, 4f), Offset(x, size.height - 4f), strokeWidth = 2.5f)
    }
    drawLine(outline, Offset(4f, size.height / 2f), Offset(size.width - 4f, size.height / 2f), strokeWidth = 2.5f)
    drawRoundRect(
        color = accentFill,
        topLeft = Offset(size.width * 0.06f, size.height * 0.16f),
        size = Size(size.width * 0.24f, size.height * 0.68f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawCircle(color = primary, radius = 13f, center = Offset(size.width * 0.66f, size.height * 0.50f))
    drawCircle(color = secondary, radius = 10f, center = Offset(size.width * 0.85f, size.height * 0.30f))
}

private data class DiagramMeta(
    val steps: List<String>,
    val caption: String
)

private fun diagramMetadata(type: LessonDiagramType): DiagramMeta = when (type) {
    LessonDiagramType.PYTHON_FLOW -> DiagramMeta(
        listOf("1. Input / Var", "2. Logic / Loop", "3. Print / Output"),
        "Data enters variables, flows through conditions or loops, and prints reliable results."
    )
    LessonDiagramType.WEB_BOX_MODEL -> DiagramMeta(
        listOf("Margin Space", "Border + Padding", "Inner Content"),
        "HTML builds structure; CSS spaces every card cleanly from outer margin to inner text."
    )
    LessonDiagramType.DATA_TABLES -> DiagramMeta(
        listOf("Schema Table", "Indexed Rows", "JOIN Result"),
        "Relational tables link cleanly by ID so queries retrieve exact rows fast."
    )
    LessonDiagramType.AI_PIPELINE -> DiagramMeta(
        listOf("Clean Data", "Pattern Training", "Verified Output"),
        "Models learn patterns from examples, then humans check every critical answer."
    )
    LessonDiagramType.COMPUTER_SAFETY -> DiagramMeta(
        listOf("Verify Sender", "Guard OTP / PIN", "Backup Files"),
        "Protect accounts with strong habits, local locks, and trusted official apps."
    )
    LessonDiagramType.ENGLISH_SENTENCE -> DiagramMeta(
        listOf("Polite Starter", "Clear Action", "Friendly Close"),
        "Respectful openings + specific actions make everyday and office speaking clear."
    )
    LessonDiagramType.MATH_PERCENT_BAR -> DiagramMeta(
        listOf("10% = ÷ 10", "5% = Half of 10%", "1% = ÷ 100"),
        "Split any percentage into 10%, 5%, and 1% blocks for instant mental math."
    )
    LessonDiagramType.SCIENCE_CYCLE -> DiagramMeta(
        listOf("Observe Cause", "Test / Cycle", "Real Evidence"),
        "Nature works in repeatable cycles you can test with simple observations."
    )
    LessonDiagramType.HISTORY_GEO_MAP -> DiagramMeta(
        listOf("Place & Climate", "Routes & Ideas", "Modern Impact"),
        "Rivers, winds, and historic choices shape how communities live today."
    )
    LessonDiagramType.BUSINESS_PROFIT -> DiagramMeta(
        listOf("50% Stock Cost", "30% Operations", "20% Net Profit"),
        "Healthy shops subtract every expense from sales before counting real profit."
    )
    LessonDiagramType.CAREER_STAR -> DiagramMeta(
        listOf("Situation & Task", "Your Action", "Measured Result"),
        "Frame projects with concrete outcomes to stand out in resumes and interviews."
    )
    LessonDiagramType.FINANCE_BUDGET -> DiagramMeta(
        listOf("50% Essentials", "30% Personal", "20% Savings"),
        "Pay essential bills first, protect emergency savings, and grow investments calmly."
    )
    LessonDiagramType.CREATIVE_SHAPES -> DiagramMeta(
        listOf("Focal Area", "Rule of Thirds", "Open Space"),
        "Simple base shapes and open breathing space make artwork and photos balanced."
    )
    LessonDiagramType.LIFE_WELLNESS -> DiagramMeta(
        listOf("Prevent Risk", "Calm Action", "Daily Habit"),
        "Small daily routines keep homes healthy, safe, and prepared."
    )
}
