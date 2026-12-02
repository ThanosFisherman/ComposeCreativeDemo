package io.github.thanosfisherman.demo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Demo(val name: String, val content: @Composable () -> Unit)

@Composable
fun DemoNavigator(demos: List<Demo>) {
    require(demos.isNotEmpty()) { "DemoNavigator needs at least one demo" }
    var index by remember { mutableStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        demos[index].content()

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .safeDrawingPadding() // keeps this clear of the nav bar / gesture area on Android
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            Button(
                onClick = { if (index > 0) index-- },
                enabled = index > 0,
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6D28D9),
                    contentColor = Color.White,
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 2.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
            ) {
                Text(
                    "← Previous",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp,
                    ),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { index = (index + 1) % demos.size },
                enabled = true,
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6D28D9),
                    contentColor = Color.White,
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 2.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
            ) {
                Text(
                    "Next →",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp,
                    ),
                )
            }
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