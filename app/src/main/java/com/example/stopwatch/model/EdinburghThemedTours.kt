package com.example.stopwatch.model

private fun routeStop(source: TourStop, id: String) = source.copy(id = id)

private fun themedTour(
    id: String,
    title: String,
    category: TourCategory,
    duration: String,
    advice: String,
    introduction: String,
    summary: String,
    notes: String,
    warning: String? = null,
    sources: List<TourSourceLink>,
    stops: List<TourStop>
) = TourDefinition(
    id = id,
    title = title,
    areaLabel = "EDINBURGH · ${category.label.uppercase()}",
    introduction = introduction,
    durationLabel = duration,
    walkingAdvice = advice,
    routeSummary = summary,
    sourceNotes = "$notes The map line connects stop markers approximately; it is not turn-by-turn pedestrian navigation.",
    sourceLinks = sources + TourSourceLink("OSM attribution", "https://www.openstreetmap.org/copyright"),
    category = category,
    contentWarning = warning,
    stops = stops,
    route = stops.map { TourCoordinate(it.longitude, it.latitude) }
)

private val undergroundSources = listOf(
    TourSourceLink("Edinburgh: Royal Mile", "https://edinburgh.org/neighbourhoods/royal-mile/"),
    TourSourceLink("Real Mary King's Close", "https://www.realmarykingsclose.com/"),
    TourSourceLink("Blair Street Vaults", "https://www.mercattours.com/edinburgh-vaults")
)

val EdinburghUndergroundWalk = themedTour(
    id = "edinburgh-underground-haunted",
    title = "Underground & Haunted Edinburgh",
    category = TourCategory.SPOOKY,
    duration = "1.5-2 hrs",
    advice = "Uneven historic lanes",
    introduction = "Explore buried streets, underground chambers and the city's darker stories, separating record from legend.",
    summary = "A compact Old Town route from Castlehill through the closes and vaults to Grassmarket and Greyfriars.",
    notes = "The close and vault attractions are ticketed guided visits; check current opening times. Plague and ghost stories are identified as folklore where records do not confirm them.",
    warning = "Themes include historic executions, witch persecution, plague stories and reported hauntings.",
    sources = undergroundSources,
    stops = listOf(
        routeStop(EdinburghPlaces.witchesWell, "01"),
        routeStop(EdinburghPlaces.maryKingsClose, "02"),
        routeStop(EdinburghPlaces.edinburghVaults, "03"),
        routeStop(EdinburghPlaces.grassmarket, "04"),
        routeStop(EdinburghPlaces.greyfriars, "05")
    )
)

val EdinburghGothicGraveyardsWalk = themedTour(
    id = "edinburgh-gothic-graveyards",
    title = "Gothic Graveyards",
    category = TourCategory.GRAVEYARDS,
    duration = "2 hrs",
    advice = "Respect cemetery access",
    introduction = "Read Edinburgh's history through landscaped Victorian cemeteries, memorials and burial grounds.",
    summary = "A cross-city cemetery route linking Old Calton, St Cuthbert's, Dean and Warriston.",
    notes = "Cemeteries are active heritage sites. Check opening and access notices, stay on paths and respect funerals and visitors.",
    sources = listOf(
        TourSourceLink("Historic Environment Scotland: Old Calton", "https://www.trove.scot/place/117126"),
        TourSourceLink("Edinburgh World Heritage", "https://ewh.org.uk/the-unesco-world-heritage-site/"),
        TourSourceLink("Edinburgh: Dean Village and West End", "https://edinburgh.org/neighbourhoods/west-end/")
    ),
    stops = listOf(
        routeStop(EdinburghPlaces.oldCalton, "01"),
        routeStop(EdinburghPlaces.stCuthberts, "02"),
        routeStop(EdinburghPlaces.deanCemetery, "03"),
        routeStop(EdinburghPlaces.warristonCemetery, "04")
    )
)

