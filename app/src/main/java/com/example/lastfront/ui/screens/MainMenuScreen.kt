package com.example.lastfront.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.lastfront.game.core.AppScreen
import com.example.lastfront.game.core.GameUiSnapshot
import com.example.lastfront.game.save.MAX_TOTAL_SAVES
import com.example.ui.theme.FrontAmber
import com.example.ui.theme.FrontBorder
import com.example.ui.theme.FrontMutedText
import com.example.ui.theme.FrontParchment
import com.example.ui.theme.FrontSurface
import com.example.ui.theme.FrontVoid

@Composable
fun MainMenuScreen(
    ui: GameUiSnapshot,
    onContinue: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onExit: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(modifier = Modifier.fillMaxSize()) {
        // Atmospheric WWII background illustration layered smoothly over live 3D scene
        Image(
            painter = painterResource(id = R.drawable.cover_last_front),
            contentDescription = "Фон главного меню Последний Фронт",
            contentScale = ContentScale.Crop,
            alpha = 0.48f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to FrontVoid.copy(alpha = 0.94f),
                        0.52f to FrontVoid.copy(alpha = 0.72f),
                        1.0f to Color.Transparent
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Menu Column
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + slideInVertically { it / 6 },
                modifier = Modifier.weight(0.56f).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "THE LAST FRONT",
                        color = FrontAmber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                    Text(
                        text = "ПОСЛЕДНИЙ ФРОНТ",
                        color = FrontParchment,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    Box(
                        modifier = Modifier
                            .padding(vertical = 6.dp)
                            .width(72.dp)
                            .height(2.dp)
                            .background(FrontAmber)
                    )
                    Text(
                        text = "1944 • Сюжетная кампания • 3 концовки",
                        color = FrontMutedText,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuPrimaryButton(
                            text = "НОВАЯ ИГРА",
                            icon = Icons.Default.Star,
                            testTag = "menu_new_game_button",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(AppScreen.NEW_GAME_SLOTS) }
                        )
                        MenuPrimaryButton(
                            text = "ПРОДОЛЖИТЬ",
                            icon = Icons.Default.PlayArrow,
                            testTag = "menu_continue_button",
                            modifier = Modifier.weight(1f),
                            enabled = ui.slotSummaries.any { it.hasSave },
                            onClick = onContinue
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuSecondaryButton("ЗАГРУЗИТЬ", Icons.Default.FolderOpen, "menu_load_button", Modifier.weight(1f)) {
                            onNavigate(AppScreen.LOAD_GAME)
                        }
                        MenuSecondaryButton("ДОСТИЖЕНИЯ", Icons.Default.EmojiEvents, "menu_achievements_button", Modifier.weight(1f)) {
                            onNavigate(AppScreen.ACHIEVEMENTS)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuSecondaryButton("НАСТРОЙКИ", Icons.Default.Settings, "menu_settings_button", Modifier.weight(1f)) {
                            onNavigate(AppScreen.SETTINGS)
                        }
                        MenuSecondaryButton("УПРАВЛЕНИЕ", Icons.Default.Gamepad, "menu_controls_button", Modifier.weight(1f)) {
                            onNavigate(AppScreen.CONTROLS)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuSecondaryButton("СТАТИСТИКА", Icons.Default.BarChart, "menu_stats_button", Modifier.weight(1f)) {
                            onNavigate(AppScreen.STATISTICS)
                        }
                        MenuSecondaryButton("ВЫХОД", Icons.Default.ExitToApp, "menu_exit_button", Modifier.weight(1f), onExit)
                    }
                }
            }

            Spacer(Modifier.width(18.dp))

            // Right Status Card (Scrollable so nothing clips on compact landscape phones)
            Column(
                modifier = Modifier
                    .weight(0.44f)
                    .fillMaxHeight()
                    .background(FrontSurface.copy(alpha = 0.86f), RoundedCornerShape(14.dp))
                    .border(1.dp, FrontBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("СВОДКА ПРОФИЛЯ", color = FrontAmber, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("${ui.profileStats.endingsUnlocked.size}/3 конц.", color = FrontMutedText, fontSize = 11.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(FrontVoid.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                            .border(1.dp, FrontBorder.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("СОХРАНЕНИЯ", color = FrontMutedText, fontSize = 9.sp, letterSpacing = 1.sp)
                        Text("${ui.totalSavesUsed} / $MAX_TOTAL_SAVES", color = FrontParchment, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(FrontVoid.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                            .border(1.dp, FrontBorder.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("ДОСТИЖЕНИЯ", color = FrontMutedText, fontSize = 9.sp, letterSpacing = 1.sp)
                        Text("${ui.profileStats.unlockedAchievements.size} / 13", color = FrontAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(2.dp))
                ui.slotSummaries.forEach { slot ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FrontVoid.copy(alpha = 0.62f), RoundedCornerShape(8.dp))
                            .border(
                                1.dp,
                                if (slot.hasSave) FrontAmber.copy(alpha = 0.42f) else FrontBorder.copy(alpha = 0.4f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Слот ${slot.slotNumber}: ${slot.characterName}",
                                color = FrontParchment,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                if (slot.hasSave) "Глава ${slot.chapter} • ${slot.endingTitle}" else "Свободный слот",
                                color = FrontMutedText,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            "${slot.saveCount}",
                            color = if (slot.hasSave) FrontAmber else FrontMutedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuPrimaryButton(
    text: String,
    icon: ImageVector,
    testTag: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = FrontAmber,
            contentColor = FrontVoid,
            disabledContainerColor = FrontBorder.copy(alpha = 0.5f),
            disabledContentColor = FrontMutedText
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        modifier = modifier.height(48.dp).testTag(testTag)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
        Text(text, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
private fun MenuSecondaryButton(
    text: String,
    icon: ImageVector,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = FrontSurface.copy(alpha = 0.78f),
            contentColor = FrontParchment
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        modifier = modifier.height(48.dp).testTag(testTag)
    ) {
        Icon(icon, contentDescription = null, tint = FrontAmber, modifier = Modifier.padding(end = 6.dp))
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, maxLines = 1)
    }
}
