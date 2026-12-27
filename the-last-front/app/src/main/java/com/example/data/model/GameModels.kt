package com.example.data.model

enum class CampaignId(val dbKey: String) {
    MOROZOV("morozov"),
    WW2_EASTERN_FRONT("ww2_eastern_front"),
}

enum class LocationType(val label: String) {
    STORY("Сюжетное место"),
    VILLAGE("Деревня"),
    RUINED_CITY("Разрушенный город"),
    FOREST("Лесной массив"),
    CAMP("Военный лагерь"),
    RAILWAY("Ж/д станция"),
    HOSPITAL("Госпиталь / Медпункт"),
    INDUSTRIAL("Промышленный район"),
    FACTORY("Заброшенная фабрика"),
    FORTIFICATION("Укрепления"),
    CROSSING("Переправа"),
    SECRET("Секретный объект"),
    BASE("База / Убежище"),
}

enum class QuestType(val label: String) {
    DOCUMENTS("Передача документов"),
    SEARCH_MISSING("Поиск товарищей"),
    MEDICAL("Помощь раненым"),
    ESCORT("Сопровождение"),
    SUPPLIES("Доставка припасов"),
    COMMS("Восстановление связи"),
    EXPLORE("Разведка руин"),
    RELIC("Поиск предмета"),
    COMMAND("Приказ командования"),
}

enum class CharacterRole(val label: String) {
    HERO("Главный герой"),
    SOLDIER("Боец подразделения"),
    OFFICER("Офицер"),
    MEDIC("Военный медик"),
    SIGNALER("Связист"),
    CIVILIAN("Мирный житель"),
    OPPONENT("Противник"),
}

enum class ArtifactCategory(val label: String) {
    LETTER("Письмо"),
    PHOTO("Фотография"),
    DOCUMENT("Военный документ"),
    MAP("Схема / Карта"),
    DIARY("Личная запись"),
    RELIC("Личная вещь"),
}

data class MapLocation(
    val id: String,
    val name: String,
    val type: LocationType,
    val mapX: Float, // normalized 0..1
    val mapY: Float, // normalized 0..1
    val sectorLabel: String,
    val summary: String,
    val historicalNote: String,
    val dangerLevel: Int, // 1..5
    val linkedQuestId: String? = null,
    val linkedArtifactId: String? = null,
    val linkedVehicleId: String? = null,
    val isSecret: Boolean = false,
    val liberationTarget: Boolean = false,
)

data class StoryChoice(
    val id: String,
    val label: String,
    val consequenceSummary: String,
    val moraleDelta: Int = 0,
    val suppliesDelta: Int = 0,
    val medkitsDelta: Int = 0,
    val fuelDelta: Int = 0,
    val civiliansDelta: Int = 0,
    val unlockArtifactId: String? = null,
    val completeQuestId: String? = null,
    val liberateLocationId: String? = null,
    val journalText: String,
)

data class StoryChapter(
    val index: Int,
    val romanNumeral: String,
    val title: String,
    val dateLabel: String,
    val locationId: String,
    val narrative: String,
    val emotionalBeat: String,
    val choices: List<StoryChoice>,
)

data class StoryQuest(
    val id: String,
    val title: String,
    val type: QuestType,
    val locationId: String,
    val chapterIndex: Int,
    val briefing: String,
    val consequence: String,
    val rewardSupplies: Int = 0,
    val rewardMorale: Int = 0,
    val rewardFuel: Int = 0,
    val rewardMedkits: Int = 0,
    val rewardCivilians: Int = 0,
    val unlockArtifactId: String? = null,
    val isMainStory: Boolean = true,
)

data class CharacterProfile(
    val id: String,
    val fullName: String,
    val callsignOrRank: String,
    val age: Int,
    val role: CharacterRole,
    val unitOrHome: String,
    val appearance: String,
    val personality: String,
    val story: String,
    val visualSlot: String, // transparent honest description, never inventing archive files
)

data class HistoricalVehicle(
    val id: String,
    val name: String,
    val hullNumber: String,
    val category: String,
    val year: String,
    val armament: String,
    val armorMm: Int,
    val maxSpeedKmh: Int,
    val fuelCapacity: Int,
    val crewCount: Int,
    val roleDescription: String,
    val battlefieldStatus: String,
    val routeName: String,
    val targetLocationId: String,
    val routeDistanceKm: Int,
    val fuelCost: Int,
    val cargoLabel: String,
)

data class HistoricalArtifact(
    val id: String,
    val title: String,
    val category: ArtifactCategory,
    val dateLabel: String,
    val authorOrSource: String,
    val locationId: String,
    val excerpt: String,
    val historicalContext: String,
)

data class HeroDossier(
    val fullName: String,
    val rank: String,
    val age: Int,
    val birthplace: String,
    val preWarProfession: String,
    val family: String,
    val motivation: String,
    val innerConflict: String,
    val uniformAndGear: String,
    val appearanceNote: String,
    val distinctiveMarker: String,
)

data class CampaignEnding(
    val id: String,
    val title: String,
    val conditionLabel: String,
    val epilogue: String,
)

data class InventoryItem(
    val id: String,
    val name: String,
    val category: String,
    val quantity: Int,
    val description: String,
)
