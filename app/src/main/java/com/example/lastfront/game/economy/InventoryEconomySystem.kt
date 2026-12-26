package com.example.lastfront.game.economy

import com.example.lastfront.game.combat.WeaponType
import com.example.lastfront.game.core.ItemCategory
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.save.InventoryEntryData

data class ItemDefinition(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val description: String,
    val basePrice: Int,
    val sellPrice: Int,
    val maxStack: Int = 20,
    val grantsWeapon: WeaponType? = null,
    val ammoType: WeaponType? = null,
    val ammoAmount: Int = 0,
    val healAmount: Float = 0f,
    val grenadeAmount: Int = 0,
    val isUnique: Boolean = false
)

data class ShopConfig(
    val id: String,
    val name: String,
    val ownerName: String,
    val description: String,
    val stockItemIds: List<String>
)

object ItemCatalog {
    val items: List<ItemDefinition> = listOf(
        // Weapons
        ItemDefinition("wpn_tt33", "Пистолет ТТ-33", ItemCategory.WEAPON, "Надёжный личный пистолет 7.62 мм.", 600, 300, 1, grantsWeapon = WeaponType.TT33),
        ItemDefinition("wpn_ppsh41", "Автомат ППШ-41", ItemCategory.WEAPON, "Легендарный пистолет-пулемёт с дисковым магазином на 71 патрон.", 1200, 650, 1, grantsWeapon = WeaponType.PPSH41),
        ItemDefinition("wpn_mosin", "Винтовка Мосина", ItemCategory.WEAPON, "Дальнобойная винтовка с высоким уроном.", 950, 500, 1, grantsWeapon = WeaponType.MOSIN),
        ItemDefinition("wpn_mp40", "Трофейный МП-40", ItemCategory.WEAPON, "Немецкий пистолет-пулемёт, точный в очередях.", 1100, 600, 1, grantsWeapon = WeaponType.MP40),

        // Ammo
        ItemDefinition("ammo_tt_ppsh", "Патроны 7.62×25 мм (35 шт.)", ItemCategory.AMMO, "Подходят к ППШ-41 и ТТ-33.", 120, 60, 15, ammoType = WeaponType.PPSH41, ammoAmount = 35),
        ItemDefinition("ammo_pistol", "Патроны ТТ-33 (16 шт.)", ItemCategory.AMMO, "Боезапас для личного пистолета.", 90, 45, 20, ammoType = WeaponType.TT33, ammoAmount = 16),
        ItemDefinition("ammo_mosin", "Патроны 7.62×54 R (10 шт.)", ItemCategory.AMMO, "Обоймы для винтовки Мосина.", 140, 70, 15, ammoType = WeaponType.MOSIN, ammoAmount = 10),
        ItemDefinition("ammo_mp40", "Патроны 9×19 мм (32 шт.)", ItemCategory.AMMO, "Коробка для трофейного МП-40.", 130, 65, 15, ammoType = WeaponType.MP40, ammoAmount = 32),
        ItemDefinition("ammo_grenade_f1", "Граната Ф-1", ItemCategory.AMMO, "Эффективна против групп пехоты и бронетехники.", 220, 110, 8, grenadeAmount = 1),

        // Medkits
        ItemDefinition("medkit_bandages", "Индивидуальный пакет", ItemCategory.MEDKIT, "Восстанавливает 40 здоровья.", 110, 55, 12, healAmount = 40f),
        ItemDefinition("medkit_army", "Военная аптечка", ItemCategory.MEDKIT, "Восстанавливает 85 здоровья.", 240, 120, 6, healAmount = 85f),

        // Keys / Story / Unique
        ItemDefinition("key_archive", "Ключ от архива", ItemCategory.KEY, "Открывает скрытое помещение с документами.", 0, 0, 1, isUnique = true),
        ItemDefinition("key_lonely_house", "Ключ пасечника", ItemCategory.KEY, "Ключ от дома без хозяина.", 0, 0, 1, isUnique = true),
        ItemDefinition("story_ration", "Солдатский паёк", ItemCategory.STORY, "Можно отдать мирным жителям ради репутации.", 80, 40, 5, healAmount = 20f),
        ItemDefinition("unique_compass", "Командирский компас", ItemCategory.UNIQUE, "Редкая довоенная реликвия с гравировкой.", 450, 260, 1, isUnique = true),
        ItemDefinition("unique_camera", "Старый фотоаппарат", ItemCategory.UNIQUE, "Плёнка с неизвестными кадрами станции.", 520, 310, 1, isUnique = true),
        ItemDefinition("unique_watch", "Карманные часы Алексея", ItemCategory.UNIQUE, "Семейная реликвия, остановившаяся на рассвете.", 0, 0, 1, isUnique = true),
        ItemDefinition("doc_bundle", "Секретные бумаги", ItemCategory.DOCUMENT, "Важные архивные записи и приказы.", 0, 0, 10, isUnique = true),
        ItemDefinition("letter_bundle", "Письма из дома", ItemCategory.LETTER, "Личные письма с фронта и от семьи.", 0, 0, 10, isUnique = true),

        // Huntable animal pelts (loot, sellable at any merchant)
        ItemDefinition("pelt_deer", "Шкура оленя", ItemCategory.LOOT, "Ценная лесная шкура. Можно выгодно продать торговцам.", 260, 220, 20),
        ItemDefinition("pelt_boar", "Шкура кабана", ItemCategory.LOOT, "Плотная шкура дикого кабана. Хорошо идёт на скупку.", 210, 180, 20),
        ItemDefinition("pelt_wolf", "Шкура волка", ItemCategory.LOOT, "Густой серый мех. Высоко ценится в городе и на заставе.", 320, 270, 20),
        ItemDefinition("pelt_hare", "Шкура зайца", ItemCategory.LOOT, "Мягкий мех для зимних рукавиц и шапок.", 110, 90, 20)
    )

