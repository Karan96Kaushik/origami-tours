package com.example.stopwatch.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

data class TourMapStop(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double
)

data class TourMapCoordinate(val longitude: Double, val latitude: Double)

@Composable
fun TourMap(
    stops: List<TourMapStop>,
    routePoints: List<TourMapCoordinate>,
    onStopSelected: (String) -> Unit,
    focusedStopId: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasLocationPermission by remember {
        mutableStateOf(context.hasLocationPermission())
    }
    var isFollowing by rememberSaveable { mutableStateOf(false) }
    val latestOnStopSelected by rememberUpdatedState(onStopSelected)
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        isFollowing = granted
    }

    val mapView = remember(context) {
        val versionName = context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName ?: "unknown"
        Configuration.getInstance().userAgentValue =
            "Origami/$versionName (${context.packageName})"
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(14.5)
            controller.setCenter(GeoPoint(51.5170, -0.0695))

            val route = Polyline().apply {
                setPoints(routePoints.map { GeoPoint(it.latitude, it.longitude) })
                outlinePaint.color = android.graphics.Color.rgb(229, 107, 74)
                outlinePaint.strokeWidth = 9f
                outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
            }
            overlays.add(route)
            stops.forEach { stop ->
                overlays.add(
                    Marker(this).apply {
                        position = GeoPoint(stop.latitude, stop.longitude)
                        title = "${stop.id} · ${stop.name}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { marker, _ ->
                            latestOnStopSelected(stop.id)
                            marker.showInfoWindow()
                            true
                        }
                    }
                )
            }
        }
    }
    val locationOverlay = remember(mapView) {
        MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
    }

    LaunchedEffect(mapView) {
        mapView.fitRoute(routePoints)
    }

    LaunchedEffect(mapView, focusedStopId) {
        val stop = stops.firstOrNull { it.id == focusedStopId } ?: return@LaunchedEffect
        mapView.post {
            mapView.controller.animateTo(GeoPoint(stop.latitude, stop.longitude))
        }
    }

    DisposableEffect(mapView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            locationOverlay.disableFollowLocation()
            locationOverlay.disableMyLocation()
            mapView.onPause()
            mapView.onDetach()
        }
    }

    DisposableEffect(mapView, hasLocationPermission, isFollowing) {
        if (hasLocationPermission && isFollowing) {
            mapView.overlays.add(locationOverlay)
            locationOverlay.enableMyLocation()
            locationOverlay.enableFollowLocation()
        } else {
            locationOverlay.disableFollowLocation()
            locationOverlay.disableMyLocation()
            mapView.overlays.remove(locationOverlay)
        }
        mapView.invalidate()
        onDispose {
            locationOverlay.disableFollowLocation()
            locationOverlay.disableMyLocation()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 300.dp)
    ) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 1.dp)
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            color = Color.White.copy(alpha = 0.94f),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text(
                text = "© OpenStreetMap contributors",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF33443D),
                modifier = Modifier
                    .clickable { uriHandler.openUri("https://www.openstreetmap.org/copyright") }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            color = Color.White.copy(alpha = 0.94f),
            shape = RoundedCornerShape(4.dp)
        ) {
            TextButton(onClick = { mapView.fitRoute(routePoints) }) {
                Text("Fit route", color = Color(0xFF173B35))
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            Button(
                onClick = {
                    if (hasLocationPermission) {
                        isFollowing = !isFollowing
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(5.dp)
            ) {
                Text(if (isFollowing) "Stop following" else "Follow me")
            }
            if (!hasLocationPermission && !isFollowing) {
                Surface(
                    color = Color.White.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "Location starts only when tapped",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF33443D),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

private fun MapView.fitRoute(routePoints: List<TourMapCoordinate>) {
    if (routePoints.isEmpty()) return
    val bounds = BoundingBox(
        routePoints.maxOf { it.latitude },
        routePoints.maxOf { it.longitude },
        routePoints.minOf { it.latitude },
        routePoints.minOf { it.longitude }
    )
    post { zoomToBoundingBox(bounds, true, 48) }
}

private fun Context.hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED