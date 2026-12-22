package com.asiradnan.cocupgradetracker.data

enum class UpgradeCategory(val displayName: String) {
    BUILDING("Building"),
    TRAP("Trap"),
    HERO("Hero"),
    TROOP("Troop"),
    SPELL("Spell"),
    SIEGE("Siege Machine"),
    PET("Hero Pet"),
    BUILDER_BASE_BUILDING("Builder Base"),
    BUILDER_BASE_RESEARCH("Star Lab")
}

object CocDataCatalog {

    private val buildingNames = mapOf(
        1000000 to "Army Camp",
        1000001 to "Town Hall",
        1000002 to "Elixir Collector",
        1000003 to "Elixir Storage",
        1000004 to "Gold Mine",
        1000005 to "Gold Storage",
        1000006 to "Barracks",
        1000007 to "Laboratory",
        1000008 to "Cannon",
        1000009 to "Archer Tower",
        1000010 to "Wall",
        1000011 to "Wizard Tower",
        1000012 to "Air Defense",
        1000013 to "Mortar",
        1000014 to "Clan Castle",
        1000015 to "Builder's Hut",
        1000016 to "Communications Mast",
        1000019 to "Hidden Tesla",
        1000020 to "Spell Factory",
        1000021 to "X-Bow",
        1000023 to "Dark Elixir Drill",
        1000024 to "Dark Elixir Storage",
        1000026 to "Dark Barracks",
        1000027 to "Inferno Tower",
        1000028 to "Air Sweeper",
        1000029 to "Dark Spell Factory",
        1000031 to "Eagle Artillery",
        1000032 to "Bomb Tower",
        1000059 to "Workshop",
        1000064 to "B.O.B's Hut",
        1000067 to "Scattershot",
        1000068 to "Pet House",
        1000070 to "Blacksmith",
        1000071 to "Hero Hall",
        1000072 to "Spell Tower",
        1000077 to "Monolith",
        1000079 to "Multi-Gear Tower",
        1000084 to "Multi-Archer Tower",
        1000085 to "Ricochet Cannon",
        1000086 to "Revenge Tower",
        1000089 to "Firespitter",
        1000093 to "Helper Hut",
        1000097 to "Crafting Station",
        1000102 to "Super Wizard Tower",
        1000105 to "Guardian Shrine",
        1000106 to "Squad Barracks",
        1000107 to "Spiky Tower",
        1000108 to "Firecracker Tower",
        // Builder Base Buildings
        1000033 to "Wall (BB)",
        1000034 to "Builder Hall",
        1000035 to "Elixir Collector (BB)",
        1000036 to "Elixir Storage (BB)",
        1000037 to "Gold Mine (BB)",
        1000038 to "Gold Storage (BB)",
        1000039 to "Clock Tower",
        1000040 to "Builder Barracks",
        1000041 to "Double Cannon",
        1000042 to "Army Camp (BB)",
        1000043 to "Hidden Tesla (BB)",
        1000044 to "Cannon (BB)",
        1000045 to "Multi Mortar",
        1000046 to "Star Laboratory",
        1000047 to "B.O.T.O's Shack",
        1000048 to "Archer Tower (BB)",
        1000049 to "Reinforcement Camp",
        1000050 to "Firecrackers",
        1000051 to "Guard Post",
        1000052 to "Mega Tesla",
        1000053 to "Battle Machine Altar",
        1000054 to "Air Bombs",
        1000055 to "Crusher",
        1000056 to "Roaster",
        1000057 to "Giant Cannon",
        1000058 to "Gem Mine",
        1000063 to "Lava Launcher",
        1000065 to "B.O.B Control",
        1000078 to "O.T.T.O's Outpost",
        1000080 to "Battle Copter Altar",
        1000081 to "X-Bow (BB)",
        1000082 to "Healing Hut"
    )

    private val trapNames = mapOf(
        12000000 to "Bomb",
        12000001 to "Spring Trap",
        12000002 to "Giant Bomb",
        12000005 to "Air Bomb",
        12000006 to "Seeking Air Mine",
        12000008 to "Skeleton Trap",
        12000010 to "Spring Trap (BB)",
        12000011 to "Push Trap (BB)",
        12000013 to "Mine (BB)",
        12000014 to "Mega Mine (BB)",
        12000016 to "Tornado Trap",
        12000020 to "Giga Bomb"
    )

    private val heroNames = mapOf(
        28000000 to "Barbarian King",
        28000001 to "Archer Queen",
        28000002 to "Grand Warden",
        28000003 to "Battle Machine",
        28000004 to "Royal Champion",
        28000005 to "Battle Copter",
        28000006 to "Minion Prince",
        28000007 to "Dragon Duke"
    )

    private val unitNames = mapOf(
        4000000 to "Barbarian",
        4000001 to "Archer",
        4000002 to "Goblin",
        4000003 to "Giant",
        4000004 to "Wall Breaker",
        4000005 to "Balloon",
        4000006 to "Wizard",
        4000007 to "Healer",
        4000008 to "Dragon",
        4000009 to "P.E.K.K.A",
        4000010 to "Minion",
        4000011 to "Hog Rider",
        4000012 to "Valkyrie",
        4000013 to "Golem",
        4000015 to "Witch",
        4000017 to "Lava Hound",
        4000022 to "Bowler",
        4000023 to "Baby Dragon",
        4000024 to "Miner",
        // Builder Base Troops
        4000031 to "Raged Barbarian",
        4000032 to "Sneaky Archer",
        4000033 to "Beta Minion",
        4000034 to "Boxer Giant",
        4000035 to "Bomber",
        4000036 to "Power P.E.K.K.A",
        4000037 to "Cannon Cart",
        4000038 to "Drop Ship",
        4000041 to "Baby Dragon (BB)",
        4000042 to "Night Witch",
        // Siege & Later Troops
        4000051 to "Wall Wrecker",
        4000052 to "Battle Blimp",
        4000053 to "Yeti",
        4000058 to "Ice Golem",
        4000059 to "Electro Dragon",
        4000062 to "Stone Slammer",
        4000065 to "Dragon Rider",
        4000070 to "Hog Glider",
        4000075 to "Siege Barracks",
        4000082 to "Headhunter",
        4000087 to "Log Launcher",
        4000091 to "Flame Flinger",
        4000092 to "Battle Drill",
        4000095 to "Electro Titan",
        4000097 to "Apprentice Warden",
        4000106 to "Electrofire Wizard",
        4000109 to "Ruin Witch",
        4000110 to "Root Rider",
        4000123 to "Druid",
        4000132 to "Thrower",
        4000135 to "Troop Launcher",
        4000150 to "Furnace",
        4000177 to "Meteor Golem",
        4000188 to "Sky Wagon",
        // Squads (Squad Barracks)
        4000195 to "Barch Squad",
        4000196 to "Giant Wizard Squad",
        4000197 to "Wall Breaker Squad",
        4000198 to "Minion Squad",
        4000199 to "Balloon Squad",
        4000200 to "Golem Witch Squad",
        4000201 to "Hog Rider Squad",
        4000202 to "Miner Squad",
        4000203 to "Healer Squad",
        4000204 to "P.E.K.K.A Titan Squad",
        4000205 to "Dragons Squad",
        4000206 to "Baby Dragon Squad"
    )

    private val siegeMachineIds = setOf(
        4000051, 4000052, 4000062, 4000075, 4000087, 4000091, 4000092, 4000135, 4000188
    )

    private val spellNames = mapOf(
        26000000 to "Lightning Spell",
        26000001 to "Healing Spell",
        26000002 to "Rage Spell",
        26000003 to "Jump Spell",
        26000005 to "Freeze Spell",
        26000009 to "Poison Spell",
        26000010 to "Earthquake Spell",
        26000011 to "Haste Spell",
        26000016 to "Clone Spell",
        26000017 to "Skeleton Spell",
        26000028 to "Bat Spell",
        26000035 to "Invisibility Spell",
        26000053 to "Recall Spell",
        26000070 to "Overgrowth Spell",
        26000098 to "Revive Spell",
        26000109 to "Ice Block Spell",
        26000120 to "Totem Spell",
        26000123 to "Angry Spell",
        26000153 to "Heroic Spell"
    )

