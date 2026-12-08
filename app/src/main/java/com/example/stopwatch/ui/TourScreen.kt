package com.example.stopwatch.ui

import android.Manifest
import android.annotation.SuppressLint
import android.location.Location
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.example.stopwatch.model.TourCatalog
import com.example.stopwatch.model.TourDefinition
import com.example.stopwatch.model.TourStop
import com.example.stopwatch.model.TourCategory

private data class NearbyTourResult(
    val tour: TourDefinition,
    val distanceMeters: Float
)

@Composable
fun TourScreen(
    tour: TourDefinition = TourCatalog.first(),
    modifier: Modifier = Modifier
) {
    var selectedTourId by rememberSaveable(tour.id) { mutableStateOf(tour.id) }
    var selectedRegion by rememberSaveable(tour.id) { mutableStateOf(tourRegion(tour)) }
    var selectedCategory by rememberSaveable { mutableStateOf<TourCategory?>(null) }
    var showTourMenu by remember { mutableStateOf(false) }
    var nearbyTours by remember { mutableStateOf<List<NearbyTourResult>>(emptyList()) }
    var isLocatingNearby by remember { mutableStateOf(false) }
    var nearbyError by remember { mutableStateOf<String?>(null) }
    val cityTours = when (selectedRegion) {
        NEARBY_REGION -> nearbyTours.map { it.tour }
        else -> TourCatalog.filter { tourRegion(it) == selectedRegion }
    }
    val availableCategories = cityTours.map { it.category }.distinct()
    val regionTours = cityTours.filter { selectedCategory == null || it.category == selectedCategory }
    val activeTour = regionTours.firstOrNull { it.id == selectedTourId } ?: regionTours.firstOrNull() ?: tour
    val tourStops = activeTour.stops
    val routeTrace = activeTour.route.map { TourMapCoordinate(it.longitude, it.latitude) }
    var visitedStops by rememberSaveable(activeTour.id) { mutableStateOf(emptySet<String>()) }
    var expandedStopId by rememberSaveable(activeTour.id) { mutableStateOf(tourStops.firstOrNull()?.id) }
    var isFullMapOpen by rememberSaveable { mutableStateOf(false) }
    var showStopStory by rememberSaveable { mutableStateOf(false) }
    var selectedMapStopId by rememberSaveable(activeTour.id) { mutableStateOf(tourStops.first().id) }
    var activeNarrationId by remember { mutableStateOf<String?>(null) }
    var narrationIsPlaying by remember { mutableStateOf(false) }
    val narrationPlayer = remember { mutableStateOf<MediaPlayer?>(null) }
    val nextStopId = tourStops.firstOrNull { it.id !in visitedStops }?.id
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val overviewNarrationResource = activeTour.overviewNarrationResource
        ?: remember(activeTour.id) {
            context.resolveTourAudioResource(activeTour.id, "overview")
        }
    val stopNarrationResources = remember(activeTour.id) {
        tourStops.associate { stop ->
            stop.id to (stop.narrationResource
                ?: context.resolveTourAudioResource(activeTour.id, "stop_${stop.id}"))
        }
    }

    fun applyNearbyLocation(location: Location?) {
        isLocatingNearby = false
        if (location == null) {
            nearbyError = "Couldn't get your location. Check that location is enabled and try again."
            return
        }

        nearbyTours = TourCatalog.map { candidate ->
            val closestStopDistance = candidate.stops.minOf { stop ->
                val distance = FloatArray(1)
                Location.distanceBetween(
                    location.latitude,
                    location.longitude,
                    stop.latitude,
                    stop.longitude,
                    distance
                )
                distance[0]
            }
            NearbyTourResult(candidate, closestStopDistance)
        }.sortedBy { it.distanceMeters }
        nearbyError = null
        selectedRegion = NEARBY_REGION
        selectedCategory = null
        selectedTourId = nearbyTours.first().tour.id
    }

    @SuppressLint("MissingPermission")
    fun requestNearbyLocation() {
        isLocatingNearby = true
        nearbyError = null
        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                CancellationTokenSource().token
            )
            .addOnSuccessListener(::applyNearbyLocation)
            .addOnFailureListener {
                isLocatingNearby = false
                nearbyError = "Couldn't get your location. Try again in a moment."
            }
    }

    val nearbyPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            requestNearbyLocation()
        } else {
            isLocatingNearby = false
            nearbyError = "Allow location access to find nearby walks."
        }
    }

    fun selectRegion(region: String) {
        if (region == NEARBY_REGION) {
            nearbyError = null
            val hasPermission = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED ||
                context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                requestNearbyLocation()
            } else {
                nearbyPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                )
            }
            return
        }
        selectedRegion = region
        selectedCategory = null
        selectedTourId = TourCatalog.first { tourRegion(it) == region }.id
        isFullMapOpen = false
        showStopStory = false
    }

    LaunchedEffect(activeTour.id) {
        isFullMapOpen = false
        showStopStory = false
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
        BrandHeader()
        Spacer(Modifier.height(22.dp))

        CitySwitcher(
            selectedRegion = selectedRegion,
            nearbyCount = nearbyTours.size,
            isLocatingNearby = isLocatingNearby,
            onSelect = ::selectRegion
        )
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("All themes") }
            )
            availableCategories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    },
                    label = { Text(category.label) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        if (nearbyError != null) {
            Text(
                text = nearbyError!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        } else if (selectedRegion == NEARBY_REGION) {
            Text(
                text = if (isLocatingNearby) "Finding walks near you…" else "Sorted by distance to each walk's closest stop.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$selectedRegion WALKS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = if (selectedRegion == NEARBY_REGION) {
                        "${regionTours.size} nearby ${if (regionTours.size == 1) "walk" else "walks"}"
                    } else {
                        "${regionTours.size} ${if (regionTours.size == 1) "walk" else "walks"}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                OutlinedButton(
                    onClick = { showTourMenu = true },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Choose walk")
                }
                DropdownMenu(
                    expanded = showTourMenu,
                    onDismissRequest = { showTourMenu = false }
                ) {
                    regionTours.forEach { catalogTour ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(catalogTour.title, fontWeight = FontWeight.SemiBold)
                                    val distanceText = nearbyTours
                                        .firstOrNull { it.tour.id == catalogTour.id }
                                        ?.distanceMeters
                                        ?.let(::formatDistance)
                                    Text(
                                        listOfNotNull(
                                            catalogTour.category.label,
                                            distanceText,
                                            "${catalogTour.stops.size} stops",
                                            catalogTour.durationLabel
                                        ).joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                selectedTourId = catalogTour.id
                                showTourMenu = false
                            }
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        Text(
            text = activeTour.areaLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = activeTour.category.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = activeTour.title,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 42.sp,
                lineHeight = 44.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = activeTour.introduction,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp
        )
        activeTour.contentWarning?.let { warning ->
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF0E1D8),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "CONTENT NOTE · $warning",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF713F32),
                    lineHeight = 18.sp
                )
            }
        }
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
                onExpandMap = {
                    selectedMapStopId = expandedStopId ?: nextStopId ?: tourStops.first().id
                    isFullMapOpen = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
            )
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
        overviewNarrationResource?.let { resource ->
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
            onClick = {
                selectedMapStopId = nextStopId ?: tourStops.first().id
                isFullMapOpen = true
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        ) {
            Text(
                text = if (nextStopId == null) "Review the route" else "Start walking",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            text = "MANUAL WALK · LOCATION FOLLOW IS AVAILABLE ON THE MAP",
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
                hasNarration = stopNarrationResources[stop.id] != null,
                isPlaying = activeNarrationId == "stop_${stop.id}" && narrationIsPlaying,
                isPaused = activeNarrationId == "stop_${stop.id}" && !narrationIsPlaying,
                onToggle = {
                    expandedStopId = if (expandedStopId == stop.id) null else stop.id
                },
                onOpenMaps = { uriHandler.openUri(googleMapsUrl(stop)) },
                onNarrate = {
                    stopNarrationResources[stop.id]?.let { toggleNarration("stop_${stop.id}", it) }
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
            onDismissRequest = {
                isFullMapOpen = false
                showStopStory = false
            },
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
                        TextButton(
                            onClick = {
                                isFullMapOpen = false
                                showStopStory = false
                            }
                        ) {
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
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { showStopStory = true }) {
                                Text("More about this stop")
                            }
                            TextButton(onClick = { uriHandler.openUri(googleMapsUrl(selectedMapStop)) }) {
                                Text("Google Maps")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            stopNarrationResources[selectedMapStop.id]?.let { resource ->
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
                if (showStopStory && isFullMapOpen) {
                    Dialog(onDismissRequest = { showStopStory = false }) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(24.dp)
                            ) {
                                Text(
                                    text = "ABOUT THIS STOP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = selectedMapStop.name,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Serif),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = selectedMapStop.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = selectedMapStop.story,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 24.sp
                                )
                                selectedMapStop.additionalInfo?.let { info ->
                                    Spacer(Modifier.height(16.dp))
                                    Text(
                                        text = "INTERESTING FACT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = info,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 24.sp
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(
                                        onClick = {
                                            uriHandler.openUri(googleMapsUrl(selectedMapStop))
                                        }
                                    ) {
                                        Text("Open in Google Maps")
                                    }
                                    TextButton(onClick = { showStopStory = false }) {
                                        Text("Close")
                                    }
                                }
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
    }
}

@Composable
private fun CitySwitcher(
    selectedRegion: String,
    nearbyCount: Int,
    isLocatingNearby: Boolean,
    onSelect: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFE9E6DC),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(4.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("LONDON", "EDINBURGH", NEARBY_REGION).forEach { region ->
                val isSelected = region == selectedRegion
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .selectable(
                            selected = isSelected,
                            onClick = { onSelect(region) },
                            role = Role.RadioButton
                        ),
                    color = if (isSelected) Color(0xFFFFFEFA) else Color.Transparent,
                    shape = RoundedCornerShape(6.dp),
                    shadowElevation = if (isSelected) 1.dp else 0.dp
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = region,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = when (region) {
                                NEARBY_REGION -> when {
                                    isLocatingNearby -> "Locating…"
                                    nearbyCount > 0 -> "$nearbyCount found"
                                    else -> "Find closest"
                                }
                                else -> "${TourCatalog.count { tourRegion(it) == region }} routes"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun tourRegion(tour: TourDefinition): String =
    if (tour.areaLabel.startsWith("EDINBURGH", ignoreCase = true)) "EDINBURGH" else "LONDON"

private fun android.content.Context.resolveTourAudioResource(tourId: String, clipId: String): Int? {
    val resourceName = "tour_${tourId.replace('-', '_')}_$clipId"
    return resources.getIdentifier(resourceName, "raw", packageName).takeIf { it != 0 }
}

private fun formatDistance(meters: Float): String = when {
    meters < 1000f -> "${meters.toInt()} m away"
    else -> String.format(java.util.Locale.getDefault(), "%.1f km away", meters / 1000f)
}

private fun googleMapsUrl(stop: TourStop): String =
    "https://www.google.com/maps/search/?api=1&query=${stop.latitude},${stop.longitude}"

private const val NEARBY_REGION = "NEARBY"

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
    hasNarration: Boolean,
    isPlaying: Boolean,
    isPaused: Boolean,
    onToggle: () -> Unit,
    onOpenMaps: () -> Unit,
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
                stop.additionalInfo?.let { info ->
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "INTERESTING FACT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(info, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 21.sp)
                }
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = onOpenMaps) {
                    Text("Open in Google Maps")
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hasNarration) {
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