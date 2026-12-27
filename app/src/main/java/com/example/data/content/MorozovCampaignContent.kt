package com.example.data.content

import com.example.data.model.ArtifactCategory
import com.example.data.model.CampaignEnding
import com.example.data.model.HeroDossier
import com.example.data.model.HistoricalArtifact
import com.example.data.model.InventoryItem
import com.example.data.model.LocationType
import com.example.data.model.MapLocation
import com.example.data.model.QuestType
import com.example.data.model.StoryChapter
import com.example.data.model.StoryChoice
import com.example.data.model.StoryQuest

/**
 * Preserved original campaign of Alexey Morozov ("Каменский рубеж"),
 * aligned directly to the user's attached world map (img_kamensk_map.png).
 */
object MorozovCampaignContent {

    const val CAMPAIGN_TITLE = "THE LAST FRONT — КАМЕНСКИЙ РУБЕЖ"
    const val CAMPAIGN_SUBTITLE = "Существующая кампания Алексея Морозова (сохранена полностью)"

    val hero = HeroDossier(
        fullName = "Алексей Морозов",
        rank = "Командир группы / Выживший",
        age = 34,
        birthplace = "г. Каменск",
        preWarProfession = "Инженер-энергетик Каменской ГЭС",
        family = "Связь с семьёй оборвалась в первые дни кризиса; следы ведут к посёлку «Рудный» и заброшенному НИИ.",
        motivation = "Узнать правду о событиях на военной базе «Восток», спасти выживших Каменска и восстановить электропитание региона.",
        innerConflict = "Выбор между личным поиском близких и безопасностью всего региона.",
        uniformAndGear = "Тёмно-оливковая куртка с капюшоном, рюкзак с инструментом, охотничий карабин, фонарь и топорик.",
        appearanceNote = "Сохранена оригинальная внешность Алексея Морозова отдельно от героя кампании WWII.",
        distinctiveMarker = "Полевой планшет с картой региона Каменский (исследовано 42%).",
    )

    val locations: List<MapLocation> = listOf(
        MapLocation(
            id = "mor_kamensk",
            name = "Город Каменск",
            type = LocationType.BASE,
            mapX = 0.53f,
            mapY = 0.44f,
            sectorLabel = "Центр региона",
            summary = "Главный город с убежищем (сохранением), медпунктом и торговцем припасами.",
            historicalNote = "Опорная точка оригинального сюжета Алексея Морозова.",
            dangerLevel = 2,
            linkedQuestId = "mor_q_city",
        ),
        MapLocation(
            id = "mor_ges",
            name = "ГЭС «Северная»",
            type = LocationType.INDUSTRIAL,
            mapX = 0.27f,
            mapY = 0.14f,
            sectorLabel = "Северный узел",
            summary = "Плотина и машинный зал, от которых зависит свет в Каменске.",
            historicalNote = "Ключевой инфраструктурный объект региона.",
            dangerLevel = 3,
        ),
        MapLocation(
            id = "mor_sosnovka",
            name = "Деревня Сосновка",
            type = LocationType.VILLAGE,
            mapX = 0.22f,
            mapY = 0.27f,
            sectorLabel = "Северо-запад",
            summary = "Тихая деревня с торговой точкой и запасом провизии.",
            historicalNote = "Мирный привал на пути к озеру Глухому.",
            dangerLevel = 1,
        ),
        MapLocation(
            id = "mor_factory",
            name = "Заброшенная фабрика",
            type = LocationType.FACTORY,
            mapX = 0.28f,
            mapY = 0.46f,
            sectorLabel = "Западный берег",
            summary = "Сюжетная метка на пути от озера Глухого к мосту в Каменск.",
            historicalNote = "Здесь хранятся важные сведения о перебоях связи.",
            dangerLevel = 4,
            linkedQuestId = "mor_q_factory",
        ),
        MapLocation(
            id = "mor_base_east",
            name = "Военная база «Восток»",
            type = LocationType.CAMP,
            mapX = 0.66f,
            mapY = 0.26f,
            sectorLabel = "Северо-восток",
            summary = "Укреплённый периметр с командным пунктом и старыми архивами.",
            historicalNote = "Военный объект оригинального сюжета.",
            dangerLevel = 4,
        ),
        MapLocation(
            id = "mor_rudny",
            name = "Разрушенный посёлок «Рудный»",
            type = LocationType.RUINED_CITY,
            mapX = 0.90f,
            mapY = 0.43f,
            sectorLabel = "Восточный склон",
            summary = "Сюжетная точка в разрушенном шахтёрском посёлке.",
            historicalNote = "Одна из ключевых глав поиска семьи.",
            dangerLevel = 4,
            linkedQuestId = "mor_q_rudny",
        ),
        MapLocation(
            id = "mor_station",
            name = "Ж/д станция Каменская",
            type = LocationType.RAILWAY,
            mapX = 0.29f,
            mapY = 0.72f,
            sectorLabel = "Южный путь",
            summary = "Станция, соединяющая регион с внешними дорогами.",
            historicalNote = "Выход к южным полям и деревне Заречье.",
            dangerLevel = 2,
        ),
        MapLocation(
            id = "mor_zarechye",
            name = "Деревня Заречье",
            type = LocationType.VILLAGE,
            mapX = 0.42f,
            mapY = 0.83f,
            sectorLabel = "Южный берег",
            summary = "Небольшая деревня с торговцем и переправой.",
            historicalNote = "Надёжный ориентир в южной части карты.",
            dangerLevel = 1,
        ),
        MapLocation(
            id = "mor_bunker",
            name = "Секретный бункер",
            type = LocationType.SECRET,
            mapX = 0.86f,
            mapY = 0.62f,
            sectorLabel = "Закрытый сектор",
            summary = "Скрытый вход в горах к северу от заброшенного НИИ.",
            historicalNote = "Секретная локация основной кампании.",
            dangerLevel = 5,
            isSecret = true,
        ),
        MapLocation(
            id = "mor_nii",
            name = "Заброшенный НИИ",
            type = LocationType.SECRET,
            mapX = 0.91f,
            mapY = 0.78f,
            sectorLabel = "Юго-восток",
            summary = "Секретный исследовательский комплекс в глубине региона.",
            historicalNote = "Ключ к финальным концовкам кампании Морозова.",
            dangerLevel = 5,
            isSecret = true,
        ),
        MapLocation(
            id = "mor_polyanskoe",
            name = "Деревня Полянское",
            type = LocationType.VILLAGE,
            mapX = 0.84f,
            mapY = 0.29f,
            sectorLabel = "Восточный тракт",
            summary = "Деревня за военной базой с запасами и торговой лавкой.",
            historicalNote = "Важный узел снабжения на пути к «Рудному».",
            dangerLevel = 2,
        ),
    )

