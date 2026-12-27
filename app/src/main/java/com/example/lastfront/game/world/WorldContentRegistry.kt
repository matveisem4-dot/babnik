package com.example.lastfront.game.world

import com.example.lastfront.engine.math.Vec3
import com.example.lastfront.game.ai.WorldNPC
import com.example.lastfront.game.core.ItemCategory
import com.example.lastfront.game.core.NPCRole
import com.example.lastfront.game.core.RegionId

data class WorldBuilding(
    val id: String,
    val region: RegionId,
    val name: String,
    val pos: Vec3,
    val width: Float,
    val depth: Float,
    val height: Float,
    val isEnterable: Boolean,
    val interiorDescription: String = "",
    val containsDocumentId: String? = null,
    val containsSecretId: String? = null,
    val shopId: String? = null,
    val hasMedpunkt: Boolean = false,
    val hasSafehouse: Boolean = false
)

data class WorldSecret(
    val id: String,
    val region: RegionId,
    val title: String,
    val description: String,
    val pos: Vec3,
    val isEasterEgg: Boolean = false,
    val hiddenFromMap: Boolean = true,
    val rewardRubles: Int = 250,
    val grantsDocumentId: String? = null
)

data class CollectibleDocument(
    val id: String,
    val title: String,
    val category: ItemCategory,
    val region: RegionId,
    val summary: String,
    val isSecretOrderEvidence: Boolean = false
)

data class RandomWorldEvent(
    val id: String,
    val title: String,
    val description: String,
    val moneyReward: Int = 0,
    val reputationDelta: Int = 0,
    val grantsItemId: String? = null
)

object WorldContentRegistry {

    val documents: List<CollectibleDocument> = listOf(
        CollectibleDocument("doc_secret_order_1", "Приказ №114 (часть I)", ItemCategory.DOCUMENT, RegionId.DUBOVKA, "Запечатанный приказ о переброске роты без прикрытия.", true),
        CollectibleDocument("doc_secret_order_2", "Шифровальный журнал высоты 194", ItemCategory.DOCUMENT, RegionId.HEIGHT_194, "Перехваченная таблица сигналов между штабом и противником.", true),
        CollectibleDocument("doc_secret_order_3", "Списки «неблагонадёжных»", ItemCategory.DOCUMENT, RegionId.FACTORY_CITY, "Скрытые бумаги из заброшенной типографии.", true),
        CollectibleDocument("doc_secret_order_4", "Радиограмма «Чёрного узла»", ItemCategory.DOCUMENT, RegionId.MILITARY_BASE, "Подтверждение утечки координат перед штурмом.", true),
        CollectibleDocument("doc_secret_order_5", "Папка «ЧЁРНЫЙ ЛИСТ»", ItemCategory.DOCUMENT, RegionId.HIDDEN_VAULT, "Полное досье о тайном сговоре в секторе.", true),
        CollectibleDocument("doc_final_evidence", "Итоговый протокол расследования", ItemCategory.DOCUMENT, RegionId.NEMAN_BRIDGE, "Собранные показания свидетелей переправы.", true),
        CollectibleDocument("doc_radio_cipher", "Радиошифр связиста", ItemCategory.DOCUMENT, RegionId.DUBOVKA, "Ключ к частотам 1944 года."),
        CollectibleDocument("doc_mine_scheme", "Схема минных полей", ItemCategory.DOCUMENT, RegionId.PINE_FOREST, "Карта безопасных проходов через сосновый бор."),
        CollectibleDocument("doc_stranger_note", "Записка Незнакомца", ItemCategory.LETTER, RegionId.PINE_FOREST, "«Ищи старый вагон у заброшенной станции...»"),
        CollectibleDocument("doc_beekeeper_key", "Ключ пасечника", ItemCategory.KEY, RegionId.HEIGHT_194, "Отпирает дом без хозяина."),
        CollectibleDocument("doc_artillery_code", "Код батареи «Катюш»", ItemCategory.DOCUMENT, RegionId.FACTORY_CITY, "Координаты огневого вала."),
        CollectibleDocument("doc_traitor_clue", "Имя связного", ItemCategory.DOCUMENT, RegionId.FACTORY_CITY, "Зашифрованные инициалы, ведущие к базе."),
        CollectibleDocument("doc_vault_key", "Ключ от архива", ItemCategory.KEY, RegionId.MILITARY_BASE, "Тяжёлый стальной ключ от скрытого помещения."),
        CollectibleDocument("letter_scout_wife", "Письмо пропавшего разведчика", ItemCategory.LETTER, RegionId.PINE_FOREST, "Трогательные строки домой о надежде на весну."),
        CollectibleDocument("letter_to_anna", "Письмо Алексея Анне", ItemCategory.LETTER, RegionId.FACTORY_CITY, "«Я обязательно вернусь. Береги нашу память.»"),
        CollectibleDocument("letter_will_ivan", "Завещание Ивану", ItemCategory.LETTER, RegionId.NEMAN_BRIDGE, "«Если меня не станет — присмотри за всем, брат.»"),
        CollectibleDocument("letter_last_anna", "Последнее письмо жене", ItemCategory.LETTER, RegionId.NEMAN_BRIDGE, "«Встретимся под мирным небом.»"),
        CollectibleDocument("doc_kamensk_registry", "Городской реестр Каменска", ItemCategory.DOCUMENT, RegionId.KAMENSK_CITY, "Журнал эвакуации жителей и список уцелевших складов."),
        CollectibleDocument("doc_dam_blueprint", "Схема шлюзов ГЭС «Северная»", ItemCategory.DOCUMENT, RegionId.HYDRO_DAM, "Технические чертежи плотины и кабельных тоннелей."),
        CollectibleDocument("doc_rudny_manifest", "Отчёт шахты «Рудный»", ItemCategory.DOCUMENT, RegionId.RUDNY_SETTLEMENT, "Записи о секретной руде и вывозе ящиков в НИИ."),
        CollectibleDocument("doc_nii_dossier", "Протокол НИИ «Горизонт»", ItemCategory.DOCUMENT, RegionId.ABANDONED_NII, "Сверхсекретная папка о спецоперациях в Каменском районе.", true)
    )

