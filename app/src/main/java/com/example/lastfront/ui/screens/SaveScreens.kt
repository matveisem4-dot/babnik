package com.example.lastfront.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lastfront.game.core.GameUiSnapshot
import com.example.lastfront.game.save.GameSaveData
import com.example.lastfront.game.save.MAX_TOTAL_SAVES
import com.example.lastfront.game.save.SaveType
import com.example.ui.theme.FrontAmber
import com.example.ui.theme.FrontBorder
import com.example.ui.theme.FrontCrimson
import com.example.ui.theme.FrontMutedText
import com.example.ui.theme.FrontParchment
import com.example.ui.theme.FrontSurface
import com.example.ui.theme.FrontVoid
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatPlaytime(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "${h}ч ${m}м" else "${m}м ${s}с"
}

fun formatDate(ms: Long): String {
    if (ms <= 0L) return "—"
    return SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(ms))
}

@Composable
fun NewGameSlotsScreen(
    ui: GameUiSnapshot,
    onSelectSlot: (Int) -> Unit,
    onBack: () -> Unit
) {
    var confirmOverwriteSlot by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.92f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        ScreenHeader("ВЫБЕРИТЕ СЛОТ ДЛЯ НОВОЙ ИГРЫ", "Всего сохранений: ${ui.totalSavesUsed} / $MAX_TOTAL_SAVES", onBack)
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ui.slotSummaries.forEach { slot ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(FrontSurface.copy(alpha = 0.94f), RoundedCornerShape(12.dp))
                        .border(1.dp, if (slot.hasSave) FrontAmber.copy(alpha = 0.65f) else FrontBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .clickable {
                            if (slot.hasSave) confirmOverwriteSlot = slot.slotNumber
                            else onSelectSlot(slot.slotNumber)
                        }
                        .testTag("slot_card_${slot.slotNumber}"),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("СЛОТ ${slot.slotNumber}", color = FrontAmber, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            Text(
                                "${slot.saveCount} сохр.",
                                color = FrontMutedText,
                                fontSize = 10.sp
                            )
                        }
                        Text(slot.statusText, color = FrontParchment, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        Text("Герой: ${slot.characterName}", color = FrontParchment, fontSize = 11.sp, maxLines = 1)
                        Text("Глава: ${if (slot.chapter > 0) slot.chapter else "—"}", color = FrontMutedText, fontSize = 11.sp)
                        Text(slot.lastMission, color = FrontMutedText, fontSize = 11.sp, maxLines = 1)
                        Text("Концовка: ${slot.endingTitle}", color = FrontAmber.copy(alpha = 0.88f), fontSize = 11.sp, maxLines = 1)
                        Text("${formatPlaytime(slot.playtimeSeconds)} • ${formatDate(slot.lastSaveDateMs)}", color = FrontMutedText, fontSize = 10.sp, maxLines = 1)
                    }

                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (slot.hasSave) confirmOverwriteSlot = slot.slotNumber
                            else onSelectSlot(slot.slotNumber)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(if (slot.hasSave) "НАЧАТЬ ЗАНОВО" else "НОВАЯ ИГРА", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }

    confirmOverwriteSlot?.let { slotNum ->
        AlertDialog(
            onDismissRequest = { confirmOverwriteSlot = null },
            containerColor = FrontSurface,
            titleContentColor = FrontAmber,
            textContentColor = FrontParchment,
            title = { Text("Начать заново в слоте $slotNum?", fontWeight = FontWeight.Bold) },
            text = { Text("В этом слоте уже есть сохранения. Новая игра создаст новую запись в пределах общего лимита 250 сохранений.") },
            confirmButton = {
                Button(
                    onClick = { confirmOverwriteSlot = null; onSelectSlot(slotNum) },
                    colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid)
                ) {
                    Text("Начать", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmOverwriteSlot = null }) { Text("Отмена", color = FrontMutedText) }
            }
        )
    }
}

@Composable
fun LoadGameScreen(
    ui: GameUiSnapshot,
    canSaveCurrent: Boolean,
    onInspectSlot: (Int) -> Unit,
    onLoadSave: (Int, String) -> Unit,
    onDeleteSave: (Int, String) -> Unit,
    onManualSave: () -> Unit,
    onOverwriteSave: (String) -> Unit,
    onClearLimitWarning: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTabSlot by remember { mutableIntStateOf(ui.activeSlot) }
    var overwriteCandidate by remember { mutableStateOf<GameSaveData?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        ScreenHeader(
            title = "УПРАВЛЕНИЕ СОХРАНЕНИЯМИ",
            subtitle = "Использовано: ${ui.totalSavesUsed} / $MAX_TOTAL_SAVES (общий лимит на 3 слота)",
            onBack = onBack
        )

        ui.saveLimitWarning?.let { warning ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .background(FrontCrimson.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .border(1.dp, FrontCrimson, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(warning, color = FrontParchment, fontSize = 12.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = onClearLimitWarning) { Text("ОК", color = FrontAmber) }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            (1..3).forEach { slot ->
                val count = ui.slotSummaries.firstOrNull { it.slotNumber == slot }?.saveCount ?: 0
                val selected = selectedTabSlot == slot
                Button(
                    onClick = {
                        selectedTabSlot = slot
                        onInspectSlot(slot)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) FrontAmber else FrontSurface,
                        contentColor = if (selected) FrontVoid else FrontParchment
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Слот $slot ($count)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.weight(1f))
            if (canSaveCurrent) {
                Button(
                    onClick = onManualSave,
                    colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                    modifier = Modifier.height(48.dp).testTag("manual_save_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("СОХРАНИТЬ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (ui.selectedSlotSaves.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("В слоте $selectedTabSlot пока нет сохранений.", color = FrontMutedText)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ui.selectedSlotSaves, key = { it.saveId }) { save ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FrontSurface, RoundedCornerShape(10.dp))
                            .border(1.dp, FrontBorder, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${save.label} • ${save.saveType.displayName}", color = FrontParchment, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                "${save.activeCharacter.displayName} • Глава ${save.currentChapter} • ${save.lastCompletedMissionTitle}",
                                color = FrontMutedText,
                                fontSize = 11.sp
                            )
                            Text(
                                "${formatDate(save.timestampMs)} • Время: ${formatPlaytime(save.playtimeSeconds)} • ${save.alexeyState.moneyRubles} ₽",
                                color = FrontAmber.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (canSaveCurrent && save.slotNumber == ui.activeSlot) {
                                OutlinedButton(
                                    onClick = { overwriteCandidate = save },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Перезаписать", fontSize = 11.sp)
                                }
                            }
                            Button(
                                onClick = { onLoadSave(save.slotNumber, save.saveId) },
                                colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Загрузить", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { onDeleteSave(save.slotNumber, save.saveId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить сохранение", tint = FrontCrimson)
                            }
                        }
                    }
                }
            }
        }
    }

    overwriteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { overwriteCandidate = null },
            containerColor = FrontSurface,
            titleContentColor = FrontAmber,
            textContentColor = FrontParchment,
            title = { Text("Перезаписать сохранение?", fontWeight = FontWeight.Bold) },
            text = { Text("Заменить «${target.label}» текущим прогрессом? Это не увеличит общий лимит 250.") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = target.saveId
                        overwriteCandidate = null
                        onOverwriteSave(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid)
                ) { Text("Перезаписать", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { overwriteCandidate = null }) { Text("Отмена", color = FrontMutedText) }
            }
        )
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("screen_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = FrontAmber)
            }
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = FrontParchment, fontWeight = FontWeight.Black, fontSize = 17.sp, maxLines = 1)
                Text(subtitle, color = FrontMutedText, fontSize = 11.sp, maxLines = 1)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .height(1.dp)
                .background(FrontBorder.copy(alpha = 0.7f))
        )
    }
}
