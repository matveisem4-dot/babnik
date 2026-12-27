package com.example.lastfront.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lastfront.game.achievements.AchievementRegistry
import com.example.lastfront.game.core.AchievementCategory
import com.example.lastfront.game.core.AchievementRarity
import com.example.lastfront.game.core.GameUiSnapshot
import com.example.lastfront.game.save.ControlScheme
import com.example.lastfront.game.save.GraphicsQuality
import com.example.lastfront.game.world.WorldContentRegistry
import com.example.ui.theme.FrontAmber
import com.example.ui.theme.FrontBorder
import com.example.ui.theme.FrontEmber
import com.example.ui.theme.FrontGold
import com.example.ui.theme.FrontMutedText
import com.example.ui.theme.FrontOlive
import com.example.ui.theme.FrontParchment
import com.example.ui.theme.FrontPlatinum
import com.example.ui.theme.FrontSteelBlue
import com.example.ui.theme.FrontSurface
import com.example.ui.theme.FrontVoid

fun rarityColor(rarity: AchievementRarity): Color = when (rarity) {
    AchievementRarity.COMMON -> Color(0xFF9EA296)
    AchievementRarity.UNCOMMON -> Color(0xFF6DA35F)
    AchievementRarity.RARE -> FrontSteelBlue
    AchievementRarity.EPIC -> Color(0xFFA767C9)
    AchievementRarity.LEGENDARY -> FrontGold
    AchievementRarity.SECRET -> FrontEmber
    AchievementRarity.PLATINUM -> FrontPlatinum
}