    val chapters: List<StoryChapter> = listOf(
        StoryChapter(
            index = 0,
            romanNumeral = "I",
            title = "Возвращение в Каменск",
            dateLabel = "День 1 · Сохранение активно",
            locationId = "mor_kamensk",
            narrative = "Алексей Морозов стоит у моста на окраине Каменска. Регион исследован на 42%, а новая историческая кампания «Восточный фронт» добавлена отдельным режимом и никак не затрагивает ваш путь в Каменске.",
            emotionalBeat = "«Каменск всё ещё держится — значит, у нас есть шанс».",
            choices = listOf(
                StoryChoice(
                    id = "mor_ch1_factory",
                    label = "Осмотреть заброшенную фабрику у реки",
                    consequenceSummary = "+12 припасы, +8 мораль, отметка в журнале.",
                    suppliesDelta = 12,
                    moraleDelta = 8,
                    completeQuestId = "mor_q_factory",
                    journalText = "На заброшенной фабрике Алексей нашёл рабочий журнал смены и следы недавнего привала.",
                ),
                StoryChoice(
                    id = "mor_ch1_rudny",
                    label = "Направиться в разрушенный посёлок «Рудный»",
                    consequenceSummary = "+15 мораль, обнаружена старая записка.",
                    moraleDelta = 15,
                    unlockArtifactId = "mor_art_note",
                    completeQuestId = "mor_q_rudny",
                    journalText = "Среди обрушенных домов «Рудного» удалось отыскать радиозапись с координатами бункера.",
                ),
            ),
        ),
    )

    val quests: List<StoryQuest> = listOf(
        StoryQuest(
            id = "mor_q_city",
            title = "Опорный пункт Каменск",
            type = QuestType.COMMAND,
            locationId = "mor_kamensk",
            chapterIndex = 0,
            briefing = "Проверить убежище, медпункт и запасы в центре города Каменск.",
            consequence = "Укрепляет безопасную зону сохранения.",
            rewardSupplies = 10,
            rewardMorale = 10,
        ),
        StoryQuest(
            id = "mor_q_factory",
            title = "Свет на западном берегу",
            type = QuestType.EXPLORE,
            locationId = "mor_factory",
            chapterIndex = 0,
            briefing = "Изучить метку на заброшенной фабрике и восстановить журнал щитовой.",
            consequence = "Приближает запуск ГЭС «Северная».",
            rewardSupplies = 15,
            rewardFuel = 10,
        ),
        StoryQuest(
            id = "mor_q_rudny",
            title = "След в «Рудном»",
            type = QuestType.SEARCH_MISSING,
            locationId = "mor_rudny",
            chapterIndex = 0,
            briefing = "Обыскать разрушенный посёлок «Рудный» на востоке карты.",
            consequence = "Раскрывает координаты секретного бункера.",
            rewardMorale = 15,
            unlockArtifactId = "mor_art_note",
        ),
    )

    val artifacts: List<HistoricalArtifact> = listOf(
        HistoricalArtifact(
            id = "mor_art_note",
            title = "Записка со щитовой ГЭС",
            category = ArtifactCategory.DOCUMENT,
            dateLabel = "Архив Каменска",
            authorOrSource = "Алексей Морозов",
            locationId = "mor_rudny",
            excerpt = "«Если связь пропадёт — встречаемся в убежище у моста в Каменске. Ключи от бункера оставили в журнале смены».",
            historicalContext = "Сохранившийся элемент оригинальной сюжетной линии Каменского региона.",
        ),
    )

    val inventory: List<InventoryItem> = listOf(
        InventoryItem("inv_map", "Карта Каменского региона", "Навигация", 1, "Исследовано 42%. Все открытые маркеры сохранены."),
        InventoryItem("inv_med", "Полевая аптечка", "Медицина", 3, "Используется в медпункте Каменска и на переходах."),
        InventoryItem("inv_radio", "Портативная рация", "Связь", 1, "Позволяет принимать сигналы с ГЭС «Северная»."),
        InventoryItem("inv_ration", "Сухой паёк", "Припасы", 5, "Запас на переход до «Рудного» и базы «Восток»."),
    )

    val endings: List<CampaignEnding> = listOf(
        CampaignEnding(
            id = "mor_end_saved",
            title = "Сохранившийся Каменск",
            conditionLabel = "Все существующие концовки сохранены без изменений",
            epilogue = "Сюжетная линия Алексея Морозова остаётся полностью доступной и независимой от кампании WORLD WAR II — EASTERN FRONT.",
        ),
    )
}
