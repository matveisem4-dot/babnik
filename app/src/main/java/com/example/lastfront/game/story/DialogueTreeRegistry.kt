package com.example.lastfront.game.story

import com.example.lastfront.game.ai.WorldNPC
import com.example.lastfront.game.core.NPCRole
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.core.RegionId
import com.example.lastfront.game.core.TimeOfDayPhase
import com.example.lastfront.game.core.WeatherType
import com.example.lastfront.game.missions.DialogueLine

data class DialogueReply(
    val id: String,
    val label: String,
    val responseText: String,
    val reputationDelta: Int = 0,
    val relationshipDelta: Int = 0,
    val opensShopId: String? = null,
    val grantsSideQuestId: String? = null,
    val grantsRubles: Int = 0,
    val healsPlayer: Boolean = false,
    val memoryTag: String? = null,
    val nextMood: String? = null
)

data class NpcConversationState(
    val npcId: String,
    val speakerName: String,
    val roleTitle: String,
    val personality: String,
    val relationship: Int,
    val moodTag: String,
    val weatherNote: String,
    val currentText: String,
    val replies: List<DialogueReply>,
    val isFollowUp: Boolean = false
)

object DialogueTreeRegistry {

    fun roleTitle(role: NPCRole): String = when (role) {
        NPCRole.MERCHANT -> "Торговец"
        NPCRole.ALLY -> "Боевой товарищ"
        NPCRole.STORY -> "Ключевой персонаж"
        NPCRole.CIVILIAN -> "Мирный житель"
        NPCRole.GUARD -> "Постовой"
        NPCRole.STRANGER -> "Незнакомец"
    }

    private fun weatherObservation(weather: WeatherType, phase: TimeOfDayPhase): String = when {
        weather == WeatherType.RAIN -> "Дождь льёт стеной, сапоги вязнут в глине."
        weather == WeatherType.STORM -> "Гроза над горизонтом — хоть бы провода не порвало."
        weather == WeatherType.SNOW -> "Снег заметает следы, мороз пробирает до костей."
        weather == WeatherType.FOG -> "Туман такой густой, что в десяти шагах ни черта не видно."
        phase == TimeOfDayPhase.SUNSET -> "Закат сегодня красный — к ветру или к тяжёлому бою."
        phase == TimeOfDayPhase.DAWN -> "На рассвете всегда тихо... слишком тихо."
        phase == TimeOfDayPhase.NIGHT -> "Ночь на передовой — самое тревожное время."
        else -> "Небо наконец прояснилось, хоть душу отогреть."
    }

    private fun moodFor(reputation: Int, relationship: Int): String = when {
        reputation < 30 -> "Настороженно"
        relationship >= 75 -> "Тепло и доверительно"
        relationship >= 55 -> "Доброжелательно"
        relationship < 35 -> "Холодно"
        else -> "Сдержанно"
    }