@Composable
fun AchievementsScreen(ui: GameUiSnapshot, onBack: () -> Unit) {
    var selectedCategory by remember { mutableStateOf<AchievementCategory?>(null) }
    val unlocked = ui.profileStats.unlockedAchievements
    val total = AchievementRegistry.all.size
    val pct = if (total == 0) 0 else (unlocked.size * 100) / total

    val filtered = AchievementRegistry.all.filter {
        selectedCategory == null || it.category == selectedCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        ScreenHeader("ДОСТИЖЕНИЯ", "Получено: ${unlocked.size} / $total ($pct%)", onBack)
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else unlocked.size.toFloat() / total },
            color = FrontAmber,
            trackColor = FrontSurface,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(6.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChipButton("Все", selectedCategory == null) { selectedCategory = null }
            AchievementCategory.values().forEach { cat ->
                FilterChipButton(cat.displayName, selectedCategory == cat) { selectedCategory = cat }
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { def ->
                val rec = unlocked[def.id]
                val isUnlocked = rec != null
                val rColor = rarityColor(def.rarity)
                // Secret achievements strictly hidden until unlocked!
                val displayTitle = if (def.isSecret && !isUnlocked) "??? — Секретное достижение" else def.title
                val displayDesc = if (def.isSecret && !isUnlocked) "Условие скрыто. Исследуйте мир и сюжет." else def.description

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isUnlocked) FrontSurface else FrontVoid.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .border(1.dp, if (isUnlocked) rColor else FrontBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(displayTitle, color = if (isUnlocked) FrontParchment else FrontMutedText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(displayDesc, color = FrontMutedText, fontSize = 12.sp)
                        Text(
                            "${def.category.displayName} • ${def.rarity.displayName}" +
                                if (rec != null) " • Получено: ${formatDate(rec.unlockedAtMs)}" else " • Закрыто",
                            color = if (isUnlocked) rColor else FrontMutedText.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                    Text(if (isUnlocked) "ОТКРЫТО" else "ЗАКРЫТО", color = if (isUnlocked) rColor else FrontBorder, fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun StatisticsScreen(ui: GameUiSnapshot, onBack: () -> Unit) {
    val p = ui.profileStats
    val totalDocs = WorldContentRegistry.documents.size
    val totalSecrets = WorldContentRegistry.secrets.size
    val rows = listOf(
        "Общее время игры" to formatPlaytime(p.totalPlaytimeSeconds),
        "Завершено миссий (профиль)" to "${p.totalMissionsCompleted}",
        "Выполнено побочных заданий" to "${p.totalSideQuestsCompleted}",
        "Найдено документов" to "${p.totalDocumentsFound.size} / $totalDocs",
        "Обнаружено секретных мест" to "${p.totalSecretsFound.size} / $totalSecrets",
        "Получено достижений" to "${p.unlockedAchievements.size} / ${AchievementRegistry.all.size}",
        "Открыто концовок" to "${p.endingsUnlocked.size} / 3",
        "Завершено кампаний" to "${p.campaignsCompleted.size}",
        "Рекорд спидрана (Алексей)" to (p.bestSpeedrunSeconds?.let { formatPlaytime(it) } ?: "Нет рекорда"),
        "Побеждено врагов (текущий слот)" to "${ui.defeatedCount}",
        "Репутация (текущий слот)" to "${ui.reputation} / 100"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        ScreenHeader("СТАТИСТИКА ПРОФИЛЯ", "Реальные показатели игровых систем", onBack)
        Spacer(Modifier.height(12.dp))
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { (k, v) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FrontSurface, RoundedCornerShape(8.dp))
                        .border(1.dp, FrontBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(k, color = FrontMutedText, fontSize = 13.sp)
                    Text(v, color = FrontAmber, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    ui: GameUiSnapshot,
    onSensitivity: (Float) -> Unit,
    onInvertY: (Boolean) -> Unit,
    onSfx: (Float) -> Unit,
    onVoice: (Float) -> Unit,
    onMusic: (Float) -> Unit,
    onGraphics: (GraphicsQuality) -> Unit,
    onAchievementNotif: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        ScreenHeader("НАСТРОЙКИ", "Графика, звук и интерфейс", onBack)
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Качество графики", color = FrontAmber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GraphicsQuality.values().forEach { q ->
                    FilterChipButton(q.displayName, ui.graphicsQuality == q) { onGraphics(q) }
                }
            }

            SettingSlider("Чувствительность камеры", ui.sensitivity, 0.3f..2.5f, formatAsMultiplier = true, onChange = onSensitivity)
            SettingSlider("Громкость эффектов", ui.sfxVolume, 0f..1f, onChange = onSfx)
            SettingSlider("Громкость диалогов и озвучки", ui.voiceVolume, 0f..1f, onChange = onVoice)
            SettingSlider("Громкость музыки", ui.musicVolume, 0f..1f, onChange = onMusic)

            val switchColors = SwitchDefaults.colors(
                checkedThumbColor = FrontVoid,
                checkedTrackColor = FrontAmber,
                uncheckedThumbColor = FrontMutedText,
                uncheckedTrackColor = FrontSurface,
                uncheckedBorderColor = FrontBorder
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Инверсия оси Y", color = FrontParchment, fontSize = 14.sp)
                Switch(checked = ui.invertY, onCheckedChange = onInvertY, colors = switchColors)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Уведомления о достижениях", color = FrontParchment, fontSize = 14.sp)
                Switch(checked = ui.profileStats.achievementNotificationsEnabled, onCheckedChange = onAchievementNotif, colors = switchColors)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "3D-модель завода: «Abandoned Factory» by ryxng_ (CC-BY-4.0)",
                color = FrontMutedText,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun ControlsScreen(
    ui: GameUiSnapshot,
    onSelectScheme: (ControlScheme) -> Unit,
    onBack: () -> Unit
) {
    val mappings = listOf(
        "Левый стик / WASD / Стрелки" to "Движение персонажа",
        "Правый стик / Мышь / Свайп" to "Обзор камеры (захват курсора на ПК)",
        "L2 / LT / ПКМ / «Прицел»" to "Прицеливание (приближение от 1-го лица)",
        "R2 / RT / ЛКМ / «Огонь»" to "Стрельба или действие",
        "Колёсико мыши / 1-4" to "Смена оружия",
        "△ / Y / R" to "Перезарядка",
        "□ / X / E" to "Взаимодействие (NPC, двери, секреты)",
        "○ / B / C / Ctrl" to "Присесть",
        "× / A / Пробел" to "Прыжок",
        "R3 / ↑ / Q" to "Активировать способность героя",
        "R1 / G / СКМ" to "Бросить гранату Ф-1",
        "L1 / Tab" to "Колесо оружия, гранат и аптечек",
        "↓ / F / V" to "Удар ближнего боя (Десятый удар)",
        "H" to "Убрать / достать оружие",
        "Select / L / Фонарь" to "Включить / выключить фонарь (для пещер и ночи)",
        "M / I / J" to "Карта / Инвентарь / Журнал",
        "Options / Esc / P" to "Меню паузы"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        ScreenHeader("УПРАВЛЕНИЕ", "При подключении геймпада или клавиатуры с мышью сенсорные кнопки скрываются", onBack)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ControlScheme.values().forEach { s ->
                FilterChipButton(s.displayName, ui.controlScheme == s) { onSelectScheme(s) }
            }
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(mappings) { (btn, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FrontSurface, RoundedCornerShape(8.dp))
                        .border(1.dp, FrontBorder.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(btn, color = FrontAmber, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(desc, color = FrontParchment, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun FilterChipButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) FrontAmber else FrontSurface,
            contentColor = if (selected) FrontVoid else FrontParchment
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.height(48.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun SettingSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    formatAsMultiplier: Boolean = false,
    onChange: (Float) -> Unit
) {
    val valueText = if (formatAsMultiplier) {
        "${"%.1f".format(value)}×"
    } else {
        "${(value * 100).toInt()}%"
    }
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = FrontParchment, fontSize = 13.sp)
            Text(valueText, color = FrontAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = FrontAmber,
                activeTrackColor = FrontAmber,
                inactiveTrackColor = FrontBorder
            )
        )
    }
}
