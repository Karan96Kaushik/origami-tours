package com.example.stopwatch.model

private fun point(longitude: Double, latitude: Double) = TourCoordinate(longitude, latitude)

private fun londonSources(slug: String, mapFile: String) = listOf(
    TourSourceLink("London for Free", "https://www.londonforfree.net/walks/$slug/"),
    TourSourceLink("MapChannels", "https://data.mapchannels.com/mc4/tourmap102.htm?feed=1095/$mapFile&paninfo=1"),
    TourSourceLink("OSM attribution", "https://www.openstreetmap.org/copyright")
)

val LondonCityWalk = TourDefinition(
    id = "london-city-great-fire",
    title = "The City & Great Fire",
    areaLabel = "LONDON · CITY OF LONDON",
    introduction = "Trace Roman and medieval streets, the Great Fire, historic markets and the old City wall.",
    durationLabel = "5 hrs",
    walkingAdvice = "Split at St Paul's",
    routeSummary = "A long walk from Monument to Tower Hill, with St Paul's as a practical halfway exit.",
    sourceNotes = "The route is lengthy; the source suggests splitting it at St Paul's. Check access and current conditions before setting out.",
    sourceLinks = londonSources("city-walk", "city_walk_1095.kml"),
    stops = listOf(
        TourStop("01", "Monument", "Route start · Great Fire memorial", "The Monument commemorates the Great Fire of 1666. The fire began nearby on Pudding Lane and reshaped much of the medieval City.", 51.510850, -0.086240),
        TourStop("02", "Old Billingsgate", "Former riverside fish market", "Billingsgate was a major fish market for centuries. Its former market building stands beside the Thames near the historic customs district.", 51.509480, -0.084740),
        TourStop("03", "Mansion House", "Official residence of the Lord Mayor", "Designed in the eighteenth century, Mansion House serves as the official residence of the Lord Mayor of the City of London.", 51.513040, -0.089370),
        TourStop("04", "Dick Whittington's City", "College Hill and Bow Lane area", "The historical Richard Whittington served as Lord Mayor several times. The walk passes locations associated with his City life and the later legends around him.", 51.511126, -0.092279),
        TourStop("05", "St Mary-le-Bow", "Cheapside · Bow Bells", "The church is associated with the Bow Bells tradition and the Cockney identity. Its Wren-designed building followed the destruction of the earlier church in the Great Fire.", 51.513830, -0.093410),
        TourStop("06", "St Paul's Cathedral", "Great Fire rebuilding", "The present cathedral was designed by Christopher Wren after the Great Fire destroyed its predecessor. It marks the halfway point of the source walk.", 51.513710, -0.099310),
        TourStop("07", "Newgate Prison", "Former prison site", "Newgate Prison stood here from the medieval period until its demolition in 1902. The neighbouring Old Bailey continues the area's long association with criminal justice.", 51.516034, -0.101849),
        TourStop("08", "Pye Corner", "Great Fire endpoint memorial", "The Golden Boy statue at Pye Corner is traditionally associated with the place where the Great Fire stopped spreading.", 51.517122, -0.101634),
        TourStop("09", "Postman's Park", "Memorial to Heroic Self-Sacrifice", "The park contains a memorial wall commemorating people who died while saving others. It is a quiet green space among the City streets.", 51.516648, -0.097826),
        TourStop("10", "London Wall", "Roman city boundary", "Sections of the Roman wall survive in the modern City. Londinium's wall once enclosed the settlement and controlled entry through its gates.", 51.517663, -0.093952),
        TourStop("11", "Guildhall", "Historic civic centre", "Guildhall has served as a centre of City government for centuries. Its courtyard also marks the site of Londinium's Roman amphitheatre.", 51.515250, -0.092170),
        TourStop("12", "Bank of England", "Threadneedle Street", "Established in 1694, the Bank of England moved to Threadneedle Street in the eighteenth century and became a central institution in British finance.", 51.513720, -0.088650),
        TourStop("13", "Leadenhall Market", "Historic market hall", "A market has operated on this site since medieval times. The ornate market structure familiar today dates from the nineteenth century.", 51.513076, -0.083846),
        TourStop("14", "Lloyd's of London", "Insurance market", "Lloyd's grew from a coffee house where maritime traders discussed shipping risks. Its current building is known for placing many services on the exterior.", 51.513370, -0.082250),
        TourStop("15", "Hoop and Grapes", "Aldgate High Street", "This timber-framed pub is among the older surviving buildings in the City and is noted for surviving the Great Fire.", 51.514191, -0.074555),
        TourStop("16", "St Olave's Church", "Seething Lane · Samuel Pepys connection", "St Olave's survived the Great Fire, with Samuel Pepys traditionally credited with taking action to protect the surrounding area. Pepys lived nearby in Seething Lane.", 51.511387, -0.078578),
        TourStop("17", "Tower of London", "Route finish · Tower Hill", "Begun after the Norman Conquest, the Tower has served as a royal residence, fortress and prison. It stands just beyond the historic City boundary.", 51.507930, -0.076180)
    ),
    route = listOf(
        point(-0.086240, 51.510850), point(-0.084740, 51.509480), point(-0.087923, 51.511100),
        point(-0.088491, 51.510639), point(-0.087783, 51.511887), point(-0.089370, 51.513040),
        point(-0.089833, 51.512802), point(-0.091163, 51.510879), point(-0.092279, 51.511126),
        point(-0.091935, 51.511928), point(-0.093845, 51.512475), point(-0.093410, 51.513830),
        point(-0.094596, 51.514118), point(-0.094950, 51.513296), point(-0.099310, 51.513710),
        point(-0.100669, 51.514231), point(-0.100476, 51.515733), point(-0.101849, 51.516034),
        point(-0.101634, 51.517122), point(-0.101634, 51.518684), point(-0.098662, 51.517316),
        point(-0.098534, 51.517022), point(-0.097826, 51.516648), point(-0.096302, 51.517636),
        point(-0.093952, 51.517663), point(-0.093942, 51.516528), point(-0.092170, 51.515250),
        point(-0.087955, 51.514565), point(-0.088650, 51.513720), point(-0.083663, 51.514525),
        point(-0.083846, 51.513530), point(-0.083846, 51.513076), point(-0.082204, 51.512822),
        point(-0.081840, 51.513417), point(-0.082250, 51.513370), point(-0.081421, 51.513590),
        point(-0.078406, 51.513323), point(-0.074555, 51.514191), point(-0.079694, 51.512321),
        point(-0.078578, 51.511387), point(-0.079232, 51.511006), point(-0.079179, 51.510746),
        point(-0.077924, 51.510666), point(-0.076180, 51.507930), point(-0.086260, 51.510545)
    )
)

