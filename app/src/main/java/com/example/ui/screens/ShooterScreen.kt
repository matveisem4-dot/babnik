package com.example.ui.screens

import android.opengl.GLSurfaceView
import android.view.MotionEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.shooter.FactoryShooterRenderer
import com.example.shooter.ShooterHudSnapshot
import com.example.shooter.ShooterInputBridge
import com.example.shooter.ShooterSoundEngine
import com.example.shooter.ShooterStatus
import com.example.ui.components.TacticalBadge
import com.example.ui.theme.BrassOchre
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.FieldOlive
import com.example.ui.theme.MedGreen
import com.example.ui.theme.SlatePanel
import kotlin.math.roundToInt
import kotlin.math.sqrt

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ShooterScreen(
    onExit: () -> Unit,
    onVictoryReward: (kills: Int, score: Int) -> Unit,
) {
    BackHandler { onExit() }

    val context = LocalContext.current
    val inputBridge = remember { ShooterInputBridge() }
    val soundEngine = remember { ShooterSoundEngine() }
    var hud by remember { mutableStateOf(ShooterHudSnapshot()) }
    var rewardClaimed by remember { mutableStateOf(false) }

    var joyKnobX by remember { mutableStateOf(0f) }
    var joyKnobY by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        onDispose { soundEngine.release() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF202527))) {
        // Real 3D OpenGL ES 2.0 Surface hosting the user's Abandoned Factory glTF model
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    preserveEGLContextOnPause = true
                    val renderer = FactoryShooterRenderer(
                        context = ctx,
                        input = inputBridge,
                        soundEngine = soundEngine,
                        onHudUpdate = { snap ->
                            post {
                                hud = snap
                                if (snap.status == ShooterStatus.VICTORY && !rewardClaimed) {
                                    rewardClaimed = true
                                    onVictoryReward(snap.kills, snap.score)
                                }
                            }
                        },
                    )
                    setRenderer(renderer)
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        inputBridge.addLookDelta(dragAmount.x, dragAmount.y)
                    }
                },
        )

        // Red damage edge vignette
        if (hud.damageFlashAlpha > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.Transparent, CrimsonBanner.copy(alpha = hud.damageFlashAlpha * 0.55f))
                        )
                    )
            )
        }

        // Dynamic center crosshair + hitmarker
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val gap = if (hud.isAds) 6.dp.toPx() else 12.dp.toPx()
            val len = 8.dp.toPx()
            val crossColor = Color(0xEEEEEBE3)
            drawLine(crossColor, Offset(cx - gap - len, cy), Offset(cx - gap, cy), strokeWidth = 2.dp.toPx())
            drawLine(crossColor, Offset(cx + gap, cy), Offset(cx + gap + len, cy), strokeWidth = 2.dp.toPx())
            drawLine(crossColor, Offset(cx, cy - gap - len), Offset(cx, cy - gap), strokeWidth = 2.dp.toPx())
            drawLine(crossColor, Offset(cx, cy + gap), Offset(cx, cy + gap + len), strokeWidth = 2.dp.toPx())
            drawCircle(crossColor, radius = 1.6.dp.toPx(), center = Offset(cx, cy))

            if (hud.hitMarkerAlpha > 0.05f) {
                val hmColor = (if (hud.lastHitHeadshot) BrassOchre else CrimsonBanner).copy(alpha = hud.hitMarkerAlpha)
                val inner = 4.dp.toPx()
                val outer = 12.dp.toPx()
                drawLine(hmColor, Offset(cx - outer, cy - outer), Offset(cx - inner, cy - inner), strokeWidth = 2.8.dp.toPx())
                drawLine(hmColor, Offset(cx + inner, cy - inner), Offset(cx + outer, cy - outer), strokeWidth = 2.8.dp.toPx())
                drawLine(hmColor, Offset(cx - outer, cy + outer), Offset(cx - inner, cy + inner), strokeWidth = 2.8.dp.toPx())
                drawLine(hmColor, Offset(cx + inner, cy + inner), Offset(cx + outer, cy + outer), strokeWidth = 2.8.dp.toPx())
            }
        }

        // Top HUD Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color(0xAA121614),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, FieldBorder),
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("shooter_exit_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Выйти в меню",
                            tint = Color.White,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = Color(0xBB121614),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, FieldBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "ВОЛНА ${hud.wave}/${hud.totalWaves}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrassOchre,
                        )
                        Text(
                            text = "ЦЕЛИ: ${hud.enemiesAlive}",
                            style = MaterialTheme.typography.labelLarge,
                            color = CrimsonBanner,
                        )
                        Text(
                            text = "СЧЁТ: ${hud.score}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }

            if (hud.modelLoaded) {
                TacticalBadge(
                    text = "3D · ryxng_ CC-BY",
                    accentColor = FieldOlive,
                )
            }
        }

        // Bottom Controls Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            // Left: Virtual movement joystick
            Column(horizontalAlignment = Alignment.Start) {
                val maxRadiusPx = 110f
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .background(Color(0x66121714))
                        .border(1.5.dp, Color(0x88EEEBE3), CircleShape)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    joyKnobX = 0f
                                    joyKnobY = 0f
                                    inputBridge.moveX = 0f
                                    inputBridge.moveY = 0f
                                },
                                onDragCancel = {
                                    joyKnobX = 0f
                                    joyKnobY = 0f
                                    inputBridge.moveX = 0f
                                    inputBridge.moveY = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val nx = joyKnobX + dragAmount.x
                                    val ny = joyKnobY + dragAmount.y
                                    val len = sqrt(nx * nx + ny * ny)
                                    if (len > maxRadiusPx) {
                                        joyKnobX = nx / len * maxRadiusPx
                                        joyKnobY = ny / len * maxRadiusPx
                                    } else {
                                        joyKnobX = nx
                                        joyKnobY = ny
                                    }
                                    inputBridge.moveX = (joyKnobX / maxRadiusPx).coerceIn(-1f, 1f)
                                    inputBridge.moveY = (-joyKnobY / maxRadiusPx).coerceIn(-1f, 1f)
                                },
                            )
                        }
                        .testTag("shooter_joystick"),
                ) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(joyKnobX.roundToInt(), joyKnobY.roundToInt()) }
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xCCEEEBE3))
                            .border(2.dp, CrimsonBanner, CircleShape)
                    )
                }
                Spacer(Modifier.height(8.dp))
                // Compact Health Bar
                Surface(
                    color = Color(0xBB121614),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, FieldBorder),
                    modifier = Modifier.width(140.dp),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                        Text(
                            text = "HP ${hud.hp}/${hud.maxHp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hud.hp > 35) MedGreen else CrimsonBanner,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { (hud.hp.toFloat() / hud.maxHp.toFloat()).coerceIn(0f, 1f) },
                            color = if (hud.hp > 35) MedGreen else CrimsonBanner,
                            trackColor = Color(0xFF2B322E),
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                        )
                    }
                }
            }

            // Right: Combat buttons + Ammo
            Column(horizontalAlignment = Alignment.End) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Weapon switch
                    Surface(
                        color = Color(0xBB121614),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, BrassOchre.copy(alpha = 0.7f)),
                    ) {
                        IconButton(
                            onClick = { inputBridge.pendingWeaponSwitch = true },
                            modifier = Modifier.testTag("shooter_switch_weapon_button"),
                        ) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "Сменить оружие", tint = BrassOchre)
                        }
                    }

                    // Reload
                    Surface(
                        color = Color(0xBB121614),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, FieldBorder),
                    ) {
                        IconButton(
                            onClick = { inputBridge.pendingReload = true },
                            modifier = Modifier.testTag("shooter_reload_button"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Перезарядить", tint = Color.White)
                        }
                    }

                    // ADS Toggle
                    Surface(
                        color = if (hud.isAds) BrassOchre else Color(0xBB121614),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, BrassOchre),
                    ) {
                        IconButton(
                            onClick = { inputBridge.isAds = !inputBridge.isAds },
                            modifier = Modifier.testTag("shooter_ads_button"),
                        ) {
                            Icon(
                                Icons.Filled.GpsFixed,
                                contentDescription = "Прицел",
                                tint = if (hud.isAds) Color(0xFF101311) else BrassOchre,
                            )
                        }
                    }

                    // Big tactile FIRE button (hold to shoot!)
                    Surface(
                        color = CrimsonBanner.copy(alpha = 0.90f),
                        shape = CircleShape,
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .size(76.dp)
                            .pointerInteropFilter { ev ->
                                when (ev.actionMasked) {
                                    MotionEvent.ACTION_DOWN -> {
                                        inputBridge.firing = true
                                        true
                                    }
                                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                        inputBridge.firing = false
                                        true
                                    }
                                    else -> false
                                }
                            }
                            .testTag("shooter_fire_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "ОГОНЬ",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Ammo HUD
                Surface(
                    color = Color(0xBB121614),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, FieldBorder),
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = if (hud.isReloading) "ПЕРЕЗАРЯДКА..." else "${hud.ammoInMag} / ${hud.reserveAmmo}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (hud.ammoInMag == 0) CrimsonBanner else Color.White,
                        )
                        Text(
                            text = hud.weapon.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassOchre,
                        )
                    }
                }
            }
        }

        // Victory / Defeat Overlay
        if (hud.status == ShooterStatus.VICTORY || hud.status == ShooterStatus.DEFEAT) {
            val isWin = hud.status == ShooterStatus.VICTORY
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().background(Color(0xAA0C0F0E)),
            ) {
                Surface(
                    color = SlatePanel,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, if (isWin) MedGreen else CrimsonBanner),
                    modifier = Modifier.padding(24.dp).fillMaxWidth(0.88f),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        TacticalBadge(
                            text = if (isWin) "Сектор очищен" else "Боец выведен из строя",
                            accentColor = if (isWin) MedGreen else CrimsonBanner,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isWin) "ФАБРИКА ОСВОБОЖДЕНА" else "ПОПРОБУЙТЕ СНОВА",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Ликвидировано: ${hud.kills} · В голову: ${hud.headshots} · Счёт: ${hud.score}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrassOchre,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "3D модель «Abandoned Factory» © ryxng_ (CC-BY-4.0)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    rewardClaimed = false
                                    inputBridge.pendingRestart = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonBanner),
                                modifier = Modifier.weight(1f).testTag("shooter_restart_button"),
                            ) {
                                Text("Ещё раз")
                            }
                            OutlinedButton(
                                onClick = onExit,
                                border = BorderStroke(1.dp, FieldBorder),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("В меню")
                            }
                        }
                    }
                }
            }
        }
    }
}
