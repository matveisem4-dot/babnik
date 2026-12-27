package com.example.lastfront.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.lastfront.game.core.AppScreen
import com.example.lastfront.game.core.GameUiSnapshot
import com.example.lastfront.game.core.ItemCategory
import com.example.lastfront.game.core.RegionId
import com.example.lastfront.game.economy.ItemCatalog
import com.example.lastfront.game.economy.PlayerInventory
import com.example.lastfront.game.missions.MissionRegistry
import com.example.lastfront.game.save.MAX_TOTAL_SAVES
import com.example.lastfront.game.story.DecisionOption
import com.example.lastfront.game.story.DecisionRegistry
import com.example.lastfront.game.story.DialogueReply
import com.example.lastfront.game.story.NpcConversationState
import com.example.lastfront.game.story.StoryDecision
import com.example.lastfront.game.world.WorldContentRegistry
import com.example.ui.theme.FrontAmber
import com.example.ui.theme.FrontBorder
import com.example.ui.theme.FrontCrimson
import com.example.ui.theme.FrontEmber
import com.example.ui.theme.FrontGold
import com.example.ui.theme.FrontMutedText
import com.example.ui.theme.FrontOlive
import com.example.ui.theme.FrontParchment
import com.example.ui.theme.FrontSteelBlue
import com.example.ui.theme.FrontSurface
import com.example.ui.theme.FrontSurfaceElevated
import com.example.ui.theme.FrontVoid
import kotlin.math.roundToInt

