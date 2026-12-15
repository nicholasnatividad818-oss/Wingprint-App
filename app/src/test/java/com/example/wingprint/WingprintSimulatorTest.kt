package com.example.wingprint

import com.example.wingprint.model.SpeciesCategory
import com.example.wingprint.sim.WingprintPhysics
import com.example.wingprint.sim.WingprintSimulator
import com.example.wingprint.sim.WingprintSites
import com.example.wingprint.sim.WingprintSpecies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WingprintSimulatorTest {

    @Test
    fun `species library has 10 pests and 2 beneficial bees`() {
        val pests = WingprintSpecies.all.count { it.category == SpeciesCategory.PEST }
        val bees = WingprintSpecies.all.count { it.category == SpeciesCategory.BENEFICIAL }
        assertEquals(10, pests)
        assertEquals(2, bees)
    }

    @Test
    fun `each of 5 groves has exactly 6 sensor nodes`() {
        assertEquals(5, WingprintSites.all.size)
        WingprintSites.all.forEach { grove ->
            assertEquals("Grove ${grove.id} should have 6 nodes", 6, grove.nodes.size)
        }
    }

    @Test
    fun `temperature compensation increases frequency in warmer air`() {
        val base = 212.0
        val warm = WingprintPhysics.correctFrequencyForTemp(base, 31.0)
        val cool = WingprintPhysics.correctFrequencyForTemp(base, 18.0)
        assertTrue(warm > base)
        assertTrue(cool < base)
    }

    @Test
    fun `edge ai off produces zero detections while preserving raw spectrum`() {
        val simulator = WingprintSimulator(Random(42))
        val grove = WingprintSites.byId.getValue("citrus")
        val node = grove.nodes.first()
        simulator.resetForGrove(grove)

        var totalDetections = 0
        repeat(60) {
            val step = simulator.step(
                grove = grove,
                selectedNode = node,
                isolatedSpeciesId = "acp",
                edgeAiEnabled = false,
                tempOverrideOffsetC = 0.0,
                windEnabled = true,
                irrigationEnabled = true
            )
            totalDetections += step.newDetections.size
            assertEquals(WingprintPhysics.LOW_BIN_COUNT, step.frame.lowBins.size)
            assertEquals(WingprintPhysics.HIGH_BIN_COUNT, step.frame.highRibbonBins.size)
        }
        assertEquals(0, totalDetections)
    }

    @Test
    fun `edge ai on emits detections with valid confidence and damage forecast`() {
        val simulator = WingprintSimulator(Random(7))
        val grove = WingprintSites.byId.getValue("vineyard")
        val node = grove.nodes[1]
        simulator.resetForGrove(grove)

        val detections = mutableListOf<com.example.wingprint.model.DetectionEvent>()
        repeat(180) {
            val step = simulator.step(
                grove = grove,
                selectedNode = node,
                isolatedSpeciesId = "swd",
                edgeAiEnabled = true,
                tempOverrideOffsetC = 0.0,
                windEnabled = true,
                irrigationEnabled = true
            )
            detections.addAll(step.newDetections)
        }

        assertTrue("Expected detections in active vineyard simulation", detections.isNotEmpty())
        detections.forEach { event ->
            assertTrue(event.confidencePct in 68..99)
            assertTrue(event.snrDb > 0.0)
            if (event.category == SpeciesCategory.BENEFICIAL) {
                assertEquals(0, event.leadTimeDays)
            } else {
                assertTrue(event.leadTimeDays > 0)
            }
        }
    }
}