    val secrets: List<WorldSecret> = listOf(
        WorldSecret(
            id = "sec_abandoned_station",
            region = RegionId.ABANDONED_STATION,
            title = "Заброшенная станция Каменская",
            description = "Старый перрон с пустым санитарным эшелоном и аудиодневником начальника станции.",
            pos = Vec3(-18f, 0f, -14f),
            hiddenFromMap = true,
            rewardRubles = 350,
            grantsDocumentId = "doc_secret_order_1"
        ),
        WorldSecret(
            id = "sec_lonely_house",
            region = RegionId.LONELY_HOUSE,
            title = "Дом без хозяина",
            description = "На столе нетронутый чайник, выцветшие фотографии и письма, которые некому забрать.",
            pos = Vec3(14f, 0f, 8f),
            hiddenFromMap = true,
            rewardRubles = 250,
            grantsDocumentId = "letter_scout_wife"
        ),
        WorldSecret(
            id = "sec_hidden_vault",
            region = RegionId.HIDDEN_VAULT,
            title = "Секретный бункер с архивом",
            description = "Бетонная комната под водонапорной башней, полная секретных папок.",
            pos = Vec3(0f, 0f, -18f),
            hiddenFromMap = true,
            rewardRubles = 500,
            grantsDocumentId = "doc_secret_order_5"
        ),
        WorldSecret(
            id = "sec_stranger_encounters",
            region = RegionId.PINE_FOREST,
            title = "Тайна Незнакомца",
            description = "Молчаливый наблюдатель, появляющийся в разных уголках карты в туман.",
            pos = Vec3(-12f, 0f, -6f),
            isEasterEgg = true,
            hiddenFromMap = true,
            rewardRubles = 300,
            grantsDocumentId = "doc_stranger_note"
        ),
        WorldSecret(
            id = "sec_audio_diary",
            region = RegionId.FACTORY_CITY,
            title = "Аудиодневник инженера",
            description = "Пластинка в цеху, сохранившая последний голос перед эвакуацией завода.",
            pos = Vec3(16f, 0f, -10f),
            isEasterEgg = true,
            hiddenFromMap = true,
            rewardRubles = 300
        ),
        WorldSecret(
            id = "sec_mountain_cache",
            region = RegionId.MOUNTAIN_PASS,
            title = "Тайник на горном перевале",
            description = "Забытый ящик с редким компасом и старинным фотоаппаратом.",
            pos = Vec3(-10f, 0f, 12f),
            isEasterEgg = true,
            hiddenFromMap = true,
            rewardRubles = 400
        ),
        WorldSecret(
            id = "sec_black_cave",
            region = RegionId.SECRET_CAVE,
            title = "Грот Чёрных скал",
            description = "Спрятанный партизанский арсенал в расщелине за водопадом.",
            pos = Vec3(0f, 0f, -7.2f),
            hiddenFromMap = true,
            rewardRubles = 450,
            grantsDocumentId = "doc_dam_blueprint"
        ),
        WorldSecret(
            id = "sec_abandoned_nii",
            region = RegionId.ABANDONED_NII,
            title = "Лаборатория №4 НИИ",
            description = "Запечатанный сейф с протоколами исследований и кодами штаба.",
            pos = Vec3(4.5f, 0f, -9.2f),
            hiddenFromMap = true,
            rewardRubles = 600,
            grantsDocumentId = "doc_nii_dossier"
        )
    )

