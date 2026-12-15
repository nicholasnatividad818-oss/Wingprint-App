package com.example.wingprint.sim

import com.example.wingprint.model.CanopyPattern
import com.example.wingprint.model.GroveSite
import com.example.wingprint.model.SensorNode

object WingprintSites {

    val all: List<GroveSite> = listOf(
        GroveSite(
            id = "vineyard",
            name = "Napa Hillside Vineyard",
            cropType = "Cabernet Trellis",
            region = "North Coast, CA",
            ambientTempC = 24.0,
            windLevel = 0.32,
            irrigationLevel = 0.25,
            pattern = CanopyPattern.VINEYARD_TRELLIS,
            summary = "Warm hillside blocks under spotted-wing drosophila and sharpshooter pressure.",
            nodes = listOf(
                SensorNode("N1", "N1 · Ridge", "North Trellis", 0.22f, 0.24f, -0.6, 0.78, false, 0.9),
                SensorNode("N2", "N2 · Swale", "Creek Block B", 0.52f, 0.28f, +0.4, 0.35, true, 1.35),
                SensorNode("N3", "N3 · East", "East Endpost", 0.80f, 0.26f, +0.2, 0.62, false, 1.0),
                SensorNode("N4", "N4 · Mid", "Center Avenue", 0.25f, 0.66f, +0.1, 0.40, true, 1.15),
                SensorNode("N5", "N5 · South", "Riparian Edge", 0.56f, 0.72f, -0.3, 0.30, true, 1.25),
                SensorNode("N6", "N6 · Gate", "Packing Shed", 0.82f, 0.68f, +0.8, 0.55, false, 0.95)
            ),
            speciesPressure = mapOf(
                "swd" to 0.92,
                "gwss" to 0.78,
                "egvm" to 0.66,
                "slf" to 0.48,
                "bmsb" to 0.44,
                "honeybee" to 0.55
            )
        ),
        GroveSite(
            id = "citrus",
            name = "Riverside Citrus Block",
            cropType = "Valencia & Navel",
            region = "Inland Valley, CA",
            ambientTempC = 29.0,
            windLevel = 0.46,
            irrigationLevel = 0.40,
            pattern = CanopyPattern.CITRUS_GRID,
            summary = "Hot grove edge monitoring weak-flying Asian citrus psyllids and silverleaf whiteflies.",
            nodes = listOf(
                SensorNode("N1", "N1 · Border", "Highway Perimeter", 0.20f, 0.22f, +0.7, 0.85, false, 1.30),
                SensorNode("N2", "N2 · Core", "Block 4 Center", 0.50f, 0.25f, +0.0, 0.35, true, 1.05),
                SensorNode("N3", "N3 · Pump", "Drip Manifold", 0.80f, 0.22f, -0.4, 0.45, true, 0.95),
                SensorNode("N4", "N4 · Flush", "Young Flush Row", 0.24f, 0.68f, +0.3, 0.50, true, 1.40),
                SensorNode("N5", "N5 · Grove", "South Canopy", 0.54f, 0.70f, +0.2, 0.42, false, 1.0),
                SensorNode("N6", "N6 · Wind", "Windbreak Gap", 0.82f, 0.68f, +0.5, 0.92, false, 1.10)
            ),
            speciesPressure = mapOf(
                "acp" to 0.95,
                "whitefly" to 0.82,
                "medfly" to 0.58,
                "gwss" to 0.48,
                "honeybee" to 0.72
            )
        ),
        GroveSite(
            id = "orchard",
            name = "Yakima Apple Orchard",
            cropType = "Honeycrisp & Pear",
            region = "Central Basin, WA",
            ambientTempC = 21.0,
            windLevel = 0.38,
            irrigationLevel = 0.22,
            pattern = CanopyPattern.ORCHARD_ROWS,
            summary = "Cool high-density orchard tracking dusk codling moth, stink bug, and medfly flights.",
            nodes = listOf(
                SensorNode("N1", "N1 · North", "Upper Slope", 0.22f, 0.25f, -0.8, 0.70, false, 1.0),
                SensorNode("N2", "N2 · High", "Trellis Tier A", 0.52f, 0.22f, -0.2, 0.52, true, 1.20),
                SensorNode("N3", "N3 · Hive", "Pollinator Strip", 0.80f, 0.28f, +0.0, 0.44, false, 1.15),
                SensorNode("N4", "N4 · Wood", "Oak Border", 0.20f, 0.70f, -0.4, 0.32, false, 1.38),
                SensorNode("N5", "N5 · Basin", "Low Frost Pocket", 0.50f, 0.72f, -1.1, 0.24, true, 1.10),
                SensorNode("N6", "N6 · Bin", "Harvest Lane", 0.80f, 0.68f, +0.3, 0.60, false, 0.90)
            ),
            speciesPressure = mapOf(
                "codling" to 0.90,
                "bmsb" to 0.84,
                "medfly" to 0.45,
                "slf" to 0.52,
                "gwss" to 0.36,
                "honeybee" to 0.68,
                "bumblebee" to 0.64
            )
        ),
        GroveSite(
            id = "berries",
            name = "Watsonville Berry Tunnel",
            cropType = "Raspberries & Strawberry",
            region = "Monterey Bay, CA",
            ambientTempC = 22.0,
            windLevel = 0.24,
            irrigationLevel = 0.52,
            pattern = CanopyPattern.BERRY_TUNNELS,
            summary = "Sheltered hoop tunnels with high humidity, bumble bee pollination, and SWD surveillance.",
            nodes = listOf(
                SensorNode("N1", "N1 · Mouth", "Tunnel 1 Entry", 0.20f, 0.26f, +0.2, 0.64, true, 1.25),
                SensorNode("N2", "N2 · Hoop 2", "Mid-Tunnel Warm", 0.50f, 0.26f, +1.4, 0.16, true, 1.35),
                SensorNode("N3", "N3 · Vent", "Ridge Vent", 0.80f, 0.26f, +0.8, 0.38, false, 1.0),
                SensorNode("N4", "N4 · Drip", "Bed 4 Low", 0.22f, 0.68f, +0.6, 0.20, true, 1.15),
                SensorNode("N5", "N5 · Hoop 5", "Bumble Box", 0.52f, 0.68f, +1.2, 0.15, true, 1.20),
                SensorNode("N6", "N6 · Hedgerow", "Bramble Margin", 0.82f, 0.68f, -0.2, 0.48, false, 1.30)
            ),
            speciesPressure = mapOf(
                "swd" to 0.96,
                "whitefly" to 0.72,
                "bmsb" to 0.54,
                "bumblebee" to 0.88,
                "honeybee" to 0.58
            )
        ),
        GroveSite(
            id = "corn",
            name = "Ames Corn Belt Plot",
            cropType = "Dent & Sweet Corn",
            region = "Story County, IA",
            ambientTempC = 27.0,
            windLevel = 0.58,
            irrigationLevel = 0.18,
            pattern = CanopyPattern.CORN_PLOT,
            summary = "Windy open-row silage plot watching fall armyworm moth flights and stink bug ingress.",
            nodes = listOf(
                SensorNode("N1", "N1 · NW", "Shelterbelt Corner", 0.20f, 0.22f, -0.2, 0.50, false, 1.25),
                SensorNode("N2", "N2 · Tassel", "Center Pivot", 0.50f, 0.24f, +0.4, 0.82, true, 1.15),
                SensorNode("N3", "N3 · NE", "Open Prairie", 0.82f, 0.24f, +0.6, 0.95, false, 0.95),
                SensorNode("N4", "N4 · Row 18", "Whorl Stage", 0.24f, 0.68f, +0.2, 0.68, false, 1.35),
                SensorNode("N5", "N5 · Silk", "Ear Zone", 0.54f, 0.70f, +0.5, 0.60, true, 1.20),
                SensorNode("N6", "N6 · Ditch", "Grass Waterway", 0.80f, 0.68f, -0.4, 0.72, false, 1.10)
            ),
            speciesPressure = mapOf(
                "faw" to 0.94,
                "bmsb" to 0.76,
                "whitefly" to 0.52,
                "bumblebee" to 0.45
            )
        )
    )

    val byId: Map<String, GroveSite> = all.associateBy { it.id }
}
