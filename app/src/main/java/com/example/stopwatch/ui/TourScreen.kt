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
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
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
import com.example.stopwatch.R

private data class TourStop(
    val id: String,
    val name: String,
    val detail: String,
    val story: String,
    val latitude: Double,
    val longitude: Double
)

private val TourStops = listOf(
    TourStop(
        id = "01",
        name = "Spitalfields Market",
        detail = "Route start · Market entrance",
        story = "The mapped walk begins at Spitalfields Market and heads east toward Whitechapel. The written guide uses Liverpool Street station as the practical start and finish point.",
        latitude = 51.519700,
        longitude = -0.074460
    ),
    TourStop(
        id = "02",
        name = "Mary Jane Kelly",
        detail = "Whitechapel · nearby historical site",
        story = "This waypoint marks the area associated with Mary Jane Kelly, the last of the five canonical victims. The original location was in Miller's Court, which no longer survives.",
        latitude = 51.517503,
        longitude = -0.073814
    ),
    TourStop(
        id = "03",
        name = "Goulston Street",
        detail = "The apron fragment site",
        story = "A fragment of Catherine Eddowes's apron was found in a doorway here after the Mitre Square murder. The associated message and its handling remain part of the case's disputed history.",
        latitude = 51.516381,
        longitude = -0.074952
    ),
    TourStop(
        id = "04",
        name = "Mitre Square",
        detail = "Catherine Eddowes waypoint",
        story = "Catherine Eddowes was killed in Mitre Square on 30 September 1888. The square is one of the better-known surviving locations on the route.",
        latitude = 51.513917,
        longitude = -0.078170
    ),
    TourStop(
        id = "05",
        name = "Hoop and Grapes",
        detail = "Aldgate High Street",
        story = "This timber-framed pub dates to the seventeenth century and survived the Great Fire of London. It offers a change of focus from the case toward the older built fabric of the area.",
        latitude = 51.514191,
        longitude = -0.074555
    ),
    TourStop(
        id = "06",
        name = "Whitechapel Bell Foundry",
        detail = "Whitechapel Road",
        story = "The bell foundry was established in 1570 and closed in 2017. Its history includes casting the Liberty Bell and Big Ben's Great Bell.",
        latitude = 51.517002,
        longitude = -0.066959
    ),
    TourStop(
        id = "07",
        name = "Royal London Hospital",
        detail = "Whitechapel Road",
        story = "The hospital has occupied this site since 1757. The route passes its main entrance before turning back through streets associated with the case.",
        latitude = 51.518845,
        longitude = -0.060039
    ),
    TourStop(
        id = "08",
        name = "Mary Ann Nichols",
        detail = "Durward Street area",
        story = "Mary Ann Nichols was found near Durward Street on 31 August 1888. The exact historic street layout has changed, so treat this as an area waypoint rather than a preserved scene.",
        latitude = 51.519505,
        longitude = -0.061541
    ),
    TourStop(
        id = "09",
        name = "Annie Chapman",
        detail = "Hanbury Street",
        story = "Annie Chapman was found in a yard behind 29 Hanbury Street on 8 September 1888. The original buildings and yard do not remain in their historic form.",
        latitude = 51.520226,
        longitude = -0.071990
    ),
    TourStop(
        id = "10",
        name = "Fournier Street",
        detail = "Eighteenth-century streetscape",
        story = "Fournier Street is known for its surviving eighteenth-century houses. Look for the architectural details that distinguish this stretch from the newer surrounding streets.",
        latitude = 51.519305,
        longitude = -0.071948
    ),
    TourStop(
        id = "11",
        name = "Ten Bells",
        detail = "Route finish · Commercial Street",
        story = "The Ten Bells has stood in the neighbourhood since the eighteenth century and is closely associated with the Ripper story. From here, continue toward Brushfield Street and Bishopsgate for Liverpool Street station.",
        latitude = 51.519339,
        longitude = -0.074362
    )
)

private val RouteTrace = listOf(
    TourMapCoordinate(-0.074460, 51.519700),
    TourMapCoordinate(-0.073814, 51.517503),
    TourMapCoordinate(-0.073299, 51.516868),
    TourMapCoordinate(-0.075166, 51.516621),
    TourMapCoordinate(-0.074952, 51.516381),
    TourMapCoordinate(-0.076776, 51.515266),
    TourMapCoordinate(-0.077248, 51.515333),
    TourMapCoordinate(-0.077902, 51.514879),
    TourMapCoordinate(-0.077387, 51.514438),
    TourMapCoordinate(-0.078170, 51.513917),
    TourMapCoordinate(-0.078321, 51.513750),
    TourMapCoordinate(-0.077387, 51.513343),
    TourMapCoordinate(-0.076733, 51.514291),
    TourMapCoordinate(-0.074812, 51.514865),
    TourMapCoordinate(-0.073514, 51.514698),
    TourMapCoordinate(-0.067055, 51.517316),
    TourMapCoordinate(-0.066959, 51.517002),
    TourMapCoordinate(-0.060039, 51.518845),
    TourMapCoordinate(-0.061541, 51.519505),
    TourMapCoordinate(-0.063021, 51.519051),
    TourMapCoordinate(-0.063493, 51.519586),
    TourMapCoordinate(-0.070499, 51.517362),
    TourMapCoordinate(-0.071990, 51.520226),
    TourMapCoordinate(-0.071948, 51.519305),
    TourMapCoordinate(-0.074460, 51.519700)
)