val LondonLegalWalk = TourDefinition(
    id = "london-legal-history",
    title = "Law, Courts & Inns",
    areaLabel = "LONDON · BLACKFRIARS TO HOLBORN",
    introduction = "Follow London's legal history from medieval Blackfriars through Temple and the Inns of Court.",
    durationLabel = "2 hrs",
    walkingAdvice = "Best on weekdays",
    routeSummary = "A walk from Blackfriars to Chancery Lane via the Old Bailey, Fleet Street, Temple, the Royal Courts and Lincoln's Inn.",
    sourceNotes = "Temple grounds and buildings may have restricted weekend access. The route line follows the published map; check access and court opening arrangements before setting out.",
    sourceLinks = londonSources("legal-walk", "legal_walk_1095.kml"),
    stops = listOf(
        TourStop("01", "Bridewell site", "Blackfriars · former palace and prison", "Bridewell began as a royal palace and later became a prison, hospital and workhouse. The site reflects several centuries of changing approaches to poverty and punishment.", 51.512735, -0.104456),
        TourStop("02", "Old Bailey", "Central Criminal Court", "The Old Bailey is the familiar name for England's Central Criminal Court. The current building dates to the early twentieth century and stands near the former Newgate Prison site.", 51.515750, -0.101970),
        TourStop("03", "Newgate Prison site", "Medieval prison and execution history", "Newgate Prison occupied this corner from the twelfth century until 1902. The nearby church of St Sepulchre-without-Newgate was connected with condemned prisoners.", 51.515994, -0.101860),
        TourStop("04", "Fleet Street", "Printing, newspapers and journalism", "Fleet Street became closely associated with printers and newspapers. The route passes sites connected with publishing, Samuel Johnson and long-established city institutions.", 51.514371, -0.106709),
        TourStop("05", "Temple Church", "Former Knights Templar precinct", "Temple takes its name from the Knights Templar, who established a London base here. The church was built in the twelfth century and the surrounding Inns remain a centre of legal life.", 51.512500, -0.111530),
        TourStop("06", "Royal Courts of Justice", "Strand · civil and appellate courts", "Opened in the nineteenth century, the Royal Courts of Justice brought several superior courts together in a purpose-built Gothic complex.", 51.513680, -0.113200),
        TourStop("07", "Old Curiosity Shop", "Portsmouth Street", "The timber-framed building is traditionally associated with Dickens's novel, though the connection is literary rather than a verified original residence for its characters.", 51.514799, -0.116751),
        TourStop("08", "Lincoln's Inn Fields", "Historic garden square", "Laid out as an early London garden square, Lincoln's Inn Fields has a long history linked with nearby legal students and the Inns of Court.", 51.516800, -0.116470),
        TourStop("09", "Sir John Soane's Museum", "Lincoln's Inn Fields", "Architect John Soane left his house and collections to the nation. The preserved interiors offer a remarkable record of his architecture and collecting.", 51.516955, -0.117438),
        TourStop("10", "London Silver Vaults", "Chancery Lane · route finish", "The underground vaults began as a safe-deposit facility in the nineteenth century and now contain specialist silver dealers.", 51.517489, -0.111859)
    ),
    route = listOf(
        point(-0.103641, 51.511587), point(-0.104456, 51.512735), point(-0.104156, 51.513764),
        point(-0.102696, 51.513804), point(-0.101860, 51.515994), point(-0.102396, 51.515540),
        point(-0.104477, 51.515193), point(-0.104671, 51.514244), point(-0.108340, 51.514278),
        point(-0.109413, 51.514104), point(-0.109155, 51.512836), point(-0.111033, 51.512315),
        point(-0.111548, 51.513704), point(-0.113297, 51.513143), point(-0.113425, 51.513443),
        point(-0.114241, 51.513276), point(-0.114616, 51.513697), point(-0.117137, 51.514398),
        point(-0.116751, 51.514799), point(-0.117427, 51.514999), point(-0.118511, 51.516635),
        point(-0.115560, 51.517289), point(-0.115786, 51.518017), point(-0.111548, 51.518137),
        point(-0.111859, 51.517489)
    )
)

