package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LocationType
import com.example.data.model.MapLocation
import com.example.ui.theme.BrassOchre
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.FieldOlive
import com.example.ui.theme.MedGreen
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TrenchCard
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveTacticalMap(
    @DrawableRes mapDrawableRes: Int,
    locations: List<MapLocation>,
    currentLocationId: String,
    liberatedLocations: Set<String>,
    visitedLocations: Set<String>,
    onSelectLocation: (MapLocation) -> Unit,
    aspectRatio: Float = 16f / 9f,
    regionLabel: String,
    exploredPercent: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = SlatePanel,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, FieldBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()

                LocalArtwork(
                    drawableRes = mapDrawableRes,
                    contentDescription = stringResource(R.string.cd_campaign_map),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                locations.forEach { loc ->
                    val isCurrent = loc.id == currentLocationId
                    val isLiberated = loc.id in liberatedLocations
                    val isVisited = loc.id in visitedLocations

                    val pinColor = when {
                        isCurrent -> CrimsonBanner
                        isLiberated -> MedGreen
                        loc.isSecret -> Color(0xFF7D8580)
                        loc.linkedVehicleId != null -> SignalBlue
                        loc.linkedQuestId != null -> BrassOchre
                        isVisited -> FieldOlive
                        else -> Color(0xFFB5B9B2)
                    }

                    val touchHalfPx = (24.dp.value * androidx.compose.ui.platform.LocalDensity.current.density)
                    val offsetX = (loc.mapX * widthPx - touchHalfPx).roundToInt()
                    val offsetY = (loc.mapY * heightPx - touchHalfPx).roundToInt()

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset { IntOffset(offsetX, offsetY) }
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clickable { onSelectLocation(loc) }
                            .testTag("map_pin_${loc.id}"),
                    ) {
                        if (isCurrent) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, CrimsonBanner.copy(alpha = 0.8f), CircleShape)
                                    .background(CrimsonBanner.copy(alpha = 0.22f))
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(pinColor)
                                .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                        ) {
                            Icon(
                                imageVector = iconForLocationType(loc.type),
                                contentDescription = loc.name,
                                tint = Color(0xFF0F1311),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }

                // Region exploration badge bottom-right (inspired by screenshot)
                Surface(
                    color = Color(0xCC121714),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, FieldBorder),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                        Text(
                            text = regionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Исследовано: $exploredPercent%",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassOchre,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Compact legend strip
        Surface(
            color = TrenchCard,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, FieldBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            FlowRow(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LegendDot(CrimsonBanner, "Отряд здесь")
                LegendDot(BrassOchre, "Задание")
                LegendDot(MedGreen, "Освобождено")
                LegendDot(SignalBlue, "Техника")
                LegendDot(Color(0xFF7D8580), "Секретно")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDetailSheet(
    location: MapLocation,
    isCurrent: Boolean,
    isLiberated: Boolean,
    questTitle: String?,
    questCompleted: Boolean,
    artifactTitle: String?,
    artifactCollected: Boolean,
    vehicleTitle: String?,
    onDismiss: () -> Unit,
    onTravel: () -> Unit,
    onCompleteQuest: (() -> Unit)?,
    onCollectArtifact: (() -> Unit)?,
    onOpenVehicle: (() -> Unit)?,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlatePanel,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TacticalBadge(
                    text = location.type.label,
                    accentColor = if (isLiberated) MedGreen else BrassOchre,
                )
                TacticalBadge(
                    text = location.sectorLabel,
                    accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (isLiberated) {
                    TacticalBadge(text = "Освобождено", accentColor = MedGreen)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = location.name,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = location.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                color = TrenchCard,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, FieldBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Историческая справка",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrassOchre,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = location.historicalNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Quick Actions inside location
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        onTravel()
                        onDismiss()
                    },
                    enabled = !isCurrent,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonBanner),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (isCurrent) Icons.Filled.CheckCircle else Icons.Filled.Flag,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isCurrent) "Отряд здесь" else "Отправиться",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (onOpenVehicle != null && vehicleTitle != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenVehicle()
                        },
                        border = BorderStroke(1.dp, SignalBlue),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = SignalBlue,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(vehicleTitle, color = SignalBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            if (questTitle != null && !questCompleted && onCompleteQuest != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onCompleteQuest()
                        onDismiss()
                    },
                    border = BorderStroke(1.dp, BrassOchre),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Выполнить задание: $questTitle",
                        color = BrassOchre,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (artifactTitle != null && !artifactCollected && onCollectArtifact != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onCollectArtifact()
                        onDismiss()
                    },
                    border = BorderStroke(1.dp, FieldOlive),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Забрать в архив: $artifactTitle",
                        color = FieldOlive,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

fun iconForLocationType(type: LocationType): ImageVector = when (type) {
    LocationType.STORY -> Icons.Filled.Flag
    LocationType.VILLAGE -> Icons.Filled.Home
    LocationType.RUINED_CITY -> Icons.Filled.AccountBalance
    LocationType.FOREST -> Icons.Filled.Forest
    LocationType.CAMP -> Icons.Filled.Security
    LocationType.RAILWAY -> Icons.Filled.Train
    LocationType.HOSPITAL -> Icons.Filled.LocalHospital
    LocationType.INDUSTRIAL -> Icons.Filled.Factory
    LocationType.FACTORY -> Icons.Filled.Factory
    LocationType.FORTIFICATION -> Icons.Filled.Security
    LocationType.CROSSING -> Icons.Filled.Water
    LocationType.SECRET -> Icons.Filled.Lock
    LocationType.BASE -> Icons.Filled.Place
}