    val shops: List<ShopConfig> = listOf(
        ShopConfig(
            id = "shop_village",
            name = "Лавка у околицы",
            ownerName = "Мария Петровна",
            description = "Бинты, пайки, базовые патроны и немного редких находок.",
            stockItemIds = listOf("medkit_bandages", "story_ration", "ammo_pistol", "ammo_tt_ppsh", "unique_compass")
        ),
        ShopConfig(
            id = "shop_city",
            name = "Лавка у фабрики",
            ownerName = "Виктор Захаров",
            description = "Оружие, трофейные патроны, уникальные вещи и скупка хабара.",
            stockItemIds = listOf("wpn_tt33", "wpn_mp40", "wpn_mosin", "ammo_mp40", "ammo_mosin", "medkit_army", "unique_camera")
        ),
        ShopConfig(
            id = "shop_kamensk",
            name = "Универмаг «Каменск»",
            ownerName = "Купец Артамонов",
            description = "Главный городской рынок: оружие, гранаты, аптечки и скупка шкур.",
            stockItemIds = listOf("wpn_ppsh41", "wpn_mosin", "wpn_tt33", "ammo_tt_ppsh", "ammo_mosin", "ammo_grenade_f1", "medkit_army", "medkit_bandages")
        ),
        ShopConfig(
            id = "shop_sosnovka",
            name = "Лавка в Сосновке",
            ownerName = "Тимофей Семёнович",
            description = "Лесные припасы, охотничьи патроны и сбыт шкур.",
            stockItemIds = listOf("medkit_bandages", "story_ration", "ammo_mosin", "ammo_pistol", "unique_compass")
        ),
        ShopConfig(
            id = "shop_polyanskoe",
            name = "Восточная лавка «Полянское»",
            ownerName = "Дарья Ильинична",
            description = "Провиант, перевязочные пакеты, патроны для фронта.",
            stockItemIds = listOf("medkit_bandages", "medkit_army", "ammo_tt_ppsh", "ammo_mp40", "story_ration")
        ),
        ShopConfig(
            id = "shop_quartermaster",
            name = "Военный склад «Восток»",
            ownerName = "Старшина Баранов",
            description = "Армейское снабжение: ППШ-41, гранаты Ф-1, аптечки.",
            stockItemIds = listOf("wpn_ppsh41", "ammo_tt_ppsh", "ammo_grenade_f1", "medkit_army", "medkit_bandages")
        )
    )

    private val byId = items.associateBy { it.id }

    fun get(id: String): ItemDefinition? = byId[id]
    fun getShop(id: String): ShopConfig? = shops.firstOrNull { it.id == id }
}

class PlayerInventory(val maxSlots: Int = 24) {
    private val quantities = linkedMapOf<String, Int>()
    var moneyRubles: Int = 600

    fun resetForWife() {
        quantities.clear()
        moneyRubles = 3000 // Strict rule: wife starts with 3000 rubles, 1 pistol, OWN inventory
        addItem("medkit_bandages", 2)
        addItem("ammo_pistol", 2)
        addItem("story_ration", 1)
    }