    val buildings: List<WorldBuilding> = listOf(
        // Дубовка
        WorldBuilding("bld_dubovka_barn", RegionId.DUBOVKA, "Кирпичный амбар", Vec3(-6f, 0f, -10f), 6.5f, 5f, 3.8f, true, "Пробитая крыша, мешки с песком и пулемётная позиция.", containsDocumentId = "doc_secret_order_1"),
        WorldBuilding("bld_dubovka_shop", RegionId.DUBOVKA, "Лавка у околицы", Vec3(9f, 0f, 6f), 5.5f, 4.5f, 3.2f, true, "Прилавок торговки Марии, ящики с бинтами и патронами.", shopId = "shop_village"),
        WorldBuilding("bld_dubovka_safe", RegionId.DUBOVKA, "Убежище (Изба у поля)", Vec3(-12f, 0f, 12f), 5.5f, 4.5f, 3.4f, true, "Тёплая печь, чистая вода и надёжный погреб для отдыха.", hasSafehouse = true),

        // Лесной массив «Заречный»
        WorldBuilding("bld_forest_bunker", RegionId.PINE_FOREST, "Железобетонный дзот", Vec3(0f, 0f, -12f), 5.4f, 4.4f, 2.8f, true, "Холодный бетон, запах пороха и карты минных полей.", containsDocumentId = "doc_mine_scheme"),

        // Заброшенная фабрика
        WorldBuilding("bld_city_store", RegionId.FACTORY_CITY, "Лавка у фабрики", Vec3(-9f, 0f, 4f), 7f, 6f, 4.2f, true, "Бывшая проходная завода. Виктор заведует скупкой трофеев.", shopId = "shop_city"),
        WorldBuilding("bld_city_house", RegionId.FACTORY_CITY, "Старая типография", Vec3(10f, 0f, -8f), 6.5f, 5.5f, 4.0f, true, "Запах типографской краски и спрятанные списки.", containsDocumentId = "doc_secret_order_3"),

        // Военная база «Восток»
        WorldBuilding("bld_base_hq", RegionId.MILITARY_BASE, "Командный бункер «Восток»", Vec3(0f, 0f, -14f), 8f, 6f, 3.5f, true, "Радиоузел, железный сейф и столы штаба.", containsDocumentId = "doc_secret_order_4", shopId = "shop_quartermaster"),

        // Станция, дом без хозяина, секретный бункер
        WorldBuilding("bld_station_hall", RegionId.ABANDONED_STATION, "Зал ожидания ст. Каменская", Vec3(0f, 0f, -6f), 9f, 5f, 4.5f, true, "Застывшие часы на 04:15 и пыльный журнал отправлений.", containsSecretId = "sec_abandoned_station"),
        WorldBuilding("bld_lonely_house", RegionId.LONELY_HOUSE, "Дом без хозяина", Vec3(0f, 0f, -4f), 6f, 5f, 3.5f, true, "Тихая горница с фотографиями и письмами.", containsSecretId = "sec_lonely_house"),
        WorldBuilding("bld_hidden_vault", RegionId.HIDDEN_VAULT, "Секретный архив", Vec3(0f, 0f, -8f), 7f, 6f, 3.4f, true, "Ряды железных шкафов с папками «Совершенно секретно».", containsSecretId = "sec_hidden_vault", containsDocumentId = "doc_secret_order_5"),

        // Город Каменск (Центральный город 15x12 км карты)
        WorldBuilding("bld_kamensk_hall", RegionId.KAMENSK_CITY, "Ратуша и площадь Каменска", Vec3(0f, 0f, -16f), 11f, 8f, 9.5f, true, "Центральное каменное здание города с часовой башней и городским архивом.", containsDocumentId = "doc_kamensk_registry"),
        WorldBuilding("bld_kamensk_shop", RegionId.KAMENSK_CITY, "Универмаг «Каменск»", Vec3(-14f, 0f, 2f), 7f, 6f, 4.6f, true, "Большой городской рынок с оружием, гранатами и скупщиками шкур.", shopId = "shop_kamensk"),
        WorldBuilding("bld_kamensk_med", RegionId.KAMENSK_CITY, "Медпункт Каменска", Vec3(14f, 0f, 3f), 6f, 5f, 3.4f, true, "Полевой лазарет с красным крестом: полное лечение ран и перевязка.", hasMedpunkt = true),
        WorldBuilding("bld_kamensk_safe", RegionId.KAMENSK_CITY, "Убежище у речного порта", Vec3(-8f, 0f, 14f), 6.5f, 5.5f, 4.2f, true, "Укреплённый подвал у причала: здесь можно отдохнуть и сохранить игру.", hasSafehouse = true),

        // ГЭС «Северная»
        WorldBuilding("bld_hydro_turbine", RegionId.HYDRO_DAM, "Турбинный зал ГЭС «Северная»", Vec3(-10f, 0f, -8f), 9f, 6f, 5.0f, true, "Шум воды, щитовые панели и чертежи плотины.", containsDocumentId = "doc_dam_blueprint"),

        // Деревня Сосновка
        WorldBuilding("bld_sosnovka_shop", RegionId.SOSNOVKA, "Лавка в Сосновке", Vec3(8f, 0f, 4f), 5.5f, 4.5f, 3.2f, true, "Свежий хлеб, бинты и патроны для винтовки.", shopId = "shop_sosnovka"),
        WorldBuilding("bld_sosnovka_med", RegionId.SOSNOVKA, "Фельдшерский медпункт", Vec3(-9f, 0f, -2f), 5.5f, 4.5f, 3.2f, true, "Сельский медпункт: бесплатная перевязка и восстановление сил.", hasMedpunkt = true),
        WorldBuilding("bld_sosnovka_safe", RegionId.SOSNOVKA, "Убежище лесника", Vec3(-4f, 0f, 14f), 5.5f, 4.5f, 3.2f, true, "Спокойная изба с точкой сохранения.", hasSafehouse = true),

        // Озеро Глухое и база «Берег»
        WorldBuilding("bld_bereg_camp", RegionId.LAKE_GLUKHOE, "База отдыха «Берег» (Убежище)", Vec3(-6f, 0f, 8f), 7f, 5f, 3.6f, true, "Деревянный приют у самой воды — отличное место для охоты и отдыха.", hasSafehouse = true),

        // Деревня Полянское
        WorldBuilding("bld_polyanskoe_shop", RegionId.POLYANSKOE, "Восточная лавка «Полянское»", Vec3(8f, 0f, -2f), 5.5f, 4.5f, 3.2f, true, "Прилавок Дарьи Ильиничны с боеприпасами и пайками.", shopId = "shop_polyanskoe"),
        WorldBuilding("bld_polyanskoe_safe", RegionId.POLYANSKOE, "Убежище у околицы", Vec3(-10f, 0f, 8f), 5.5f, 4.5f, 3.2f, true, "Скрытый хутор с точкой сохранения.", hasSafehouse = true),

        // Разрушенный посёлок «Рудный»
        WorldBuilding("bld_rudny_office", RegionId.RUDNY_SETTLEMENT, "Контора шахты «Рудный»", Vec3(0f, 0f, -12f), 7f, 5.5f, 4.0f, true, "Разбитые витрины, журналы отгрузки руды и следы вражеской колонны.", containsDocumentId = "doc_rudny_manifest"),

        // Болота «Тихие»
        WorldBuilding("bld_swamp_hut", RegionId.QUIET_SWAMP, "Заимка у топей", Vec3(-10f, 0f, 6f), 5.2f, 4.4f, 3.0f, true, "Хлипкий сруб на сваях над болотом; внутри сухие дрова и аптечка.", hasSafehouse = true),

        // Секретная пещера и Заброшенный НИИ
        WorldBuilding("bld_secret_cave", RegionId.SECRET_CAVE, "Вход в пещеру Чёрных скал", Vec3(0f, 0f, -12f), 7.5f, 6.5f, 4.5f, true, "Холодный каменный грот с ящиками армейского снабжения.", containsSecretId = "sec_black_cave"),
        WorldBuilding("bld_abandoned_nii", RegionId.ABANDONED_NII, "Главный корпус НИИ", Vec3(0f, 0f, -14f), 10f, 7f, 6.0f, true, "Заброшенные лаборатории, приборы и стальной сейф с протоколами.", containsSecretId = "sec_abandoned_nii", containsDocumentId = "doc_nii_dossier")
    )

