package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.HistoricalVehicle
import com.example.ui.theme.BrassOchre
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.DangerAmber
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.FieldOlive
import com.example.ui.theme.MedGreen
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TrenchCard

/**
 * Playable tactical vehicle sortie dialog for T-34-76, KV-2, ZiS-5 and BA-64.
 * Lets the player manage pace, detour around shell craters, perform field repairs,
 * and consume actual fuel from the Room campaign save.
 */
@Composable
fun VehicleSortieDialog(
    vehicle: HistoricalVehicle,
    availableFuel: Int,
    onDismiss: () -> Unit,
    onComplete: (fuelUsed: Int, hullRemaining: Int, repairedInField: Boolean) -> Unit,
) {
    var progressKm by remember { mutableIntStateOf(0) }
    var hull by remember { mutableIntStateOf(100) }
    var fuelSpent by remember { mutableIntStateOf(0) }
    var repaired by remember { mutableStateOf(false) }
    var radioLog by remember {
        mutableStateOf("Экипаж на местах. Двигатель прогрет. Выберите режим движения по маршруту «${vehicle.routeName}».")
    }
    var stepIndex by remember { mutableIntStateOf(0) }

    val arrived = progressKm >= vehicle.routeDistanceKm
    val fuelRemaining = (availableFuel - fuelSpent).coerceAtLeast(0)
    val baseStepFuel = (vehicle.fuelCost / 3).coerceAtLeast(2)

    fun advance(mode: String) {
        if (arrived) return
        stepIndex++
        val (kmGain, fuelDelta, hullDelta, msg) = when (mode) {
            "careful" -> listOf(2, baseStepFuel, 2, "Малый ход: экипаж аккуратно обходит размытые колеи и воронки.")
            "march" -> listOf(3, baseStepFuel + 1, if (stepIndex % 2 == 0) 10 else 4, "Походный марш: ровный ход дизеля, впереди выбоины у переправы.")
            else -> listOf(4, baseStepFuel + 3, 14, "Рывок по грейдеру: высокая скорость, нагрузка на ходовую и расход топлива.")
        }
        val safeKm = (kmGain as Int)
        val fCost = (fuelDelta as Int).coerceAtMost(fuelRemaining)
        val hDrop = if (vehicle.armorMm >= 45) (hullDelta as Int) / 2 else (hullDelta as Int)
        progressKm = (progressKm + safeKm).coerceAtMost(vehicle.routeDistanceKm)
        fuelSpent += fCost
        hull = (hull - hDrop).coerceAtLeast(25)
        radioLog = if (progressKm >= vehicle.routeDistanceKm) {
            "Прибытие! ${vehicle.name} ${vehicle.hullNumber} вышел к цели: ${vehicle.cargoLabel}."
        } else {
            msg as String
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SlatePanel,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.5.dp, SignalBlue.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.DirectionsCar,
                        contentDescription = null,
                        tint = SignalBlue,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${vehicle.name} ${vehicle.hullNumber}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = vehicle.routeName,
                            style = MaterialTheme.typography.bodySmall,
                            color = BrassOchre,
                        )
                    }
                    TacticalBadge(text = vehicle.cargoLabel, accentColor = FieldOlive)
                }

                Spacer(Modifier.height(14.dp))

                // Progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Пройдено: $progressKm / ${vehicle.routeDistanceKm} км",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (arrived) "ЦЕЛЬ ДОСТИГНУТА" else "В ПУТИ",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (arrived) MedGreen else BrassOchre,
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (progressKm.toFloat() / vehicle.routeDistanceKm.toFloat()).coerceIn(0f, 1f) },
                    color = if (arrived) MedGreen else SignalBlue,
                    trackColor = TrenchCard,
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                )

                Spacer(Modifier.height(12.dp))

                // Gauges row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GaugeCard(
                        icon = Icons.Filled.Shield,
                        label = "Прочность",
                        value = "$hull%",
                        color = if (hull >= 60) MedGreen else DangerAmber,
                        modifier = Modifier.weight(1f),
                    )
                    GaugeCard(
                        icon = Icons.Filled.LocalGasStation,
                        label = "Топливо",
                        value = "$fuelRemaining",
                        color = if (fuelRemaining >= 15) BrassOchre else CrimsonBanner,
                        modifier = Modifier.weight(1f),
                    )
                    GaugeCard(
                        icon = Icons.Filled.Speed,
                        label = "Макс. км/ч",
                        value = "${vehicle.maxSpeedKmh}",
                        color = SignalBlue,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(12.dp))

                Surface(
                    color = TrenchCard,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, FieldBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = radioLog,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))

                if (!arrived) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(
                            onClick = { advance("careful") },
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, FieldOlive),
                            modifier = Modifier.weight(1f).testTag("drive_careful_button"),
                        ) {
                            Text("Малый ход", style = MaterialTheme.typography.labelSmall, color = FieldOlive, maxLines = 1)
                        }
                        Button(
                            onClick = { advance("march") },
                            colors = ButtonDefaults.buttonColors(containerColor = SignalBlue),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).testTag("drive_march_button"),
                        ) {
                            Text("Марш", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { advance("dash") },
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, DangerAmber),
                            modifier = Modifier.weight(1f).testTag("drive_dash_button"),
                        ) {
                            Text("Рывок", style = MaterialTheme.typography.labelSmall, color = DangerAmber, maxLines = 1)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = {
                                hull = (hull + 20).coerceAtMost(100)
                                repaired = true
                                radioLog = "Экипаж подтянул траки и проверил шланги — прочность восстановлена (+20%)."
                            },
                            enabled = hull < 100,
                        ) {
                            Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Полевой ремонт")
                        }
                        TextButton(onClick = onDismiss) {
                            Text("Отмена")
                        }
                    }
                } else {
                    Button(
                        onClick = { onComplete(fuelSpent, hull, repaired) },
                        colors = ButtonDefaults.buttonColors(containerColor = MedGreen),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().testTag("complete_sortie_button"),
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Завершить выезд и сохранить")
                    }
                }
            }
        }
    }
}

@Composable
private fun GaugeCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = TrenchCard,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, FieldBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
