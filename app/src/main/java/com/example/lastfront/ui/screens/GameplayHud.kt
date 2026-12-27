package com.example.lastfront.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lastfront.game.core.AppScreen
import com.example.lastfront.game.core.GameUiSnapshot
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.core.WeaponWheelSlice
import com.example.ui.theme.FrontAmber
import com.example.ui.theme.FrontBorder
import com.example.ui.theme.FrontCrimson
import com.example.ui.theme.FrontEmber
import com.example.ui.theme.FrontMutedText
import com.example.ui.theme.FrontParchment
import com.example.ui.theme.FrontSurface
import com.example.ui.theme.FrontVoid
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val SubtleGuideGreen = Color(0xFF66BB6A)
private val EnemyMarkerRed = Color(0xFFE53935)
private val BloodDark = Color(0xFF5A0808)
private val BloodBright = Color(0xFFA81212)

@Composable
fun GameplayHud(
    ui: GameUiSnapshot,
    onMoveTouch: (Float, Float) -> Unit,
    onLookTouch: (Float, Float) -> Unit,
    onFireToggle: (Boolean) -> Unit,
    onAimToggle: () -> Unit,
    onReload: () -> Unit,
    onInteract: () -> Unit,
    onCrouchToggle: () -> Unit,
    onJump: () -> Unit,
    onMelee: () -> Unit,
    onGrenade: () -> Unit,
    onHolsterToggle: () -> Unit,
    onSwitchWeapon: () -> Unit,
    onOpenWeaponWheel: () -> Unit,
    onCloseWeaponWheel: (Boolean) -> Unit,
    onSelectWheelSlice: (Int) -> Unit,
    onActivateAbility: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenScreen: (AppScreen) -> Unit,
    onRespawn: () -> Unit,
    onDismissTransition: () -> Unit
) {
    val showTouchControls = !ui.isGamepadActive && !ui.isDesktopInputActive

    Box(modifier = Modifier.fillMaxSize()) {
        // Touch drag look surface (disabled when desktop mouse look is active to prevent double delta)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (showTouchControls) {
                        Modifier.pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onLookTouch(dragAmount.x * 1.15f, dragAmount.y * 1.0f)
                            }
                        }
                    } else {
                        Modifier
                    }
                )
        )

        // Dramatic Blood Screen Vignette + Edge Splatter Droplets (on hit & low HP)
        val bloodStrength = maxOf(ui.damageFlashAlpha, ui.lowHealthBloodAlpha).coerceIn(0f, 1f)
        if (bloodStrength > 0.02f) {
            BloodScreenOverlay(strength = bloodStrength)
        }

        // World-space HUD overlays: subtle green guide line + red markers above spotted enemies
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Subtle translucent green guiding line on the ground toward the objective
            val pts = ui.guideLinePoints
            if (pts.size >= 2) {
                val strokePx = 2.8.dp.toPx()
                for (i in 0 until pts.size - 1) {
                    val a = pts[i]
                    val b = pts[i + 1]
                    val t = i.toFloat() / (pts.size - 1).coerceAtLeast(1)
                    val segAlpha = (0.48f * (1f - t * 0.55f)).coerceIn(0.14f, 0.48f)
                    drawLine(
                        color = SubtleGuideGreen.copy(alpha = segAlpha),
                        start = Offset(a.screenX * w, a.screenY * h),
                        end = Offset(b.screenX * w, b.screenY * h),
                        strokeWidth = strokePx * (1f - t * 0.35f),
                        cap = StrokeCap.Round
                    )
                }
            } else {
                // If objective is behind or far off-side, draw a tiny subtle green chevron pointing toward it
                ui.objectiveEdgeAngleRad?.let { ang ->
                    val cx = w * 0.5f
                    val cy = h * 0.5f
                    val rx = (w * 0.32f).coerceAtMost(210.dp.toPx())
                    val ry = (h * 0.30f).coerceAtMost(120.dp.toPx())
                    val px = cx + sin(ang) * rx
                    val py = cy - cos(ang) * ry
                    val sz = 7.dp.toPx()
                    val tipX = px + sin(ang) * sz
                    val tipY = py - cos(ang) * sz
                    val leftX = px - cos(ang) * sz * 0.7f - sin(ang) * sz * 0.5f
                    val leftY = py - sin(ang) * sz * 0.7f + cos(ang) * sz * 0.5f
                    val rightX = px + cos(ang) * sz * 0.7f - sin(ang) * sz * 0.5f
                    val rightY = py + sin(ang) * sz * 0.7f + cos(ang) * sz * 0.5f
                    val path = Path().apply {
                        moveTo(tipX, tipY)
                        lineTo(leftX, leftY)
                        lineTo(rightX, rightY)
                        close()
                    }
                    drawPath(path, color = SubtleGuideGreen.copy(alpha = 0.55f))
                }
            }

            // 2. Crisp red diamond markers above spotted living enemies
            for (marker in ui.enemyMarkers) {
                val mx = marker.screenX * w
                val my = marker.screenY * h
                val half = if (marker.isOfficer) 7.dp.toPx() else 5.5.dp.toPx()
                val path = Path().apply {
                    moveTo(mx, my - half)
                    lineTo(mx + half, my)
                    lineTo(mx, my + half)
                    lineTo(mx - half, my)
                    close()
                }
                drawPath(path, color = EnemyMarkerRed.copy(alpha = 0.92f))
                drawPath(
                    path,
                    color = FrontVoid.copy(alpha = 0.75f),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
        }

        // Alexey "ПОСЛЕДНИЙ РУБЕЖ" memory line (subtle, centered high)
        AnimatedVisibility(
            visible = ui.ability.showAlexeyMemoryOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 56.dp, start = 40.dp, end = 40.dp)
        ) {
            Text(
                ui.ability.memoryText,
                color = FrontAmber,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .background(FrontVoid.copy(alpha = 0.62f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        // Minimal First-Person Center Crosshair & Hitmarker
        Canvas(modifier = Modifier.size(30.dp).align(Alignment.Center)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val crosshairAlpha = ((1f - ui.aimBlend * 0.62f) * 0.78f).coerceIn(0.24f, 0.85f)
            val color = if (ui.hitMarkerActive) FrontEmber else Color.White.copy(alpha = crosshairAlpha)
            val gap = 6.2f - ui.aimBlend * 3.8f
            val len = if (ui.isReloading) 4.0f else 6.5f
            drawLine(color, Offset(cx - gap - len, cy), Offset(cx - gap, cy), strokeWidth = 2f, cap = StrokeCap.Round)
            drawLine(color, Offset(cx + gap, cy), Offset(cx + gap + len, cy), strokeWidth = 2f, cap = StrokeCap.Round)
            drawLine(color, Offset(cx, cy - gap - len), Offset(cx, cy - gap), strokeWidth = 2f, cap = StrokeCap.Round)
            drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + gap + len), strokeWidth = 2f, cap = StrokeCap.Round)
            if (ui.isReloading) {
                drawCircle(
                    color = FrontAmber.copy(alpha = 0.85f),
                    radius = 2.4f,
                    center = Offset(cx, cy)
                )
            }
        }

        // Safe-area minimal HUD overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Top Left: Slim, compact status strip (HP + Rubles + Enemies)
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .background(FrontVoid.copy(alpha = 0.48f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .width(168.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (ui.health / ui.maxHealth.coerceAtLeast(1f)).coerceIn(0f, 1f) },
                    color = if (ui.ability.isActive && ui.activeCharacter == PlayableCharacter.ALEXEY) FrontAmber else FrontCrimson,
                    trackColor = FrontSurface.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth().height(5.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${ui.moneyRubles} ₽", color = FrontParchment.copy(alpha = 0.9f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (ui.enemiesAlive > 0) "Врагов: ${ui.enemiesAlive}" else ui.currentRegion.displayName,
                        color = FrontMutedText,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }

            // Top Right: Clean Map + Pause/Menu buttons (minimal corner cluster)
            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = FrontVoid.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    IconButton(
                        onClick = { onOpenScreen(AppScreen.MAP) },
                        modifier = Modifier.testTag("hud_map_button")
                    ) {
                        Icon(Icons.Default.Map, contentDescription = "Карта мира", tint = FrontParchment)
                    }
                }
                Surface(
                    color = FrontVoid.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    IconButton(
                        onClick = { onOpenScreen(AppScreen.PAUSED) },
                        modifier = Modifier.testTag("hud_pause_button")
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = "Пауза и меню", tint = FrontAmber)
                    }
                }
            }

            // Achievement Unlocked Toast (top center)
            AnimatedVisibility(
                visible = ui.achievementPopup != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp)
            ) {
                ui.achievementPopup?.let { pop ->
                    val rCol = rarityColor(pop.definition.rarity)
                    Row(
                        modifier = Modifier
                            .background(FrontVoid.copy(alpha = 0.88f), RoundedCornerShape(8.dp))
                            .border(1.dp, rCol, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${pop.definition.title}", color = FrontParchment, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Center-Bottom: Dynamic prompts, subtitles & minimal ammo readout
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ui.pendingTransitionMessage?.let { msg ->
                    Row(
                        modifier = Modifier
                            .background(FrontSurface.copy(alpha = 0.88f), RoundedCornerShape(8.dp))
                            .border(1.dp, FrontAmber, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(msg, color = FrontParchment, fontSize = 11.sp, modifier = Modifier.width(260.dp))
                        Button(onClick = onDismissTransition, modifier = Modifier.height(48.dp)) { Text("ОК", fontSize = 11.sp) }
                    }
                }

                ui.interactPrompt?.let { prompt ->
                    Button(
                        onClick = onInteract,
                        colors = ButtonDefaults.buttonColors(containerColor = FrontAmber.copy(alpha = 0.9f), contentColor = FrontVoid),
                        modifier = Modifier.height(48.dp).testTag("hud_interact_button")
                    ) {
                        Text(prompt, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                ui.toastMessage?.let { toast ->
                    Text(
                        toast,
                        color = FrontAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .background(FrontVoid.copy(alpha = 0.68f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                ui.subtitle?.let { sub ->
                    Text(
                        "${sub.speaker}: «${sub.text}»",
                        color = FrontParchment,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(FrontVoid.copy(alpha = 0.72f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (ui.isHolstered) "Руки свободны" else "${ui.weaponName}  ${ui.ammoInMag}/${ui.ammoReserve}",
                        color = FrontParchment.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(FrontVoid.copy(alpha = 0.48f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )

                    val desktopOnly = ui.isDesktopInputActive && !ui.isGamepadActive
                    if (ui.activeCharacter != PlayableCharacter.WIFE) {
                        val ready = ui.ability.cooldownRemainingSec <= 0f
                        val keyPrefix = if (desktopOnly) "[Q] " else "[R3] "
                        val labelText = when {
                            ui.ability.isActive -> if (showTouchControls) "АКТИВНА" else "${keyPrefix}АКТИВНА"
                            ready -> if (showTouchControls) "Способн." else "${keyPrefix}Способн."
                            else -> "${ui.ability.cooldownRemainingSec.toInt()}с"
                        }
                        if (showTouchControls && (ui.ability.isActive || ready)) {
                            Button(
                                onClick = onActivateAbility,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (ui.ability.isActive) FrontEmber.copy(alpha = 0.8f) else FrontVoid.copy(alpha = 0.52f),
                                    contentColor = FrontAmber
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier.height(48.dp).testTag("hud_ability_button")
                            ) {
                                Text(labelText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (!showTouchControls) {
                            Text(
                                text = labelText,
                                color = if (ui.ability.isActive) FrontEmber else if (ready) FrontAmber else FrontMutedText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(FrontVoid.copy(alpha = 0.48f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                    if (!showTouchControls) {
                        Text(
                            text = if (desktopOnly) "[Tab] Колесо" else "[L1] Колесо",
                            color = FrontAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(FrontVoid.copy(alpha = 0.48f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
                if (ui.isDesktopInputActive && !ui.isGamepadActive) {
                    Text(
                        text = "WASD Движение • ЛКМ Огонь • ПКМ Прицел • R Перезарядка • [L] Фонарь • Колёсико Оружие • M Карта",
                        color = FrontParchment.copy(alpha = 0.72f),
                        fontSize = 9.sp,
                        modifier = Modifier
                            .background(FrontVoid.copy(alpha = 0.42f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            // Touch Controls — AUTOMATICALLY HIDDEN when gamepad or keyboard+mouse is active!
            if (showTouchControls) {
                VirtualJoystick(
                    modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 10.dp, start = 6.dp),
                    onMove = onMoveTouch
                )

                // Essential-only minimal translucent touch buttons (4 total)
                Column(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MinimalHudButton("Пер.", onReload, isHighlighted = ui.isReloading)
                        MinimalHudButton("Фонарь", onToggleFlashlight, isHighlighted = ui.isFlashlightOn)
                        MinimalHudButton("Колесо", onOpenWeaponWheel, isHighlighted = ui.isWeaponWheelOpen)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MinimalHudButton("Приц.", onAimToggle, isHighlighted = ui.isAiming)
                        Button(
                            onClick = { onFireToggle(true); onFireToggle(false) },
                            shape = CircleShape,
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FrontEmber.copy(alpha = 0.72f),
                                contentColor = FrontParchment
                            ),
                            modifier = Modifier
                                .size(60.dp)
                                .border(1.dp, FrontAmber.copy(alpha = 0.6f), CircleShape)
                                .testTag("hud_fire_button")
                        ) {
                            Text("ОГОНЬ", fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // L1 / Tab Radial Weapon & Gear Wheel Overlay
        if (ui.isWeaponWheelOpen && ui.weaponWheelSlices.isNotEmpty()) {
            WeaponWheelOverlay(
                slices = ui.weaponWheelSlices,
                selectedIndex = ui.weaponWheelSelectedIndex,
                onSelectSlice = onSelectWheelSlice,
                onDismiss = { onCloseWeaponWheel(false) }
            )
        }

        // Death / Checkpoint Respawn Overlay
        if (ui.isPlayerDead) {
            Box(
                modifier = Modifier.fillMaxSize().background(FrontVoid.copy(alpha = 0.84f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ВЫ ПОГИБЛИ В БОЮ", color = FrontCrimson, fontSize = 26.sp, fontWeight = FontWeight.Black)
                    Button(
                        onClick = onRespawn,
                        colors = ButtonDefaults.buttonColors(containerColor = FrontAmber, contentColor = FrontVoid),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("ВОЗРОДИТЬСЯ С КОНТРОЛЬНОЙ ТОЧКИ", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BloodScreenOverlay(strength: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val radius = maxOf(w, h) * 0.72f
        val edgeAlpha = (strength * 0.68f).coerceIn(0f, 0.72f)
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.46f to BloodBright.copy(alpha = edgeAlpha * 0.10f),
                    0.78f to BloodBright.copy(alpha = edgeAlpha * 0.56f),
                    1.0f to BloodDark.copy(alpha = edgeAlpha)
                ),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = radius
            )
        )
        // Organic edge blood splatter droplets
        val drops = listOf(
            Triple(0.08f, 0.14f, 0.042f), Triple(0.14f, 0.09f, 0.022f), Triple(0.05f, 0.28f, 0.028f),
            Triple(0.92f, 0.18f, 0.046f), Triple(0.86f, 0.11f, 0.020f), Triple(0.94f, 0.34f, 0.026f),
            Triple(0.10f, 0.86f, 0.048f), Triple(0.19f, 0.91f, 0.024f), Triple(0.04f, 0.72f, 0.022f),
            Triple(0.90f, 0.84f, 0.050f), Triple(0.82f, 0.92f, 0.026f), Triple(0.95f, 0.68f, 0.024f),
            Triple(0.32f, 0.05f, 0.022f), Triple(0.68f, 0.06f, 0.024f),
            Triple(0.42f, 0.94f, 0.026f), Triple(0.62f, 0.95f, 0.020f)
        )
        val minDim = minOf(w, h)
        for ((fx, fy, fr) in drops) {
            val c = Offset(w * fx, h * fy)
            val r = minDim * fr
            drawCircle(
                color = BloodBright.copy(alpha = (strength * 0.56f).coerceIn(0f, 0.60f)),
                radius = r,
                center = c
            )
            drawCircle(
                color = BloodDark.copy(alpha = (strength * 0.64f).coerceIn(0f, 0.68f)),
                radius = r * 0.62f,
                center = Offset(c.x + r * 0.12f, c.y + r * 0.18f)
            )
        }
    }
}

@Composable
private fun WeaponWheelOverlay(
    slices: List<WeaponWheelSlice>,
    selectedIndex: Int,
    onSelectSlice: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val count = slices.size.coerceAtLeast(1)
    val wheelRadiusDp = 122.dp
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FrontVoid.copy(alpha = 0.58f))
            .clickable { onDismiss() }
            .testTag("weapon_wheel_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.size(340.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(290.dp)) {
                val r = size.minDimension * 0.44f
                val stepDeg = 360f / count
                for (i in 0 until count) {
                    val isSel = i == selectedIndex
                    val startAngle = -90f + i * stepDeg - stepDeg * 0.5f
                    drawArc(
                        color = if (isSel) FrontAmber.copy(alpha = 0.42f) else FrontSurface.copy(alpha = 0.78f),
                        startAngle = startAngle,
                        sweepAngle = stepDeg - 3f,
                        useCenter = false,
                        style = Stroke(width = if (isSel) 42.dp.toPx() else 32.dp.toPx())
                    )
                }
                drawCircle(
                    color = FrontVoid.copy(alpha = 0.86f),
                    radius = r * 0.52f
                )
                drawCircle(
                    color = FrontAmber.copy(alpha = 0.6f),
                    radius = r * 0.52f,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }

            // Center title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val sel = slices.getOrNull(selectedIndex)
                Text(
                    sel?.label ?: "СНАРЯЖЕНИЕ",
                    color = FrontAmber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Text(
                    sel?.subLabel ?: "L1 / Tab",
                    color = FrontParchment,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Отпустите L1 / Tab",
                    color = FrontMutedText,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Tappable radial slice pills
            slices.forEachIndexed { idx, slice ->
                val angRad = (-Math.PI / 2.0) + idx * (2.0 * Math.PI / count)
                val ox = (cos(angRad) * wheelRadiusDp.value).dp
                val oy = (sin(angRad) * wheelRadiusDp.value).dp
                val isSel = idx == selectedIndex
                Surface(
                    color = when {
                        isSel -> FrontAmber
                        slice.isActive -> FrontSurface.copy(alpha = 0.96f)
                        else -> FrontVoid.copy(alpha = 0.90f)
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .offset(x = ox, y = oy)
                        .border(
                            width = if (isSel || slice.isActive) 1.5.dp else 1.dp,
                            color = if (isSel || slice.isActive) FrontAmber else FrontBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectSlice(idx) }
                        .heightIn(min = 48.dp)
                        .testTag("wheel_slice_$idx")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            slice.label,
                            color = if (isSel) FrontVoid else if (slice.isEnabled) FrontParchment else FrontMutedText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            slice.subLabel,
                            color = if (isSel) FrontVoid.copy(alpha = 0.85f) else FrontMutedText,
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalHudButton(
    label: String,
    onClick: () -> Unit,
    isHighlighted: Boolean = false
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isHighlighted) FrontAmber.copy(alpha = 0.58f) else FrontVoid.copy(alpha = 0.44f),
            contentColor = if (isHighlighted) FrontVoid else FrontParchment
        ),
        modifier = Modifier
            .height(48.dp)
            .border(1.dp, FrontBorder.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onMove: (Float, Float) -> Unit
) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    val maxRadius = 54f
    Box(
        modifier = modifier
            .size(96.dp)
            .background(FrontVoid.copy(alpha = 0.28f), CircleShape)
            .border(1.dp, FrontBorder.copy(alpha = 0.48f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, drag ->
                        change.consume()
                        val next = knob + drag
                        val dist = next.getDistance()
                        knob = if (dist > maxRadius) next * (maxRadius / dist) else next
                        onMove(knob.x / maxRadius, knob.y / maxRadius)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knob.x.roundToInt(), knob.y.roundToInt()) }
                .size(38.dp)
                .background(FrontAmber.copy(alpha = 0.56f), CircleShape)
                .border(1.dp, FrontParchment.copy(alpha = 0.7f), CircleShape)
        )
    }
}