    fun resetForAlexey() {
        quantities.clear()
        moneyRubles = 600
        addItem("medkit_bandages", 2)
        addItem("medkit_army", 1)
        addItem("ammo_tt_ppsh", 2)
        addItem("ammo_mosin", 1)
        addItem("story_ration", 1)
        addItem("unique_watch", 1)
    }

    fun getEntries(): List<InventoryEntryData> =
        quantities.map { (id, qty) -> InventoryEntryData(id, qty) }

    fun getEntriesByCategory(category: ItemCategory): List<Pair<ItemDefinition, Int>> {
        return quantities.mapNotNull { (id, qty) ->
            val def = ItemCatalog.get(id) ?: return@mapNotNull null
            if (def.category == category && qty > 0) def to qty else null
        }
    }

    fun getQuantity(itemId: String): Int = quantities[itemId] ?: 0

    fun usedSlots(): Int = quantities.size

    fun canAdd(itemId: String, amount: Int = 1): Boolean {
        if (amount <= 0) return false
        val def = ItemCatalog.get(itemId) ?: return false
        val current = quantities[itemId] ?: 0
        if (current == 0 && quantities.size >= maxSlots) return false
        return current + amount <= def.maxStack
    }

    fun addItem(itemId: String, amount: Int = 1): Boolean {
        if (amount <= 0) return false
        val def = ItemCatalog.get(itemId) ?: return false
        val current = quantities[itemId] ?: 0
        if (current == 0 && quantities.size >= maxSlots) return false
        val next = (current + amount).coerceAtMost(def.maxStack)
        quantities[itemId] = next
        return true
    }

    fun removeItem(itemId: String, amount: Int = 1): Boolean {
        if (amount <= 0) return false
        val current = quantities[itemId] ?: return false
        if (current < amount) return false
        val next = current - amount
        if (next <= 0) quantities.remove(itemId) else quantities[itemId] = next
        return true
    }

    fun computeBuyPrice(def: ItemDefinition, reputation: Int, character: PlayableCharacter): Int {
        var mult = when {
            reputation >= 80 -> 0.85f
            reputation <= 25 -> 1.35f
            else -> 1.0f
        }
        if (character == PlayableCharacter.WIFE) mult *= 0.85f // Sympathy discount
        return (def.basePrice * mult).toInt().coerceAtLeast(10)
    }

    fun computeSellPrice(def: ItemDefinition, reputation: Int): Int {
        val mult = if (reputation >= 80) 1.15f else if (reputation <= 25) 0.75f else 1.0f
        return (def.sellPrice * mult).toInt().coerceAtLeast(0)
    }

    fun buyItem(itemId: String, reputation: Int, character: PlayableCharacter): Pair<Boolean, String> {
        val def = ItemCatalog.get(itemId) ?: return false to "Товар не найден"
        if (def.basePrice <= 0) return false to "Предмет не продаётся"
        val price = computeBuyPrice(def, reputation, character)
        if (moneyRubles < price) return false to "Недостаточно рублей (нужно $price ₽)"
        if (!canAdd(itemId, 1)) return false to "Инвентарь заполнен"
        moneyRubles -= price
        addItem(itemId, 1)
        return true to "Куплено: ${def.name} (−$price ₽)"
    }

    fun sellItem(itemId: String, reputation: Int): Pair<Boolean, String> {
        val def = ItemCatalog.get(itemId) ?: return false to "Предмет не найден"
        if (def.sellPrice <= 0 || def.isUnique) return false to "Этот предмет нельзя продать"
        if (getQuantity(itemId) <= 0) return false to "Нет в инвентаре"
        val price = computeSellPrice(def, reputation)
        removeItem(itemId, 1)
        moneyRubles += price
        return true to "Продано: ${def.name} (+$price ₽)"
    }

    fun replaceFromSnapshot(money: Int, entries: List<InventoryEntryData>) {
        quantities.clear()
        moneyRubles = money.coerceAtLeast(0)
        for (e in entries) {
            if (e.quantity > 0) quantities[e.itemId] = e.quantity
        }
    }

    /**
     * Deep-copies inventory so transitioning from Alexey -> Ivan never aliases mutable maps or duplicates items.
     */
    fun copySnapshotEntries(): List<InventoryEntryData> =
        quantities.map { (k, v) -> InventoryEntryData(k, v) }
}