val LondonBridgesWalk = TourDefinition(
    id = "london-thames-bridges",
    title = "Thames Bridges & River History",
    areaLabel = "LONDON · WESTMINSTER TO TOWER HILL",
    introduction = "Cross the Thames on historic bridges and follow riverside landmarks east through the heart of London.",
    durationLabel = "3 hrs",
    walkingAdvice = "Weekend walk",
    routeSummary = "A west-to-east route from Westminster Bridge to Tower Bridge and Tower Hill, crossing major central Thames bridges.",
    sourceNotes = "The route includes riverfront sections and stairs at bridges; check access and river path conditions. The map follows the published route geometry.",
    sourceLinks = londonSources("bridges-walk", "bridges_walk_1095.kml"),
    stops = listOf(
        TourStop("01", "Westminster Bridge", "Route start · Westminster", "The present bridge opened in 1862, replacing an earlier crossing. Its position beside Parliament makes it one of the most recognizable Thames crossings.", 51.500836, -0.121922),
        TourStop("02", "Hungerford Bridge", "Rail and pedestrian crossing", "The current railway bridge stands beside the Golden Jubilee footbridges. Earlier pedestrian access here was associated with Hungerford Market and an Isambard Kingdom Brunel bridge.", 51.506071, -0.119991),
        TourStop("03", "Waterloo Bridge", "Thames crossing · opened in 1945", "The current Waterloo Bridge opened in 1945, replacing the earlier bridge named after the Battle of Waterloo. Its construction during wartime involved many women workers.", 51.508662, -0.117030),
        TourStop("04", "Blackfriars Bridge", "City-to-Southwark crossing", "Opened in 1869, Blackfriars Bridge replaced an earlier crossing. Remains of a parallel railway bridge are visible in the river nearby.", 51.509597, -0.104499),
        TourStop("05", "Millennium Bridge", "Footbridge to St Paul's", "The Millennium Bridge opened in 2000 and was temporarily closed soon after due to movement under pedestrian traffic. It reopened in 2002 after modifications.", 51.509704, -0.098448),
        TourStop("06", "Southwark Bridge", "River crossing by Bankside", "Southwark Bridge links the City with Bankside. The current bridge dates to the twentieth century and replaced an earlier iron bridge.", 51.508823, -0.094113),
        TourStop("07", "London Bridge", "Historic Thames crossing", "Many versions of London Bridge have occupied this crossing, including the medieval bridge lined with houses and shops. The current bridge opened in 1973.", 51.508182, -0.087719),
        TourStop("08", "Tower Bridge", "Route finish · Tower Hill", "Opened in 1894, Tower Bridge is a combined bascule and suspension bridge built to preserve access for river traffic farther upstream.", 51.505617, -0.075359)
    ),
    route = listOf(
        point(-0.125098, 51.501103), point(-0.119820, 51.500996), point(-0.119648, 51.502973),
        point(-0.118489, 51.505510), point(-0.115528, 51.507460), point(-0.117974, 51.510238),
        point(-0.114069, 51.511039), point(-0.106130, 51.511280), point(-0.104671, 51.510826),
        point(-0.104756, 51.508395), point(-0.098534, 51.508369), point(-0.098448, 51.511039),
        point(-0.097203, 51.511761), point(-0.094028, 51.511841), point(-0.092869, 51.510639),
        point(-0.094371, 51.507968), point(-0.088577, 51.506712), point(-0.085144, 51.506579),
        point(-0.076389, 51.504522), point(-0.074587, 51.507060), point(-0.074201, 51.509303),
        point(-0.076303, 51.509891)
    )
)

