# Adding walking tours

Each walk is a `TourDefinition` in a city-specific source file under `app/src/main/java/com/example/stopwatch/model/` (for example `LondonTours.kt` or `EdinburghTours.kt`). Register it in `TourCatalog.kt`. The screen, interactive map, stop navigation, and optional audio controls are shared; a new walk only needs its own metadata and data.

## Tour data

Add a `TourDefinition` with:

- A unique stable `id`, title, area label, introduction, duration, walking advice, and primary `TourCategory`.
- Source notes and links so route provenance stays visible in the app.
- Ordered `TourStop` entries with unique IDs, concise names, details, story text, and latitude/longitude.
- An ordered `route` polyline made from `TourCoordinate(longitude, latitude)` values. KML coordinates use longitude first too.
- Optional `narrationResource` on a stop and `overviewNarrationResource` on the tour. Leave them `null` when narration is not available.
- An optional `contentWarning` for routes involving violence, crime, graveyards, medical material, or other sensitive themes.

Use the shared `EdinburghPlaces` entries in `EdinburghPlaceLibrary.kt` when a landmark appears in multiple Edinburgh walks. Copy with a route-local stop ID when needed; this keeps coordinates and base facts consistent while allowing route-specific narration.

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

Narration MP3 files belong in `app/src/main/res/raw` and filenames must use lowercase letters, digits, and underscores. The Polly generator reads tour titles, introductions, route notes and stop stories from the Kotlin catalog, then creates one overview and one stop clip for each catalog tour except the Ripper Walk, whose original recordings are preserved. It uses Amy's en-GB generative voice and the `mis-api-full` AWS profile by default; `AWS_PROFILE` and `POLLY_REGION` can override those settings. Run `node scripts/generate_tour_audio.mjs --dry-run` to check the inventory before synthesis, or run it without arguments to generate missing or changed clips. Clip files are hash-checked and unchanged audio is skipped.

Audio resource names are derived from the tour ID and stop ID (for example `tour_edinburgh_old_town_stop_01`). The screen resolves those names automatically; the original Ripper clips continue to use their existing explicit resource references.

Use details you have permission to reuse. Prefer original, concise summaries and keep source attribution with the tour data. Clearly separate documented history from legend, and label map lines as indicative when the source has no pedestrian GPX/KML track.