private val TourStop.narrationResource: Int
    get() = when (id) {
        "01" -> R.raw.ripper_stop_01
        "02" -> R.raw.ripper_stop_02
        "03" -> R.raw.ripper_stop_03
        "04" -> R.raw.ripper_stop_04
        "05" -> R.raw.ripper_stop_05
        "06" -> R.raw.ripper_stop_06
        "07" -> R.raw.ripper_stop_07
        "08" -> R.raw.ripper_stop_08
        "09" -> R.raw.ripper_stop_09
        "10" -> R.raw.ripper_stop_10
        "11" -> R.raw.ripper_stop_11
        else -> error("Unknown tour stop id: $id")
    }

@Composable
fun TourScreen(modifier: Modifier = Modifier) {
    var previewStarted by rememberSaveable { mutableStateOf(false) }
    var visitedStops by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var expandedStopId by rememberSaveable { mutableStateOf<String?>("01") }
    var isFullMapOpen by rememberSaveable { mutableStateOf(false) }
    var selectedMapStopId by rememberSaveable { mutableStateOf("01") }
    var activeNarrationId by remember { mutableStateOf<String?>(null) }
    var narrationIsPlaying by remember { mutableStateOf(false) }
    val narrationPlayer = remember { mutableStateOf<MediaPlayer?>(null) }
    val nextStopId = TourStops.firstOrNull { it.id !in visitedStops }?.id
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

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
        BrandHeader()
        Spacer(Modifier.height(32.dp))

        Text(
            text = "WHITECHAPEL & SPITALFIELDS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "The Ripper\nWalk",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 42.sp,
                lineHeight = 44.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "An East End route through the streets\nand landmarks of Whitechapel.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp
        )
        Spacer(Modifier.height(24.dp))

        TourMap(
            stops = TourStops.map { stop ->
                TourMapStop(
                    id = stop.id,
                    name = stop.name,
                    latitude = stop.latitude,
                    longitude = stop.longitude
                )
            },
            routePoints = RouteTrace,
            onStopSelected = { stopId -> expandedStopId = stopId },
            modifier = Modifier.height(330.dp)
        )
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
            RouteFact(value = "11", label = "WAYPOINTS", modifier = Modifier.weight(1f))
            RouteFact(value = "3 hrs", label = "ALLOW", modifier = Modifier.weight(1f))
            RouteFact(value = "Daylight", label = "ADVISED", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        NarrationButton(
            label = "Listen to overview",
            isPlaying = activeNarrationId == "overview" && narrationIsPlaying,
            isPaused = activeNarrationId == "overview" && !narrationIsPlaying,
            modifier = Modifier.fillMaxWidth(),
            onClick = { toggleNarration("overview", R.raw.ripper_overview) }
        )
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
                isPlaying = activeNarrationId == "stop_${stop.id}" && narrationIsPlaying,
                isPaused = activeNarrationId == "stop_${stop.id}" && !narrationIsPlaying,
                onToggle = {
                    expandedStopId = if (expandedStopId == stop.id) null else stop.id
                },
                onNarrate = { toggleNarration("stop_${stop.id}", stop.narrationResource) },
                onVisit = {
                    visitedStops = visitedStops + stop.id
                    expandedStopId = null
                }
            )
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "The mapped route starts at Spitalfields Market; the written guide uses Liverpool Street station as the start and return point. Check current access and street conditions before setting out. Geofence-triggered narration is not yet connected.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 22.dp)
        )
        ClickableText(
            text = AnnotatedString("Route: London for Free · Map data: MapChannels"),
            modifier = Modifier.padding(bottom = 24.dp),
            style = TextStyle(
                color = MaterialTheme.colorScheme.primary,
                fontSize = 12.sp
            ),
            onClick = { offset ->
                when {
                    offset < 20 -> uriHandler.openUri("https://www.londonforfree.net/walks/ripper-walk/")
                    else -> uriHandler.openUri("https://data.mapchannels.com/mc4/tourmap102.htm?feed=1095/ripper_walk_1095.kml&paninfo=1")
                }
            }
        )
    }

    val selectedMapStopIndex = TourStops.indexOfFirst { it.id == selectedMapStopId }
        .coerceAtLeast(0)
    val selectedMapStop = TourStops[selectedMapStopIndex]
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
                            text = "Ripper Walk",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${selectedMapStopIndex + 1} / ${TourStops.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TourMap(
                        stops = TourStops.map { stop ->
                            TourMapStop(
                                id = stop.id,
                                name = stop.name,
                                latitude = stop.latitude,
                                longitude = stop.longitude
                            )
                        },
                        routePoints = RouteTrace,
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
                                    selectedMapStopId = TourStops[previousIndex].id
                                },
                                enabled = selectedMapStopIndex > 0
                            ) {
                                Text("Previous")
                            }
                            TextButton(
                                onClick = {
                                    val nextIndex = (selectedMapStopIndex + 1).coerceAtMost(TourStops.lastIndex)
                                    selectedMapStopId = TourStops[nextIndex].id
                                },
                                enabled = selectedMapStopIndex < TourStops.lastIndex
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
                            NarrationButton(
                                label = "Listen to stop",
                                isPlaying = activeNarrationId == "stop_${selectedMapStop.id}" && narrationIsPlaying,
                                isPaused = activeNarrationId == "stop_${selectedMapStop.id}" && !narrationIsPlaying,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    toggleNarration("stop_${selectedMapStop.id}", selectedMapStop.narrationResource)
                                }
                            )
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
                    NarrationButton(
                        label = "Listen to stop",
                        isPlaying = isPlaying,
                        isPaused = isPaused,
                        onClick = onNarrate
                    )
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