    val randomEvents: List<RandomWorldEvent> = listOf(
        RandomWorldEvent("evt_courier", "Потерянный курьер", "В канаве у дороги найден велосипед связиста с целой сумкой.", moneyReward = 120, reputationDelta = +2),
        RandomWorldEvent("evt_patrol", "Застава у перекрёстка", "Проходящий патруль делится новостями о погоде и ценах в городе.", reputationDelta = +1),
        RandomWorldEvent("evt_stash", "Схрон с аптечками", "Под старой берёзой спрятан герметичный ящик с бинтами.", grantsItemId = "medkit_bandages"),
        RandomWorldEvent("evt_stranger", "Тень Незнакомца", "Фигура в пальто на секунду мелькает между деревьями и исчезает.", reputationDelta = 0)
    )

    fun createWorldNPCs(): List<WorldNPC> = listOf(
        WorldNPC(
            id = "npc_merchant_maria",
            name = "Мария Петровна",
            role = NPCRole.MERCHANT,
            pos = Vec3(6.2f, 0f, 8.8f),
            workPos = Vec3(6.2f, 0f, 8.8f),
            homePos = Vec3(9.0f, 0f, 9.6f),
            personality = "Бережливая, но справедливая торговка",
            defaultGreeting = "Заходи, солдат! Бинты, патроны, консервы — всё по честной цене.",
            hostileGreeting = "Люди говорят о тебе недоброе... Сегодня цены выше.",
            wifeGreeting = "Аннушка... Крепись, милая. Для тебя всё по себестоимости.",
            ivanInvestigationGreeting = "Иван? Я видела, кто выходил из штаба ночью. Поговорим тихо.",
            ivanLegacyGreeting = "Память об Алексее жива. Его все в округе уважали.",
            shopId = "shop_village",
            region = RegionId.DUBOVKA
        ),
        WorldNPC(
            id = "npc_merchant_viktor",
            name = "Виктор Захаров",
            role = NPCRole.MERCHANT,
            pos = Vec3(-6.2f, 0f, 7.8f),
            workPos = Vec3(-6.2f, 0f, 7.8f),
            homePos = Vec3(-9.0f, 0f, 8.6f),
            personality = "Опытный городской торговец трофеями",
            defaultGreeting = "Оружие, боезапас, редкие находки. Покупаю и продаю!",
            hostileGreeting = "Охрана рядом, держи руки на виду.",
            wifeGreeting = "Простите за утрату, Анна. Чем смогу — помогу.",
            ivanInvestigationGreeting = "Твои бумаги стоят дорого, но правда дороже.",
            ivanLegacyGreeting = "Алексей оставил достойный след. Выбирай, что нужно.",
            shopId = "shop_city",
            region = RegionId.FACTORY_CITY
        ),
        WorldNPC(
            id = "npc_quartermaster",
            name = "Старшина Баранов",
            role = NPCRole.MERCHANT,
            pos = Vec3(2.8f, 0f, -9.8f),
            workPos = Vec3(2.8f, 0f, -9.8f),
            homePos = Vec3(5.6f, 0f, -10.0f),
            personality = "Строгий армейский интендант",
            defaultGreeting = "Склад работает по расписанию. Патроны и гранаты под учёт.",
            hostileGreeting = "С твоей репутацией — только через проверку комендатуры!",
            shopId = "shop_quartermaster",
            region = RegionId.MILITARY_BASE
        ),
        WorldNPC(
            id = "npc_kovalev",
            name = "Сержант Ковалёв",
            role = NPCRole.ALLY,
            pos = Vec3(-3.0f, 0f, 18.0f),
            personality = "Верный боевой товарищ",
            defaultGreeting = "Алексей, держи строй! Прикрою спину.",
            hostileGreeting = "Не узнаю тебя, Алексей... Что происходит?",
            wifeGreeting = "Анна... Мы сделали всё, что могли. Прости нас.",
            ivanInvestigationGreeting = "Иван, я готов дать показания о той ночи на мосту.",
            ivanLegacyGreeting = "Стоим за память о нашем друге."
        ),
        WorldNPC(
            id = "npc_ivan",
            name = "Иван Иванов",
            role = NPCRole.STORY,
            pos = Vec3(3.2f, 0f, 17.5f),
            personality = "Стойкий, несломленный фронтовой друг",
            defaultGreeting = "Мы ещё повоюем, Алексей. До победного конца.",
            hostileGreeting = "Не переходи черту, брат.",
            wifeGreeting = "Анна, если понадобится помощь — мой дом всегда открыт.",
            ivanInvestigationGreeting = "Я найду каждого, кто был в этом замешан.",
            ivanLegacyGreeting = "Обещание, данное Алексею, я сдержу."
        ),
        WorldNPC(
            id = "npc_civilian_elena",
            name = "Елена, жительница",
            role = NPCRole.CIVILIAN,
            pos = Vec3(5.5f, 0f, 12.0f),
            workPos = Vec3(5.5f, 0f, 12.0f),
            homePos = Vec3(9.5f, 0f, 14.0f),
            personality = "Осторожная свидетельница событий",
            defaultGreeting = "Слава богу, стрельба стихла... Может, скоро домой вернёмся.",
            hostileGreeting = "Пожалуйста, уходите! Я ничего не скажу!",
            wifeGreeting = "Анна, я слышала, в городе шепчутся о странном приказе в ту ночь."
        ),
        WorldNPC(
            id = "npc_guard_sergei",
            name = "Постовой Сергей",
            role = NPCRole.GUARD,
            pos = Vec3(-6.0f, 0f, 11.0f),
            workPos = Vec3(-6.0f, 0f, 11.0f),
            homePos = Vec3(-6.0f, 0f, 14.0f),
            personality = "Следит за порядком и репутацией",
            defaultGreeting = "Порядок на участке соблюдается. Проходи, боец.",
            hostileGreeting = "Стой! Поступила жалоба. Придётся заплатить штраф или пройти в комендатуру."
        ),
        WorldNPC(
            id = "npc_stranger",
            name = "Незнакомец",
            role = NPCRole.STRANGER,
            pos = Vec3(-12.0f, 0f, -6.0f),
            workPos = Vec3(-12.0f, 0f, -6.0f),
            homePos = Vec3(-16.0f, 0f, -10.0f),
            personality = "Загадочный наблюдатель",
            defaultGreeting = "Не всё то правда, что в газетах печатают. Ищи станцию и дом без хозяина.",
            hostileGreeting = "Спешка — враг правды.",
            wifeGreeting = "Выстрел был не случайным, Анна. Ищите человека с ключом.",
            ivanInvestigationGreeting = "Наконец-то кто-то собрал все страницы.",
            ivanLegacyGreeting = "Долгая жизнь — лучшая награда тому, кто выстоял."
        ),
        WorldNPC(
            id = "npc_medic_olga",
            name = "Медсестра Ольга",
            role = NPCRole.CIVILIAN,
            pos = Vec3(4.5f, 0f, 10.0f),
            workPos = Vec3(4.5f, 0f, 10.0f),
            homePos = Vec3(7.5f, 0f, 13.0f),
            personality = "Добрая, но уставшая полевая медсестра",
            defaultGreeting = "Раненых нынче много, береги себя. Если что — заглядывай за бинтами.",
            hostileGreeting = "Не шуми возле санитарной палатки!",
            wifeGreeting = "Анна, ты держись... Все мы молимся о мире."
        ),
        WorldNPC(
            id = "npc_radio_dmitry",
            name = "Радист Дмитрий",
            role = NPCRole.ALLY,
            pos = Vec3(-9.5f, 0f, 15.5f),
            workPos = Vec3(-9.5f, 0f, 15.5f),
            homePos = Vec3(-12.5f, 0f, 18.0f),
            personality = "Сосредоточенный связист",
            defaultGreeting = "Штаб передаёт: на северной дороге спокойно, но будь начеку.",
            hostileGreeting = "Посторонним к рации подходить запрещено."
        ),
        WorldNPC(
            id = "npc_old_man_fedor",
            name = "Дед Фёдор",
            role = NPCRole.CIVILIAN,
            pos = Vec3(-14.0f, 0f, 12.5f),
            workPos = Vec3(-14.0f, 0f, 12.5f),
            homePos = Vec3(-18.0f, 0f, 15.0f),
            personality = "Старожил деревни, помнит прошлую войну",
            defaultGreeting = "Эта земля много видела, внучек. И сейчас выстоит.",
            hostileGreeting = "Уходи, недобрый у тебя взгляд."
        ),
        WorldNPC(
            id = "npc_mechanic_pavel",
            name = "Механик Павел",
            role = NPCRole.CIVILIAN,
            pos = Vec3(14.5f, 0f, 4.5f),
            workPos = Vec3(14.5f, 0f, 4.5f),
            homePos = Vec3(18.0f, 0f, 8.0f),
            personality = "Шутливый мастер по технике",
            defaultGreeting = "Танк чиним проволокой и добрым словом! Заглядывай на огонёк.",
            hostileGreeting = "Руки прочь от инструментов!"
        ),
        WorldNPC(
            id = "npc_guard_alexei_p",
            name = "Часовой Громов",
            role = NPCRole.GUARD,
            pos = Vec3(0.5f, 0f, 25.0f),
            workPos = Vec3(0.5f, 0f, 25.0f),
            homePos = Vec3(-4.0f, 0f, 26.0f),
            personality = "Бдительный постовой на южной заставе",
            defaultGreeting = "Стой... Свой! Проходи, дорога на юг открыта.",
            hostileGreeting = "Назад! Без пропуска не пущу."
        ),
        WorldNPC(
            id = "npc_guard_nikita",
            name = "Часовой Никита",
            role = NPCRole.GUARD,
            pos = Vec3(22.0f, 0f, -6.0f),
            workPos = Vec3(22.0f, 0f, -6.0f),
            homePos = Vec3(25.0f, 0f, -3.0f),
            personality = "Молодой боец на восточном фланге",
            defaultGreeting = "На востоке тихо, только птицы кружат над рощей.",
            hostileGreeting = "Стой, кто идёт?!"
        ),
        WorldNPC(
            id = "npc_scout_vera",
            name = "Разведчица Вера",
            role = NPCRole.ALLY,
            pos = Vec3(-22.0f, 0f, 8.0f),
            workPos = Vec3(-22.0f, 0f, 8.0f),
            homePos = Vec3(-26.0f, 0f, 11.0f),
            personality = "Тихая и наблюдательная разведчица",
            defaultGreeting = "Видела дым за дальним холмом — лучше осмотреть старый бункер.",
            hostileGreeting = "Держи дистанцию."
        ),
        WorldNPC(
            id = "npc_woman_nina",
            name = "Нина, хозяйка избы",
            role = NPCRole.CIVILIAN,
            pos = Vec3(12.5f, 0f, 16.0f),
            workPos = Vec3(12.5f, 0f, 16.0f),
            homePos = Vec3(16.0f, 0f, 19.0f),
            personality = "Заботливая, переживает за сыновей на фронте",
            defaultGreeting = "Чай ещё тёплый, присядь, передохни с дороги.",
            hostileGreeting = "Не пугай детей, прошу!"
        ),
        WorldNPC(
            id = "npc_baker_stepan",
            name = "Пекарь Степан",
            role = NPCRole.MERCHANT,
            pos = Vec3(-4.0f, 0f, 22.0f),
            workPos = Vec3(-4.0f, 0f, 22.0f),
            homePos = Vec3(-7.0f, 0f, 25.0f),
            personality = "Добродушный пекарь с полевой кухни",
            defaultGreeting = "Свежий хлеб и кипяток — на передовой дороже золота!",
            hostileGreeting = "Тебе сегодня пайка не положено.",
            shopId = "shop_village"
        ),
        WorldNPC(
            id = "npc_correspondent",
            name = "Военкор Смирнов",
            role = NPCRole.STORY,
            pos = Vec3(18.0f, 0f, 14.0f),
            workPos = Vec3(18.0f, 0f, 14.0f),
            homePos = Vec3(22.0f, 0f, 17.0f),
            personality = "Любопытный журналист с блокнотом",
            defaultGreeting = "Собираю истории для газеты. Расскажешь, что творится у моста?",
            hostileGreeting = "Плохие новости сами себя пишут..."
        ),
        WorldNPC(
            id = "npc_patrol_north",
            name = "Ефрейтор Орлов",
            role = NPCRole.GUARD,
            pos = Vec3(-2.5f, 0f, -34.0f),
            workPos = Vec3(-2.5f, 0f, -34.0f),
            homePos = Vec3(3.5f, 0f, -36.0f),
            personality = "Ветеран северного рубежа",
            defaultGreeting = "Дальше за бункером пустоши. Патроны не экономь — береги голову.",
            hostileGreeting = "Держи оружие на предохранителе!"
        ),
        WorldNPC(
            id = "npc_driver_kolya",
            name = "Шофёр Коля",
            role = NPCRole.CIVILIAN,
            pos = Vec3(26.0f, 0f, 18.0f),
            workPos = Vec3(26.0f, 0f, 18.0f),
            homePos = Vec3(30.0f, 0f, 20.0f),
            personality = "Весёлый водитель грузовика снабжения",
            defaultGreeting = "Привёз ящики со станции — дорога вся в воронках, еле проехал.",
            hostileGreeting = "Эй, не лезь в кузов!"
        ),
        WorldNPC(
            id = "npc_outpost_west",
            name = "Рядовой Соколов",
            role = NPCRole.ALLY,
            pos = Vec3(-34.0f, 0f, -10.0f),
            workPos = Vec3(-34.0f, 0f, -10.0f),
            homePos = Vec3(-38.0f, 0f, -12.0f),
            personality = "Осторожный боец западной заставы",
            defaultGreeting = "Прикрою западный фланг. Если что — свисти.",
            hostileGreeting = "Мне сейчас не до разговоров."
        ),
        WorldNPC(
            id = "npc_farmer_grigory",
            name = "Григорий, кузнец",
            role = NPCRole.CIVILIAN,
            pos = Vec3(-28.0f, 0f, 22.0f),
            workPos = Vec3(-28.0f, 0f, 22.0f),
            homePos = Vec3(-32.0f, 0f, 26.0f),
            personality = "Молчаливый, надёжный сельский кузнец",
            defaultGreeting = "Подковы, замки, скобы — всё чиню. Война войной, а работа идёт.",
            hostileGreeting = "Убирайся с моего двора."
        ),
        WorldNPC(
            id = "npc_east_watch",
            name = "Старшина Кузнецов",
            role = NPCRole.GUARD,
            pos = Vec3(40.0f, 0f, 2.0f),
            workPos = Vec3(40.0f, 0f, 2.0f),
            homePos = Vec3(44.0f, 0f, 4.0f),
            personality = "Начальник дальнего восточного поста",
            defaultGreeting = "Дозорная линия держится. На перекрёстке у ящиков можно переждать бурю.",
            hostileGreeting = "Пропуск предъяви!"
        ),
        WorldNPC(
            id = "npc_south_villager",
            name = "Тётя Клава",
            role = NPCRole.CIVILIAN,
            pos = Vec3(-18.0f, 0f, 34.0f),
            workPos = Vec3(-18.0f, 0f, 34.0f),
            homePos = Vec3(-22.0f, 0f, 36.0f),
            personality = "Бодрая старушка, всё знает про соседей",
            defaultGreeting = "Даже у дальних изб жизнь теплится. Не теряй веры, солдат!",
            hostileGreeting = "Ох, не нравится мне твой вид.",
            region = RegionId.DUBOVKA
        ),
        // Город Каменск
        WorldNPC(
            id = "npc_kamensk_merchant",
            name = "Купец Артамонов",
            role = NPCRole.MERCHANT,
            pos = Vec3(-9.5f, 0f, 5.2f),
            workPos = Vec3(-9.5f, 0f, 5.2f),
            homePos = Vec3(-11.5f, 0f, 6.8f),
            personality = "Деловитый хозяин главного универмага Каменска",
            defaultGreeting = "Добро пожаловать в Каменск! Шкуры, трофеи, оружие — всё в ходу.",
            hostileGreeting = "В городе комендантский час, не бузи!",
            wifeGreeting = "Анна, держись. В Каменске память о твоём муже берегут.",
            shopId = "shop_kamensk",
            region = RegionId.KAMENSK_CITY
        ),
        WorldNPC(
            id = "npc_doctor_kuzmina",
            name = "Доктор Кузьмина",
            role = NPCRole.ALLY,
            pos = Vec3(10.0f, 0f, 5.4f),
            workPos = Vec3(10.0f, 0f, 5.4f),
            homePos = Vec3(12.0f, 0f, 7.0f),
            personality = "Неутомимый главный врач медпункта Каменска",
            defaultGreeting = "Ранен? Проходи в медпункт — перевяжем и поставим на ноги.",
            hostileGreeting = "В лазарете порядок прежде всего.",
            region = RegionId.KAMENSK_CITY,
            isHealer = true
        ),
        WorldNPC(
            id = "npc_harbor_master",
            name = "Смотритель причала Захар",
            role = NPCRole.CIVILIAN,
            pos = Vec3(-3.8f, 0f, 16.5f),
            workPos = Vec3(-3.8f, 0f, 16.5f),
            homePos = Vec3(-5.0f, 0f, 18.2f),
            personality = "Опытный речник на переправе Каменска",
            defaultGreeting = "Отсюда баржи шли к ГЭС «Северная» и ниже к Неману.",
            hostileGreeting = "Нечего тебе делать у причала.",
            region = RegionId.KAMENSK_CITY
        ),
        // ГЭС «Северная»
        WorldNPC(
            id = "npc_dam_engineer",
            name = "Инженер-гидротехник Лукин",
            role = NPCRole.STORY,
            pos = Vec3(-6.0f, 0f, -3.5f),
            workPos = Vec3(-6.0f, 0f, -3.5f),
            homePos = Vec3(-9.0f, 0f, -3.5f),
            personality = "Упрямый главный механик плотины",
            defaultGreeting = "Пока турбины крутятся, Каменск и госпиталь будут со светом!",
            hostileGreeting = "К шлюзам не подходи!",
            region = RegionId.HYDRO_DAM
        ),
        // Деревня Сосновка
        WorldNPC(
            id = "npc_sosnovka_merchant",
            name = "Лавочник Тимофей",
            role = NPCRole.MERCHANT,
            pos = Vec3(5.8f, 0f, 7.2f),
            workPos = Vec3(5.8f, 0f, 7.2f),
            homePos = Vec3(8.5f, 0f, 7.8f),
            personality = "Охотник и торговец из Сосновки",
            defaultGreeting = "Принёс волчью или оленью шкуру? Куплю по честной цене!",
            hostileGreeting = "Уходи из Сосновки по-добру.",
            shopId = "shop_sosnovka",
            region = RegionId.SOSNOVKA
        ),
        // Озеро Глухое
        WorldNPC(
            id = "npc_forester_ignat",
            name = "Егерь Игнат",
            role = NPCRole.ALLY,
            pos = Vec3(-3.8f, 0f, 11.4f),
            workPos = Vec3(-3.8f, 0f, 11.4f),
            homePos = Vec3(-6.2f, 0f, 12.2f),
            personality = "Знаток всех звериных троп у озера Глухого",
            defaultGreeting = "Вокруг озера оленей и кабанов полно — бей зверя, снимай шкуру и неси в Каменск!",
            hostileGreeting = "Не пугай зверя зря!",
            region = RegionId.LAKE_GLUKHOE
        ),
        // Деревня Полянское
        WorldNPC(
            id = "npc_polyanskoe_merchant",
            name = "Дарья Ильинична",
            role = NPCRole.MERCHANT,
            pos = Vec3(5.6f, 0f, 1.4f),
            workPos = Vec3(5.6f, 0f, 1.4f),
            homePos = Vec3(8.4f, 0f, 1.8f),
            personality = "Радушная хозяйка восточной лавки",
            defaultGreeting = "Даже у самой границы фронта держим лавку открытой!",
            hostileGreeting = "Ступай своей дорогой.",
            shopId = "shop_polyanskoe",
            region = RegionId.POLYANSKOE
        ),
        // Разрушенный посёлок «Рудный»
        WorldNPC(
            id = "npc_miner_stepan",
            name = "Шахтёр-ветеран Макарыч",
            role = NPCRole.STORY,
            pos = Vec3(-6.5f, 0f, 11.0f),
            workPos = Vec3(-6.5f, 0f, 11.0f),
            homePos = Vec3(-9.0f, 0f, 14.0f),
            personality = "Бывший бригадир рудника",
            defaultGreeting = "Из «Рудного» вывозили закрытые ящики прямо к тихому болоту и НИИ...",
            hostileGreeting = "Проваливай от копра!",
            region = RegionId.RUDNY_SETTLEMENT
        ),
        // Болота «Тихие»
        WorldNPC(
            id = "npc_swamp_hermit",
            name = "Травник Еремей",
            role = NPCRole.CIVILIAN,
            pos = Vec3(-7.6f, 0f, 9.2f),
            workPos = Vec3(-7.6f, 0f, 9.2f),
            homePos = Vec3(-10.0f, 0f, 9.8f),
            personality = "Молчаливый отшельник Тихих болот",
            defaultGreeting = "На болотах волки злые, а на юго-востоке светится старый НИИ.",
            hostileGreeting = "Топи чужаков не любят.",
            region = RegionId.QUIET_SWAMP
        )
    )

    val allSecretOrderDocIds: Set<String> = documents
        .filter { it.isSecretOrderEvidence }
        .map { it.id }
        .toSet()

    val allSecretIds: Set<String> = secrets.map { it.id }.toSet()
}