    private val petNames = mapOf(
        73000000 to "L.A.S.S.I",
        73000001 to "Mighty Yak",
        73000002 to "Electro Owl",
        73000003 to "Unicorn",
        73000004 to "Phoenix",
        73000007 to "Poison Lizard",
        73000008 to "Diggy",
        73000009 to "Frosty",
        73000010 to "Spirit Fox",
        73000011 to "Angry Jelly",
        73000016 to "Sneezy",
        73000017 to "Greedy Raven"
    )

    private val helperNames = mapOf(
        93000000 to "Builder's Apprentice",
        93000001 to "Lab Assistant",
        93000002 to "Alchemist",
        93000003 to "Prospector"
    )

    private val builderBaseUnitIds = setOf(
        4000031, 4000032, 4000033, 4000034, 4000035, 4000036,
        4000037, 4000038, 4000041, 4000042, 4000070, 4000106
    )

    /**
     * Required Home Village Laboratory level for each unit/spell/siege level (index 0 = Lv 1, index 1 = Lv 2, ...).
     * Level 1 is unlocked via Barracks / Spell Factory / Workshop (Lab level 0).
     */
    private val homeLabRequiredLevels: Map<Int, IntArray> = mapOf(
        // Troops & Siege Machines
        4000000 to intArrayOf(0, 1, 3, 5, 6, 7, 8, 9, 10, 12, 13, 14, 16, 17), // Barbarian
        4000001 to intArrayOf(0, 1, 3, 5, 6, 7, 8, 9, 10, 12, 13, 14, 15, 16, 17), // Archer
        4000002 to intArrayOf(0, 1, 3, 5, 6, 7, 8, 10, 13, 16, 17), // Goblin
        4000003 to intArrayOf(0, 2, 4, 5, 6, 7, 8, 9, 10, 11, 13, 14, 15, 16, 17), // Giant
        4000004 to intArrayOf(0, 2, 4, 5, 6, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17), // Wall Breaker
        4000005 to intArrayOf(0, 2, 4, 5, 6, 7, 9, 10, 11, 12, 14, 15, 16, 17), // Balloon
        4000006 to intArrayOf(0, 3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 14, 15, 16, 17), // Wizard
        4000007 to intArrayOf(0, 5, 6, 7, 9, 11, 12, 13, 14, 15, 16, 17), // Healer
        4000008 to intArrayOf(0, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17), // Dragon
        4000009 to intArrayOf(0, 6, 6, 7, 8, 8, 9, 10, 11, 13, 14, 15, 16, 17), // P.E.K.K.A
        4000010 to intArrayOf(0, 5, 6, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17), // Minion
        4000011 to intArrayOf(0, 5, 6, 6, 7, 8, 9, 10, 10, 11, 12, 13, 14, 15, 16, 17), // Hog Rider
        4000012 to intArrayOf(0, 6, 7, 7, 8, 9, 10, 11, 12, 13, 14, 15, 17), // Valkyrie
        4000013 to intArrayOf(0, 6, 7, 7, 8, 9, 9, 10, 10, 11, 12, 13, 14, 15, 16, 17), // Golem
        4000015 to intArrayOf(0, 7, 8, 9, 10, 13, 14, 16, 17), // Witch
        4000017 to intArrayOf(0, 7, 8, 9, 10, 11, 14, 16, 17), // Lava Hound
        4000022 to intArrayOf(0, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17), // Bowler
        4000023 to intArrayOf(0, 7, 8, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17), // Baby Dragon
        4000024 to intArrayOf(0, 8, 8, 9, 9, 10, 11, 12, 13, 14, 15, 16, 17), // Miner
        4000051 to intArrayOf(0, 10, 10, 11, 13, 16), // Wall Wrecker
        4000052 to intArrayOf(0, 10, 10, 11, 13, 16), // Battle Blimp
        4000053 to intArrayOf(0, 10, 11, 12, 13, 14, 15, 16, 17), // Yeti
        4000058 to intArrayOf(0, 9, 9, 10, 10, 12, 13, 14, 15), // Ice Golem
        4000059 to intArrayOf(0, 9, 10, 11, 12, 13, 14, 15, 16, 17), // Electro Dragon
        4000062 to intArrayOf(0, 10, 10, 11, 13, 16), // Stone Slammer
        4000065 to intArrayOf(0, 11, 12, 14, 15, 16, 17), // Dragon Rider
        4000075 to intArrayOf(0, 10, 10, 11, 14, 16), // Siege Barracks
        4000082 to intArrayOf(0, 10, 11, 16, 17), // Headhunter
        4000087 to intArrayOf(0, 10, 10, 11, 14, 16), // Log Launcher
        4000091 to intArrayOf(0, 10, 10, 11, 14, 17), // Flame Flinger
        4000092 to intArrayOf(0, 13, 13, 13, 15, 16), // Battle Drill
        4000095 to intArrayOf(0, 12, 13, 14, 16, 17), // Electro Titan
        4000097 to intArrayOf(0, 11, 12, 13), // Apprentice Warden
        4000109 to intArrayOf(0, 14, 15, 16, 17), // Ruin Witch
        4000110 to intArrayOf(0, 13, 14, 16, 17), // Root Rider
        4000123 to intArrayOf(0, 12, 13, 14, 15, 16, 17), // Druid
        4000132 to intArrayOf(0, 14, 15, 16, 17), // Thrower
        4000135 to intArrayOf(0, 14, 14, 15), // Troop Launcher
        4000150 to intArrayOf(0, 13, 14, 15), // Furnace
        4000177 to intArrayOf(0, 15, 16, 17), // Meteor Golem
        4000188 to intArrayOf(0, 15, 16, 16), // Sky Wagon
        // Squads (Squad Barracks)
        4000195 to intArrayOf(0, 17, 17), // Barch Squad
        4000196 to intArrayOf(0, 17, 17), // Giant Wizard Squad
        4000197 to intArrayOf(0, 17, 17), // Wall Breaker Squad
        4000198 to intArrayOf(0, 17, 17), // Minion Squad
        4000199 to intArrayOf(0, 17, 17), // Balloon Squad
        4000200 to intArrayOf(0, 17, 17), // Golem Witch Squad
        4000201 to intArrayOf(0, 17, 17), // Hog Rider Squad
        4000202 to intArrayOf(0, 17, 17), // Miner Squad
        4000203 to intArrayOf(0, 17, 17), // Healer Squad
        4000204 to intArrayOf(0, 17, 17), // P.E.K.K.A Titan Squad
        4000205 to intArrayOf(0, 17, 17), // Dragons Squad
        4000206 to intArrayOf(0, 17, 17), // Baby Dragon Squad
        // Spells
        26000000 to intArrayOf(0, 1, 2, 3, 6, 7, 8, 9, 10, 13, 14, 15, 16, 17), // Lightning Spell
        26000001 to intArrayOf(0, 2, 4, 5, 6, 7, 8, 11, 13, 14, 15, 16, 17), // Healing Spell
        26000002 to intArrayOf(0, 3, 4, 5, 6, 10, 16), // Rage Spell
        26000003 to intArrayOf(0, 5, 8, 11, 13), // Jump Spell
        26000005 to intArrayOf(0, 7, 8, 8, 8, 9, 10, 16), // Freeze Spell
        26000009 to intArrayOf(0, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17), // Poison Spell
        26000010 to intArrayOf(0, 6, 7, 8, 9, 12, 14, 16), // Earthquake Spell
        26000011 to intArrayOf(0, 7, 8, 8, 9, 15, 16, 17), // Haste Spell
        26000016 to intArrayOf(0, 8, 8, 9, 9, 11, 12, 13, 16), // Clone Spell
        26000017 to intArrayOf(0, 8, 8, 9, 10, 10, 11, 13), // Skeleton Spell
        26000028 to intArrayOf(0, 8, 8, 9, 10, 13, 15, 16, 17), // Bat Spell
        26000035 to intArrayOf(0, 9, 10, 11), // Invisibility Spell
        26000053 to intArrayOf(0, 11, 12, 13, 14, 15, 16), // Recall Spell
        26000070 to intArrayOf(0, 10, 12, 14, 16), // Overgrowth Spell
        26000098 to intArrayOf(0, 13, 14, 15, 16), // Revive Spell
        26000109 to intArrayOf(0, 12, 13, 14, 15, 16), // Ice Block Spell
        26000120 to intArrayOf(0, 14, 15, 16, 17), // Totem Spell
        26000123 to intArrayOf(0, 14, 15, 16), // Angry Spell
        26000153 to intArrayOf(0, 15, 16, 17) // Heroic Spell
    )

