package com.example.lastfront.game.core

enum class PlayableCharacter(
    val id: String,
    val displayName: String,
    val shortTitle: String,
    val abilityName: String,
    val abilityDescription: String
) {
    ALEXEY(
        id = "alexey",
        displayName = "Алексей Морозов",
        shortTitle = "Солдат",
        abilityName = "Последний рубеж",
        abilityDescription = "15 сек. полной неуязвимости. Воспоминание о жене и дочери. Перезарядка 60 сек."
    ),
    WIFE(
        id = "wife",
        displayName = "Анна Морозова",
        shortTitle = "Жена Алексея",
        abilityName = "Десятый удар",
        abilityDescription = "Каждый 10-й успешный удар ближнего боя мгновенно побеждает врага. Выстрелы не считаются."
    ),
    IVAN_INVESTIGATION(
        id = "ivan_investigation",
        displayName = "Иван Иванов",
        shortTitle = "Расследование",
        abilityName = "Я ещё стою",
        abilityDescription = "3 мин. стойкости и силы: 1-е попадание выводит из строя, 2-е завершает бой. Перезарядка 2 мин. 30 сек."
    ),
    IVAN_LEGACY(
        id = "ivan_legacy",
        displayName = "Иван Иванов",
        shortTitle = "Наследие",
        abilityName = "Я ещё стою",
        abilityDescription = "3 мин. стойкости и силы: 1-е попадание выводит из строя, 2-е завершает бой. Перезарядка 2 мин. 30 сек."
    );

    val isIvan: Boolean get() = this == IVAN_INVESTIGATION || this == IVAN_LEGACY
}

enum class CampaignEnding(
    val id: String,
    val title: String,
    val subtitle: String,
    val nextCharacter: PlayableCharacter
) {
    BAD_LAST_SHOT(
        id = "bad_last_shot",
        title = "Последний выстрел",
        subtitle = "Плохая концовка",
        nextCharacter = PlayableCharacter.WIFE
    ),
    SECRET_TRUTH(
        id = "secret_truth",
        title = "Правда, которую нельзя было знать",
        subtitle = "Секретная концовка",
        nextCharacter = PlayableCharacter.IVAN_INVESTIGATION
    ),
    GOOD_LEGACY(
        id = "good_legacy",
        title = "Наследие",
        subtitle = "Хорошая концовка",
        nextCharacter = PlayableCharacter.IVAN_LEGACY
    )
}

enum class WeatherType(val displayName: String) {
    CLEAR("Ясно"),
    FOG("Туман"),
    RAIN("Дождь"),
    SNOW("Снег"),
    STORM("Гроза")
}

enum class TimeOfDayPhase(val displayName: String) {
    DAWN("Рассвет"),
    DAY("День"),
    SUNSET("Закат"),
    NIGHT("Ночь")
}