@Composable
fun PauseMenuOverlay(
    ui: GameUiSnapshot,
    onResume: () -> Unit,
    onSave: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onTriggerEndingPreview: () -> Unit
) {
    val pauseOutlineColors = ButtonDefaults.outlinedButtonColors(contentColor = FrontParchment)
    val pauseOutlineBorder = BorderStroke(1.dp, FrontBorder)
    val timeText = "%02d:%02d".format(ui.timeHours.toInt() % 24, ((ui.timeHours % 1f) * 60f).toInt())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.88f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .background(FrontSurface, RoundedCornerShape(14.dp))
                .border(1.dp, FrontAmber.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("ПАУЗА", color = FrontAmber, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
            Box(modifier = Modifier.width(64.dp).height(1.dp).background(FrontAmber.copy(alpha = 0.6f)))
            Text(
                "Слот ${ui.activeSlot} • ${ui.activeCharacter.displayName} • ${ui.totalSavesUsed}/$MAX_TOTAL_SAVES",
                color = FrontMutedText,
                fontSize = 11.sp
            )
            Text(
                "${ui.currentRegion.displayName} • $timeText • ${ui.weather.displayName}",
                color = FrontParchment.copy(alpha = 0.82f),
                fontSize = 11.sp,
                maxLines = 1
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("pause_resume_button")
                ) {
                    Text("Продолжить", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                }
                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(containerColor = FrontVoid.copy(alpha = 0.85f), contentColor = FrontAmber),
                    border = BorderStroke(1.dp, FrontAmber.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("pause_save_button")
                ) {
                    Text("Сохранить", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onNavigate(AppScreen.LOAD_GAME) }, colors = pauseOutlineColors, border = pauseOutlineBorder, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_load_button")) { Text("Загрузить", fontSize = 12.sp, maxLines = 1) }
                OutlinedButton(onClick = { onNavigate(AppScreen.INVENTORY) }, colors = pauseOutlineColors, border = pauseOutlineBorder, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_inventory_button")) { Text("Инвентарь", fontSize = 12.sp, maxLines = 1) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onNavigate(AppScreen.MAP) }, colors = pauseOutlineColors, border = pauseOutlineBorder, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_map_button")) { Text("Карта", fontSize = 12.sp, maxLines = 1) }
                OutlinedButton(onClick = { onNavigate(AppScreen.JOURNAL) }, colors = pauseOutlineColors, border = pauseOutlineBorder, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_journal_button")) { Text("Задания", fontSize = 12.sp, maxLines = 1) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onNavigate(AppScreen.SETTINGS) }, colors = pauseOutlineColors, border = pauseOutlineBorder, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_settings_button")) { Text("Настройки", fontSize = 12.sp, maxLines = 1) }
                OutlinedButton(onClick = { onNavigate(AppScreen.CONTROLS) }, colors = pauseOutlineColors, border = pauseOutlineBorder, modifier = Modifier.weight(1f).height(48.dp).testTag("pause_controls_button")) { Text("Управление", fontSize = 12.sp, maxLines = 1) }
            }
            OutlinedButton(
                onClick = { onNavigate(AppScreen.MAIN_MENU) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = FrontMutedText),
                border = pauseOutlineBorder,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_main_menu_button")
            ) {
                Text("В главное меню", fontSize = 12.sp, maxLines = 1)
            }
            if (ui.activeCharacter.name == "ALEXEY" && ui.currentChapter >= 8) {
                Button(onClick = onTriggerEndingPreview, colors = ButtonDefaults.buttonColors(containerColor = FrontCrimson, contentColor = FrontParchment), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("Перейти к финальному выбору", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InventoryScreen(
    ui: GameUiSnapshot,
    inventory: PlayerInventory,
    onUseItem: (String) -> Unit,
    onSellItem: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCat by remember { mutableStateOf<ItemCategory?>(null) }
    val entries = inventory.getEntries().mapNotNull { entry ->
        val def = ItemCatalog.get(entry.itemId) ?: return@mapNotNull null
        if (selectedCat == null || def.category == selectedCat) def to entry.quantity else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        ScreenHeader("ИНВЕНТАРЬ (${inventory.usedSlots()}/${inventory.maxSlots})", "Баланс: ${ui.moneyRubles} ₽ • Герой: ${ui.activeCharacter.displayName}", onBack)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChipButton("Все", selectedCat == null) { selectedCat = null }
            listOf(ItemCategory.WEAPON, ItemCategory.AMMO, ItemCategory.MEDKIT, ItemCategory.LOOT, ItemCategory.DOCUMENT, ItemCategory.KEY, ItemCategory.UNIQUE).forEach { cat ->
                FilterChipButton(cat.displayName, selectedCat == cat) { selectedCat = cat }
            }
        }
        if (entries.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("В этой категории пока нет предметов", color = FrontMutedText, fontSize = 13.sp)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries, key = { it.first.id }) { (def, qty) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().background(FrontSurface, RoundedCornerShape(10.dp)).border(1.dp, FrontBorder, RoundedCornerShape(10.dp)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("${def.name} ×$qty", color = FrontParchment, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${def.category.displayName} • ${def.description}", color = FrontMutedText, fontSize = 11.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (def.healAmount > 0f) {
                                Button(
                                    onClick = { onUseItem(def.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text("Применить", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            }
                            if (!def.isUnique && def.sellPrice > 0) {
                                OutlinedButton(
                                    onClick = { onSellItem(def.id) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FrontParchment),
                                    border = BorderStroke(1.dp, FrontBorder),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text("Продать", fontSize = 11.sp) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MapScreen(
    ui: GameUiSnapshot,
    onTravel: (RegionId) -> Unit,
    onNavigate: (AppScreen) -> Unit = {},
    onQuickSave: () -> Unit = {},
    onBack: () -> Unit
) {
    var selectedRegion by remember { mutableStateOf<RegionId?>(null) }
    var showRegionList by remember { mutableStateOf(false) }
    var showCharacterSheet by remember { mutableStateOf(false) }

    val totalRegions = RegionId.values().size
    val exploredPct = ((ui.discoveredRegions.size * 100f) / totalRegions.coerceAtLeast(1)).roundToInt().coerceIn(0, 100)
    val activeSideQuestRegions = remember(ui.activeCharacter, ui.completedSideQuests) {
        MissionRegistry.sideQuests
            .filter { it.character == ui.activeCharacter && !ui.completedSideQuests.contains(it.id) }
            .map { it.region }
            .toSet()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1110))
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val hitSizePx = with(density) { 48.dp.toPx() }

        // 1. Fullscreen World Map Artwork matching the user's tactical map 1:1
        Image(
            painter = painterResource(id = R.drawable.world_map_last_front),
            contentDescription = "Тактическая карта мира 15 на 12 км",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Seamless Interactive Hotspots on all 19 painted landmarks (hollow reticles preserve the map art!)
        for (region in RegionId.values()) {
            val isHere = ui.currentRegion == region
            val isSelected = selectedRegion == region
            val isStoryTarget = ui.activeMission.region == region
            val isSideTarget = activeSideQuestRegions.contains(region)

            val px = (widthPx * region.mapX - hitSizePx * 0.5f).roundToInt()
            val py = (heightPx * region.mapZ - hitSizePx * 0.5f).roundToInt()

            Box(
                modifier = Modifier
                    .offset { IntOffset(px, py) }
                    .size(48.dp)
                    .clickable {
                        showRegionList = false
                        showCharacterSheet = false
                        selectedRegion = if (selectedRegion == region) null else region
                    }
                    .testTag("map_pin_${region.id}"),
                contentAlignment = Alignment.Center
            ) {
                if (isHere) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .border(2.2.dp, Color.White, CircleShape)
                            .padding(2.dp)
                            .border(1.5.dp, FrontAmber, CircleShape)
                    )
                    Text(
                        text = "ВЫ",
                        color = FrontVoid,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .background(FrontAmber, RoundedCornerShape(3.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                } else if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .border(2.5.dp, FrontAmber, CircleShape)
                    )
                } else if (isStoryTarget) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .border(1.8.dp, FrontGold.copy(alpha = 0.92f), CircleShape)
                    )
                } else if (isSideTarget) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .border(1.2.dp, Color(0xFFD6DDD8).copy(alpha = 0.65f), CircleShape)
                    )
                }
            }
        }

        // 3. Aligned Seamless Left Menu Buttons matching the artwork menu rows (x: 0..0.155, y: 0.088..0.388)
        val menuW = maxWidth * 0.158f
        val menuTop = maxHeight * 0.088f
        val menuRowH = maxHeight * 0.050f
        val menuActions = listOf<Pair<String, () -> Unit>>(
            "Карта" to {
                showRegionList = false
                showCharacterSheet = false
            },
            "Задания" to { onNavigate(AppScreen.JOURNAL) },
            "Инвентарь" to { onNavigate(AppScreen.INVENTORY) },
            "Персонаж" to {
                showRegionList = false
                showCharacterSheet = !showCharacterSheet
            },
            "Журнал" to { onNavigate(AppScreen.JOURNAL) },
            "Настройки" to { onNavigate(AppScreen.SETTINGS) }
        )
        menuActions.forEachIndexed { idx, (label, action) ->
            val centerY = menuTop + menuRowH * (idx + 0.5f)
            val touchH = maxOf(menuRowH, 26.dp)
            Box(
                modifier = Modifier
                    .offset(x = 0.dp, y = (centerY - touchH * 0.5f).coerceAtLeast(0.dp))
                    .width(menuW)
                    .height(touchH)
                    .clickable(onClick = action)
                    .testTag("map_sidebar_${label.lowercase()}")
            )
        }

        // 4. Compact Top-Bar Controls tucked cleanly into the open dark header gap
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 2.dp, start = 96.dp, end = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable {
                        showCharacterSheet = false
                        showRegionList = !showRegionList
                    }
                    .testTag("map_toggle_list_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xDC141816), RoundedCornerShape(4.dp))
                        .border(1.dp, Color(0xFF5D6560), RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        if (showRegionList) "На карту" else "Локации ($totalRegions)",
                        color = FrontParchment,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onBack)
                    .testTag("map_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xDC141816), RoundedCornerShape(4.dp))
                        .border(1.dp, Color(0xFF7D241C), RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "В игру ✕",
                        color = FrontParchment,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 5. Live Bottom-Right Region & Explored Card matching the artwork card geometry 1:1
        val cardW = maxWidth * 0.172f
        val cardH = maxHeight * 0.104f
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = maxWidth * 0.009f, bottom = maxHeight * 0.014f)
                .widthIn(min = 148.dp, max = maxOf(cardW, 176.dp))
                .heightIn(min = cardH)
                .background(Color(0xF0121614), RoundedCornerShape(3.dp))
                .border(1.dp, Color(0xFF5D6560), RoundedCornerShape(3.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Регион: ${ui.currentRegion.displayName}",
                color = FrontParchment,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Исследовано: $exploredPct%",
                color = Color(0xFFC5CCC7),
                fontSize = 10.sp,
                maxLines = 1
            )
            LinearProgressIndicator(
                progress = { exploredPct / 100f },
                color = Color(0xFFDDE3DE),
                trackColor = Color(0xFF313734),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
        }

        // 6. Floating Selected Landmark Card (centered between Legend and Region Box, ONLY visible after tapping a pin)
        selectedRegion?.let { region ->
            val discovered = ui.discoveredRegions.contains(region.id)
            val hidden = region.isSecret && !discovered
            val isHere = region == ui.currentRegion
            val badges = buildList {
                if (region == ui.activeMission.region) add("Сюжет !")
                if (region.isCity) add("Город")
                if (region.hasShop) add("Магазин")
                if (region.hasMedpunkt) add("Медпункт")
                if (region.hasSafehouse) add("Убежище")
                if (region.isMilitary) add("Военный объект")
                if (region.isSecret) add("Секрет")
            }.joinToString(" • ")

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp, start = 150.dp, end = 160.dp)
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .background(Color(0xF0121614), RoundedCornerShape(6.dp))
                    .border(1.dp, FrontAmber.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = if (hidden) "??? — Секретная локация" else "${region.displayName} (${region.kmX}×${region.kmY} км)",
                        color = FrontAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hidden) "Отправляйтесь, чтобы открыть точку." else if (badges.isNotEmpty()) badges else region.subtitle,
                        color = FrontParchment.copy(alpha = 0.88f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isHere && region.hasSafehouse) {
                        OutlinedButton(
                            onClick = onQuickSave,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FrontAmber),
                            border = BorderStroke(1.dp, FrontAmber.copy(alpha = 0.65f)),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Сохранить", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { onTravel(region) },
                        colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("map_travel_button")
                    ) {
                        Text(if (isHere) "Остаться" else "Отправиться", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // 7. Optional Overlay: Character Status Card (when clicking "Персонаж" in left menu)
        if (showCharacterSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable { showCharacterSheet = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth(0.8f)
                        .background(Color(0xF5141816), RoundedCornerShape(8.dp))
                        .border(1.2.dp, FrontAmber.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                        .clickable(enabled = false) {}
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(ui.activeCharacter.displayName.uppercase(), color = FrontAmber, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text("${ui.activeCharacter.shortTitle} • Глава ${ui.currentChapter}", color = Color(0xFFC5CCC7), fontSize = 12.sp)
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF424A45)))
                    Text("Здоровье: ${ui.health.roundToInt()} / ${ui.maxHealth.roundToInt()}", color = FrontParchment, fontSize = 12.sp)
                    Text("Деньги: ${ui.moneyRubles} ₽ • Репутация: ${ui.reputation}/100", color = FrontParchment, fontSize = 12.sp)
                    Text("Открыто локаций: ${ui.discoveredRegions.size}/$totalRegions ($exploredPct%)", color = FrontParchment, fontSize = 12.sp)
                    Text("Секретов: ${ui.foundSecrets.size}/${WorldContentRegistry.secrets.size} • Документов: ${ui.foundDocuments.size}", color = FrontParchment, fontSize = 12.sp)
                    Text("Способность «${ui.activeCharacter.abilityName}»: ${ui.activeCharacter.abilityDescription}", color = FrontAmber.copy(alpha = 0.9f), fontSize = 11.sp)
                    Button(
                        onClick = { showCharacterSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                        modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                    ) {
                        Text("Закрыть", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // 8. Optional Overlay: All 19 Regions Quick-Travel List (when clicking "Локации (19)")
        if (showRegionList) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable { showRegionList = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .fillMaxHeight(0.82f)
                        .background(Color(0xF5121614), RoundedCornerShape(8.dp))
                        .border(1.2.dp, FrontAmber.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                        .clickable(enabled = false) {}
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ЛОКАЦИИ КАРТЫ 15×12 КМ ($totalRegions)", color = FrontAmber, fontSize = 14.sp, fontWeight = FontWeight.Black)
                        OutlinedButton(
                            onClick = { showRegionList = false },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FrontParchment),
                            border = BorderStroke(1.dp, Color(0xFF5D6560)),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("К карте", fontSize = 11.sp)
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(RegionId.values().toList(), key = { it.id }) { region ->
                            val discovered = ui.discoveredRegions.contains(region.id)
                            val hidden = region.isSecret && !discovered
                            val isHere = ui.currentRegion == region
                            val isMission = ui.activeMission.region == region
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF1A1F1C), RoundedCornerShape(6.dp))
                                    .border(
                                        1.dp,
                                        if (isHere) FrontAmber else if (isMission) FrontGold else Color(0xFF424A45),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable {
                                        selectedRegion = region
                                        showRegionList = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = buildString {
                                            if (isMission) append("[!] ")
                                            append(if (hidden) "??? — Секретная локация" else region.displayName)
                                        },
                                        color = if (isHere) FrontAmber else FrontParchment,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = if (hidden) "Исследуйте мир, чтобы открыть" else "${region.kmX}×${region.kmY} км • ${region.subtitle}",
                                        color = FrontMutedText,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { onTravel(region) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(if (isHere) "Здесь" else "Перейти", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JournalScreen(
    ui: GameUiSnapshot,
    onCompleteSideQuest: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onBack: () -> Unit
) {
    val allChapters = MissionRegistry.getMissionsForCharacter(ui.activeCharacter)
    val sideQuests = MissionRegistry.sideQuests.filter { it.character == ui.activeCharacter }
    val docs = WorldContentRegistry.documents.filter { ui.foundDocuments.contains(it.id) || ui.foundLetters.contains(it.id) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        ScreenHeader("ЖУРНАЛ ЗАДАНИЙ И ГЛАВ", "Главы: ${allChapters.size} • Решений: ${ui.decisionsMade.size}/${DecisionRegistry.decisions.size}", onBack)
        LazyColumn(modifier = Modifier.weight(1f).padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Column(modifier = Modifier.fillMaxWidth().background(FrontSurface, RoundedCornerShape(10.dp)).border(1.dp, FrontAmber, RoundedCornerShape(10.dp)).padding(12.dp)) {
                    Text("АКТИВНАЯ МИССИЯ: ${ui.activeMission.title}", color = FrontAmber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(ui.activeMission.briefingText, color = FrontParchment, fontSize = 12.sp)
                }
            }
            item {
                Text(
                    "СЮЖЕТНЫЕ ГЛАВЫ (${allChapters.size})",
                    color = FrontAmber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(allChapters, key = { it.id }) { ch ->
                val isCurrent = ch.chapterNumber == ui.currentChapter
                val isCompleted = ui.completedMissions.contains(ch.id)
                val statusLabel = when {
                    isCurrent -> "АКТИВНА"
                    isCompleted -> "ПРОЙДЕНО"
                    else -> "ДОСТУПНА"
                }
                val statusColor = when {
                    isCurrent -> FrontAmber
                    isCompleted -> FrontGold
                    else -> FrontParchment
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isCurrent) FrontSurface else FrontVoid.copy(alpha = 0.72f), RoundedCornerShape(10.dp))
                        .border(1.dp, if (isCurrent) FrontAmber else FrontBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            "${ch.title}  •  $statusLabel",
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text("${ch.locationName} • +${ch.rewardRubles} ₽", color = FrontMutedText, fontSize = 11.sp)
                    }
                    Button(
                        onClick = { onSelectChapter(ch.chapterNumber) },
                        enabled = !isCurrent,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FrontAmber,
                            contentColor = FrontVoid,
                            disabledContainerColor = FrontVoid.copy(alpha = 0.6f),
                            disabledContentColor = FrontAmber
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chapter_select_button_${ch.chapterNumber}")
                    ) {
                        Text(if (isCurrent) "Здесь" else "Играть", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (sideQuests.isNotEmpty()) {
                item {
                    Text(
                        "ПОБОЧНЫЕ ЗАДАНИЯ",
                        color = FrontAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            items(sideQuests, key = { it.id }) { sq ->
                val done = ui.completedSideQuests.contains(sq.id)
                Row(
                    modifier = Modifier.fillMaxWidth().background(FrontSurface, RoundedCornerShape(10.dp)).border(1.dp, FrontBorder, RoundedCornerShape(10.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sq.title, color = FrontParchment, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${sq.description} (+${sq.rewardRubles} ₽)", color = FrontMutedText, fontSize = 11.sp)
                    }
                    Button(
                        onClick = { onCompleteSideQuest(sq.id) },
                        enabled = !done,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FrontAmber,
                            contentColor = FrontVoid,
                            disabledContainerColor = FrontVoid.copy(alpha = 0.6f),
                            disabledContentColor = FrontMutedText
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(if (done) "Готово" else "Выполнить", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (docs.isNotEmpty()) {
                item { Text("НАЙДЕННЫЕ ДОКУМЕНТЫ И ПИСЬМА", color = FrontAmber, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp)) }
                items(docs, key = { it.id }) { d ->
                    Column(modifier = Modifier.fillMaxWidth().background(FrontSurface, RoundedCornerShape(8.dp)).padding(10.dp)) {
                        Text(d.title, color = FrontParchment, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(d.summary, color = FrontMutedText, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ShopScreen(
    ui: GameUiSnapshot,
    inventory: PlayerInventory,
    onBuy: (String) -> Unit,
    onSell: (String) -> Unit,
    onBack: () -> Unit
) {
    val shop = ui.activeShop ?: return
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        ScreenHeader("${shop.name} (${shop.ownerName})", "Баланс: ${ui.moneyRubles} ₽ • Репутация: ${ui.reputation}", onBack)
        Spacer(Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(shop.stockItemIds) { itemId ->
                val def = ItemCatalog.get(itemId) ?: return@items
                val buyPrice = inventory.computeBuyPrice(def, ui.reputation, ui.activeCharacter)
                val owned = inventory.getQuantity(itemId)
                Row(
                    modifier = Modifier.fillMaxWidth().background(FrontSurface, RoundedCornerShape(10.dp)).border(1.dp, FrontBorder, RoundedCornerShape(10.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${def.name} (в инв.: $owned)", color = FrontParchment, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(def.description, color = FrontMutedText, fontSize = 11.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (owned > 0 && !def.isUnique && def.sellPrice > 0) {
                            OutlinedButton(
                                onClick = { onSell(itemId) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = FrontParchment),
                                border = BorderStroke(1.dp, FrontBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Продать", fontSize = 11.sp)
                            }
                        }
                        Button(
                            onClick = { onBuy(itemId) },
                            colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("$buyPrice ₽", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
            val sellableLoot = inventory.getEntries().mapNotNull { entry ->
                val def = ItemCatalog.get(entry.itemId) ?: return@mapNotNull null
                if (entry.quantity > 0 && !def.isUnique && def.sellPrice > 0 && !shop.stockItemIds.contains(def.id)) {
                    def to entry.quantity
                } else null
            }
            if (sellableLoot.isNotEmpty()) {
                item {
                    Text(
                        "ПРОДАТЬ ШКУРЫ И ТРОФЕИ",
                        color = FrontAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(sellableLoot, key = { "sell_${it.first.id}" }) { (def, qty) ->
                    val sellPrice = inventory.computeSellPrice(def, ui.reputation)
                    Row(
                        modifier = Modifier.fillMaxWidth().background(FrontSurface, RoundedCornerShape(10.dp)).border(1.dp, FrontBorder, RoundedCornerShape(10.dp)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("${def.name} ×$qty", color = FrontParchment, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${def.category.displayName} • ${def.description}", color = FrontMutedText, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { onSell(def.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Продать +$sellPrice ₽", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoryDecisionModal(
    decision: StoryDecision,
    onChoose: (StoryDecision, DecisionOption) -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        containerColor = FrontSurface,
        titleContentColor = FrontAmber,
        textContentColor = FrontParchment,
        title = { Text(decision.title, color = FrontAmber, fontWeight = FontWeight.Black) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(decision.prompt, color = FrontParchment, fontSize = 13.sp)
                decision.options.forEach { opt ->
                    Button(
                        onClick = { onChoose(decision, opt) },
                        colors = ButtonDefaults.buttonColors(containerColor = FrontVoid.copy(alpha = 0.85f), contentColor = FrontParchment),
                        border = BorderStroke(1.dp, FrontAmber.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text(opt.label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FrontAmber)
                            Text(opt.consequenceSummary, fontSize = 11.sp, color = FrontMutedText)
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun NpcConversationModal(
    conversation: NpcConversationState,
    onChooseReply: (DialogueReply) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.62f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .background(FrontSurface.copy(alpha = 0.96f), RoundedCornerShape(14.dp))
                .border(1.5.dp, FrontAmber.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        conversation.speakerName,
                        color = FrontAmber,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "${conversation.roleTitle} • ${conversation.personality}",
                        color = FrontMutedText,
                        fontSize = 11.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        conversation.moodTag,
                        color = FrontParchment,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (conversation.relationship / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.width(88.dp).height(5.dp),
                        color = FrontAmber,
                        trackColor = FrontBorder
                    )
                }
            }

            if (!conversation.isFollowUp) {
                Text(
                    conversation.weatherNote,
                    color = FrontMutedText,
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FrontVoid.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .border(1.dp, FrontBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Text(
                    "«${conversation.currentText}»",
                    color = FrontParchment,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }

            if (conversation.replies.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    conversation.replies.forEachIndexed { idx, reply ->
                        Button(
                            onClick = { onChooseReply(reply) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (reply.opensShopId != null) FrontAmber else FrontVoid.copy(alpha = 0.85f),
                                contentColor = if (reply.opensShopId != null) FrontVoid else FrontParchment
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (reply.opensShopId != null) FrontAmber else FrontBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("npc_reply_${reply.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${idx + 1}. ${reply.label}",
                                    fontSize = 12.sp,
                                    fontWeight = if (reply.opensShopId != null) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FrontAmber),
                    border = BorderStroke(1.dp, FrontAmber.copy(alpha = 0.6f)),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("npc_dialogue_close")
                ) {
                    Text(if (conversation.isFollowUp) "Закончить разговор" else "Уйти", color = FrontAmber, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun EndingTransitionScreen(
    ui: GameUiSnapshot,
    onProceed: () -> Unit,
    onReturnToMenu: () -> Unit
) {
    val ending = ui.pendingEnding ?: return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.96f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .background(FrontSurface, RoundedCornerShape(16.dp))
                .border(2.dp, FrontAmber, RoundedCornerShape(16.dp))
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(ending.subtitle.uppercase(), color = FrontAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text("«${ending.title}»", color = FrontParchment, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text(
                when (ending) {
                    com.example.lastfront.game.core.CampaignEnding.BAD_LAST_SHOT ->
                        "Алексей погибает от вражеского снайпера. Продолжите историю за его жену Анну Морозову (3000 ₽, личный пистолет ТТ-33, свой инвентарь)."
                    com.example.lastfront.game.core.CampaignEnding.SECRET_TRUTH ->
                        "Алексей успевает сохранить доказательства и гибнет. Продолжите игру за Ивана Иванова — он получает ВСЁ имущество и документы Алексея для расследования."
                    com.example.lastfront.game.core.CampaignEnding.GOOD_LEGACY ->
                        "Алексей возвращается домой, проживает долгую жизнь и умирает от старости. Продолжите игру за Ивана Иванова — он принимает наследие Алексея."
                },
                color = FrontMutedText,
                fontSize = 13.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onReturnToMenu,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FrontParchment),
                    border = BorderStroke(1.dp, FrontBorder),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("В меню")
                }
                Button(
                    onClick = onProceed,
                    colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("ending_proceed_button")
                ) {
                    Text("ПРОДОЛЖИТЬ ЗА: ${ending.nextCharacter.displayName.uppercase()}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
