package com.asiradnan.cocupgradetracker

import com.asiradnan.cocupgradetracker.data.CocDataCatalog
import com.asiradnan.cocupgradetracker.data.CocVillageParser
import com.asiradnan.cocupgradetracker.data.ParseResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CocVillageParserTest {

    @Test
    fun parseSampleVillageJson_extractsBuildersLabPetsHelpersAndBoosts() {
        val exportTime = 1793633644L
        val sampleJson = CocVillageParser.generateSampleVillageJson(exportTime)
        val result = CocVillageParser.parse(sampleJson, exportTime)

        assertTrue("Expected ParseResult.Success", result is ParseResult.Success)
        val village = (result as ParseResult.Success).village

        assertEquals("#2PP9LU80Q", village.tag)
        assertEquals(16, village.townHallLevel)
        assertEquals(6, village.totalHomeBuilders)
        assertEquals(7, village.builderUpgrades.size)
        assertEquals(2, village.labUpgrades.size)
        assertEquals(1, village.petUpgrades.size)
        assertEquals(2, village.helpers.size)
        assertTrue(village.hasPetHouse)

        val earliestBuilder = village.builderUpgrades.first()
        assertEquals("Tornado Trap", earliestBuilder.name)
        assertEquals("Lv 4 → 5", earliestBuilder.levelTransitionText)
        assertEquals(exportTime + 792L, earliestBuilder.finishEpochSeconds(exportTime))

        val earliestLab = village.labUpgrades.first()
        assertEquals("Root Rider", earliestLab.name)
        assertEquals(exportTime + 54300L, earliestLab.finishEpochSeconds(exportTime))

        assertEquals(2, village.activeBoostCount(exportTime))
        assertEquals(0, village.getFreeSlotCount(exportTime))
        assertEquals(1, village.getFreeSlotCount(exportTime + 1000L))
    }

    @Test
    fun maxedLabsAndSquadBarracks_notCountedAsFreeAndNamedCorrectly() {
        val exportTime = 1793633644L
        val json = """
        {
          "tag": "#MAXLAB01",
          "timestamp": $exportTime,
          "buildings": [
            { "data": 1000001, "lvl": 10 },
            { "data": 1000015, "lvl": 1, "cnt": 2 },
            { "data": 1000007, "lvl": 8 },
            { "data": 1000106, "lvl": 2, "timer": 36000 },
            { "data": 1000021, "lvl": 3, "timer": 72000 }
          ],
          "units": [
            { "data": 4000000, "lvl": 7 },
            { "data": 4000001, "lvl": 7 },
            { "data": 4000002, "lvl": 7 }
          ],
          "spells": [
            { "data": 26000000, "lvl": 7 }
          ],
          "buildings2": [
            { "data": 1000034, "lvl": 10 },
            { "data": 1000046, "lvl": 10 },
            { "data": 1000052, "lvl": 9, "timer": 54000 }
          ],
          "units2": [
            { "data": 4000031, "lvl": 20 },
            { "data": 4000032, "lvl": 20 },
            { "data": 4000036, "lvl": 20 }
          ]
        }
        """.trimIndent()

        val result = CocVillageParser.parse(json, exportTime)
        assertTrue(result is ParseResult.Success)
        val village = (result as ParseResult.Success).village

        assertEquals("Squad Barracks", CocDataCatalog.getBuildingName(1000106))
        assertEquals("Barch Squad", CocDataCatalog.getUnitName(4000195))
        assertTrue(village.isLabMaxed)
        assertTrue(village.isStarLabMaxed)
        assertEquals(0, village.getFreeSlotCount(exportTime))
        assertNull(village.getFreeDurationSeconds(exportTime))
    }

    @Test
    fun invalidAndMalformedInputs_returnGracefulErrors() {
        assertTrue(CocVillageParser.parse("", 1000L) is ParseResult.Error)
        assertTrue(CocVillageParser.parse("not json at all", 1000L) is ParseResult.Error)
        assertTrue(CocVillageParser.parse("""{"hello": "world"}""", 1000L) is ParseResult.Error)
        assertTrue(CocVillageParser.parse("""{"buildings": [broken}""", 1000L) is ParseResult.Error)
    }

    @Test
    fun deeplyNestedJson_returnsErrorInsteadOfStackOverflow() {
        val open = "{\"a\":".repeat(100)
        val close = "}".repeat(100)
        val deepJson = "${open}1$close"
        val result = CocVillageParser.parse(deepJson, 1000L)
        assertTrue("Expected ParseResult.Error for excessive nesting", result is ParseResult.Error)
    }

    @Test
    fun looksLikeCocExport_distinguishesExportsFromRandomText() {
        assertFalse(CocVillageParser.looksLikeCocExport(null))
        assertFalse(CocVillageParser.looksLikeCocExport("Hello world"))
        assertFalse(CocVillageParser.looksLikeCocExport("""{"tag": "#ABC", "other": 1}"""))
        assertTrue(CocVillageParser.looksLikeCocExport("""{"tag": "#ABC", "buildings": []}"""))
    }

    @Test
    fun craftedDefenseModuleTimer_countsAsBusyHomeBuilderWithBoostMath() {
        val exportTime = 1793633644L
        val json = """
        {
          "tag": "#CRAFT1",
          "timestamp": $exportTime,
          "boosts": {
            "builder_boost": 3600
          },
          "buildings": [
            { "data": 1000001, "lvl": 17 },
            { "data": 1000015, "lvl": 6, "cnt": 2 },
            { "data": 1000008, "lvl": 21, "timer": 36000 },
            {
              "data": 1000097,
              "types": [
                {
                  "data": 103000000,
                  "modules": [
                    { "data": 102000001, "lvl": 3, "timer": 36000 },
                    { "data": 102000002, "lvl": 2 }
                  ]
                }
              ]
            }
          ]
        }
        """.trimIndent()

        val result = CocVillageParser.parse(json, exportTime)
        assertTrue(result is ParseResult.Success)
        val village = (result as ParseResult.Success).village

        assertEquals(2, village.builderUpgrades.size)
        val crafted = village.builderUpgrades.firstOrNull { it.name == "Hook Tower" }
        assertTrue("Expected Crafted Defense upgrade to be parsed", crafted != null)
        // 36000s work at 10x Builder Potion = 3600s real time
        assertEquals(3600L, crafted!!.effectiveDurationSeconds)
        assertEquals(2, village.busyRegularHomeBuilderCount(exportTime))
    }

    @Test
    fun trackedDepartments_togglingOffBuilderBaseIgnoresIdleBuilderBaseSlots() {
        val exportTime = 1793633644L
        val json = """
        {
          "tag": "#BBTOGGLE",
          "timestamp": $exportTime,
          "buildings": [
            { "data": 1000001, "lvl": 15 },
            { "data": 1000015, "lvl": 5, "cnt": 1 },
            { "data": 1000008, "lvl": 20, "timer": 7200 }
          ],
          "units": [
            { "data": 4000000, "lvl": 11, "timer": 14400 }
          ],
          "buildings2": [
            { "data": 1000034, "lvl": 10 }
          ]
        }
        """.trimIndent()

        val result = CocVillageParser.parse(json, exportTime)
        assertTrue(result is ParseResult.Success)
        val village = (result as ParseResult.Success).village

        // With all departments enabled, idle Builder Base marks village as idle
        assertTrue(village.getFreeSlotCount(exportTime) > 0)
        assertTrue(village.getFreeDurationSeconds(exportTime) != null)

        // Turning off Builder Base builders & Star Lab clears false idle state
        val homeOnly = com.asiradnan.cocupgradetracker.data.TrackedDepartments(
            builderBaseBuilders = false,
            starLab = false
        )
        assertEquals(0, village.getFreeSlotCount(exportTime, homeOnly))
        assertNull(village.getFreeDurationSeconds(exportTime, homeOnly))
        assertEquals(7200L, village.earliestActiveUpgrade(exportTime, homeOnly)?.effectiveDurationSeconds)
    }

    @Test
    fun parse_mapsAll2026PetsGuardiansHeroesBuildingsSpellsAndCraftedDefenses() {
        val exportTime = 1793633644L
        val json = """
        {
          "tag": "#TH19FULL",
          "timestamp": $exportTime,
          "buildings": [
            { "data": 1000001, "lvl": 18 },
            { "data": 1000015, "lvl": 6, "cnt": 5 },
            { "data": 1000064, "lvl": 1 },
            { "data": 1000105, "lvl": 1, "timer": 3600 },
            {
              "data": 1000097,
              "types": [
                { "data": 103000011, "modules": [{ "data": 102000033, "lvl": 1, "timer": 7200 }] }
              ]
            }
          ],
          "heroes": [
            { "data": 28000007, "lvl": 10, "timer": 10800 }
          ],
          "guardians": [
            { "data": 107000008, "lvl": 2, "timer": 14400 }
          ],
          "spells": [
            { "data": 26000123, "lvl": 2, "timer": 18000 }
          ],
          "pets": [
            { "data": 73000016, "lvl": 5, "timer": 21600 }
          ]
        }
        """.trimIndent()

        val result = CocVillageParser.parse(json, exportTime)
        assertTrue(result is ParseResult.Success)
        val village = (result as ParseResult.Success).village

        val builderNames = village.builderUpgrades.map { it.name }.toSet()
        assertTrue("Guardian Shrine" in builderNames)
        assertTrue("Hot Candle" in builderNames)
        assertTrue("Dragon Duke" in builderNames)
        assertTrue("Logger" in builderNames)

        assertEquals("Angry Spell", village.labUpgrades.single().name)
        assertEquals("Sneezy", village.petUpgrades.single().name)
    }
}
