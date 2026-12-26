package com.example.lastfront.game.missions

import com.example.lastfront.engine.math.Vec3
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.core.RegionId

data class DialogueLine(
    val speaker: String,
    val text: String,
    val durationSeconds: Float = 3.5f,
    val isRadio: Boolean = false,
    val speakerRank: String = "Рядовой"
)

data class MissionObjective(
    val id: String,
    val description: String,
    var isCompleted: Boolean = false,
    val targetCount: Int = 1,
    var currentCount: Int = 0
)

data class SideQuestConfig(
    val id: String,
    val title: String,
    val character: PlayableCharacter,
    val region: RegionId,
    val description: String,
    val rewardRubles: Int,
    val reputationReward: Int = 5,
    val grantsDocumentId: String? = null
)

data class MissionConfig(
    val id: String = "",
    val chapterNumber: Int,
    val title: String,
    val subtitle: String,
    val locationName: String,
    val region: RegionId = RegionId.DUBOVKA,
    val character: PlayableCharacter = PlayableCharacter.ALEXEY,
    val briefingText: String,
    val objectives: List<MissionObjective>,
    val introDialogues: List<DialogueLine>,
    val victoryDialogues: List<DialogueLine>,
    val playerStartPos: Vec3,
    val playerStartYaw: Float,
    val fogColor: FloatArray,
    val fogStart: Float,
    val fogEnd: Float,
    val ambientColor: FloatArray,
    val sunColor: FloatArray,
    val sunDir: FloatArray,
    val rewardRubles: Int = 250
)

