package com.example.stopwatch.model

val EdinburghOldTownWalk = TourDefinition(
    id = "edinburgh-old-town",
    title = "Old Town: Castle to Palace",
    areaLabel = "EDINBURGH · OLD TOWN",
    introduction = "Follow the medieval ridge from the Castle through closes, kirkyards and the Royal Mile to Holyrood.",
    durationLabel = "2-3 hrs",
    walkingAdvice = "Hills + cobbles",
    routeSummary = "A suggested west-to-east sequence from Edinburgh Castle to the Palace of Holyroodhouse, with a southern loop through Grassmarket and Greyfriars.",
    sourceNotes = "The map line joins landmark coordinates and is indicative, not turn-by-turn pedestrian routing. Check access, opening times and street conditions before setting out.",
    sourceLinks = listOf(
        TourSourceLink("Edinburgh: Royal Mile", "https://edinburgh.org/neighbourhoods/royal-mile/"),
        TourSourceLink("UNESCO: Old and New Towns", "https://whc.unesco.org/en/list/728/"),
        TourSourceLink("OSM attribution", "https://www.openstreetmap.org/copyright")
    ),
    stops = listOf(
        TourStop(
            id = "01",
            name = "Edinburgh Castle",
            detail = "Castlehill · route start",
            story = "The Castle occupies a volcanic rock at the western end of the Old Town ridge. UNESCO describes the medieval Old Town as stretching from this fortress toward Holyrood Palace.",
            latitude = 55.9486914,
            longitude = -3.2004318
        ),
        TourStop(
            id = "02",
            name = "Grassmarket",
            detail = "Historic marketplace below the Castle",
            story = "Set beneath the Castle rock, Grassmarket is one of the Old Town's historic market spaces. Its position below the ridge makes a striking change of level from the Castle esplanade.",
            latitude = 55.9474898,
            longitude = -3.1962363
        ),
        TourStop(
            id = "03",
            name = "Greyfriars Kirkyard",
            detail = "Kirkyard and historic burial ground",
            story = "Greyfriars Kirkyard sits south of the High Street. The surrounding Old Town retains a dense pattern of narrow closes and courts branching away from its main ridge street.",
            latitude = 55.9468282,
            longitude = -3.1928949
        ),
        TourStop(
            id = "04",
            name = "St Giles' Cathedral",
            detail = "High Street · historic civic centre",
            story = "St Giles' stands on the High Street, the principal spine of the Old Town. The cathedral is among the important historic public buildings within the World Heritage area.",
            latitude = 55.9494838,
            longitude = -3.1908740
        ),
        TourStop(
            id = "05",
            name = "John Knox House",
            detail = "High Street · sixteenth-century house",
            story = "This historic house stands on the Canongate stretch of the High Street. It offers a close look at the tall, narrow building plots characteristic of the Old Town.",
            latitude = 55.9506494,
            longitude = -3.1850976
        ),
        TourStop(
            id = "06",
            name = "Canongate Kirk",
            detail = "Canongate · parish church",
            story = "Canongate developed as a burgh associated with Holyrood Abbey. Its separate history is visible in the street's older civic and religious buildings.",
            latitude = 55.9518201,
            longitude = -3.1796423
        ),
        TourStop(
            id = "07",
            name = "Palace of Holyroodhouse",
            detail = "Canongate · route finish",
            story = "The Palace marks the eastern end of the Old Town ridge. Together with Edinburgh Castle at the western end, it frames the long historic route along the Royal Mile.",
            latitude = 55.9526948,
            longitude = -3.1716130
        )
    ),
    route = listOf(
        TourCoordinate(-3.2004318, 55.9486914),
        TourCoordinate(-3.1962363, 55.9474898),
        TourCoordinate(-3.1928949, 55.9468282),
        TourCoordinate(-3.1908740, 55.9494838),
        TourCoordinate(-3.1850976, 55.9506494),
        TourCoordinate(-3.1796423, 55.9518201),
        TourCoordinate(-3.1716130, 55.9526948)
    )
)

