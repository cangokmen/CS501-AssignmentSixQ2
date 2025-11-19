package com.example.assignmentsixq2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.assignmentsixq2.ui.theme.AssignmentSixQ2Theme
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin


class MainActivity : ComponentActivity() {
    private val viewModel: SensorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AssignmentSixQ2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: SensorViewModel) {
    val azimuth by viewModel.azimuth.collectAsState()
    val pitch by viewModel.pitch.collectAsState()
    val roll by viewModel.roll.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        CompassView(azimuth)
        DigitalLevelView(pitch, roll)
    }
}

@Composable
fun CompassView(azimuth: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Compass",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "${(360 - azimuth.toInt()) % 360}°",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(8.dp)
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Draw compass background
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2
                val strokeWidth = 8.dp.toPx()
                drawCircle(
                    color = Color.LightGray,
                    radius = radius,
                    center = center,
                    style = Stroke(width = strokeWidth)
                )

                // Draw cardinal direction markers
                for (i in 0 until 360 step 30) {
                    val angleInRad = Math.toRadians(i.toDouble() - 90) // Subtract 90 to align 0 degrees to the top
                    val isCardinal = i % 90 == 0
                    val lineLength = if (isCardinal) 24.dp.toPx() else 12.dp.toPx()
                    val lineStrokeWidth = if (isCardinal) 6.dp.toPx() else 3.dp.toPx()

                    // Calculate start and end points for each line
                    val startRadius = radius - (strokeWidth / 2)
                    val endRadius = startRadius - lineLength

                    val startX = center.x + (startRadius * cos(angleInRad)).toFloat()
                    val startY = center.y + (startRadius * sin(angleInRad)).toFloat()
                    val endX = center.x + (endRadius * cos(angleInRad)).toFloat()
                    val endY = center.y + (endRadius * sin(angleInRad)).toFloat()

                    drawLine(
                        color = if (isCardinal) Color.Black else Color.Gray,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = lineStrokeWidth
                    )
                }
            }
            Image(
                painter = painterResource(id = R.drawable.needle),
                contentDescription = "Compass Needle",
                modifier = Modifier
                    .fillMaxSize(0.8f)
                    .rotate(-azimuth) // Rotate the needle
            )
        }
    }
}


@Composable
fun DigitalLevelView(pitch: Float, roll: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 32.dp)) {
        Text(
            text = "Digital Level",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.height(15.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Text(text = "Roll: ${roll.toInt()}°", fontSize = 18.sp)
            Text(text = "Pitch: ${pitch.toInt()}°", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(200.dp)
                .padding(16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Outer circle
                drawCircle(
                    color = Color.Gray,
                    style = Stroke(width = 4.dp.toPx())
                )
                // Center target lines
                drawLine(Color.LightGray, start = Offset(0f, size.height / 2), end = Offset(size.width, size.height / 2))
                drawLine(Color.LightGray, start = Offset(size.width / 2, 0f), end = Offset(size.width / 2, size.height))

                // Inner movable bubble
                val maxOffset = size.width / 2 - 20.dp.toPx()
                val bubbleOffsetX = (roll / 90f * maxOffset).coerceIn(-maxOffset, maxOffset)
                val bubbleOffsetY = (pitch / 90f * maxOffset).coerceIn(-maxOffset, maxOffset)

                drawCircle(
                    color = Color.Red.copy(alpha = 0.7f),
                    radius = 20.dp.toPx(),
                    center = center.copy(
                        x = center.x + bubbleOffsetX,
                        y = center.y + bubbleOffsetY
                    )
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.5f),
                    radius = 8.dp.toPx(),
                    center = center.copy(
                        x = center.x + bubbleOffsetX,
                        y = center.y + bubbleOffsetY
                    )
                )
            }
        }
    }
}