object MissionRegistry {
    // Main Alexey Morozov campaign (8 full chapters, protagonist surname unified to Морозов)
    val missions = listOf(
        MissionConfig(
            id = "alexey_ch1",
            chapterNumber = 1,
            title = "Глава 1: Прорыв на рассвете",
            subtitle = "Операция «Багратион», лето 1944 года",
            locationName = "Разрушенная деревня Дубовка",
            region = RegionId.DUBOVKA,
            briefingText = "Рядовой Морозов! Наш батальон перешёл в наступление. Ваша рота должна войти в разрушенную деревню, выбить немецкий гарнизон и подавить пулемётное гнездо в кирпичном амбаре.",
            objectives = listOf(
                MissionObjective("c1_obj1", "Зачистить передовые посты противника (4 солдата)", targetCount = 4),
                MissionObjective("c1_obj2", "Подавить пулемётное гнездо в амбаре", targetCount = 1),
                MissionObjective("c1_obj3", "Выйти к мосту и соединиться с отрядом", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Сержант Ковалёв", "Алексей, держись рядом! Деревня впереди разбита артиллерией, но фрицы ещё огрызаются.", 4.0f, speakerRank = "Сержант"),
                DialogueLine("Капитан Орлов", "Застава, говорит Сокол! Не сбавлять темп, выбейте врага из домов!", 3.5f, isRadio = true, speakerRank = "Капитан"),
                DialogueLine("Алексей Морозов", "Есть, товарищ капитан! Оружие к бою, пошли!", 3.0f, speakerRank = "Рядовой")
            ),
            victoryDialogues = listOf(
                DialogueLine("Сержант Ковалёв", "Молодец, Алексей! Пулемёт заткнулся. Дорога на запад свободна!", 3.5f, speakerRank = "Сержант"),
                DialogueLine("Капитан Орлов", "Отличная работа, бойцы. Перегруппироваться и готовиться к ночному маршу.", 3.5f, isRadio = true, speakerRank = "Капитан")
            ),
            playerStartPos = Vec3(0f, 0f, 22f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.48f, 0.46f, 0.44f, 1.0f),
            fogStart = 15f,
            fogEnd = 55f,
            ambientColor = floatArrayOf(0.35f, 0.35f, 0.36f),
            sunColor = floatArrayOf(0.85f, 0.70f, 0.55f),
            sunDir = floatArrayOf(0.5f, -0.8f, -0.4f),
            rewardRubles = 300
        ),

        MissionConfig(
            id = "alexey_ch2",
            chapterNumber = 2,
            title = "Глава 2: Ночь в сосновом бору",
            subtitle = "Тыловой рейд разведгруппы",
            locationName = "Позиции в лесу у высоты",
            region = RegionId.PINE_FOREST,
            briefingText = "Ночной рейд через заминированный лес. Ваша задача — обнаружить немецкий опорный пункт, уничтожить охранение и зачистить железобетонный дзот.",
            objectives = listOf(
                MissionObjective("c2_obj1", "Ликвидировать ночной дозор в лесу (5 солдат)", targetCount = 5),
                MissionObjective("c2_obj2", "Уничтожить гарнизон немецкого дзота", targetCount = 1),
                MissionObjective("c2_obj3", "Захватить штабные карты наступления", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Сержант Ковалёв", "Тс-с... В лесу темнота, хоть глаз выколи. Используй Мосинку.", 4.0f, speakerRank = "Сержант"),
                DialogueLine("Алексей Морозов", "Вижу тени у костра. Дозорные.", 3.0f, speakerRank = "Рядовой"),
                DialogueLine("Сержант Ковалёв", "Сними их без лишнего шума. Дзот на пригорке за соснами.", 3.5f, speakerRank = "Сержант")
            ),
            victoryDialogues = listOf(
                DialogueLine("Алексей Морозов", "Карты у нас! Здесь вся схема немецких минных полей!", 3.5f, speakerRank = "Рядовой"),
                DialogueLine("Сержант Ковалёв", "Это спасёт сотни жизней наших ребят при общем штурме. Уходим!", 3.5f, speakerRank = "Сержант")
            ),
            playerStartPos = Vec3(0f, 0f, 24f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.08f, 0.10f, 0.16f, 1.0f),
            fogStart = 12f,
            fogEnd = 45f,
            ambientColor = floatArrayOf(0.18f, 0.20f, 0.28f),
            sunColor = floatArrayOf(0.35f, 0.40f, 0.55f),
            sunDir = floatArrayOf(0.2f, -0.9f, 0.3f),
            rewardRubles = 350
        ),

        MissionConfig(
            id = "alexey_ch3",
            chapterNumber = 3,
            title = "Глава 3: Танковый клин на высоте 194",
            subtitle = "Отражение танковой контратаки",
            locationName = "Окопы и поле боя с ежами",
            region = RegionId.HEIGHT_194,
            briefingText = "Враг бросил в прорыв тяжёлый танк «Тигр» и роту гренадеров. Удержите высоту в окопах! Используйте гранаты Ф-1 против бронетехники.",
            objectives = listOf(
                MissionObjective("c3_obj1", "Отразить наступающую пехоту врага (6 солдат)", targetCount = 6),
                MissionObjective("c3_obj2", "Подорвать тяжёлый танк «Тигр» гранатами", targetCount = 1),
                MissionObjective("c3_obj3", "Удержать траншею до сигнала горна", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Капитан Орлов", "Всем держаться в окопах! Немецкие танки пошли в атаку!", 3.5f, isRadio = true, speakerRank = "Капитан"),
                DialogueLine("Сержант Ковалёв", "«Тигр» выползает из балки! Алексей, готовь связку гранат!", 3.5f, speakerRank = "Сержант"),
                DialogueLine("Алексей Морозов", "Подпустим ближе к ежам, там у него гусеницы заклинит!", 3.5f, speakerRank = "Рядовой")
            ),
            victoryDialogues = listOf(
                DialogueLine("Сержант Ковалёв", "Горит! «Тигр» горит! Красавец, Алексей!", 3.5f, speakerRank = "Сержант"),
                DialogueLine("Капитан Орлов", "Высота 194 удержана! Враг откатывается к городу!", 3.5f, isRadio = true, speakerRank = "Капитан")
            ),
            playerStartPos = Vec3(0f, 0f, 20f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.40f, 0.36f, 0.30f, 1.0f),
            fogStart = 15f,
            fogEnd = 50f,
            ambientColor = floatArrayOf(0.32f, 0.30f, 0.28f),
            sunColor = floatArrayOf(0.90f, 0.75f, 0.50f),
            sunDir = floatArrayOf(-0.6f, -0.7f, -0.3f),
            rewardRubles = 400
        ),

        MissionConfig(
            id = "alexey_ch4",
            chapterNumber = 4,
            title = "Глава 4: Развалины завода",
            subtitle = "Ожесточённый городской бой",
            locationName = "Индустриальная промзона",
            region = RegionId.FACTORY_CITY,
            briefingText = "Штурм заводских корпусов. Противник укрепился в цехах и ведёт огонь с верхних металлических галерей. Подавите снайперов и спасите раненого радиста.",
            objectives = listOf(
                MissionObjective("c4_obj1", "Зачистить территорию сборочного цеха (6 солдат)", targetCount = 6),
                MissionObjective("c4_obj2", "Ликвидировать снайперов на позициях (2 снайпера)", targetCount = 2),
                MissionObjective("c4_obj3", "Спасти раненого радиста и навести артиллерию", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Сержант Ковалёв", "В цехах эхо жуткое, каждый выстрел как гром. Смотри на перекрытия!", 3.5f, speakerRank = "Сержант"),
                DialogueLine("Алексей Морозов", "Снайпер на ферме слева! Прижми его огнём!", 3.0f, speakerRank = "Рядовой"),
                DialogueLine("Радист Соколов", "Свои... сюда... рация повреждена, но координаты передать успеем...", 3.5f, speakerRank = "Рядовой")
            ),
            victoryDialogues = listOf(
                DialogueLine("Капитан Орлов", "Координаты приняты! Наша батарея «Катюш» накрыла резервы врага!", 4.0f, isRadio = true, speakerRank = "Капитан"),
                DialogueLine("Сержант Ковалёв", "Держись, Соколов, санитары уже близко. Мы очистили завод!", 3.5f, speakerRank = "Сержант")
            ),
            playerStartPos = Vec3(0f, 0f, 22f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.32f, 0.34f, 0.36f, 1.0f),
            fogStart = 14f,
            fogEnd = 50f,
            ambientColor = floatArrayOf(0.28f, 0.30f, 0.32f),
            sunColor = floatArrayOf(0.75f, 0.75f, 0.80f),
            sunDir = floatArrayOf(0.3f, -0.8f, -0.5f),
            rewardRubles = 450
        ),

        MissionConfig(
            id = "alexey_ch5",
            chapterNumber = 5,
            title = "Глава 5: Штурм укреплённой базы",
            subtitle = "Штурм подземного командного узла",
            locationName = "Немецкая укреплённая база",
            region = RegionId.MILITARY_BASE,
            briefingText = "Враг отступил в главную цитадель сектора с бронированными бункерами. Пробейте внешние заграждения, уничтожьте гарнизон и взорвите радиоузел противника.",
            objectives = listOf(
                MissionObjective("c5_obj1", "Прорвать внешнюю линию обороны (7 солдат)", targetCount = 7),
                MissionObjective("c5_obj2", "Уничтожить генератор связи гранатой", targetCount = 1),
                MissionObjective("c5_obj3", "Ликвидировать штабных офицеров гарнизона", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Капитан Орлов", "Бойцы, это логово зверя! Если возьмём базу — фронт противника рассыплется!", 4.0f, speakerRank = "Капитан"),
                DialogueLine("Сержант Ковалёв", "Алексей, на рожон не лезь! Работаем двойками!", 3.5f, speakerRank = "Сержант"),
                DialogueLine("Алексей Морозов", "Понял, сержант! Гранаты наготове!", 3.0f, speakerRank = "Рядовой")
            ),
            victoryDialogues = listOf(
                DialogueLine("Алексей Морозов", "Генератор взорван, связь базы перерезана!", 3.5f, speakerRank = "Рядовой"),
                DialogueLine("Капитан Орлов", "Штаб взят! Враг панически отходит к последнему мосту!", 3.5f, isRadio = true, speakerRank = "Капитан")
            ),
            playerStartPos = Vec3(0f, 0f, 25f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.25f, 0.28f, 0.30f, 1.0f),
            fogStart = 16f,
            fogEnd = 55f,
            ambientColor = floatArrayOf(0.30f, 0.32f, 0.35f),
            sunColor = floatArrayOf(0.80f, 0.82f, 0.85f),
            sunDir = floatArrayOf(0.4f, -0.8f, -0.4f),
            rewardRubles = 500
        ),

        MissionConfig(
            id = "alexey_ch6",
            chapterNumber = 6,
            title = "Глава 6: Последний рубеж",
            subtitle = "Решающая битва за мост через Неман",
            locationName = "Стратегический мост через реку",
            region = RegionId.NEMAN_BRIDGE,
            briefingText = "Финальная операция 1944 года. За нами — стратегическая переправа. Отразите генеральное наступление вражеских бронетанковых сил плечом к плечу с союзным танком Т-34! Ваши решения и найденные документы определят финал.",
            objectives = listOf(
                MissionObjective("c6_obj1", "Занять огневой рубеж у баррикады моста", targetCount = 1),
                MissionObjective("c6_obj2", "Отразить штурмовые волны пехоты (8 солдат)", targetCount = 8),
                MissionObjective("c6_obj3", "Уничтожить вражеский танк поддержки", targetCount = 1),
                MissionObjective("c6_obj4", "Обезопасить переправу и принять новый приказ", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Сержант Ковалёв", "Вот он, Алексей... Мост через Неман! За рекой — свободная земля!", 4.0f, speakerRank = "Сержант"),
                DialogueLine("Капитан Орлов", "Танковый корпус на подходе! Продержитесь любой ценой, ни шагу назад!", 4.0f, isRadio = true, speakerRank = "Капитан"),
                DialogueLine("Командир Т-34", "Пехота, держись брони! Орудие заряжено, сейчас врежем!", 3.5f, isRadio = true, speakerRank = "Лейтенант"),
                DialogueLine("Алексей Морозов", "Стоим насмерть! За Родину, огонь!", 3.5f, speakerRank = "Рядовой")
            ),
            victoryDialogues = listOf(
                DialogueLine("Командир Т-34", "Танки прорвали фланг врага! Мост наш!", 3.5f, isRadio = true, speakerRank = "Лейтенант"),
                DialogueLine("Капитан Орлов", "Не расслабляться! Остатки штаба уходят к горному перевалу. Выдвигайтесь в погоню!", 4.0f, isRadio = true, speakerRank = "Капитан"),
                DialogueLine("Сержант Ковалёв", "Слышишь, Алексей? Ещё не конец. Переходим в предгорья!", 3.5f, speakerRank = "Сержант")
            ),
            playerStartPos = Vec3(0f, 0f, 22f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.48f, 0.35f, 0.28f, 1.0f),
            fogStart = 16f,
            fogEnd = 60f,
            ambientColor = floatArrayOf(0.38f, 0.32f, 0.28f),
            sunColor = floatArrayOf(1.0f, 0.65f, 0.35f),
            sunDir = floatArrayOf(0.6f, -0.5f, -0.6f),
            rewardRubles = 550
        ),

        MissionConfig(
            id = "alexey_ch7",
            chapterNumber = 7,
            title = "Глава 7: Горный перевал",
            subtitle = "Преследование резервной колонны",
            locationName = "Высокий перевал и река",
            region = RegionId.MOUNTAIN_PASS,
            briefingText = "Остатки немецкого штаба прорвались к горному перевалу и закрепились среди скал. Перехватите охранение, уничтожьте бронетехнику и отрежьте врагу путь к железнодорожному узлу.",
            objectives = listOf(
                MissionObjective("c7_obj1", "Зачистить заслоны на перевале (6 солдат)", targetCount = 6),
                MissionObjective("c7_obj2", "Подавить вражеский танк у склона", targetCount = 1),
                MissionObjective("c7_obj3", "Перехватить приказ об эвакуации архива", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Сержант Ковалёв", "Ветер в горах пробирает до костей. Смотри по скалам — противник засел сверху.", 4.0f, speakerRank = "Сержант"),
                DialogueLine("Капитан Орлов", "Сокол на связи! Не дайте колонне уйти к станции с секретными бумагами!", 3.8f, isRadio = true, speakerRank = "Капитан"),
                DialogueLine("Алексей Морозов", "Понял! Обходим с фланга и закрываем перевал!", 3.2f, speakerRank = "Рядовой")
            ),
            victoryDialogues = listOf(
                DialogueLine("Алексей Морозов", "Колонна разбита! В планшете офицера — расписание последнего эшелона.", 4.0f, speakerRank = "Рядовой"),
                DialogueLine("Сержант Ковалёв", "Они ждут поезд на заброшенной станции. Финальный рывок, Алексей!", 3.5f, speakerRank = "Сержант")
            ),
            playerStartPos = Vec3(0f, 0f, 22f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.36f, 0.42f, 0.48f, 1.0f),
            fogStart = 18f,
            fogEnd = 68f,
            ambientColor = floatArrayOf(0.30f, 0.34f, 0.40f),
            sunColor = floatArrayOf(0.82f, 0.85f, 0.92f),
            sunDir = floatArrayOf(-0.4f, -0.7f, -0.5f),
            rewardRubles = 650
        ),

        MissionConfig(
            id = "alexey_ch8",
            chapterNumber = 8,
            title = "Глава 8: Последний эшелон",
            subtitle = "Финальная операция 1944 года",
            locationName = "Заброшенная станция",
            region = RegionId.ABANDONED_STATION,
            briefingText = "Заключительная битва кампании. На заброшенной станции сосредоточены элитные остатки гарнизона и секретный архив. Разбейте охрану и примите решение, от которого зависит судьба Алексея и всей истории.",
            objectives = listOf(
                MissionObjective("c8_obj1", "Прорвать оборону перрона (7 солдат)", targetCount = 7),
                MissionObjective("c8_obj2", "Ликвидировать командира эвакуации", targetCount = 1),
                MissionObjective("c8_obj3", "Принять финальное решение у архива", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Сержант Ковалёв", "Ну вот и всё, Алексей... Станция впереди. Дальше только рассвет.", 4.2f, speakerRank = "Сержант"),
                DialogueLine("Капитан Орлов", "Всем группам — общий штурм! За тех, кто не дошёл до этого утра!", 4.0f, isRadio = true, speakerRank = "Капитан"),
                DialogueLine("Алексей Морозов", "Заканчиваем это здесь. Вперёд!", 3.0f, speakerRank = "Рядовой")
            ),
            victoryDialogues = listOf(
                DialogueLine("Сержант Ковалёв", "Тишина... Алексей, мы дошли до конца.", 3.8f, speakerRank = "Сержант"),
                DialogueLine("Капитан Орлов", "Операция «Последний фронт» завершена. Выбор за тобой, боец.", 4.0f, isRadio = true, speakerRank = "Капитан")
            ),
            playerStartPos = Vec3(0f, 0f, 22f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.56f, 0.44f, 0.34f, 1.0f),
            fogStart = 18f,
            fogEnd = 72f,
            ambientColor = floatArrayOf(0.42f, 0.36f, 0.30f),
            sunColor = floatArrayOf(1.0f, 0.78f, 0.48f),
            sunDir = floatArrayOf(0.55f, -0.45f, -0.6f),
            rewardRubles = 1000
        )
    )

    // Campaign 2A: Wife (Anna Morozova) after Bad Ending "Последний выстрел" (4 chapters across Kamensk & Front)
    val wifeMissions = listOf(
        MissionConfig(
            id = "wife_ch1",
            chapterNumber = 1,
            title = "Эпилог А.1: Свидетели Каменска",
            subtitle = "Кампания Анны Морозовой",
            locationName = "Город Каменск",
            region = RegionId.KAMENSK_CITY,
            character = PlayableCharacter.WIFE,
            briefingText = "После гибели Алексея вы прибываете в Каменск с 3000 ₽ и личным пистолетом ТТ-33. Поговорите с купцом Артамоновым, посетите медпункт и соберите слухи о подмене приказа.",
            objectives = listOf(
                MissionObjective("w1_obj1", "Поговорить с купцом Артамоновым или доктором Кузьминой", targetCount = 1),
                MissionObjective("w1_obj2", "Изучить городской реестр Каменска", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Анна Морозова", "Они сказали, это был случайный выстрел... Но я найду каждого, кто стоял за этим.", 4.0f, speakerRank = "Жена Алексея"),
                DialogueLine("Купец Артамонов", "Анна, в городе держат связь с фабрикой и рудником — там остались следы той ночи.", 3.8f, speakerRank = "Торговец")
            ),
            victoryDialogues = listOf(
                DialogueLine("Анна Морозова", "Нити ведут в старую типографию у заброшенной фабрики.", 3.5f, speakerRank = "Жена Алексея")
            ),
            playerStartPos = Vec3(0f, 0f, 18f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.42f, 0.44f, 0.48f, 1.0f),
            fogStart = 18f,
            fogEnd = 64f,
            ambientColor = floatArrayOf(0.36f, 0.38f, 0.42f),
            sunColor = floatArrayOf(0.84f, 0.82f, 0.78f),
            sunDir = floatArrayOf(0.4f, -0.7f, -0.4f),
            rewardRubles = 350
        ),
        MissionConfig(
            id = "wife_ch2",
            chapterNumber = 2,
            title = "Эпилог А.2: Типография у фабрики",
            subtitle = "Следы заговора",
            locationName = "Заброшенная фабрика",
            region = RegionId.FACTORY_CITY,
            character = PlayableCharacter.WIFE,
            briefingText = "Прорвитесь к старой типографии у фабрики, разгоните мародёров и добудьте скрытые списки «неблагонадёжных».",
            objectives = listOf(
                MissionObjective("w2_obj1", "Обезвредить мародёров у цехов (3 врага)", targetCount = 3),
                MissionObjective("w2_obj2", "Осмотреть старую типографию", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Анна Морозова", "Если подойдут близко — десятый удар всё решит.", 3.5f, speakerRank = "Жена Алексея"),
                DialogueLine("Виктор Захаров", "Будь осторожна, Анна — типографию сторожат вооружённые люди.", 3.5f, speakerRank = "Торговец")
            ),
            victoryDialogues = listOf(
                DialogueLine("Анна Морозова", "В списках есть пометки о поставках ящиков из посёлка «Рудный».", 3.5f, speakerRank = "Жена Алексея")
            ),
            playerStartPos = Vec3(0f, 0f, 18f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.36f, 0.38f, 0.42f, 1.0f),
            fogStart = 16f,
            fogEnd = 58f,
            ambientColor = floatArrayOf(0.32f, 0.34f, 0.38f),
            sunColor = floatArrayOf(0.78f, 0.75f, 0.72f),
            sunDir = floatArrayOf(0.3f, -0.7f, -0.4f),
            rewardRubles = 450
        ),
        MissionConfig(
            id = "wife_ch3",
            chapterNumber = 3,
            title = "Эпилог А.3: Тени посёлка «Рудный»",
            subtitle = "Восточный след",
            locationName = "Разрушенный посёлок «Рудный»",
            region = RegionId.RUDNY_SETTLEMENT,
            character = PlayableCharacter.WIFE,
            briefingText = "Доберитесь до разбитого шахтёрского посёлка «Рудный» на востоке карты, расспросите шахтёра Макарыча и заберите журнал отгрузки.",
            objectives = listOf(
                MissionObjective("w3_obj1", "Зачистить заслон у конторы шахты (4 врага)", targetCount = 4),
                MissionObjective("w3_obj2", "Забрать отчёт шахты «Рудный»", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Макарыч", "Из наших шахт отправляли спецгруз к самому фронту... Не зря стреляли на мосту.", 4.0f, speakerRank = "Шахтёр")
            ),
            victoryDialogues = listOf(
                DialogueLine("Анна Морозова", "Последний эшелон ждёт на заброшенной станции Каменская. Я успею.", 3.5f, speakerRank = "Жена Алексея")
            ),
            playerStartPos = Vec3(0f, 0f, 20f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.30f, 0.31f, 0.34f, 1.0f),
            fogStart = 15f,
            fogEnd = 54f,
            ambientColor = floatArrayOf(0.30f, 0.30f, 0.32f),
            sunColor = floatArrayOf(0.75f, 0.68f, 0.60f),
            sunDir = floatArrayOf(-0.4f, -0.6f, -0.4f),
            rewardRubles = 550
        ),
        MissionConfig(
            id = "wife_ch4",
            chapterNumber = 4,
            title = "Эпилог А.4: Правда о последнем выстреле",
            subtitle = "Финал истории Анны",
            locationName = "Ж/д станция Каменская",
            region = RegionId.ABANDONED_STATION,
            character = PlayableCharacter.WIFE,
            briefingText = "Заключительная битва Анны. Одолейте наёмников у перрона станции Каменская, вскройте архив и верните честное имя Алексею.",
            objectives = listOf(
                MissionObjective("w4_obj1", "Одолеть охрану станции (4 противника)", targetCount = 4),
                MissionObjective("w4_obj2", "Прочитать последнее донесение о мосте", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Анна Морозова", "Мой личный ТТ-33 при мне... И больше я не отступлю.", 4.0f, speakerRank = "Жена Алексея")
            ),
            victoryDialogues = listOf(
                DialogueLine("Анна Морозова", "Теперь весь город и весь фронт знают, каким героем был Алексей.", 4.5f, speakerRank = "Жена Алексея")
            ),
            playerStartPos = Vec3(0f, 0f, 18f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.28f, 0.30f, 0.35f, 1.0f),
            fogStart = 14f,
            fogEnd = 52f,
            ambientColor = floatArrayOf(0.28f, 0.30f, 0.34f),
            sunColor = floatArrayOf(0.70f, 0.65f, 0.60f),
            sunDir = floatArrayOf(0.3f, -0.6f, -0.5f),
            rewardRubles = 750
        )
    )

    // Campaign 2B: Ivan Ivanov — Investigation (after Secret Ending "Правда, которую нельзя было знать", 4 chapters)
    val ivanInvestigationMissions = listOf(
        MissionConfig(
            id = "ivan_inv_ch1",
            chapterNumber = 1,
            title = "Расследование I: Следы приказа",
            subtitle = "Иван Иванов — после секретной концовки",
            locationName = "Военная база «Восток»",
            region = RegionId.MILITARY_BASE,
            character = PlayableCharacter.IVAN_INVESTIGATION,
            briefingText = "Алексей погиб, передав вам всё оружие, деньги и секретные документы. Разгромите заговорщиков у штаба на базе «Восток» и сверьте шифры!",
            objectives = listOf(
                MissionObjective("ii1_obj1", "Одолеть заговорщиков у штаба (4 противника)", targetCount = 4),
                MissionObjective("ii1_obj2", "Сверить папку «ЧЁРНЫЙ ЛИСТ» с радиограммой", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Иван Иванов", "Алексей отдал жизнь за эти бумаги. Я не дам их сжечь. Я ещё стою!", 4.0f, speakerRank = "Расследование"),
                DialogueLine("Сержант Ковалёв", "Иван, я с тобой до конца. Пора вскрыть этот нарыв.", 3.5f, speakerRank = "Сержант")
            ),
            victoryDialogues = listOf(
                DialogueLine("Иван Иванов", "Отключена спецлиния... Следующий узел связи — на ГЭС «Северная».", 4.0f, speakerRank = "Расследование")
            ),
            playerStartPos = Vec3(0f, 0f, 20f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.20f, 0.22f, 0.28f, 1.0f),
            fogStart = 12f,
            fogEnd = 48f,
            ambientColor = floatArrayOf(0.24f, 0.26f, 0.30f),
            sunColor = floatArrayOf(0.60f, 0.65f, 0.78f),
            sunDir = floatArrayOf(0.2f, -0.7f, -0.4f),
            rewardRubles = 500
        ),
        MissionConfig(
            id = "ivan_inv_ch2",
            chapterNumber = 2,
            title = "Расследование II: Ток плотины",
            subtitle = "Диверсия на ГЭС «Северная»",
            locationName = "ГЭС «Северная»",
            region = RegionId.HYDRO_DAM,
            character = PlayableCharacter.IVAN_INVESTIGATION,
            briefingText = "Диверсанты пытаются заминировать ГЭС «Северная» и уничтожить резервный кабель к Каменску. Спасите плотину и допросите инженера Лукина.",
            objectives = listOf(
                MissionObjective("ii2_obj1", "Отбить плотину у диверсантов (5 противников)", targetCount = 5),
                MissionObjective("ii2_obj2", "Забрать схему шлюзов и кабельных тоннелей", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Инженер Лукин", "Иван! Они уже у машинного зала! Если подорвут турбины — весь сектор ляжет во тьму!", 4.0f, speakerRank = "Инженер")
            ),
            victoryDialogues = listOf(
                DialogueLine("Иван Иванов", "Питание удержано. Вторая линия кабеля тянется далеко за болота — в Заброшенный НИИ.", 4.0f, speakerRank = "Расследование")
            ),
            playerStartPos = Vec3(0f, 0f, 22f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.26f, 0.32f, 0.38f, 1.0f),
            fogStart = 14f,
            fogEnd = 56f,
            ambientColor = floatArrayOf(0.28f, 0.32f, 0.36f),
            sunColor = floatArrayOf(0.76f, 0.80f, 0.88f),
            sunDir = floatArrayOf(0.4f, -0.7f, -0.3f),
            rewardRubles = 600
        ),
        MissionConfig(
            id = "ivan_inv_ch3",
            chapterNumber = 3,
            title = "Расследование III: Заброшенный НИИ",
            subtitle = "Секретная лаборатория за болотами",
            locationName = "Заброшенный НИИ",
            region = RegionId.ABANDONED_NII,
            character = PlayableCharacter.IVAN_INVESTIGATION,
            briefingText = "Прорвитесь к секретному научному комплексу в юго-восточной глуши, уничтожьте отряд прикрытия и вскройте сейф с протоколом НИИ «Горизонт».",
            objectives = listOf(
                MissionObjective("ii3_obj1", "Ликвидировать охрану НИИ (5 противников)", targetCount = 5),
                MissionObjective("ii3_obj2", "Изъять протокол НИИ «Горизонт»", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Иван Иванов", "Вот откуда шли поддельные коды. Сейчас вытрясем из них всё до последней папки.", 4.0f, speakerRank = "Расследование")
            ),
            victoryDialogues = listOf(
                DialogueLine("Иван Иванов", "Все подписи у нас на руках! Последняя точка — секретный бункер приказа №114.", 4.0f, speakerRank = "Расследование")
            ),
            playerStartPos = Vec3(0f, 0f, 20f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.22f, 0.24f, 0.22f, 1.0f),
            fogStart = 12f,
            fogEnd = 48f,
            ambientColor = floatArrayOf(0.24f, 0.28f, 0.24f),
            sunColor = floatArrayOf(0.68f, 0.72f, 0.65f),
            sunDir = floatArrayOf(-0.3f, -0.6f, -0.5f),
            rewardRubles = 700
        ),
        MissionConfig(
            id = "ivan_inv_ch4",
            chapterNumber = 4,
            title = "Расследование IV: Дело №114 закрыто",
            subtitle = "Сохранение доказательств",
            locationName = "Секретный бункер",
            region = RegionId.HIDDEN_VAULT,
            character = PlayableCharacter.IVAN_INVESTIGATION,
            briefingText = "Последняя схватка с отрядом зачистки в секретном бункере. Защитите все собранные документы и передайте их верховной комиссии.",
            objectives = listOf(
                MissionObjective("ii4_obj1", "Ликвидировать отряд зачистки (6 противников)", targetCount = 6),
                MissionObjective("ii4_obj2", "Сохранить и опечатать архив правды", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Иван Иванов", "За Алексея. За правду. Никто отсюда с бумагами не уйдёт!", 3.5f, speakerRank = "Расследование")
            ),
            victoryDialogues = listOf(
                DialogueLine("Иван Иванов", "Комиссия приняла дело. Предатели предстанут перед судом. Спи спокойно, брат.", 4.5f, speakerRank = "Расследование")
            ),
            playerStartPos = Vec3(0f, 0f, 16f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.18f, 0.16f, 0.20f, 1.0f),
            fogStart = 12f,
            fogEnd = 45f,
            ambientColor = floatArrayOf(0.26f, 0.22f, 0.24f),
            sunColor = floatArrayOf(0.85f, 0.55f, 0.40f),
            sunDir = floatArrayOf(0.3f, -0.6f, -0.4f),
            rewardRubles = 900
        )
    )

    // Campaign 2C: Ivan Ivanov — Legacy (after Good Ending "Наследие", 4 chapters)
    val ivanLegacyMissions = listOf(
        MissionConfig(
            id = "ivan_leg_ch1",
            chapterNumber = 1,
            title = "Наследие I: Письма старого солдата",
            subtitle = "Иван Иванов — после хорошей концовки",
            locationName = "Деревня Дубовка",
            region = RegionId.DUBOVKA,
            character = PlayableCharacter.IVAN_LEGACY,
            briefingText = "Алексей прожил долгую жизнь и ушёл с миром, завещав вам всё своё наследие. Защитите Дубовку от мародёров и откройте памятную доску.",
            objectives = listOf(
                MissionObjective("il1_obj1", "Встретить старых сослуживцев и жителей", targetCount = 1),
                MissionObjective("il1_obj2", "Обезвредить мародёров у памятного амбара (3 врага)", targetCount = 3)
            ),
            introDialogues = listOf(
                DialogueLine("Иван Иванов", "Мирное небо над Дубовкой... Ты прожил достойную жизнь, Алексей.", 4.0f, speakerRank = "Наследие"),
                DialogueLine("Мария Петровна", "Иван! Вы принесли старые письма Алексея? Вся деревня ждёт.", 3.5f, speakerRank = "Жительница")
            ),
            victoryDialogues = listOf(
                DialogueLine("Иван Иванов", "Памятная доска в Дубовке установлена. Теперь путь лежит в Сосновку.", 3.5f, speakerRank = "Наследие")
            ),
            playerStartPos = Vec3(0f, 0f, 20f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.62f, 0.68f, 0.72f, 1.0f),
            fogStart = 20f,
            fogEnd = 70f,
            ambientColor = floatArrayOf(0.45f, 0.45f, 0.44f),
            sunColor = floatArrayOf(1.0f, 0.90f, 0.72f),
            sunDir = floatArrayOf(0.5f, -0.8f, -0.2f),
            rewardRubles = 450
        ),
        MissionConfig(
            id = "ivan_leg_ch2",
            chapterNumber = 2,
            title = "Наследие II: Дорога в Сосновку",
            subtitle = "Помощь северным сёлам",
            locationName = "Деревня Сосновка",
            region = RegionId.SOSNOVKA,
            character = PlayableCharacter.IVAN_LEGACY,
            briefingText = "Доставьте медикаменты и письма фронтовиков в деревню Сосновка, отбив дорогу у бандитской шайки.",
            objectives = listOf(
                MissionObjective("il2_obj1", "Очистить лесную околицу Сосновки (3 врага)", targetCount = 3),
                MissionObjective("il2_obj2", "Посетить лавку Тимофея и медпункт", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Лавочник Тимофей", "Спасибо, Иван! Без вашей поддержки на тракт и выйти было страшно.", 3.8f, speakerRank = "Торговец")
            ),
            victoryDialogues = listOf(
                DialogueLine("Иван Иванов", "Северная дорога открыта. Дальше едем в центр района — в Каменск.", 3.5f, speakerRank = "Наследие")
            ),
            playerStartPos = Vec3(0f, 0f, 20f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.58f, 0.64f, 0.68f, 1.0f),
            fogStart = 20f,
            fogEnd = 70f,
            ambientColor = floatArrayOf(0.42f, 0.44f, 0.40f),
            sunColor = floatArrayOf(0.95f, 0.88f, 0.70f),
            sunDir = floatArrayOf(0.4f, -0.8f, -0.3f),
            rewardRubles = 500
        ),
        MissionConfig(
            id = "ivan_leg_ch3",
            chapterNumber = 3,
            title = "Наследие III: Площадь Каменска",
            subtitle = "Городской мемориал",
            locationName = "Город Каменск",
            region = RegionId.KAMENSK_CITY,
            character = PlayableCharacter.IVAN_LEGACY,
            briefingText = "Передайте фронтовые реликвии Алексея в ратушу Каменска и отгоните остатки налётчиков от городского склада.",
            objectives = listOf(
                MissionObjective("il3_obj1", "Защитить площадь и ратушу Каменска (4 врага)", targetCount = 4),
                MissionObjective("il3_obj2", "Внести запись в городской реестр Каменска", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Купец Артамонов", "Весь Каменск помнит ваш батальон! Проходи в ратушу, Иван.", 3.8f, speakerRank = "Торговец")
            ),
            victoryDialogues = listOf(
                DialogueLine("Иван Иванов", "Имя Алексея вписано в книгу Каменска. Остался последний поклон у моста через Неман.", 3.8f, speakerRank = "Наследие")
            ),
            playerStartPos = Vec3(0f, 0f, 22f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.60f, 0.62f, 0.66f, 1.0f),
            fogStart = 22f,
            fogEnd = 72f,
            ambientColor = floatArrayOf(0.44f, 0.44f, 0.42f),
            sunColor = floatArrayOf(0.98f, 0.86f, 0.68f),
            sunDir = floatArrayOf(0.5f, -0.7f, -0.4f),
            rewardRubles = 650
        ),
        MissionConfig(
            id = "ivan_leg_ch4",
            chapterNumber = 4,
            title = "Наследие IV: Обещание на мосту",
            subtitle = "Продолжение начатого дела",
            locationName = "Мост через Неман",
            region = RegionId.NEMAN_BRIDGE,
            character = PlayableCharacter.IVAN_LEGACY,
            briefingText = "Завершите путь наследия: доставьте завещанные архивы на мемориальный пост у Немана и сохраните память о батальоне навсегда.",
            objectives = listOf(
                MissionObjective("il4_obj1", "Защитить конвой памяти у моста (4 врага)", targetCount = 4),
                MissionObjective("il4_obj2", "Возложить памятную записку на переправе", targetCount = 1)
            ),
            introDialogues = listOf(
                DialogueLine("Иван Иванов", "Ты научил нас стоять до конца. Теперь это наследие будет жить вечно.", 4.0f, speakerRank = "Наследие")
            ),
            victoryDialogues = listOf(
                DialogueLine("Иван Иванов", "Наследие Алексея Морозова передано новым поколениям. Конец истории.", 4.5f, speakerRank = "Наследие")
            ),
            playerStartPos = Vec3(0f, 0f, 20f),
            playerStartYaw = 180f,
            fogColor = floatArrayOf(0.66f, 0.56f, 0.42f, 1.0f),
            fogStart = 18f,
            fogEnd = 68f,
            ambientColor = floatArrayOf(0.48f, 0.42f, 0.36f),
            sunColor = floatArrayOf(1.0f, 0.80f, 0.50f),
            sunDir = floatArrayOf(0.6f, -0.6f, -0.4f),
            rewardRubles = 850
        )
    )

    val sideQuests: List<SideQuestConfig> = listOf(
        SideQuestConfig("sq_dubovka_meds", "Лекарства для подвала", PlayableCharacter.ALEXEY, RegionId.DUBOVKA, "Принесите бинты семье в разбитом доме.", 150, +8),
        SideQuestConfig("sq_forest_letters", "Письма пропавшего разведчика", PlayableCharacter.ALEXEY, RegionId.PINE_FOREST, "Найдите вещмешок в сосновом бору.", 200, +10, "letter_scout_wife"),
        SideQuestConfig("sq_kamensk_supply", "Снабжение Каменска", PlayableCharacter.ALEXEY, RegionId.KAMENSK_CITY, "Передайте ящик перевязок доктору Кузьминой в Каменске.", 260, +10, "doc_kamensk_registry"),
        SideQuestConfig("sq_dam_defense", "Сигнальные провода плотины", PlayableCharacter.ALEXEY, RegionId.HYDRO_DAM, "Проверьте щитовую и чертежи на ГЭС «Северная».", 320, +8, "doc_dam_blueprint"),
        SideQuestConfig("sq_lake_hunt", "Охота у базы «Берег»", PlayableCharacter.ALEXEY, RegionId.LAKE_GLUKHOE, "Добудьте шкуру зверя у озера Глухого для егеря Игната.", 280, +6),
        SideQuestConfig("sq_sosnovka_post", "Хлеб для Сосновки", PlayableCharacter.ALEXEY, RegionId.SOSNOVKA, "Помогите лавочнику Тимофею укрепить околицу.", 220, +7),
        SideQuestConfig("sq_polyanskoe_watch", "Восточный дозор в Полянском", PlayableCharacter.ALEXEY, RegionId.POLYANSKOE, "Проверьте склады Дарьи Ильиничны и рубеж у реки.", 240, +6),
        SideQuestConfig("sq_rudny_mine", "Журнал рудника", PlayableCharacter.ALEXEY, RegionId.RUDNY_SETTLEMENT, "Найдите отгрузку в разрушенном посёлке «Рудный».", 340, +8, "doc_rudny_manifest"),
        SideQuestConfig("sq_swamp_wolves", "Волчья стая Тихих болот", PlayableCharacter.ALEXEY, RegionId.QUIET_SWAMP, "Отгоните зверей от заимки отшельника Еремея.", 290, +7),
        SideQuestConfig("sq_cave_cache", "Тайник Чёрных скал", PlayableCharacter.ALEXEY, RegionId.SECRET_CAVE, "Отыщите скрытый грот в горах на севере.", 420, +10),
        SideQuestConfig("sq_nii_files", "Секреты НИИ «Горизонт»", PlayableCharacter.ALEXEY, RegionId.ABANDONED_NII, "Добудьте закрытое досье в заброшенном НИИ.", 500, +12, "doc_nii_dossier"),
        SideQuestConfig("sq_station_mystery", "Тайна санитарного эшелона", PlayableCharacter.ALEXEY, RegionId.ABANDONED_STATION, "Обследуйте зал ожидания заброшенной станции.", 350, +8, "doc_secret_order_1"),
        SideQuestConfig("sq_lonely_house", "Фотографии без адреса", PlayableCharacter.ALEXEY, RegionId.LONELY_HOUSE, "Откройте дом без хозяина ключом пасечника.", 300, +6),
        SideQuestConfig("sq_wife_witnesses", "Голоса прошлого", PlayableCharacter.WIFE, RegionId.KAMENSK_CITY, "Расспросите жителей Каменска и фабрики о последней ночи Алексея.", 280, +10),
        SideQuestConfig("sq_ivan_inv_archive", "Последний свидетель", PlayableCharacter.IVAN_INVESTIGATION, RegionId.ABANDONED_NII, "Сверьте коды НИИ с журналом отправлений станции.", 380, +10, "doc_nii_dossier"),
        SideQuestConfig("sq_ivan_leg_museum", "Вещи для школьного музея", PlayableCharacter.IVAN_LEGACY, RegionId.KAMENSK_CITY, "Передайте памятные фотографии и записки в ратушу Каменска.", 350, +12),
        SideQuestConfig("sq_height_recon", "Разведка высоты 194", PlayableCharacter.ALEXEY, RegionId.HEIGHT_194, "Обследуйте траншеи и заберите утерянный планшет.", 250, +8, "doc_secret_order_2"),
        SideQuestConfig("sq_base_intel", "Штабные секреты базы", PlayableCharacter.ALEXEY, RegionId.MILITARY_BASE, "Проникните в офицерский блиндаж.", 380, +12, "doc_secret_order_3"),
        SideQuestConfig("sq_bridge_defense", "Переправа под огнём", PlayableCharacter.ALEXEY, RegionId.NEMAN_BRIDGE, "Укрепите подходы к мосту через Неман.", 310, +9),
        SideQuestConfig("sq_pass_patrol", "Горный дозор", PlayableCharacter.ALEXEY, RegionId.MOUNTAIN_PASS, "Зачистите тропу в Чёрных скалах.", 360, +10),
        SideQuestConfig("sq_vault_secrets", "Архив приказа №114", PlayableCharacter.ALEXEY, RegionId.HIDDEN_VAULT, "Найдите сейф с секретными шифрами в бункере.", 480, +15, "doc_secret_order_4")
    )

    fun getMission(chapterNumber: Int): MissionConfig =
        missions.firstOrNull { it.chapterNumber == chapterNumber } ?: missions[0]

    fun getMissionsForCharacter(character: PlayableCharacter): List<MissionConfig> = when (character) {
        PlayableCharacter.ALEXEY -> missions
        PlayableCharacter.WIFE -> wifeMissions
        PlayableCharacter.IVAN_INVESTIGATION -> ivanInvestigationMissions
        PlayableCharacter.IVAN_LEGACY -> ivanLegacyMissions
    }

    fun getMissionFor(character: PlayableCharacter, chapterNumber: Int): MissionConfig {
        val list = getMissionsForCharacter(character)
        return list.firstOrNull { it.chapterNumber == chapterNumber } ?: list.first()
    }
}
