package com.example.stopwatch.ui

import android.media.MediaPlayer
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stopwatch.model.TourCatalog
import com.example.stopwatch.model.TourDefinition
import com.example.stopwatch.model.TourStop

@Composable
fun TourScreen(
    tour: TourDefinition = TourCatalog.first(),
    modifier: Modifier = Modifier
) {
    var selectedTourId by rememberSaveable(tour.id) { mutableStateOf(tour.id) }
    var showTourMenu by remember { mutableStateOf(false) }
    val activeTour = TourCatalog.firstOrNull { it.id == selectedTourId } ?: tour
    val tourStops = activeTour.stops
    val routeTrace = activeTour.route.map { TourMapCoordinate(it.longitude, it.latitude) }
    var previewStarted by rememberSaveable { mutableStateOf(false) }
    var visitedStops by rememberSaveable(activeTour.id) { mutableStateOf(emptySet<String>()) }
    var expandedStopId by rememberSaveable(activeTour.id) { mutableStateOf(tourStops.firstOrNull()?.id) }
    var isFullMapOpen by rememberSaveable { mutableStateOf(false) }
    var selectedMapStopId by rememberSaveable(activeTour.id) { mutableStateOf(tourStops.first().id) }
    var activeNarrationId by remember { mutableStateOf<String?>(null) }
    var narrationIsPlaying by remember { mutableStateOf(false) }
    val narrationPlayer = remember { mutableStateOf<MediaPlayer?>(null) }
    val nextStopId = tourStops.firstOrNull { it.id !in visitedStops }?.id
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    LaunchedEffect(activeTour.id) {
        isFullMapOpen = false
        activeNarrationId = null
        narrationIsPlaying = false
        narrationPlayer.value?.setOnCompletionListener(null)
        narrationPlayer.value?.release()
        narrationPlayer.value = null
    }

    DisposableEffect(Unit) {
        onDispose {
            narrationPlayer.value?.setOnCompletionListener(null)
            narrationPlayer.value?.release()
            narrationPlayer.value = null
        }
    }

    fun toggleNarration(clipId: String, audioResource: Int) {
        val currentPlayer = narrationPlayer.value
        if (activeNarrationId == clipId && currentPlayer != null) {
            if (narrationIsPlaying) {
                currentPlayer.pause()
                narrationIsPlaying = false
            } else {
                currentPlayer.start()
                narrationIsPlaying = true
            }
            return
        }

        currentPlayer?.setOnCompletionListener(null)
        currentPlayer?.release()
        val newPlayer = MediaPlayer.create(context, audioResource) ?: return
        narrationPlayer.value = newPlayer
        activeNarrationId = clipId
        newPlayer.setOnCompletionListener { completedPlayer ->
            if (narrationPlayer.value === completedPlayer) {
                narrationPlayer.value = null
                activeNarrationId = null
                narrationIsPlaying = false
            }
            completedPlayer.release()
        }
        newPlayer.start()
        narrationIsPlaying = true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        BrandHeader(
            onShowTours = if (TourCatalog.size > 1) {
                { showTourMenu = true }
            } else {
                null
            }
        )
        DropdownMenu(
            expanded = showTourMenu,
            onDismissRequest = { showTourMenu = false }
        ) {
            TourCatalog.forEach { catalogTour ->
                DropdownMenuItem(
                    text = { Text(catalogTour.title) },
                    onClick = {
                        selectedTourId = catalogTour.id
                        showTourMenu = false
                    }
                )
            }
        }
        Spacer(Modifier.height(32.dp))

        Text(
            text = activeTour.areaLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = activeTour.title,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 42.sp,
                lineHeight = 44.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = activeTour.introduction,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp
        )
        Spacer(Modifier.height(24.dp))

        if (!isFullMapOpen) {
            TourMap(
                stops = tourStops.map { stop ->
                    TourMapStop(
                        id = stop.id,
                        name = stop.name,
                        latitude = stop.latitude,
                        longitude = stop.longitude
                    )
                },
                routePoints = routeTrace,
                onStopSelected = { stopId -> expandedStopId = stopId },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
            )
        }
        TextButton(
            onClick = {
                selectedMapStopId = expandedStopId ?: selectedMapStopId
                isFullMapOpen = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open full-screen map")
        }
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RouteFact(value = tourStops.size.toString(), label = "WAYPOINTS", modifier = Modifier.weight(1f))
            RouteFact(value = activeTour.durationLabel, label = "ALLOW", modifier = Modifier.weight(1f))
            RouteFact(value = activeTour.walkingAdvice, label = "ADVISED", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        activeTour.overviewNarrationResource?.let { resource ->
            NarrationButton(
                label = "Listen to overview",
                isPlaying = activeNarrationId == "overview" && narrationIsPlaying,
                isPaused = activeNarrationId == "overview" && !narrationIsPlaying,
                modifier = Modifier.fillMaxWidth(),
                onClick = { toggleNarration("overview", resource) }
            )
            Spacer(Modifier.height(22.dp))
        }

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
            text = if (previewStarted) "ROUTE PREVIEW OPEN · MARK STOPS AS YOU GO" else "SOURCE ROUTE · LOCATION TRIGGERS NOT SET UP",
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
                text = "${visitedStops.size} / ${tourStops.size} VISITED",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }
        Spacer(Modifier.height(12.dp))

        tourStops.forEach { stop ->
            StopRow(
                stop = stop,
                isNext = stop.id == nextStopId,
                isVisited = stop.id in visitedStops,
                isExpanded = stop.id == expandedStopId,
                isPlaying = activeNarrationId == "stop_${stop.id}" && narrationIsPlaying,
                isPaused = activeNarrationId == "stop_${stop.id}" && !narrationIsPlaying,
                onToggle = {
                    expandedStopId = if (expandedStopId == stop.id) null else stop.id
                },
                onNarrate = {
                    stop.narrationResource?.let { toggleNarration("stop_${stop.id}", it) }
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
            text = "${activeTour.routeSummary} ${activeTour.sourceNotes}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 22.dp)
        )
        Row(
            modifier = Modifier.padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            activeTour.sourceLinks.forEach { source ->
                TextButton(onClick = { uriHandler.openUri(source.url) }) {
                    Text(source.label)
                }
            }
        }
    }

    val selectedMapStopIndex = tourStops.indexOfFirst { it.id == selectedMapStopId }.coerceAtLeast(0)
    val selectedMapStop = tourStops[selectedMapStopIndex]
    if (isFullMapOpen) {
        Dialog(
            onDismissRequest = { isFullMapOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(0.dp),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { isFullMapOpen = false }) {
                            Text("Close map")
                        }
                        Text(
                            text = activeTour.title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${selectedMapStopIndex + 1} / ${tourStops.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TourMap(
                        stops = tourStops.map { stop ->
                            TourMapStop(
                                id = stop.id,
                                name = stop.name,
                                latitude = stop.latitude,
                                longitude = stop.longitude
                            )
                        },
                        routePoints = routeTrace,
                        onStopSelected = { selectedMapStopId = it },
                        focusedStopId = selectedMapStopId,
                        modifier = Modifier.weight(1f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selectedMapStop.name,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            TextButton(
                                onClick = {
                                    val previousIndex = (selectedMapStopIndex - 1).coerceAtLeast(0)
                                    selectedMapStopId = tourStops[previousIndex].id
                                },
                                enabled = selectedMapStopIndex > 0
                            ) {
                                Text("Previous")
                            }
                            TextButton(
                                onClick = {
                                    val nextIndex = (selectedMapStopIndex + 1).coerceAtMost(tourStops.lastIndex)
                                    selectedMapStopId = tourStops[nextIndex].id
                                },
                                enabled = selectedMapStopIndex < tourStops.lastIndex
                            ) {
                                Text("Next")
                            }
                        }
                        Text(
                            text = selectedMapStop.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = selectedMapStop.story,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            selectedMapStop.narrationResource?.let { resource ->
                                NarrationButton(
                                    label = "Listen to stop",
                                    isPlaying = activeNarrationId == "stop_${selectedMapStop.id}" && narrationIsPlaying,
                                    isPaused = activeNarrationId == "stop_${selectedMapStop.id}" && !narrationIsPlaying,
                                    modifier = Modifier.weight(1f),
                                    onClick = { toggleNarration("stop_${selectedMapStop.id}", resource) }
                                )
                            }
                            Button(
                                onClick = {
                                    visitedStops = visitedStops + selectedMapStop.id
                                },
                                enabled = selectedMapStop.id !in visitedStops,
                                shape = RoundedCornerShape(5.dp)
                            ) {
                                Text(if (selectedMapStop.id in visitedStops) "Visited" else "Mark visited")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NarrationButton(
    label: String,
    isPlaying: Boolean,
    isPaused: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(5.dp)
    ) {
        Text(
            text = when {
                isPlaying -> "Pause narration"
                isPaused -> "Resume narration"
                else -> label
            }
        )
    }
}

@Composable
private fun BrandHeader(onShowTours: (() -> Unit)?) {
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
        if (onShowTours != null) {
            TextButton(onClick = onShowTours) {
                Text("Choose walk")
            }
        }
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
    isPlaying: Boolean,
    isPaused: Boolean,
    onToggle: () -> Unit,
    onNarrate: () -> Unit,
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
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (stop.narrationResource != null) {
                        NarrationButton(
                            label = "Listen to stop",
                            isPlaying = isPlaying,
                            isPaused = isPaused,
                            modifier = Modifier.weight(1f),
                            onClick = onNarrate
                        )
                    }
                    Button(
                        onClick = onVisit,
                        enabled = !isVisited,
                        shape = RoundedCornerShape(5.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(if (isVisited) "Already visited" else "Mark visited")
                    }
                }
            }
        }
    }
}