    fun buildConversation(
        npc: WorldNPC,
        character: PlayableCharacter,
        reputation: Int,
        weather: WeatherType,
        timePhase: TimeOfDayPhase,
        region: RegionId,
        decisionsMade: Map<String, String>,
        worldFlags: Set<String>,
        memories: Set<String>
    ): NpcConversationState {
        val weatherNote = weatherObservation(weather, timePhase)
        val mood = moodFor(reputation, npc.relationship)
        val talkedBefore = memories.contains("talked_${character.id}")
        val sparedRadio = worldFlags.contains("spared_radio_operator") || decisionsMade.values.any { it.contains("spare") }
        val highRep = reputation >= 70

        val baseOpening: String
        val replies: List<DialogueReply>

        when (npc.id) {
            "npc_merchant_maria" -> {
                baseOpening = when {
                    reputation < 30 -> "Слыхала я недоброе про тебя, боец. Не ищи у меня скидок — сейчас люди и так на нервах. ${weatherNote}"
                    character == PlayableCharacter.WIFE -> "Аннушка, родная... Заходи под навес, не стой под открытым небом. Я для тебя приберегла лучшие бинты и тёплого хлеба."
                    character == PlayableCharacter.IVAN_INVESTIGATION -> "Тише, Ваня, не свети бумагами у прилавка. В ту ночь мимо лавки прошла машина с погашенными фарами — на штабную похожа."
                    character == PlayableCharacter.IVAN_LEGACY -> "Иван, заходи! Всё спрашивают, как там хозяйство. Алексей добрый след оставил — тут о нём до сих пор с уважением говорят."
                    talkedBefore -> "Опять ты, Алексей? Хорошо, что живой. Присаживайся на минуту, передохни. ${weatherNote}"
                    else -> "Заходи, солдат! Бинты, патроны, консервы — всё что уцелело после обстрела. ${weatherNote}"
                }
                replies = listOf(
                    DialogueReply(
                        id = "maria_shop",
                        label = "Покажи, что есть в лавке",
                        responseText = "Смотри на прилавок, выбирай. Для своих всегда найду запас.",
                        opensShopId = npc.shopId
                    ),
                    DialogueReply(
                        id = "maria_rumors",
                        label = "Какие новости в округе? Кто проходил?",
                        responseText = if (sparedRadio || highRep) {
                            "Скажу тебе по секрету: ночью у околицы жгли бумаги в бочке, а потом уехали к железной дороге. Проверь заброшенную станцию — там не всё чисто."
                        } else {
                            "Да какие новости... Одни похоронки да обозы. Слышала, на севере мост берегут пуще города, а зачем — никто не говорит."
                        },
                        relationshipDelta = 6,
                        reputationDelta = 1,
                        memoryTag = "maria_rumor_station",
                        nextMood = "Доверительно"
                    ),
                    DialogueReply(
                        id = "maria_warm",
                        label = "Держись, Мария Петровна. Мы не отдадим деревню.",
                        responseText = "Эх, милок, от твоих слов на сердце легче. Возьми-ка сорок рублей сдачи на табак — и береги себя под пулями.",
                        relationshipDelta = 8,
                        reputationDelta = 2,
                        grantsRubles = if (!memories.contains("maria_gift_${character.id}")) 40 else 0,
                        memoryTag = "maria_gift_${character.id}",
                        nextMood = "С теплотой"
                    )
                )
            }

            "npc_merchant_viktor" -> {
                baseOpening = when {
                    reputation < 30 -> "Эй, не подходи резко. Руки держи на виду — мне проблемы с комендатурой не нужны."
                    character == PlayableCharacter.WIFE -> "Анна... Простите за Алексея. Город жёсткий стал, но для вас найду всё без наценки."
                    character == PlayableCharacter.IVAN_INVESTIGATION -> "Ты копаешь глубоко, Иван. Будь осторожен: здесь за правду платят свинцом быстрее, чем рублями."
                    character == PlayableCharacter.IVAN_LEGACY -> "Редко теперь встретишь человека со старой закваской. Чем помочь в добром деле?"
                    talkedBefore -> "Живой вернулся, уже хорошо. Цены скачут, но товар крепкий. ${weatherNote}"
                    else -> "Оружие, боезапас, редкие трофеи. В разрушенном городе без надёжного ствола долго не живут."
                }
                replies = listOf(
                    DialogueReply(
                        id = "viktor_shop",
                        label = "Открыть торговлю",
                        responseText = "Выкладывай трофеи или выбирай патроны.",
                        opensShopId = npc.shopId
                    ),
                    DialogueReply(
                        id = "viktor_ask_city",
                        label = "Как держится город? Есть работа?",
                        responseText = "Работы выше крыши: то типография заперта, то мародёры в цеху шарят. Слышал, там до сих пор лежит старая пластинка инженера — люди говорят, страшная запись.",
                        relationshipDelta = 5,
                        memoryTag = "viktor_city_info",
                        nextMood = "Деловито"
                    ),
                    DialogueReply(
                        id = "viktor_respect",
                        label = "Честно торгуешь — это сейчас редкость.",
                        responseText = "Я не спекулянт, парень. Просто хочу, чтобы мои дожили до весны. Заглядывай ещё — найдёшь редкий ствол, всегда помогу.",
                        relationshipDelta = 7,
                        reputationDelta = 1,
                        nextMood = "Уважительно"
                    )
                )
            }

            "npc_quartermaster" -> {
                baseOpening = when {
                    reputation < 30 -> "Кругом! С твоей характеристикой — только через рапорт коменданта. Но склад есть склад, говори кратко."
                    talkedBefore -> "Снова на складе? Патроны не трать попусту, каждая гильза на вес золота. ${weatherNote}"
                    else -> "Здравия желаю. Старшина Баранов. Всё снаряжение по описи, лишнего не проси."
                }
                replies = listOf(
                    DialogueReply(
                        id = "qm_shop",
                        label = "Получить боеприпасы и снаряжение",
                        responseText = "Смотри опись. Расписался — и вперёд на позицию.",
                        opensShopId = npc.shopId
                    ),
                    DialogueReply(
                        id = "qm_orders",
                        label = "Что слышно из штаба о приказе №114?",
                        responseText = "Не задавай лишних вопросов, солдат. Бумаги в сейфе — для тех, у кого звёзд на погонах побольше. Хотя... на мою совесть эта бумага тоже давит.",
                        relationshipDelta = 6,
                        memoryTag = "qm_order_hint",
                        nextMood = "Задумчиво"
                    ),
                    DialogueReply(
                        id = "qm_salute",
                        label = "Есть, товарищ старшина! Держим линию.",
                        responseText = "Вот это разговор. Надёжные люди — единственное, на чём фронт ещё стоит.",
                        relationshipDelta = 5,
                        reputationDelta = 2,
                        nextMood = "Одобрительно"
                    )
                )
            }

            "npc_kovalev" -> {
                baseOpening = when {
                    reputation < 30 -> "Лёша... я тебя не узнаю. Что с тобой стало? Мы же в одном окопе хлеб делили."
                    character == PlayableCharacter.WIFE -> "Аннушка... Не могу в глаза тебе смотреть. Алексей меня тогда из-под огня вытащил, а я не уберёг его. Прости."
                    character == PlayableCharacter.IVAN_INVESTIGATION -> "Иван, я не боюсь больше. Скажу трибуналу всё, как было на мосту в ту ночь. Кто отдавал приказ и кто молчал."
                    character == PlayableCharacter.IVAN_LEGACY -> "Помнишь, как Алексей говорил: «Главное — оставаться человеком»? Стоим за его память, брат."
                    else -> "Алексей, дружище. Дай-ка закурить... ${weatherNote} Хорошо, что ты рядом — с тобой не так страшно."
                }
                replies = listOf(
                    DialogueReply(
                        id = "kov_tactics",
                        label = "Как обстановка впереди? Что видят разведчики?",
                        responseText = "На ${region.displayName} немцы окопались плотно. Если пойдём в лоб — поляжем. Держись укрытий, слушай мою очередь, а я прикрою фланг.",
                        relationshipDelta = 6,
                        nextMood = "Сосредоточенно"
                    ),
                    DialogueReply(
                        id = "kov_heart",
                        label = "После войны обязательно сядем у тебя дома. Поговорим.",
                        responseText = "Эх, брат... Знаешь, я дочке обещал, что привезу деревянную лошадку, как только вернёмся. Выживем — я тебя первым за стол позову.",
                        relationshipDelta = 10,
                        reputationDelta = 1,
                        nextMood = "Искренне и тепло"
                    ),
                    DialogueReply(
                        id = "kov_past",
                        label = "Ты не сомневаешься в наших приказах?",
                        responseText = if (highRep || talkedBefore) {
                            "Сомневаюсь, Лёша. Но молчу, потому что пацаны вокруг на меня смотрят. Если найдёшь доказательства — покажи мне первым. Я тебя не сдам."
                        } else {
                            "Тише... Не при всех. Дойдём до привала — там и поговорим по душам."
                        },
                        relationshipDelta = 4,
                        memoryTag = "kovalev_trust",
                        nextMood = "Тревожно"
                    )
                )
            }

            "npc_ivan" -> {
                baseOpening = when {
                    reputation < 30 -> "Остановись, брат. Не переходи ту черту, откуда уже не возвращаются."
                    character == PlayableCharacter.WIFE -> "Анна, слышишь меня? Пока я дышу, ты не останешься одна. Если понадобятся деньги или помощь — стучись в любое время."
                    character == PlayableCharacter.IVAN_INVESTIGATION -> "Хватит прятать правду по сейфам. Я обещал Алексею, что доберусь до каждого, кто подписал этот приказ."
                    character == PlayableCharacter.IVAN_LEGACY -> "Тихо здесь сегодня. Иногда кажется, что Алексей просто вышел к реке и сейчас вернётся."
                    else -> "Мы ещё повоюем, Алексей. До победного конца. ${weatherNote} Как сам — держишься?"
                }
                replies = listOf(
                    DialogueReply(
                        id = "ivan_hold",
                        label = "Держусь, Ваня. Главное — не потерять себя здесь.",
                        responseText = "Верно говоришь. Железо ржавеет, стены падают, а характер остаётся. Если меня прижмёт — я ещё стою, сам знаешь.",
                        relationshipDelta = 8,
                        reputationDelta = 1,
                        nextMood = "Твёрдо и тепло"
                    ),
                    DialogueReply(
                        id = "ivan_promise",
                        label = "Если со мной что случится — присмотри за Анной.",
                        responseText = "Не каркай! Вернёшься сам и обнимешь её. Но если вдруг... клянусь тебе, брат, я её в беде не оставлю. Ни за что.",
                        relationshipDelta = 12,
                        memoryTag = "ivan_promise_anna",
                        nextMood = "Глубоко тронут"
                    ),
                    DialogueReply(
                        id = "ivan_plan",
                        label = "Пора двигаться. Есть новости о секретных бумагах?",
                        responseText = "Ковалёв шепнул про архив на военной базе и дом у старой дороги. Не лезь туда без гранат и аптечки — береги голову.",
                        relationshipDelta = 4,
                        nextMood = "Собранно"
                    )
                )
            }

            "npc_civilian_elena" -> {
                baseOpening = when {
                    reputation < 30 -> "Пожалуйста, не трогайте меня! У меня ничего нет, я ничего не видела!"
                    character == PlayableCharacter.WIFE -> "Анна... мне так жаль. Я видела, как той ночью над рекой загорелась ракета — не немецкая, а будто кто-то сигнал подавал."
                    else -> "Слава богу, стрельба на время стихла... ${weatherNote} Устали мы все от страха."
                }
                replies = listOf(
                    DialogueReply(
                        id = "elena_calm",
                        label = "Не бойтесь, мы здесь чтобы защитить деревню.",
                        responseText = "Спасибо вам, сынки... Когда слышу русские голоса у калитки, хоть дышать могу спокойно. Если нужно, я подскажу, где старые погреба с едой.",
                        relationshipDelta = 9,
                        reputationDelta = 2,
                        nextMood = "С облегчением"
                    ),
                    DialogueReply(
                        id = "elena_witness",
                        label = "Видели кого-то подозрительного возле дома?",
                        responseText = "Да, недели две назад приходил человек в длинном тёмном пальто. Всё смотрел в сторону леса и оставил записку под камнем. Я туда и подходить боюсь.",
                        relationshipDelta = 5,
                        memoryTag = "elena_stranger_tip",
                        nextMood = "Тихо и испуганно"
                    ),
                    DialogueReply(
                        id = "elena_bye",
                        label = "Берегите себя и прячьтесь при обстреле.",
                        responseText = "Храни вас небо, ребята. Возвращайтесь живыми.",
                        relationshipDelta = 4,
                        nextMood = "С надеждой"
                    )
                )
            }

            "npc_guard_sergei" -> {
                baseOpening = when {
                    reputation < 40 -> "Стой, боец! Есть жалобы на твоё поведение. Веди себя смирно, иначе оформлю штраф по всей строгости."
                    else -> "Порядок на участке соблюдается. ${weatherNote} Что хотел, солдат?"
                }
                replies = listOf(
                    DialogueReply(
                        id = "sergei_status",
                        label = "Доложи обстановку на перекрёстке.",
                        responseText = "Ночью была тишина, под утро прошла колонна связистов. Подозрительных машин не отмечал — кроме одной у восточного просёлка.",
                        relationshipDelta = 4,
                        nextMood = "По уставу"
                    ),
                    DialogueReply(
                        id = "sergei_respect",
                        label = "Тяжёлая у тебя служба под таким небом.",
                        responseText = "Да уж, не курорт. Но порядок нужен, иначе город в разбой уйдёт. Счастливо дойти до своих.",
                        relationshipDelta = 6,
                        reputationDelta = 1,
                        nextMood = "Спокойно"
                    ),
                    DialogueReply(
                        id = "sergei_leave",
                        label = "Спасибо, иду дальше.",
                        responseText = "Счастливого пути.",
                        nextMood = "Сдержанно"
                    )
                )
            }

            "npc_kamensk_merchant" -> {
                baseOpening = when {
                    reputation < 30 -> "В Каменске и так неспокойно, боец. Без лишнего шума у прилавка. ${weatherNote}"
                    character == PlayableCharacter.WIFE -> "Анна, добро пожаловать в Каменск. Для вдовы солдата цены держу по себестоимости — заглядывай за припасами."
                    else -> "Добро пожаловать в универмаг Каменска! Скупаю шкуры зверей, продаю оружие, патроны и гранаты."
                }
                replies = listOf(
                    DialogueReply("kam_shop", "Открыть универмаг и сдать шкуры", "Выбирай товар, а трофейные шкуры сразу оценим!", opensShopId = npc.shopId),
                    DialogueReply("kam_city", "Что сейчас происходит в Каменске?", "На правом берегу работает медпункт доктора Кузьминой, а у порта есть надёжное убежище. На северо-западе — ГЭС «Северная».", relationshipDelta = 6, nextMood = "Деловито"),
                    DialogueReply("kam_respect", "Спасибо за снабжение города.", "Пока фронт держится, Каменск будет стоять!", relationshipDelta = 5, reputationDelta = 1, nextMood = "Уважительно")
                )
            }

            "npc_doctor_kuzmina", "npc_medic_olga" -> {
                baseOpening = when {
                    reputation < 30 -> "В медпункте действует порядок для всех. Показывай рану, но не шуми. ${weatherNote}"
                    else -> "${npc.defaultGreeting} ${weatherNote}"
                }
                replies = listOf(
                    DialogueReply("doc_heal", "Мне нужна перевязка и лечение", "Садись спокойно. Промыли рану, наложили свежую повязку — здоровье полностью восстановлено!", relationshipDelta = 8, healsPlayer = true, nextMood = "Заботливо"),
                    DialogueReply("doc_news", "Много ли раненых с передовой?", "Везут с Высоты 194 и от плотины ГЭС. Берегите себя, а мы всегда поможем в медпункте.", relationshipDelta = 5, reputationDelta = 1, nextMood = "Сосредоточенно")
                )
            }

            "npc_sosnovka_merchant", "npc_polyanskoe_merchant", "npc_baker_stepan" -> {
                baseOpening = "${npc.defaultGreeting} ${weatherNote}"
                replies = listOf(
                    DialogueReply("reg_shop", "Посмотреть товары в лавке", "Всё, что удалось привезти, прямо на прилавке.", opensShopId = npc.shopId ?: "shop_village"),
                    DialogueReply("reg_news", "Как обстановка в окрестностях?", "Люди держатся: рядом с озером Глухим много дичи, а на востоке в «Рудном» видели вражеские разъезды.", relationshipDelta = 5, nextMood = "Доброжелательно")
                )
            }

            "npc_dam_engineer" -> {
                baseOpening = "${npc.defaultGreeting} ${weatherNote}"
                replies = listOf(
                    DialogueReply("dam_turbines", "Удаётся удерживать плотину?", "Турбины пока работают. Если перебьют щитовую, Каменск останется без света и связи.", relationshipDelta = 7, reputationDelta = 1, nextMood = "Решительно"),
                    DialogueReply("dam_secret", "Куда ведут кабели за плотиной?", "Один кабель шёл в горы к старой пещере, другой — через лес к НИИ. Непростое там место.", relationshipDelta = 5, memoryTag = "dam_cable_clue", nextMood = "Задумчиво")
                )
            }

            "npc_harbor_master" -> {
                baseOpening = "${npc.defaultGreeting} ${weatherNote}"
                replies = listOf(
                    DialogueReply("harbor_routes", "Какие маршруты сейчас открыты?", "Вдоль реки можно выйти к мосту через Неман, а по старой дороге — к Сосновке и озеру Глухому.", relationshipDelta = 6, nextMood = "По-деловому"),
                    DialogueReply("harbor_safe", "Где здесь безопасно передохнуть?", "Спускайся в укреплённый подвал у порта — там сухо, тихо и можно сохранить путь.", relationshipDelta = 5, nextMood = "Тепло")
                )
            }

            "npc_forester_ignat" -> {
                baseOpening = "${npc.defaultGreeting} ${weatherNote}"
                replies = listOf(
                    DialogueReply("forest_hunt", "Где искать зверя вокруг озера?", "Олени и кабаны выходят на поляны у базы «Берег», а волков много в Тихих болотах на юге. Шкуры хорошо берут в Каменске и Сосновке.", relationshipDelta = 7, nextMood = "Увлечённо"),
                    DialogueReply("forest_trail", "Есть ли безопасная тропа на север?", "Вдоль берега дойдёшь прямо к Сосновке и ГЭС «Северная».", relationshipDelta = 5, reputationDelta = 1, nextMood = "Дружелюбно")
                )
            }

            "npc_miner_stepan" -> {
                baseOpening = "${npc.defaultGreeting} ${weatherNote}"
                replies = listOf(
                    DialogueReply("mine_cargo", "Что за груз вывозили из «Рудного»?", "Опломбированные ящики. Охрана говорила про заказ от Заброшенного НИИ и секретного бункера на западе отсюда.", relationshipDelta = 6, memoryTag = "rudny_nii_clue", nextMood = "Хмуро"),
                    DialogueReply("mine_shelter", "Опасны ли старые шахты?", "Верхние штреки обвалились, но у конторы ещё сохранились крепкие стены и журналы отгрузки.", relationshipDelta = 4, nextMood = "Серьёзно")
                )
            }

            "npc_swamp_hermit" -> {
                baseOpening = "${npc.defaultGreeting} ${weatherNote}"
                replies = listOf(
                    DialogueReply("swamp_nii", "Что находится за болотами?", "На юго-востоке стоит заброшенный НИИ — огорожен, да свет там ночью иногда мелькает. Будь осторожен.", relationshipDelta = 6, memoryTag = "swamp_nii_hint", nextMood = "Настороженно"),
                    DialogueReply("swamp_herbs", "Помоги подлечиться травами", "На вот, выпей настой из брусники и чабреца — сразу легче дышать станет.", relationshipDelta = 8, healsPlayer = true, nextMood = "Спокойно")
                )
            }

            else -> {
                if (npc.role == NPCRole.STRANGER) {
                    baseOpening = when {
                        character == PlayableCharacter.WIFE -> "Выстрел на мосту не был случайностью, Анна. Война лишь прикрыла чужую руку. Ищите человека, у которого остался ключ."
                        character == PlayableCharacter.IVAN_INVESTIGATION -> "Ты всё-таки собрал страницы, которые они жгли. Забавно, как бумага переживает людей, которые её подписали."
                        character == PlayableCharacter.IVAN_LEGACY -> "Редко кто уходит с фронта и успевает состариться в тишине. Береги этот покой — за него заплачено слишком дорого."
                        talkedBefore -> "Мы снова встречаемся, Алексей. ${weatherNote} Скажи: ты всё ещё веришь, что выбираешь дорогу сам?"
                        else -> "Не всё то правда, что печатают в сводках, солдат. Если хочешь увидеть целую картину — ищи заброшенную станцию, пещеру в скалах и старый НИИ."
                    }
                    replies = listOf(
                        DialogueReply(
                            id = "stranger_who",
                            label = "Кто ты вообще такой? Откуда знаешь моё имя?",
                            responseText = "Я? Просто человек, который умеет слушать тишину между выстрелами. Имена здесь мало значат — важны лишь поступки.",
                            relationshipDelta = 5,
                            memoryTag = "stranger_identity",
                            nextMood = "Загадочно"
                        ),
                        DialogueReply(
                            id = "stranger_truth",
                            label = "Правда стоит риска, даже если за ней следят.",
                            responseText = "Хороший ответ. Взгляни в секретный бункер или заброшенный НИИ — найдёшь то, что ищешь.",
                            relationshipDelta = 8,
                            reputationDelta = 1,
                            memoryTag = "stranger_vault_hint",
                            nextMood = "Усмехаясь"
                        ),
                        DialogueReply(
                            id = "stranger_bye",
                            label = "Мне не до загадок. Впереди бой.",
                            responseText = "Спешка — враг правды, Алексей. Но и я тебя не держу. Мы ещё увидимся.",
                            nextMood = "Невозмутимо"
                        )
                    )
                } else {
                    baseOpening = if (reputation < 30) npc.hostileGreeting else "${npc.defaultGreeting} ${weatherNote}"
                    val opts = mutableListOf<DialogueReply>()
                    if (npc.shopId != null) {
                        opts.add(DialogueReply("${npc.id}_shop", "Открыть торговлю", "Выбирай припасы или продавай трофеи.", opensShopId = npc.shopId))
                    }
                    if (npc.isHealer) {
                        opts.add(DialogueReply("${npc.id}_heal", "Обратиться за лечением", "Раны обработаны, можешь идти дальше.", relationshipDelta = 6, healsPlayer = true, nextMood = "Заботливо"))
                    }
                    opts.add(DialogueReply("${npc.id}_region", "Как обстановка в районе «${region.displayName}»?", "${npc.personality}. В округе слышна перестрелка, держи оружие наготове.", relationshipDelta = 5, nextMood = "Собранно"))
                    opts.add(DialogueReply("${npc.id}_bye", "Держитесь, удачи вам.", "И тебе выстоять в этом бою, боец!", relationshipDelta = 4, reputationDelta = 1, nextMood = "Тепло"))
                    replies = opts
                }
            }
        }

        return NpcConversationState(
            npcId = npc.id,
            speakerName = npc.name,
            roleTitle = roleTitle(npc.role),
            personality = npc.personality,
            relationship = npc.relationship,
            moodTag = mood,
            weatherNote = weatherNote,
            currentText = baseOpening,
            replies = replies
        )
    }
}