    fun getMaxLabBuildingLevelForTownHall(townHallLevel: Int): Int =
        if (townHallLevel < 3) 0 else (townHallLevel - 2).coerceIn(1, 17)

    fun getMaxStarLabBuildingLevelForBuilderHall(builderHallLevel: Int?): Int =
        if (builderHallLevel == null || builderHallLevel < 1) 0 else builderHallLevel.coerceIn(1, 10)

    /**
     * Returns the maximum researchable level for a Home Village troop, spell, or siege machine
     * at the given [labLevel], or null if the item ID is unknown or [labLevel] <= 0.
     */
    fun getMaxHomeLabResearchLevel(dataId: Int, labLevel: Int): Int? {
        if (labLevel <= 0) return null
        val reqLevels = homeLabRequiredLevels[dataId] ?: return null
        var maxLvl = 1
        for (i in reqLevels.indices) {
            if (reqLevels[i] <= labLevel) {
                maxLvl = i + 1
            }
        }
        return maxLvl
    }

    /**
     * Returns the maximum researchable level for a Builder Base troop at the given [starLabLevel],
     * or null if the item ID is not a known Builder Base troop or [starLabLevel] <= 0.
     */
    fun getMaxStarLabResearchLevel(dataId: Int, starLabLevel: Int): Int? {
        if (starLabLevel <= 0 || dataId !in builderBaseUnitIds) return null
        return starLabLevel.coerceIn(1, 10) * 2
    }

