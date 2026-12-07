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

val EdinburghWaterOfLeithWalk = TourDefinition(
    id = "edinburgh-water-of-leith",
    title = "Dean Village & Water of Leith",
    areaLabel = "EDINBURGH · WATER OF LEITH",
    introduction = "Follow a peaceful river section past old mills, a neoclassical well and Stockbridge.",
    durationLabel = "1-2 hrs",
    walkingAdvice = "Check path closures",
    routeSummary = "A central section from Dean Village downstream via St Bernard's Well and Stockbridge to the Shore in Leith.",
    sourceNotes = "This is a landmark-based section of the 13-mile Water of Leith Walkway, not the whole route. The Trust currently reports bridge closures and diversions; verify conditions and follow signed diversions before walking.",
    sourceLinks = listOf(
        TourSourceLink("Edinburgh: Water of Leith", "https://edinburgh.org/blog/discover-the-water-of-leith-walkway/"),
        TourSourceLink("Water of Leith Conservation Trust", "https://www.waterofleith.org.uk/walkway/"),
        TourSourceLink("Edinburgh World Heritage: Dean Village", "https://ewh.org.uk/world-heritage-sites/dean-village/"),
        TourSourceLink("OSM attribution", "https://www.openstreetmap.org/copyright")
    ),
    stops = listOf(
        TourStop(
            id = "01",
            name = "Dean Village",
            detail = "Former milling community · route start",
            story = "Dean Village grew as a milling settlement beside the Water of Leith. Its surviving buildings preserve traces of Edinburgh's industrial past, including the mills that used the river's power.",
            latitude = 55.9522594,
            longitude = -3.2182207
        ),
        TourStop(
            id = "02",
            name = "St Bernard's Well",
            detail = "Neoclassical riverside well",
            story = "A natural spring here became a destination for people seeking its waters. Alexander Nasmyth designed the domed neoclassical structure in the late eighteenth century.",
            latitude = 55.9552770,
            longitude = -3.2114797
        ),
        TourStop(
            id = "03",
            name = "Stockbridge",
            detail = "Historic neighbourhood by the river",
            story = "Stockbridge developed around a crossing of the Water of Leith. Its streets connect the riverside path with one of Edinburgh's established neighbourhoods.",
            latitude = 55.9579716,
            longitude = -3.2093404
        ),
        TourStop(
            id = "04",
            name = "The Shore, Leith",
            detail = "River outflow · route finish",
            story = "The Water of Leith reaches the Firth of Forth at Leith. The Shore reflects the area's long relationship with river traffic, docks and the port.",
            latitude = 55.9765685,
            longitude = -3.1692253
        )
    ),
    route = listOf(
        TourCoordinate(-3.2182207, 55.9522594),
        TourCoordinate(-3.2114797, 55.9552770),
        TourCoordinate(-3.2093404, 55.9579716),
        TourCoordinate(-3.1692253, 55.9765685)
    )
)

val EdinburghLeithHarbourWalk = TourDefinition(
    id = "edinburgh-leith-harbour",
    title = "Leith: Harbour & Maritime History",
    areaLabel = "EDINBURGH · LEITH",
    introduction = "Explore the old port, maritime institutions and the waterfront at the mouth of the Water of Leith.",
    durationLabel = "1-2 hrs",
    walkingAdvice = "Check venue access",
    routeSummary = "A compact one-way waterfront walk from The Shore through Trinity House and Leith's harbour crossings to Ocean Drive.",
    sourceNotes = "This is a suggested landmark loop, not a waymarked route. Britannia and Trinity House have their own opening arrangements; confirm access before visiting.",
    sourceLinks = listOf(
        TourSourceLink("Edinburgh: Leith", "https://edinburgh.org/neighbourhoods/leith/"),
        TourSourceLink("Edinburgh: Leith historic highlights", "https://edinburgh.org/neighbourhoods/leith/things-to-do-in-leith/"),
        TourSourceLink("Royal Yacht Britannia", "https://www.royalyachtbritannia.co.uk/"),
        TourSourceLink("OSM attribution", "https://www.openstreetmap.org/copyright")
    ),
    stops = listOf(
        TourStop(
            id = "01",
            name = "The Shore",
            detail = "Historic harbour district · route start",
            story = "Leith's harbour has served as Edinburgh's port for centuries. The Shore grew around the working waterfront and remains a visible meeting point of river and maritime history.",
            latitude = 55.9765685,
            longitude = -3.1692253
        ),
        TourStop(
            id = "02",
            name = "Trinity House",
            detail = "Kirkgate · Mariners and Shipmasters",
            story = "This Georgian building was associated with the Incorporation of Mariners and Shipmasters. Its collections interpret the navigation, ships and working lives connected with Leith's port.",
            latitude = 55.9721884,
            longitude = -3.1713454
        ),
        TourStop(
            id = "03",
            name = "St Mary's Star of the Sea",
            detail = "Constitution Street",
            story = "The church is a longstanding landmark in Leith's historic street pattern, close to the old port and the route between Kirkgate and the waterfront.",
            latitude = 55.9731467,
            longitude = -3.1689304
        ),
        TourStop(
            id = "04",
            name = "Victoria Swing Bridge",
            detail = "Water of Leith harbour crossing",
            story = "The swing bridge marks the transition between the river channel and Leith's harbour basin. It remains part of the working waterfront's network of crossings.",
            latitude = 55.9787822,
            longitude = -3.1699290
        ),
        TourStop(
            id = "05",
            name = "Port of Leith Distillery",
            detail = "Whisky Quay · modern waterfront industry",
            story = "The vertical distillery is a contemporary addition to Leith's maritime waterfront, carrying the area's long history of trade and production into a new industry.",
            latitude = 55.9827018,
            longitude = -3.1754809
        ),
        TourStop(
            id = "06",
            name = "Royal Yacht Britannia",
            detail = "Ocean Drive · route finish",
            story = "HMY Britannia served as the Royal Family's yacht from 1953 to 1997 and is now permanently berthed in Leith. The ship travelled more than one million nautical miles during its service.",
            latitude = 55.9821463,
            longitude = -3.1773092
        )
    ),
    route = listOf(
        TourCoordinate(-3.1692253, 55.9765685),
        TourCoordinate(-3.1713454, 55.9721884),
        TourCoordinate(-3.1689304, 55.9731467),
        TourCoordinate(-3.1699290, 55.9787822),
        TourCoordinate(-3.1754809, 55.9827018),
        TourCoordinate(-3.1773092, 55.9821463)
    )
)