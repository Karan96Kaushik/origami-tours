package com.example.stopwatch.model

import com.example.stopwatch.R

val RipperWalk = TourDefinition(
    id = "ripper-walk",
    title = "The Ripper Walk",
    areaLabel = "WHITECHAPEL & SPITALFIELDS",
    introduction = "An East End route through the streets and landmarks of Whitechapel.",
    durationLabel = "3 hrs",
    walkingAdvice = "Daylight",
    routeSummary = "The mapped route starts at Spitalfields Market; the written guide uses Liverpool Street station as the start and return point.",
    sourceNotes = "Check current access and street conditions before setting out. Geofence-triggered narration is not yet connected.",
    sourceLinks = listOf(
        TourSourceLink("London for Free", "https://www.londonforfree.net/walks/ripper-walk/"),
        TourSourceLink("MapChannels", "https://data.mapchannels.com/mc4/tourmap102.htm?feed=1095/ripper_walk_1095.kml&paninfo=1")
    ),
    overviewNarrationResource = R.raw.ripper_overview,
    stops = listOf(
        TourStop(
            id = "01",
            name = "Spitalfields Market",
            detail = "Route start · Market entrance",
            story = "The mapped walk begins at Spitalfields Market and heads east toward Whitechapel. The written guide uses Liverpool Street station as the practical start and finish point.",
            latitude = 51.519700,
            longitude = -0.074460,
            narrationResource = R.raw.ripper_stop_01
        ),
        TourStop(
            id = "02",
            name = "Mary Jane Kelly",
            detail = "Whitechapel · nearby historical site",
            story = "This waypoint marks the area associated with Mary Jane Kelly, the last of the five canonical victims. The original location was in Miller's Court, which no longer survives.",
            latitude = 51.517503,
            longitude = -0.073814,
            narrationResource = R.raw.ripper_stop_02
        ),
        TourStop(
            id = "03",
            name = "Goulston Street",
            detail = "The apron fragment site",
            story = "A fragment of Catherine Eddowes's apron was found in a doorway here after the Mitre Square murder. The associated message and its handling remain part of the case's disputed history.",
            latitude = 51.516381,
            longitude = -0.074952,
            narrationResource = R.raw.ripper_stop_03
        ),
        TourStop(
            id = "04",
            name = "Mitre Square",
            detail = "Catherine Eddowes waypoint",
            story = "Catherine Eddowes was killed in Mitre Square on 30 September 1888. The square is one of the better-known surviving locations on the route.",
            latitude = 51.513917,
            longitude = -0.078170,
            narrationResource = R.raw.ripper_stop_04
        ),
        TourStop(
            id = "05",
            name = "Hoop and Grapes",
            detail = "Aldgate High Street",
            story = "This timber-framed pub dates to the seventeenth century and survived the Great Fire of London. It offers a change of focus from the case toward the older built fabric of the area.",
            latitude = 51.514191,
            longitude = -0.074555,
            narrationResource = R.raw.ripper_stop_05
        ),
        TourStop(
            id = "06",
            name = "Whitechapel Bell Foundry",
            detail = "Whitechapel Road",
            story = "The bell foundry was established in 1570 and closed in 2017. Its history includes casting the Liberty Bell and Big Ben's Great Bell.",
            latitude = 51.517002,
            longitude = -0.066959,
            narrationResource = R.raw.ripper_stop_06
        ),
        TourStop(
            id = "07",
            name = "Royal London Hospital",
            detail = "Whitechapel Road",
            story = "The hospital has occupied this site since 1757. The route passes its main entrance before turning back through streets associated with the case.",
            latitude = 51.518845,
            longitude = -0.060039,
            narrationResource = R.raw.ripper_stop_07
        ),
        TourStop(
            id = "08",
            name = "Mary Ann Nichols",
            detail = "Durward Street area",
            story = "Mary Ann Nichols was found near Durward Street on 31 August 1888. The exact historic street layout has changed, so treat this as an area waypoint rather than a preserved scene.",
            latitude = 51.519505,
            longitude = -0.061541,
            narrationResource = R.raw.ripper_stop_08
        ),
        TourStop(
            id = "09",
            name = "Annie Chapman",
            detail = "Hanbury Street",
            story = "Annie Chapman was found in a yard behind 29 Hanbury Street on 8 September 1888. The original buildings and yard do not remain in their historic form.",
            latitude = 51.520226,
            longitude = -0.071990,
            narrationResource = R.raw.ripper_stop_09
        ),
        TourStop(
            id = "10",
            name = "Fournier Street",
            detail = "Eighteenth-century streetscape",
            story = "Fournier Street is known for its surviving eighteenth-century houses. Look for the architectural details that distinguish this stretch from the newer surrounding streets.",
            latitude = 51.519305,
            longitude = -0.071948,
            narrationResource = R.raw.ripper_stop_10
        ),
        TourStop(
            id = "11",
            name = "Ten Bells",
            detail = "Route finish · Commercial Street",
            story = "The Ten Bells has stood in the neighbourhood since the eighteenth century and is closely associated with the Ripper story. From here, continue toward Brushfield Street and Bishopsgate for Liverpool Street station.",
            latitude = 51.519339,
            longitude = -0.074362,
            narrationResource = R.raw.ripper_stop_11
        )
    ),
    route = listOf(
        TourCoordinate(-0.074460, 51.519700),
        TourCoordinate(-0.073814, 51.517503),
        TourCoordinate(-0.073299, 51.516868),
        TourCoordinate(-0.075166, 51.516621),
        TourCoordinate(-0.074952, 51.516381),
        TourCoordinate(-0.076776, 51.515266),
        TourCoordinate(-0.077248, 51.515333),
        TourCoordinate(-0.077902, 51.514879),
        TourCoordinate(-0.077387, 51.514438),
        TourCoordinate(-0.078170, 51.513917),
        TourCoordinate(-0.078321, 51.513750),
        TourCoordinate(-0.077387, 51.513343),
        TourCoordinate(-0.076733, 51.514291),
        TourCoordinate(-0.074812, 51.514865),
        TourCoordinate(-0.073514, 51.514698),
        TourCoordinate(-0.067055, 51.517316),
        TourCoordinate(-0.066959, 51.517002),
        TourCoordinate(-0.060039, 51.518845),
        TourCoordinate(-0.061541, 51.519505),
        TourCoordinate(-0.063021, 51.519051),
        TourCoordinate(-0.063493, 51.519586),
        TourCoordinate(-0.070499, 51.517362),
        TourCoordinate(-0.071990, 51.520226),
        TourCoordinate(-0.071948, 51.519305),
        TourCoordinate(-0.074460, 51.519700)
    )
)

val TourCatalog: List<TourDefinition> = listOf(
    RipperWalk,
    LondonCityWalk,
    LondonLegalWalk,
    LondonBridgesWalk,
    GreenwichNauticalWalk,
    EdinburghOldTownWalk,
    EdinburghNewTownWalk,
    EdinburghWaterOfLeithWalk,
    EdinburghLeithHarbourWalk,
    EdinburghUndergroundWalk,
    EdinburghGothicGraveyardsWalk,
    EdinburghBurkeHareWalk,
    EdinburghDeaconBrodieWalk,
    EdinburghWritersWalk,
    EdinburghEnlightenmentWalk,
    EdinburghArthursSeatWalk,
    EdinburghWomenWalk,
    EdinburghMaryQueenWalk,
    EdinburghCramondForthWalk
    EdinburghUndergroundWalk,
    EdinburghGothicGraveyardsWalk,
    EdinburghBurkeHareWalk,
    EdinburghDeaconBrodieWalk,
    EdinburghWritersWalk,
    EdinburghEnlightenmentWalk,
    EdinburghArthursSeatWalk,
    EdinburghWomenWalk,
    EdinburghMaryQueenWalk,
    EdinburghCramondForthWalk
)