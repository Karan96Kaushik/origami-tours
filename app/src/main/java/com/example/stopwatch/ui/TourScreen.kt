package com.example.stopwatch.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class TourStop(
    val id: String,
    val name: String,
    val detail: String,
    val story: String
)

private val TourStops = listOf(
    TourStop(
        id = "01",
        name = "St Bartholomew's Hospital",
        detail = "The quiet courtyard",
        story = "Begin beside the old stonework. Take a moment to notice how the courtyard softens the pace of the surrounding city before the walk turns toward Smithfield."
    ),
    TourStop(
        id = "02",
        name = "Smithfield",
        detail = "Where the lanes open up",
        story = "Follow the curve of the streets and watch the city shift around the market. This is the final stop on the sample route; linger a little before heading back into the wider City."
    )
)

@Composable
fun TourScreen(modifier: Modifier = Modifier) {
    var previewStarted by rememberSaveable { mutableStateOf(false) }
    var visitedStops by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var expandedStopId by rememberSaveable { mutableStateOf<String?>("01") }
    val nextStopId = TourStops.firstOrNull { it.id !in visitedStops }?.id

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        BrandHeader()
        Spacer(Modifier.height(32.dp))

        Text(
            text = "THE CITY, LONDON",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Smithfield\nafter dark",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 42.sp,
                lineHeight = 44.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "A small walk through the city\nwith room to look closer.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp
        )
        Spacer(Modifier.height(24.dp))

        RouteArtwork()
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RouteFact(value = "2", label = "STOPS", modifier = Modifier.weight(1f))
            RouteFact(value = "1.4 km", label = "DISTANCE", modifier = Modifier.weight(1f))
            RouteFact(value = "35 min", label = "AT YOUR PACE", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(22.dp))

        Button(
            onClick = { previewStarted = !previewStarted },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (previewStarted) Color(0xFFE7E2D6) else MaterialTheme.colorScheme.primary,
                contentColor = if (previewStarted) MaterialTheme.colorScheme.primary else Color.White
            )
        ) {
            Text(
                text = if (previewStarted) "End route preview" else "Explore this route",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            text = if (previewStarted) "PREVIEW OPEN · MARK STOPS AS YOU GO" else "SAMPLE ROUTE · LOCATION TRIGGERS NOT SET UP",
            modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.6.sp
        )

        Spacer(Modifier.height(30.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Along the way",
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Serif),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${visitedStops.size} / ${TourStops.size} VISITED",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }
        Spacer(Modifier.height(12.dp))

        TourStops.forEach { stop ->
            StopRow(
                stop = stop,
                isNext = stop.id == nextStopId,
                isVisited = stop.id in visitedStops,
                isExpanded = stop.id == expandedStopId,
                onToggle = {
                    expandedStopId = if (expandedStopId == stop.id) null else stop.id
                },
                onVisit = {
                    visitedStops = visitedStops + stop.id
                    expandedStopId = null
                }
            )
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "This is a route preview. Stop locations and route details are sample placeholders; automatic location and audio playback are not yet connected.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 22.dp)
        )
    }
}

@Composable
private fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FoldMark()
        Spacer(Modifier.width(10.dp))
        Text(
            text = "origami",
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "WALK 01",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun FoldMark() {
    val primaryColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.background
    Canvas(Modifier.size(30.dp)) {
        val fold = Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.28f)
            lineTo(size.width * 0.56f, size.height * 0.08f)
            lineTo(size.width * 0.9f, size.height * 0.35f)
            lineTo(size.width * 0.7f, size.height * 0.84f)
            lineTo(size.width * 0.28f, size.height * 0.92f)
            lineTo(size.width * 0.12f, size.height * 0.28f)
            close()
        }
        drawPath(fold, color = primaryColor)
        drawLine(
            color = backgroundColor,
            start = Offset(size.width * 0.12f, size.height * 0.28f),
            end = Offset(size.width * 0.56f, size.height * 0.53f),
            strokeWidth = 1.6.dp.toPx()
        )
        drawLine(
            color = Color(0xFFE56B4A),
            start = Offset(size.width * 0.56f, size.height * 0.08f),
            end = Offset(size.width * 0.56f, size.height * 0.53f),
            strokeWidth = 1.6.dp.toPx()
        )
    }
}

@Composable
private fun RouteArtwork() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(7.dp),
        color = Color(0xFF173B35)
    ) {
        Box(modifier = Modifier.height(174.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val road = Color(0xFF41635A)
                drawLine(road, Offset(size.width * 0.05f, size.height * 0.8f), Offset(size.width * 0.4f, size.height * 0.26f), 1.dp.toPx())
                drawLine(road, Offset(size.width * 0.21f, size.height * 0.04f), Offset(size.width * 0.62f, size.height * 0.98f), 1.dp.toPx())
                drawLine(road, Offset(size.width * 0.7f, 0f), Offset(size.width * 0.48f, size.height), 1.dp.toPx())
                drawLine(road, Offset(size.width * 0.96f, size.height * 0.15f), Offset(size.width * 0.65f, size.height * 0.78f), 1.dp.toPx())

                val route = Path().apply {
                    moveTo(size.width * 0.23f, size.height * 0.68f)
                    cubicTo(
                        size.width * 0.34f, size.height * 0.36f,
                        size.width * 0.56f, size.height * 0.76f,
                        size.width * 0.73f, size.height * 0.35f
                    )
                }
                drawPath(
                    path = route,
                    color = Color(0xFFE56B4A),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx())))
                )
                drawCircle(Color(0xFFF5F1E7), radius = 5.dp.toPx(), center = Offset(size.width * 0.23f, size.height * 0.68f))
                drawCircle(Color(0xFFE56B4A), radius = 5.dp.toPx(), center = Offset(size.width * 0.73f, size.height * 0.35f))
            }
            Column(modifier = Modifier.align(Alignment.TopStart).padding(16.dp)) {
                Text("SAMPLE ROUTE", color = Color(0xFFB7C6BC), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.3.sp)
                Spacer(Modifier.height(3.dp))
                Text("Smithfield loop", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = "LONDON · EC1",
                modifier = Modifier.align(Alignment.BottomEnd).padding(15.dp),
                color = Color(0xFFB7C6BC),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun RouteFact(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.5.sp)
    }
}

@Composable
private fun StopRow(
    stop: TourStop,
    isNext: Boolean,
    isVisited: Boolean,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onVisit: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFFFFFEFA)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(if (isVisited) MaterialTheme.colorScheme.primary else Color(0xFFECE8DC), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stop.id,
                        color = if (isVisited) Color.White else MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    if (isNext && !isVisited) {
                        Text("UP NEXT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        Spacer(Modifier.height(3.dp))
                    }
                    Text(stop.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text(stop.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (isVisited) {
                    Text("VISITED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp)
                }
            }
            if (isExpanded) {
                Spacer(Modifier.height(14.dp))
                Text(stop.story, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 21.sp)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onVisit,
                    enabled = !isVisited,
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(if (isVisited) "Already visited" else "Mark as visited")
                }
            }
        }
    }
}