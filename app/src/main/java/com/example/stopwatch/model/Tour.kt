package com.example.stopwatch.model

data class TourCoordinate(
    val longitude: Double,
    val latitude: Double
)

data class TourStop(
    val id: String,
    val name: String,
    val detail: String,
    val story: String,
    val latitude: Double,
    val longitude: Double,
    val narrationResource: Int? = null,
    val additionalInfo: String? = null
)

enum class TourCategory(val label: String) {
    HISTORY("History"),
    ARCHITECTURE("Architecture"),
    MARITIME("Maritime"),
    SPOOKY("Spooky"),
    GRAVEYARDS("Graveyards"),
    CRIME("Crime"),
    LITERARY("Literary"),
    SCIENCE("Science"),
    NATURE("Nature"),
    WOMENS_HISTORY("Women's history"),
    ROYAL_HISTORY("Royal history"),
    COASTAL("Coastal")
}

data class TourDefinition(
    val id: String,
    val title: String,
    val areaLabel: String,
    val introduction: String,
    val durationLabel: String,
    val walkingAdvice: String,
    val routeSummary: String,
    val sourceNotes: String,
    val sourceLinks: List<TourSourceLink>,
    val category: TourCategory = TourCategory.HISTORY,
    val contentWarning: String? = null,
    val overviewNarrationResource: Int? = null,
    val stops: List<TourStop>,
    val route: List<TourCoordinate>
) {
    init {
        require(stops.isNotEmpty()) { "A tour must have at least one stop" }
        require(route.size >= 2) { "A tour route must have at least two coordinates" }
        require(stops.map { it.id }.distinct().size == stops.size) { "Tour stop IDs must be unique" }
    }
}

data class TourSourceLink(
    val label: String,
    val url: String
)