val EdinburghNewTownWalk = TourDefinition(
    id = "edinburgh-new-town",
    title = "New Town & Calton Hill",
    areaLabel = "EDINBURGH · NEW TOWN",
    introduction = "Explore Georgian squares, public gardens and the monuments above the city centre.",
    durationLabel = "2-3 hrs",
    walkingAdvice = "Hill climb",
    routeSummary = "A suggested city-centre loop from Princes Street Gardens through New Town squares and up to the Calton Hill monuments.",
    sourceNotes = "The map line joins landmark coordinates and is indicative, not turn-by-turn pedestrian routing. The Georgian House currently notes conservation-related closure; check opening status and access before visiting.",
    sourceLinks = listOf(
        TourSourceLink("Edinburgh: New Town", "https://edinburgh.org/neighbourhoods/new-town/"),
        TourSourceLink("National Trust for Scotland: Georgian House", "https://www.nts.org.uk/visit/places/georgian-house"),
        TourSourceLink("UNESCO: Old and New Towns", "https://whc.unesco.org/en/list/728/"),
        TourSourceLink("OSM attribution", "https://www.openstreetmap.org/copyright")
    ),
    stops = listOf(
        TourStop(
            id = "01",
            name = "Princes Street Gardens",
            detail = "Public gardens below the Castle",
            story = "The gardens occupy the valley between the Old and New Towns. Their position below the Castle gives one of the city's most recognizable views across the historic centre.",
            latitude = 55.9502500,
            longitude = -3.1994946
        ),
        TourStop(
            id = "02",
            name = "Scott Monument",
            detail = "Princes Street · literary monument",
            story = "This Gothic monument commemorates Scottish writer Sir Walter Scott and rises beside Princes Street Gardens, creating a prominent point on the New Town edge.",
            latitude = 55.9523603,
            longitude = -3.1932563
        ),
        TourStop(
            id = "03",
            name = "Scottish National Portrait Gallery",
            detail = "Queen Street · art and Scottish history",
            story = "The gallery's portraits offer a visual route through people who shaped Scotland's history and culture. The building stands on the northern side of New Town.",
            latitude = 55.9554798,
            longitude = -3.1936020
        ),
        TourStop(
            id = "04",
            name = "St Andrew Square",
            detail = "Georgian square · New Town",
            story = "St Andrew Square is one of the planned squares in the Georgian New Town. The New Town's ordered streets and squares contrast with the Old Town's organic medieval layout.",
            latitude = 55.9544585,
            longitude = -3.1943535
        ),
        TourStop(
            id = "05",
            name = "Calton Hill",
            detail = "City panorama and historic monuments",
            story = "Calton Hill brings together monuments and observatory buildings above the city. The climb rewards a broad view over the New Town, Old Town and Firth of Forth direction.",
            latitude = 55.9552543,
            longitude = -3.1827977
        ),
        TourStop(
            id = "06",
            name = "National Monument of Scotland",
            detail = "Calton Hill · unfinished monument",
            story = "The National Monument is one of the defining structures on Calton Hill. Its unfinished classical form is part of the distinctive skyline of Edinburgh.",
            latitude = 55.9547486,
            longitude = -3.1818764
        ),
        TourStop(
            id = "07",
            name = "Nelson Monument",
            detail = "Calton Hill · naval memorial",
            story = "The tower commemorates Admiral Horatio Nelson and stands among Calton Hill's collection of historic monuments and observatory buildings.",
            latitude = 55.9543570,
            longitude = -3.1825790
        ),
        TourStop(
            id = "08",
            name = "Charlotte Square",
            detail = "West end of the New Town",
            story = "Charlotte Square is a planned Georgian ensemble. The New Town developed from the late eighteenth century as a major example of formal neoclassical urban planning.",
            latitude = 55.9524068,
            longitude = -3.2073074
        ),
        TourStop(
            id = "09",
            name = "The Georgian House",
            detail = "Charlotte Square · Robert Adam design",
            story = "Designed by Robert Adam, this townhouse interprets the lives of a wealthy family and their servants in late eighteenth- and early nineteenth-century Edinburgh.",
            latitude = 55.9524878,
            longitude = -3.2082145
        )
    ),
    route = listOf(
        TourCoordinate(-3.1994946, 55.9502500),
        TourCoordinate(-3.1932563, 55.9523603),
        TourCoordinate(-3.1936020, 55.9554798),
        TourCoordinate(-3.1943535, 55.9544585),
        TourCoordinate(-3.1827977, 55.9552543),
        TourCoordinate(-3.1818764, 55.9547486),
        TourCoordinate(-3.1825790, 55.9543570),
        TourCoordinate(-3.2073074, 55.9524068),
        TourCoordinate(-3.2082145, 55.9524878)
    )
)