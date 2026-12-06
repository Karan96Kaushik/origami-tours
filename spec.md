# Geofenced Audio Walk App: Kotlin Structure

A small native Android app that plays an audio clip automatically when you walk into a stop's radius. Android's geofencing does the location watching, so battery use stays low and you need no server.

## 1. Overview

The app has four parts:

1. A list of stops, each with a name, latitude, longitude, radius and an audio file.
2. A function that registers all stops as geofences with the GeofencingClient.
3. A BroadcastReceiver that Android wakes when you enter a geofence.
4. A foreground service that plays the matching audio clip, so playback survives the screen being off.

## 2. Setup

In build.gradle, add the Play Services location library: `com.google.android.gms:play-services-location`.

In AndroidManifest.xml, declare these permissions: ACCESS_FINE_LOCATION, ACCESS_BACKGROUND_LOCATION, FOREGROUND_SERVICE, FOREGROUND_SERVICE_MEDIA_PLAYBACK and POST_NOTIFICATIONS. Also declare the receiver and the service.

At runtime, ask for fine location first, then background location as a separate second request. Android 11 and later requires them to be requested separately, and the background one sends the user to Settings to choose Allow all the time.

## 3. The stops list

```kotlin
data class Stop(
    val id: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val radiusMeters: Float,
    val audioRes: Int // R.raw.stop_1 and so on
)

val stops = listOf(
    Stop("1", "St Bartholomew's Hospital", 51.5174, -0.1003, 40f, R.raw.stop_1),
    Stop("2", "Smithfield", 51.5186, -0.1020, 40f, R.raw.stop_2)
    // add the rest of your route here
)
```

The coordinates above are placeholders. Take the real ones from the walk you choose, for example the City of London spooky walk, and put your audio files in res/raw.

## 4. Registering the geofences

```kotlin
fun registerGeofences(context: Context) {
    val client = LocationServices.getGeofencingClient(context)

    val geofences = stops.map { stop ->
        Geofence.Builder()
            .setRequestId(stop.id)
            .setCircularRegion(stop.lat, stop.lng, stop.radiusMeters)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
            .build()
    }

    val request = GeofencingRequest.Builder()
        .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
        .addGeofences(geofences)
        .build()

    val intent = Intent(context, GeofenceReceiver::class.java)
    val pending = PendingIntent.getBroadcast(
        context, 0, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
    )

    client.addGeofences(request, pending)
}
```

The PendingIntent must be mutable, because Play Services adds the geofence event data to it.

## 5. The receiver

```kotlin
class GeofenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return
        if (event.geofenceTransition != Geofence.GEOFENCE_TRANSITION_ENTER) return

        event.triggeringGeofences?.forEach { fence ->
            val svc = Intent(context, AudioService::class.java)
                .putExtra("stopId", fence.requestId)
            ContextCompat.startForegroundService(context, svc)
        }
    }
}
```

## 6. The audio service

```kotlin
class AudioService : Service() {
    private var player: MediaPlayer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val stop = stops.first { it.id == intent?.getStringExtra("stopId") }

        startForeground(1, buildNotification(stop.name),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)

        player?.release()
        player = MediaPlayer.create(this, stop.audioRes).apply {
            setOnCompletionListener { stopSelf() }
            start()
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() { player?.release(); super.onDestroy() }
}
```

buildNotification is a normal notification builder with a notification channel. It shows the stop name while the clip plays.

## 7. Gotchas worth knowing

- Geofence accuracy is typically around 100 metres in dense areas, and entry can be delayed by up to a couple of minutes to save battery. For a walking tour, use radii of 50 to 100 metres rather than tiny ones.
- In the dense City of London, GPS can drift between tall buildings, so test the route on foot before relying on it.
- Geofences are cleared on reboot, so re-register them on BOOT_COMPLETED if you want them to persist.
- Some manufacturers, such as Xiaomi, Samsung and OnePlus, aggressively kill background work. Set the app's battery usage to Unrestricted if triggers go missing.
- There is a limit of 100 active geofences per app, which is far more than a walk needs.
- To stop clips replaying when you wander back, keep a set of played stop ids and skip any already played.

## 8. Suggested next steps

1. Create the project and add the stops for one short route.
2. Record or generate the audio, for example with text-to-speech, and drop the files in res/raw.
3. Wire up the permission flow and call registerGeofences.
4. Walk the route with the app installed and tune the radii.