val EdinburghBurkeHareWalk = themedTour(
    id = "edinburgh-burke-hare",
    title = "Burke & Hare: Body Snatchers",
    category = TourCategory.CRIME,
    duration = "1.5-2 hrs",
    advice = "Check museum access",
    introduction = "Trace the West Port murders and the medical demand that made grave robbery a public fear.",
    summary = "A Southside and Old Town route connecting the West Port, Grassmarket, medical history and Greyfriars.",
    notes = "Surgeons' Hall Museums is ticketed and some displays are graphic. The app summarizes the history; it does not claim that every nearby building survives from the events.",
    warning = "Includes murder, grave robbing and historical anatomy; museum displays may contain graphic material.",
    sources = listOf(
        TourSourceLink("Surgeons' Hall Museums", "https://museum.rcsed.ac.uk/"),
        TourSourceLink("University of Edinburgh: Anatomy Museum", "https://www.ed.ac.uk/medical-school/anatomy/anatomy-museum"),
        TourSourceLink("Edinburgh: Old Town", "https://edinburgh.org/neighbourhoods/royal-mile/")
    ),
    stops = listOf(
        routeStop(EdinburghPlaces.westPort, "01"),
        routeStop(EdinburghPlaces.grassmarket, "02"),
        routeStop(EdinburghPlaces.edinburghSeven, "03"),
        routeStop(EdinburghPlaces.oldCollege, "04"),
        routeStop(EdinburghPlaces.greyfriars, "05")
    )
)

val EdinburghDeaconBrodieWalk = themedTour(
    id = "edinburgh-deacon-brodie",
    title = "Deacon Brodie: Jekyll & Hyde",
    category = TourCategory.CRIME,
    duration = "1 hr",
    advice = "Old Town hills and closes",
    introduction = "Follow the story of a respected cabinet-maker whose secret burglary life became an enduring Edinburgh legend.",
    summary = "A short Royal Mile walk through Brodie's Close, his namesake tavern and the former Tolbooth site.",
    notes = "Brodie's double life is documented; claims that it directly inspired Stevenson's novella are commonly repeated but not definitively proven.",
    warning = "Includes historical crime and execution references.",
    sources = listOf(
        TourSourceLink("Edinburgh: Royal Mile", "https://edinburgh.org/neighbourhoods/royal-mile/"),
        TourSourceLink("National Library of Scotland", "https://www.nls.uk/"),
        TourSourceLink("Edinburgh World Heritage", "https://ewh.org.uk/the-unesco-world-heritage-site/")
    ),
    stops = listOf(
        routeStop(EdinburghPlaces.brodiesClose, "01"),
        routeStop(EdinburghPlaces.deaconBrodieTavern, "02"),
        routeStop(EdinburghPlaces.heartOfMidlothian, "03"),
        routeStop(EdinburghPlaces.lawnmarket, "04")
    )
)

val EdinburghWritersWalk = themedTour(
    id = "edinburgh-writers",
    title = "Writers' Edinburgh",
    category = TourCategory.LITERARY,
    duration = "2 hrs",
    advice = "Check venue opening times",
    introduction = "Visit the city landmarks connected with Scott, Burns, Stevenson, Conan Doyle, Rowling and Rankin.",
    summary = "An Old Town and New Town literary route from Lady Stair's Close to Picardy Place.",
    notes = "Some stops are businesses or ticketed venues; check opening hours and be respectful of customers. Café and hotel writing stories may be local lore unless clearly documented.",
    sources = listOf(
        TourSourceLink("Writers' Museum", "https://cultureedinburgh.com/our-venues/writers-museum"),
        TourSourceLink("Edinburgh UNESCO City of Literature", "https://cityofliterature.com/"),
        TourSourceLink("The Balmoral: History", "https://www.roccofortehotels.com/hotels-and-resorts/the-balmoral-hotel/heritage/")
    ),
    stops = listOf(
        routeStop(EdinburghPlaces.writersMuseum, "01"),
        routeStop(EdinburghPlaces.scottMonument, "02"),
        routeStop(EdinburghPlaces.elephantHouse, "03"),
        routeStop(EdinburghPlaces.balmoral, "04"),
        routeStop(EdinburghPlaces.oxfordBar, "05"),
        routeStop(EdinburghPlaces.sherlockStatue, "06")
    )
)