object AmbientBanterRegistry {

    private var lastIndex = -1

    fun pickBanter(
        region: RegionId,
        weather: WeatherType,
        timePhase: TimeOfDayPhase,
        character: PlayableCharacter,
        isLowHealth: Boolean,
        hasEnemiesAlive: Boolean
    ): DialogueLine {
        val pool = mutableListOf<DialogueLine>()

        if (isLowHealth) {
            pool.add(DialogueLine("Сержант Ковалёв", "Держись, брат! Прижмись к стене и перевяжись!", 3.5f))
            pool.add(DialogueLine("Внутренний голос", "В глазах темнеет... нужна аптечка, пока ещё стою.", 3.4f))
        }

        when (weather) {
            WeatherType.RAIN, WeatherType.STORM -> {
                pool.add(DialogueLine("Сержант Ковалёв", "Ну и ливень... шинель хоть выжимай, а впереди ещё километры.", 3.6f))
                pool.add(DialogueLine("Радио «Заря-2»", "Помехи из-за грозы. Сектор, подтвердите приём.", 3.2f, isRadio = true))
            }
            WeatherType.SNOW -> {
                pool.add(DialogueLine("Иван Иванов", "Снег бьёт прямо в лицо — затвор держи сухим, не дай замёрзнуть.", 3.6f))
                pool.add(DialogueLine("Сержант Ковалёв", "Тише по насту, скрип слышно за двести метров.", 3.2f))
            }
            WeatherType.FOG -> {
                pool.add(DialogueLine("Сержант Ковалёв", "Туман молочный — смотри внимательнее на силуэты у деревьев.", 3.4f))
                pool.add(DialogueLine("Радио «Заря-2»", "Наблюдатели сообщают о движении в тумане. Будьте начеку.", 3.5f, isRadio = true))
            }
            WeatherType.CLEAR -> {
                pool.add(DialogueLine("Иван Иванов", "Хороший закат будет, если доживём. Как в старые мирные дни...", 3.5f))
            }
        }

        when (timePhase) {
            TimeOfDayPhase.NIGHT -> {
                pool.add(DialogueLine("Сержант Ковалёв", "Костёр горит хорошо, хоть пальцы отогреть. Но не стой долго на свету.", 3.6f))
                pool.add(DialogueLine("Радио «Заря-2»", "Ночной патруль на связи. Позиции удерживать до рассвета.", 3.3f, isRadio = true))
            }
            TimeOfDayPhase.SUNSET -> {
                pool.add(DialogueLine("Внутренний голос", "Солнце садится за холмы. Длинные тени ложатся на дорогу...", 3.5f))
            }
            TimeOfDayPhase.DAWN -> {
                pool.add(DialogueLine("Сержант Ковалёв", "Рассветает... сейчас они могут пойти. Проверь магазин.", 3.4f))
            }
            else -> Unit
        }

        if (character == PlayableCharacter.WIFE) {
            pool.add(DialogueLine("Анна Морозова", "Я узнаю всю правду об Алексее. Чего бы мне это ни стоило.", 3.5f))
        } else if (character == PlayableCharacter.IVAN_INVESTIGATION) {
            pool.add(DialogueLine("Иван Иванов", "Каждая найденная папка приближает нас к ответу.", 3.4f))
        }

        when (region) {
            RegionId.KAMENSK_CITY -> pool.add(DialogueLine("Радио «Заря-2»", "Каменск держится. На площади работает рынок и городской медпункт.", 3.5f, isRadio = true))
            RegionId.HYDRO_DAM -> pool.add(DialogueLine("Сержант Ковалёв", "Слышишь гул плотины? Главное — не дать взорвать турбины ГЭС «Северная».", 3.6f))
            RegionId.LAKE_GLUKHOE -> pool.add(DialogueLine("Иван Иванов", "У озера Глухого свежий ветер и зверья полно — отличное место пополнить припасы.", 3.5f))
            RegionId.RUDNY_SETTLEMENT -> pool.add(DialogueLine("Сержант Ковалёв", "Посёлок «Рудный» разбит до основания... смотри под ноги среди вагонеток.", 3.5f))
            RegionId.QUIET_SWAMP -> pool.add(DialogueLine("Иван Иванов", "Тихие болота... одно название, а волки так и рыщут в камышах.", 3.5f))
            RegionId.ABANDONED_NII, RegionId.SECRET_CAVE -> pool.add(DialogueLine("Внутренний голос", "Здесь скрыто то, о чём не писали ни в одном приказе...", 3.5f))
            else -> Unit
        }

        if (hasEnemiesAlive) {
            pool.add(DialogueLine("Сержант Ковалёв", "Противник рядом! Не высовывайся зря.", 3.0f))
        } else {
            pool.add(DialogueLine("Радио «Заря-2»", "Сектор «${region.displayName}» чист. Можно передохнуть и осмотреть местность.", 3.6f, isRadio = true))
        }

        lastIndex = (lastIndex + 1) % pool.size
        return pool[lastIndex]
    }
}