    fun getBuildingName(dataId: Int): String =
        buildingNames[dataId] ?: "Building (#$dataId)"

    fun getTrapName(dataId: Int): String =
        trapNames[dataId] ?: "Trap (#$dataId)"

    fun getHeroName(dataId: Int): String =
        heroNames[dataId] ?: "Hero (#$dataId)"

    fun getUnitName(dataId: Int): String =
        unitNames[dataId] ?: "Troop (#$dataId)"

    fun isSiegeMachine(dataId: Int): Boolean =
        dataId in siegeMachineIds

    fun getSpellName(dataId: Int): String =
        spellNames[dataId] ?: "Spell (#$dataId)"

    fun getPetName(dataId: Int): String =
        petNames[dataId] ?: "Pet (#$dataId)"

    private val craftedDefenseTypeNames = mapOf(
        103000000 to "Hook Tower",
        103000001 to "Flame Spinner",
        103000002 to "Crusher Mortar",
        103000003 to "Bomb Hive",
        103000004 to "Hero Bell",
        103000005 to "Light Beam",
        103000011 to "Hot Candle",
        103000012 to "Hero Hunter",
        103000013 to "Cake-A-Pult"
    )

    private val guardianNames = mapOf(
        107000000 to "Longshot",
        107000001 to "Smasher",
        107000008 to "Logger"
    )

    fun getCraftedDefenseName(typeId: Int): String =
        craftedDefenseTypeNames[typeId] ?: "Crafted Defense"

    fun getGuardianName(dataId: Int): String =
        guardianNames[dataId] ?: "Guardian"

    fun getHelperName(dataId: Int): String =
        helperNames[dataId] ?: "Helper (#$dataId)"
}