enum class RegionId(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val mapX: Float,
    val mapZ: Float,
    val kmX: Float,
    val kmY: Float,
    val isSecret: Boolean = false,
    val hasShop: Boolean = false,
    val hasMedpunkt: Boolean = false,
    val hasSafehouse: Boolean = false,
    val isMilitary: Boolean = false,
    val isCity: Boolean = false
) {
    DUBOVKA(
        "dubovka", "Деревня Заречье (Дубовка)", "Южная околица, поля «Южные», амбар и лавка",
        0.396f, 0.835f, 5.8f, 9.6f,
        hasShop = true, hasSafehouse = true
    ),
    PINE_FOREST(
        "pine_forest", "Лесной массив «Заречный»", "Сосновый бор и лесные рубежи",
        0.312f, 0.348f, 4.2f, 4.3f
    ),
    HEIGHT_194(
        "height_194", "Холмы Ветровые (Высота 194)", "Окопы, противотанковые ежи и поле боя",
        0.752f, 0.440f, 11.4f, 5.3f,
        isMilitary = true
    ),
    FACTORY_CITY(
        "factory_city", "Заброшенная фабрика", "Промышленные цеха и старая типография",
        0.285f, 0.480f, 3.2f, 6.2f,
        hasShop = true
    ),
    MILITARY_BASE(
        "military_base", "Военная база «Восток»", "Укреплённый узел, склад и штаб",
        0.694f, 0.214f, 10.3f, 3.2f,
        hasShop = true, isMilitary = true
    ),
    NEMAN_BRIDGE(
        "neman_bridge", "Мост через Неман", "Стратегическая переправа у Каменска",
        0.452f, 0.572f, 6.9f, 6.6f,
        isMilitary = true
    ),
    ABANDONED_STATION(
        "abandoned_station", "Ж/д станция Каменская", "Разбитый перрон, пути и эшелон",
        0.275f, 0.672f, 3.8f, 8.6f
    ),
    MOUNTAIN_PASS(
        "mountain_pass", "Хребет «Чёрные скалы»", "Северный горный перевал и дозоры",
        0.608f, 0.058f, 9.4f, 1.3f,
        isMilitary = true
    ),
    LONELY_HOUSE(
        "lonely_house", "Дом без хозяина", "Заброшенная усадьба у излучины реки",
        0.504f, 0.692f, 7.5f, 8.4f,
        isSecret = true
    ),
    HIDDEN_VAULT(
        "hidden_vault", "Секретный бункер", "Подземный бетонный архив приказа №114",
        0.840f, 0.598f, 12.8f, 7.0f,
        isSecret = true, isMilitary = true
    ),
    KAMENSK_CITY(
        "kamensk_city", "Город Каменск", "Центр района: рынок, медпункт, убежище и порт",
        0.531f, 0.402f, 7.9f, 5.4f,
        hasShop = true, hasMedpunkt = true, hasSafehouse = true, isCity = true
    ),
    HYDRO_DAM(
        "hydro_dam", "ГЭС «Северная»", "Плотина, водохранилище и турбинный зал",
        0.258f, 0.142f, 3.5f, 1.9f,
        isMilitary = true
    ),
    SOSNOVKA(
        "sosnovka", "Деревня Сосновка", "Северо-западное село у лесной дороги",
        0.200f, 0.242f, 2.6f, 3.2f,
        hasShop = true, hasMedpunkt = true, hasSafehouse = true
    ),
    LAKE_GLUKHOE(
        "lake_glukhoe", "Озеро Глухое и база «Берег»", "Охотничий берег, причал и приют",
        0.189f, 0.588f, 1.6f, 6.8f,
        hasSafehouse = true
    ),
    POLYANSKOE(
        "polyanskoe", "Деревня Полянское", "Восточное село и лавка снабжения",
        0.838f, 0.262f, 12.7f, 3.6f,
        hasShop = true, hasSafehouse = true
    ),
    RUDNY_SETTLEMENT(
        "rudny_settlement", "Разрушенный посёлок «Рудный»", "Старые шахты, копры и заслон врага",
        0.916f, 0.445f, 13.9f, 5.2f
    ),
    QUIET_SWAMP(
        "quiet_swamp", "Болота «Тихие»", "Топи, мостки и дикие стаи волков",
        0.728f, 0.788f, 11.0f, 9.5f
    ),
    SECRET_CAVE(
        "secret_cave", "Пещера в Чёрных скалах", "Скрытый горный грот и контрабандный схрон",
        0.774f, 0.130f, 11.6f, 2.0f,
        isSecret = true
    ),
    ABANDONED_NII(
        "abandoned_nii", "Заброшенный НИИ", "Секретный научный комплекс в глуши",
        0.869f, 0.766f, 13.6f, 9.4f,
        isSecret = true
    )
}

enum class NPCRole(val displayName: String) {
    CIVILIAN("Житель"),
    MERCHANT("Торговец"),
    GUARD("Охрана"),
    ALLY("Союзник"),
    STORY("Персонаж"),
    STRANGER("Незнакомец")
}

enum class ItemCategory(val displayName: String) {
    WEAPON("Оружие"),
    AMMO("Боеприпасы"),
    MEDKIT("Аптечки"),
    DOCUMENT("Документы"),
    LETTER("Письма"),
    KEY("Ключи"),
    STORY("Сюжетные"),
    LOOT("Трофеи"),
    UNIQUE("Уникальные")
}

enum class AchievementCategory(val displayName: String) {
    STORY("Сюжетные"),
    EXPLORER("Исследователь"),
    COMBAT("Боевые"),
    COLLECTOR("Коллекционер"),
    SECRET("Секретные"),
    SPECIAL("Особые"),
    FUNNY("Смешные")
}

enum class AchievementRarity(val displayName: String) {
    COMMON("Обычное"),
    UNCOMMON("Необычное"),
    RARE("Редкое"),
    EPIC("Эпическое"),
    LEGENDARY("Легендарное"),
    SECRET("Секретное"),
    PLATINUM("Платиновое")
}
