# Adding walking tours

Each walk is a `TourDefinition` in a city-specific source file under `app/src/main/java/com/example/stopwatch/model/` (for example `LondonTours.kt` or `EdinburghTours.kt`). Register it in `TourCatalog.kt`. The screen, interactive map, stop navigation, and optional audio controls are shared; a new walk only needs its own metadata and data.

## Tour data

Add a `TourDefinition` with:

- A unique stable `id`, title, area label, introduction, duration, and walking advice.
- Source notes and links so route provenance stays visible in the app.
- Ordered `TourStop` entries with unique IDs, concise names, details, story text, and latitude/longitude.
- An ordered `route` polyline made from `TourCoordinate(longitude, latitude)` values. KML coordinates use longitude first too.
- Optional `narrationResource` on a stop and `overviewNarrationResource` on the tour. Leave them `null` when narration is not available.

Example waypoint:

```kotlin
TourStop(
    id = "01",
    name = "Riverside Gate",
    detail = "Route start",
    story = "A short original narration for this stop.",
    latitude = 51.5000,
    longitude = -0.1200
)
```

Append the new definition to `TourCatalog`. When the catalog contains more than one walk, the app displays a walk selector automatically. Keep stop IDs unique within each tour and route coordinates ordered as the actual walk proceeds. If a source does not provide a GPX/KML track, mark the map line as indicative in `sourceNotes` rather than implying it is street-level navigation.

## Narration

Narration MP3 files belong in `app/src/main/res/raw` and filenames must use lowercase letters, digits, and underscores. Add each resource reference to the corresponding stop or tour. The current Polly generator is specific to the Ripper Walk; add the new tour's approved narration text and stable clip IDs to `scripts/generate_tour_audio.mjs` before generating its clips.

Use details you have permission to reuse. Prefer original, concise summaries and keep source attribution with the tour data.