val EdinburghEnlightenmentWalk = themedTour(
    id = "edinburgh-enlightenment-science",
    title = "Enlightenment & Science",
    category = TourCategory.SCIENCE,
    duration = "2 hrs",
    advice = "Hill path at Salisbury Crags",
    introduction = "Meet the philosophers, physicians and geologists who helped shape Edinburgh's scientific reputation.",
    summary = "A route from Old College through medical and museum collections to Camera Obscura and Hutton's geological outcrop.",
    notes = "Surgeons' Hall and Camera Obscura are ticketed. Museum material can be graphic. Hutton's Section is an outdoor location on exposed, uneven ground.",
    warning = "Some medical museum displays contain graphic material.",
    sources = listOf(
        TourSourceLink("National Museum: Dolly the Sheep", "https://www.nms.ac.uk/discover-catalogue/the-story-of-dolly-the-sheep"),
        TourSourceLink("University of Edinburgh", "https://www.ed.ac.uk/about/edinburgh"),
        TourSourceLink("National Museum of Scotland", "https://www.nms.ac.uk/national-museum-of-scotland/"),
        TourSourceLink("Surgeons' Hall Museums", "https://museum.rcsed.ac.uk/"),
        TourSourceLink("Historic Environment Scotland: Holyrood Park", "https://www.historicenvironment.scot/visit-a-place/places/holyrood-park/")
    ),
    stops = listOf(
        routeStop(EdinburghPlaces.oldCollege, "01"),
        routeStop(EdinburghPlaces.davidHumeStatue, "02"),
        routeStop(EdinburghPlaces.surgeonsHall, "03"),
        routeStop(EdinburghPlaces.nationalMuseum, "04"),
        routeStop(EdinburghPlaces.cameraObscura, "05"),
        routeStop(EdinburghPlaces.huttonsSection, "06")
    )
)

val EdinburghArthursSeatWalk = themedTour(
    id = "edinburgh-arthurs-seat",
    title = "Arthur's Seat & Holyrood Park",
    category = TourCategory.NATURE,
    duration = "2-3 hrs",
    advice = "Weather and footwear check",
    introduction = "Climb through Holyrood Park's volcanic landscape, chapel ruins, crags and lochs.",
    summary = "A steep outdoor circuit from the park entrance past St Anthony's Chapel and Salisbury Crags to Arthur's Seat and Duddingston.",
    notes = "This is an exposed hill walk, not a city pavement tour. Check weather and park notices, wear sturdy footwear, follow marked paths, and avoid the summit in poor conditions.",
    sources = listOf(
        TourSourceLink("Historic Environment Scotland: Holyrood Park", "https://www.historicenvironment.scot/visit-a-place/places/holyrood-park/"),
        TourSourceLink("Edinburgh: Holyrood Park", "https://edinburgh.org/neighbourhoods/holyrood/"),
        TourSourceLink("OSM attribution", "https://www.openstreetmap.org/copyright")
    ),
    stops = listOf(
        routeStop(EdinburghPlaces.holyroodEntrance, "01"),
        routeStop(EdinburghPlaces.stAnthonysChapel, "02"),
        routeStop(EdinburghPlaces.salisburyCrags, "03"),
        routeStop(EdinburghPlaces.huttonsSection, "04"),
        routeStop(EdinburghPlaces.arthursSeat, "05"),
        routeStop(EdinburghPlaces.dunsapieLoch, "06"),
        routeStop(EdinburghPlaces.duddingstonVillage, "07")
    )
)