val GreenwichNauticalWalk = TourDefinition(
    id = "greenwich-nautical",
    title = "Greenwich: Royal & Maritime",
    areaLabel = "LONDON · GREENWICH",
    introduction = "Explore Greenwich's royal, scientific and maritime heritage beside the Thames.",
    durationLabel = "3 hrs",
    walkingAdvice = "Good weather",
    routeSummary = "A loop from Greenwich Foot Tunnel through Cutty Sark, the market, Greenwich Park, the Observatory and the old Naval College.",
    sourceNotes = "The park climb is steep and parts of the route have limited shelter. Check venue opening times; the mapped trace shows the supplied route, not every pedestrian turn.",
    sourceLinks = londonSources("nautical-walk", "nautical_walk_1095.kml"),
    stops = listOf(
        TourStop("01", "Greenwich Foot Tunnel", "Route start · river crossing", "Opened in 1902, the foot tunnel connects Greenwich with the Isle of Dogs beneath the Thames. It was built to serve people working on either side of the river.", 51.482545, -0.011222),
        TourStop("02", "Cutty Sark", "Historic tea clipper", "Launched in 1869, Cutty Sark was built for the tea trade and later carried wool from Australia. The ship is preserved in a dry dock in Greenwich.", 51.482820, -0.009220),
        TourStop("03", "Greenwich Market", "Historic market", "The market received a formal long-term charter in 1700. Today it remains part of the historic centre of maritime Greenwich.", 51.481423, -0.009195),
        TourStop("04", "Greenwich Park", "Royal park and hill climb", "Greenwich Park was enclosed as a royal park in the fifteenth century. The route climbs through the park toward the Observatory and city views.", 51.477534, -0.000858),
        TourStop("05", "Royal Observatory", "Prime Meridian and timekeeping", "Founded in 1675, the Observatory was established to improve astronomical observations and navigation. The Prime Meridian runs through its grounds.", 51.477810, -0.001270),
        TourStop("06", "National Maritime Museum", "British maritime collections", "The museum explores Britain's seafaring history through ship models, navigation instruments, maps and artworks. It sits beside the Queen's House.", 51.481050, -0.005570),
        TourStop("07", "Old Royal Naval College", "Former Royal Hospital for Seamen", "The complex began as the Royal Hospital for Seamen in 1694 and later became the Royal Naval College. Its riverside grounds are open to walk through.", 51.482000, -0.006800),
        TourStop("08", "Trafalgar Tavern", "Riverside tavern", "Built in the nineteenth century, the tavern became known for political whitebait dinners and has connections with writers including Charles Dickens.", 51.484390, -0.004635),
        TourStop("09", "Trinity Hospital", "Route finish · riverside almshouse", "Founded in 1613, Trinity Hospital was established to house retired men. Its historic buildings complete this Greenwich loop before returning toward the foot tunnel.", 51.484683, -0.003412)
    ),
    route = listOf(
        point(-0.010235, 51.483294), point(-0.011222, 51.482545), point(-0.010664, 51.482292),
        point(-0.009220, 51.482820), point(-0.009795, 51.481196), point(-0.009195, 51.481423),
        point(-0.008744, 51.481029), point(-0.008175, 51.481162), point(-0.000858, 51.477534),
        point(-0.001270, 51.477810), point(-0.005570, 51.481050), point(-0.004635, 51.484390),
        point(-0.003412, 51.484683), point(-0.010235, 51.483294)
    )
)
