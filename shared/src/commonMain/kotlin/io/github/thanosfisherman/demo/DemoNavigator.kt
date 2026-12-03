package io.github.thanosfisherman.demo

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

data class Demo(val name: String, val content: @Composable () -> Unit)

// Arrow opacity per state
private const val ARROW_ALPHA_IDLE = 0.40f
private const val ARROW_ALPHA_HOVERED = 0.75f
private const val ARROW_ALPHA_PRESSED = 0.95f
private const val ARROW_ALPHA_DISABLED = 0.12f

private enum class ArrowDirection { Left, Right }

@Composable
fun DemoNavigator(demos: List<Demo>) {
    require(demos.isNotEmpty()) { "DemoNavigator needs at least one demo" }
    var index by remember { mutableStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        demos[index].content()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .safeDrawingPadding() // keeps this clear of the nav bar / gesture area on Android
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavArrow(
                direction = ArrowDirection.Left,
                enabled = index > 0,
                label = "Previous demo",
                onClick = { if (index > 0) index-- },
            )
            NavArrow(
                direction = ArrowDirection.Right,
                enabled = true,
                label = "Next demo",
                onClick = { index = (index + 1) % demos.size },
            )
        }
    }
}

@Composable
private fun NavArrow(
    direction: ArrowDirection,
    enabled: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()

    val targetAlpha = when {
        !enabled -> ARROW_ALPHA_DISABLED
        pressed -> ARROW_ALPHA_PRESSED
        hovered -> ARROW_ALPHA_HOVERED
        else -> ARROW_ALPHA_IDLE
    }
    val alpha by animateFloatAsState(targetAlpha, tween(150))

    Box(
        modifier = Modifier
            .size(100.dp)
            .semantics { this.contentDescription = label }
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null, // the alpha change is the feedback. No ripple over the demo
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(86.dp)) {
            val tipX = if (direction == ArrowDirection.Right) size.width * 0.7f else size.width * 0.3f
            val tailX = if (direction == ArrowDirection.Right) size.width * 0.3f else size.width * 0.7f

            val chevron = Path().apply {
                moveTo(tailX, size.height * 0.15f)
                lineTo(tipX, size.height * 0.5f)
                lineTo(tailX, size.height * 0.85f)
            }
            drawPath(
                path = chevron,
                color = Color.White.copy(alpha = alpha),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

@Composable
@Preview
fun DemoNavigatorPreview() {
    DemoNavigator(
        demos = listOf(
            Demo(name = "Demo 1", content = { Text("Demo 1 Content") }),
            Demo(name = "Demo 2", content = { Text("Demo 2 Content") }),
            Demo(name = "Demo 3", content = { Text("Demo 3 Content") }),
        )
    )
}