val EdinburghWomenWalk = themedTour(
    id = "edinburgh-women-history",
    title = "Women Who Shaped Edinburgh",
    category = TourCategory.WOMENS_HISTORY,
    duration = "2 hrs",
    advice = "Old Town hills and closes",
    introduction = "Explore stories of religious protest, working-class resilience, medical education and women's public service.",
    summary = "An Old Town and Southside route through St Giles', Grassmarket, Surgeons' Hall and Dean Cemetery.",
    notes = "The Jenny Geddes stool story is a tradition with debated details. Check museum and cemetery opening/access information before visiting.",
    sources = listOf(
        TourSourceLink("Edinburgh Seven", "https://en.wikipedia.org/wiki/Edinburgh_Seven"),
        TourSourceLink("BBC: Elsie Inglis", "https://www.bbc.co.uk/news/uk-scotland-edinburgh-east-fife-42172047"),
        TourSourceLink("Elsie Inglis biography", "https://en.wikipedia.org/wiki/Elsie_Inglis"),
        TourSourceLink("Surgeons' Hall Museums", "https://museum.rcsed.ac.uk/"),
        TourSourceLink("Edinburgh World Heritage", "https://ewh.org.uk/the-unesco-world-heritage-site/")
    ),
    stops = listOf(
        routeStop(EdinburghPlaces.stGiles, "01"),
        routeStop(EdinburghPlaces.grassmarket, "02"),
        routeStop(EdinburghPlaces.surgeonsHall, "03"),
        routeStop(EdinburghPlaces.elsieInglis, "04")
    )
)

val EdinburghMaryQueenWalk = themedTour(
    id = "edinburgh-mary-queen-scots",
    title = "Mary, Queen of Scots",
    category = TourCategory.ROYAL_HISTORY,
    duration = "2-3 hrs",
    advice = "Check palace opening times",
    introduction = "Follow a royal story from the Castle where James VI was born to Holyrood, where court politics turned violent.",
    summary = "A Royal Mile route linking the Castle, John Knox House, Canongate and the Holyrood palace and abbey precinct.",
    notes = "Holyroodhouse and some Castle interiors require admission and may have restricted access. The Rizzio murder is tied to the palace apartments; exact visitor access varies.",
    warning = "Includes a brief historical account of a political murder.",
    sources = listOf(
        TourSourceLink("Historic Environment Scotland: Edinburgh Castle", "https://www.edinburghcastle.scot/"),
        TourSourceLink("Royal Collection Trust: Palace of Holyroodhouse", "https://www.rct.uk/visit/palace-of-holyroodhouse"),
        TourSourceLink("Edinburgh: Royal Mile", "https://edinburgh.org/neighbourhoods/royal-mile/")
    ),
    stops = listOf(
        routeStop(EdinburghPlaces.castle, "01"),
        routeStop(EdinburghPlaces.johnKnoxHouse, "02"),
        routeStop(EdinburghPlaces.canongateKirk, "03"),
        routeStop(EdinburghPlaces.holyroodAbbey, "04"),
        routeStop(EdinburghPlaces.holyroodPalace, "05")
    )
)

val EdinburghCramondForthWalk = themedTour(
    id = "edinburgh-cramond-forth",
    title = "Cramond & the Forth Bridges",
    category = TourCategory.COASTAL,
    duration = "Half day",
    advice = "Check tide times + transit",
    introduction = "Pair Edinburgh's Roman coastal site with the great bridge crossings at South Queensferry.",
    summary = "Two coastal sections: Cramond's Roman fort and tidal causeway, then South Queensferry's Forth Bridge viewpoints.",
    notes = "This is not one continuous walking route; use local transit between Cramond and South Queensferry. Cramond Island's causeway floods at high tide: check official tide tables and allow a safe return window before crossing.",
    sources = listOf(
        TourSourceLink("Cramond Roman Fort", "https://en.wikipedia.org/wiki/Cramond_Roman_Fort"),
        TourSourceLink("Forth Bridges", "https://www.theforthbridges.org/"),
        TourSourceLink("Edinburgh: Cramond", "https://edinburgh.org/neighbourhoods/"),
        TourSourceLink("OSM attribution", "https://www.openstreetmap.org/copyright")
    ),
    stops = listOf(
        routeStop(EdinburghPlaces.cramondFort, "01"),
        routeStop(EdinburghPlaces.cramondCauseway, "02"),
        routeStop(EdinburghPlaces.hawesPier, "03"),
        routeStop(EdinburghPlaces.forthBridgeView, "04")
    )
)
