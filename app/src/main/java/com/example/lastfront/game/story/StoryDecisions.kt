package com.example.lastfront.game.story

import com.example.lastfront.game.core.RegionId

data class DecisionOption(
    val id: String,
    val label: String,
    val consequenceSummary: String,
    val reputationDelta: Int = 0,
    val moneyDelta: Int = 0,
    val grantsFlag: String? = null,
    val grantsDocumentId: String? = null,
    val npcId: String? = null,
    val npcRelationDelta: Int = 0
)

data class StoryDecision(
    val id: String,
    val chapter: Int,
    val region: RegionId,
    val title: String,
    val prompt: String,
    val options: List<DecisionOption>
)

/**
 * 30 meaningful story decisions across the 6 chapters and post-ending arcs.
 * Every decision affects reputation, NPC relationships, economy, world flags, or ending paths.
 */
object DecisionRegistry {
    val decisions: List<StoryDecision> = listOf(
        // Ch 1 (5 decisions)
        StoryDecision("d01", 1, RegionId.DUBOVKA, "Пленный связист", "Молодой немецкий связист сдаётся с повреждённой рацией.",
            listOf(
                DecisionOption("spare", "Допросить и оставить охране", "Получены координаты поста. +Репутация", +6, 0, "spared_radio_operator", "doc_radio_cipher", "npc_kovalev", +8),
                DecisionOption("take_gear", "Забрать документы и отправить в тыл", "Добыты шифры и 150 руб.", +2, +150, "captured_cipher", "doc_radio_cipher"),
                DecisionOption("ignore", "Спешить к амбару", "Без задержек (для спидрана), риск засады", -4, 0, "rushed_dubovka")
            )),
        StoryDecision("d02", 1, RegionId.DUBOVKA, "Хлеб для семьи", "Мирная жительница прячет детей в подвале сгоревшего дома.",
            listOf(
                DecisionOption("share", "Отдать свой паёк и 100 руб.", "Семья спасена. +10 репутации", +10, -100, "helped_dubovka_family", npcId = "npc_merchant_maria", npcRelationDelta = +15),
                DecisionOption("escort", "Указать путь к безопасному оврагу", "Жители благодарны", +5, 0, "escorted_civilians"),
                DecisionOption("refuse", "Приказ важнее, идти дальше", "Отношения ухудшаются", -8, 0, "refused_dubovka_family")
            )),
        StoryDecision("d03", 1, RegionId.DUBOVKA, "Пожар в амбаре", "В горящем амбаре остались ящики с патронами и раненый ефрейтор.",
            listOf(
                DecisionOption("save_man", "Вытащить раненого", "Высокий риск, большая честь", +8, 0, "saved_corporal", npcId = "npc_orlov", npcRelationDelta = +10),
                DecisionOption("save_ammo", "Спасти боеприпасы", "+200 руб. премии и боекомплект", -2, +200, "saved_ammo_crate")
            )),
        StoryDecision("d04", 1, RegionId.DUBOVKA, "Командирский приказ Орлова", "Орлов требует штурмовать мост в лоб до рассвета.",
            listOf(
                DecisionOption("flank", "Предложить обход через реку", "Меньше потерь, +связь с Ковалёвым", +5, 0, "flanked_bridge", npcId = "npc_kovalev", npcRelationDelta = +10),
                DecisionOption("obey", "Выполнить приказ в лоб", "Доверие Орлова растёт", +3, +100, "frontal_bridge", npcId = "npc_orlov", npcRelationDelta = +12)
            )),
        StoryDecision("d05", 1, RegionId.DUBOVKA, "Трофейный конверт", "На столе командира гарнизона лежит запечатанный приказ №114.",
            listOf(
                DecisionOption("keep_secret", "Спрятать приказ для проверки", "Шаг к секретной концовке!", +4, 0, "has_order_114", "doc_secret_order_1"),
                DecisionOption("hand_in", "Сдать в штаб", "+300 руб., след потерян", +2, +300, "surrendered_order_114")
            )),

        // Ch 2 (5 decisions)
        StoryDecision("d06", 2, RegionId.PINE_FOREST, "Огни у костра", "В сосновом бору видны часовые — можно обойти или снять.",
            listOf(
                DecisionOption("stealth", "Снять тихо из винтовки Мосина", "Без тревоги в лесу", +6, 0, "forest_stealth"),
                DecisionOption("bypass", "Обойти через болото", "Сэкономлены патроны", +2, 0, "forest_bypass")
            )),
        StoryDecision("d07", 2, RegionId.PINE_FOREST, "Незнакомец на тропе", "В темноте вас окликает человек в потрёпанном пальто.",
            listOf(
                DecisionOption("talk", "Выслушать его", "Упомянут тайный архив на станции", +4, 0, "met_stranger_forest", "doc_stranger_note", "npc_stranger", +15),
                DecisionOption("warn", "Прогнать как подозрительного", "Незнакомец исчезает", -3, 0, "dismissed_stranger")
            )),
        StoryDecision("d08", 2, RegionId.PINE_FOREST, "Карты минных полей", "В дзоте лежат полные схемы минных полей сектора.",
            listOf(
                DecisionOption("copy", "Снять копию для себя и штаба", "Важная улика для расследования", +6, +150, "copied_mine_maps", "doc_mine_scheme"),
                DecisionOption("original", "Сразу передать в полк", "+250 руб. и уважение штаба", +4, +250, "delivered_mine_maps")
            )),
        StoryDecision("d09", 2, RegionId.PINE_FOREST, "Оставленный вещмешок", "Найден рюкзак пропавшего разведчика с письмами к жене.",
            listOf(
                DecisionOption("take_letters", "Забрать письма и передать родным", "+10 репутации", +10, 0, "took_scout_letters", "letter_scout_wife"),
                DecisionOption("take_supplies", "Взять только аптечки", "Память утрачена", -6, +80, "looted_scout_bag")
            )),
        StoryDecision("d10", 2, RegionId.PINE_FOREST, "Разведчик в ловушке", "Союзный разведчик ранен у проволочного заграждения.",
            listOf(
                DecisionOption("rescue", "Нести до базы", "+12 репутации, союзник выживает", +12, 0, "saved_forest_scout", npcId = "npc_ivan", npcRelationDelta = +10),
                DecisionOption("leave_medkit", "Оставить бинты и идти дальше", "Шанс спасения 50/50", +1, 0, "left_medkit_scout")
            )),

        // Ch 3 (5 decisions)
        StoryDecision("d11", 3, RegionId.HEIGHT_194, "Позиция против «Тигра»", "Танк выходит на склон высоты 194.",
            listOf(
                DecisionOption("hedgehogs", "Заманить к ежам и подорвать", "Меньше потерь в траншее", +8, +200, "tiger_trapped"),
                DecisionOption("charge", "Рвануть с гранатами навстречу", "Рискованный подвиг", +10, +100, "tiger_heroic")
            )),
        StoryDecision("d12", 3, RegionId.HEIGHT_194, "Просьба старика-пасечника", "У высоты остался старик с раненой собакой.",
            listOf(
                DecisionOption("help_oldman", "Увести старика в блиндаж", "Получен ключ от дома у поля", +8, 0, "helped_beekeeper", "doc_beekeeper_key"),
                DecisionOption("leave", "Сказать спрятаться самому", "Холодная реакция", -5, 0)
            )),
        StoryDecision("d13", 3, RegionId.HEIGHT_194, "Трофейное оружие", "После боя найден офицерский ящик с шифровальным журналом.",
            listOf(
                DecisionOption("decode", "Сохранить журнал", "Раскрытие тайного приказа!", +5, 0, "has_cipher_log", "doc_secret_order_2"),
                DecisionOption("sell", "Продать скупщику", "+450 руб.", -4, +450)
            )),
        StoryDecision("d14", 3, RegionId.HEIGHT_194, "Конфликт в окопе", "Бойцы спорят из-за нехватки воды перед атакой.",
            listOf(
                DecisionOption("share_water", "Поделить свою флягу поровну", "+8 репутации, боевой дух", +8, 0, "high_morale_194"),
                DecisionOption("order_silence", "Жёстко пресечь спор", "Порядок, но напряжение", -2, 0)
            )),
        StoryDecision("d15", 3, RegionId.HEIGHT_194, "Спорный донос", "Особист подозревает сержанта Ковалёва в лишних вопросах о приказе.",
            listOf(
                DecisionOption("defend_kovalev", "Поручиться за Ковалёва", "Дружба спасена, слежка за вами", +10, 0, "defended_kovalev", npcId = "npc_kovalev", npcRelationDelta = +25),
                DecisionOption("stay_silent", "Промолчать", "Ковалёв теряет доверие", -10, 0, "abandoned_kovalev", npcId = "npc_kovalev", npcRelationDelta = -20)
            )),

        // Ch 4 (5 decisions)
        StoryDecision("d16", 4, RegionId.FACTORY_CITY, "Раненый радист Соколов", "Соколов ранен у разбитого пульта управления «Катюш».",
            listOf(
                DecisionOption("rescue_first", "Сперва перевязать Соколова", "Соколов выживает и передаст код", +10, 0, "sokolov_alive", "doc_artillery_code", "npc_sokolov", +25),
                DecisionOption("radio_first", "Сперва вызвать огонь батареи", "Враг отброшен, Соколов тяжело ранен", -4, +150, "sokolov_critical")
            )),
        StoryDecision("d17", 4, RegionId.FACTORY_CITY, "Склад в разрушенном городе", "Торговец просит выкупить медикаменты для госпиталя.",
            listOf(
                DecisionOption("buy_meds", "Оплатить 250 руб. для госпиталя", "+12 репутации и скидки", +12, -250, "city_hospital_helped", npcId = "npc_merchant_maria", npcRelationDelta = +20),
                DecisionOption("take_discount", "Уговорить отдать в долг", "Умеренный исход", +2, 0),
                DecisionOption("demand_free", "Потребовать бесплатно", "Охрана и жители возмущены", -14, 0, "extorted_merchant")
            )),
        StoryDecision("d18", 4, RegionId.FACTORY_CITY, "Подпись на письме из дома", "Вы находите почтовый мешок с неотправленным письмом Анне.",
            listOf(
                DecisionOption("send_letter", "Отправить с санитаром", "Жена получит весточку!", +5, 0, "sent_letter_to_anna", "letter_to_anna"),
                DecisionOption("keep_close", "Хранить в нагрудном кармане", "Воспоминание усиливает решимость", +3, 0, "kept_letter_close", "letter_to_anna")
            )),
        StoryDecision("d19", 4, RegionId.FACTORY_CITY, "Снайпер на балке", "Снайпер бросает винтовку и просит пощады.",
            listOf(
                DecisionOption("arrest", "Сдать конвою", "Честный поступок", +6, +100, "arrested_sniper"),
                DecisionOption("interrogate", "Узнать имя предателя в штабе", "Важнейшая улика!", +4, 0, "learned_traitor_hint", "doc_traitor_clue")
            )),
        StoryDecision("d20", 4, RegionId.FACTORY_CITY, "Заброшенная типография", "В подвале найдены отпечатанные списки «неблагонадёжных».",
            listOf(
                DecisionOption("hide_lists", "Спрятать списки и передать Ивану", "Укрепляет путь к секретной концовке", +8, 0, "gave_lists_to_ivan", "doc_secret_order_3", "npc_ivan", +15),
                DecisionOption("burn_lists", "Сжечь бумаги", "Меньше опасности сейчас", +2, 0, "burned_lists")
            )),

        // Ch 5 (5 decisions)
        StoryDecision("d21", 5, RegionId.MILITARY_BASE, "Генератор связи", "Как поступить с немецким радиоузлом?",
            listOf(
                DecisionOption("intercept", "Сперва перехватить шифрограммы", "Открывает доступ к архиву!", +6, 0, "intercepted_radio_secret", "doc_secret_order_4"),
                DecisionOption("blow_up", "Немедленно подорвать гранатой", "Чистое выполнение приказа", +4, +200, "blew_generator_fast")
            )),
        StoryDecision("d22", 5, RegionId.MILITARY_BASE, "Двойной агент", "Задержанный офицер утверждает, что передаёт данные Москве.",
            listOf(
                DecisionOption("trust", "Сохранить его записи и отпустить", "Получен доступ к Скрытому помещению!", +5, 0, "trusted_agent", "doc_vault_key"),
                DecisionOption("detain", "Задержать и передать штабу", "+300 руб., тайна остаётся закрытой", +1, +300, "detained_agent")
            )),
        StoryDecision("d23", 5, RegionId.MILITARY_BASE, "Вход в подвал штаба", "За решёткой виден запертый сейф с папкой «ЧЁРНЫЙ ЛИСТ».",
            listOf(
                DecisionOption("open_vault", "Забрать папку в вещмешок", "Ключевое доказательство!", +6, 0, "has_black_list", "doc_secret_order_5"),
                DecisionOption("leave_vault", "Не рисковать, идти к выходу", "Безопасный путь", -2, 0)
            )),
        StoryDecision("d24", 5, RegionId.MILITARY_BASE, "Встреча с Иваном", "Иван просит разрешения прикрыть ваш отход.",
            listOf(
                DecisionOption("entrust_docs", "Передать Ивану копии всех документов", "Если Алексей погибнет, Иван продолжит!", +10, 0, "ivan_has_copies", npcId = "npc_ivan", npcRelationDelta = +25),
                DecisionOption("keep_all", "Оставить всё при себе", "Рискованно для доказательств", 0, 0)
            )),
        StoryDecision("d25", 5, RegionId.MILITARY_BASE, "Схватка с караулом", "Охрана штаба блокирует двор.",
            listOf(
                DecisionOption("negotiate", "Обмануть паролем из шифрограммы", "Мирный проход, +репутация", +8, +150, "used_base_password"),
                DecisionOption("assault", "Прорваться боем", "Шум и потери патронов", -2, 0)
            )),

        // Ch 6 (5 decisions — directly shape the 3 main endings!)
        StoryDecision("d26", 6, RegionId.NEMAN_BRIDGE, "Секретный приказ перед мостом", "Перед финальной атакой вы понимаете, что кто-то навёл врага на переправу.",
            listOf(
                DecisionOption("expose", "Огласить правду и сохранить доказательства", "Путь к секретной концовке", +10, 0, "exposed_secret_order", "doc_final_evidence"),
                DecisionOption("focus_defense", "Сосредоточиться на обороне моста", "Путь к спасению переправы", +6, 0, "focused_bridge_defense"),
                DecisionOption("reckless_rush", "Броситься в одиночный рывок", "Высокий риск снайперского выстрела!", -4, 0, "reckless_bridge_rush")
            )),
        StoryDecision("d27", 6, RegionId.NEMAN_BRIDGE, "Приказ на отход", "Капитан Орлов зовёт отойти под прикрытие Т-34.",
            listOf(
                DecisionOption("stay_with_t34", "Держаться рядом с танком Т-34", "Максимум шансов выжить (Хорошая концовка)", +8, 0, "stayed_with_t34"),
                DecisionOption("cover_friends", "Остаться на баррикаде прикрывать передачу улик", "Секретный исход вероятен", +10, 0, "covered_evidence_transfer"),
                DecisionOption("solo_stand", "Остаться в одиночку без укрытия", "Риск «Последнего выстрела»", +2, 0, "solo_open_bridge")
            )),
        StoryDecision("d28", 6, RegionId.NEMAN_BRIDGE, "Судьба трофейного золота", "У подбитой штабной машины найден саквояж с купюрами.",
            listOf(
                DecisionOption("donate_regiment", "Передать в фонд восстановления", "+15 репутации", +15, 0, "donated_bridge_fund"),
                DecisionOption("split_half", "Взять часть на нужды отряда", "+600 руб.", +2, +600),
                DecisionOption("take_all", "Забрать всё себе", "+1500 руб., -15 репутации", -15, +1500)
            )),
        StoryDecision("d29", 6, RegionId.NEMAN_BRIDGE, "Завещание Ивану", "Перед последним рывком вы пишете короткую записку Ивану.",
            listOf(
                DecisionOption("leave_legacy", "Завещать оружие, вещи и память", "Подготовлено наследие для Ивана", +8, 0, "wrote_will_to_ivan", "letter_will_ivan"),
                DecisionOption("write_anna", "Написать только слова любви Анне", "Глубокий личный выбор", +6, 0, "wrote_last_letter_anna", "letter_last_anna")
            )),
        StoryDecision("d30", 6, RegionId.NEMAN_BRIDGE, "Финальный выбор у переправы", "Снайперский отблеск на той стороне реки. Момент истины.",
            listOf(
                DecisionOption("survive_good", "Занять укрытие и дождаться корпуса (Наследие)", "Ведёт к хорошей концовке", +10, 0, "final_good_choice"),
                DecisionOption("deliver_truth", "Передать чемодан с доказательствами курьеру", "Ведёт к секретной концовке", +10, 0, "final_secret_choice"),
                DecisionOption("draw_fire", "Отвлечь снайпера на себя ради отряда", "Ведёт к плохой концовке «Последний выстрел»", +12, 0, "final_bad_choice")
            ))
    )

    fun getDecisionsForChapter(chapter: Int): List<StoryDecision> =
        decisions.filter { it.chapter == chapter }

    fun getDecisionsForRegion(region: RegionId): List<StoryDecision> =
        decisions.filter { it.region == region }
}
