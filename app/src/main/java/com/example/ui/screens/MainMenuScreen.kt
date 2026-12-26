package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.MorozovCampaignContent
import com.example.data.content.Ww2CampaignContent
import com.example.data.local.CampaignSaveEntity
import com.example.data.model.CampaignId
import com.example.ui.components.LocalArtwork
import com.example.ui.components.TacticalBadge
import com.example.ui.theme.BrassOchre
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.FieldOlive
import com.example.ui.theme.ObsidianMap
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TrenchCard

@Composable
fun MainMenuScreen(
    ww2Save: CampaignSaveEntity?,
    morozovSave: CampaignSaveEntity?,
    onOpenCampaign: (CampaignId) -> Unit,
    onOpenShooter: () -> Unit,
    onResetCampaign: (CampaignId) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingReset by remember { mutableStateOf<CampaignId?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF141A16), ObsidianMap, Color(0xFF0A0D0B))
                )
            )
    ) {
        // Subtle cartographic grid & compass reticle behind the menu
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 64.dp.toPx()
            val gridColor = Color(0x149CA49A)
            var x = 0f
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
            drawCircle(
                color = Color(0x12D6A84E),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.85f, size.height * 0.14f),
                style = Stroke(width = 1.5f),
            )
            drawCircle(
                color = Color(0x10C93B2B),
                radius = size.minDimension * 0.25f,
                center = Offset(size.width * 0.85f, size.height * 0.14f),
                style = Stroke(width = 1.2f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.widthIn(max = 680.dp)) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        color = CrimsonBanner,
                        shape = RoundedCornerShape(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MilitaryTech,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(8.dp).size(24.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.menu_title),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.menu_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // PROMINENT 3D SHOOTER LAUNCH CARD (Abandoned Factory glTF)
                Surface(
                    color = Color(0xFF281513),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, CrimsonBanner),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TacticalBadge(text = "3D ШУТЕР · FPS", accentColor = CrimsonBanner)
                            TacticalBadge(text = "Abandoned Factory (glTF)", accentColor = BrassOchre)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "ШТУРМ ЗАБРОШЕННОЙ ФАБРИКИ",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Настоящий 3D-бой с вашей моделью scene.gltf и текстурами из папки textures: ППШ-41, винтовка Мосина, 3 волны противников, Т-34 и КВ-2 во дворе.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onOpenShooter,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonBanner,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("launch_3d_shooter_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MilitaryTech,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ИГРАТЬ — 3D ШУТЕР",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // NEW EXPANSION CARD: WWII — EASTERN FRONT
                val ww2Chapter = ww2Save?.let {
                    Ww2CampaignContent.chapters.getOrNull(it.currentChapterIndex)
                } ?: Ww2CampaignContent.chapters.first()
                val ww2Liberated = ww2Save?.liberatedLocations()?.size ?: 1
                val ww2Artifacts = ww2Save?.collectedArtifacts()?.size ?: 1

                Surface(
                    color = SlatePanel,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, CrimsonBanner.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            LocalArtwork(
                                drawableRes = R.drawable.img_t34_kv2_scene,
                                contentDescription = stringResource(R.string.cd_tank_column),
                                aspectRatio = 16f / 9f,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color(0xCC121614))
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TacticalBadge(text = "Новое расширение", accentColor = CrimsonBanner)
                                TacticalBadge(text = "1941–1943", accentColor = BrassOchre)
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.ww2_title),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                )
                                Text(
                                    text = "«${stringResource(R.string.ww2_subtitle)}»",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrassOchre,
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Новый главный герой — ст. сержант Дмитрий Соколов. 11 исторических локаций, 5 сюжетных глав, 9 заданий с последствиями, техника (КВ-2, Т-34-76, ЗИС-5, БА-64) и архив документов.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CampaignMetricChip(
                                    label = "Глава ${ww2Chapter.romanNumeral}/V",
                                    modifier = Modifier.weight(1f),
                                )
                                CampaignMetricChip(
                                    label = "Архив: $ww2Artifacts/${Ww2CampaignContent.artifacts.size}",
                                    modifier = Modifier.weight(1f),
                                )
                                CampaignMetricChip(
                                    label = "Секторы: $ww2Liberated",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { onOpenCampaign(CampaignId.WW2_EASTERN_FRONT) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CrimsonBanner,
                                        contentColor = Color.White,
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_ww2_campaign_button"),
                                ) {
                                    Text(
                                        text = "Открыть кампанию",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                OutlinedButton(
                                    onClick = { pendingReset = CampaignId.WW2_EASTERN_FRONT },
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, FieldBorder),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                    modifier = Modifier.testTag("reset_ww2_button"),
                                ) {
                                    Icon(Icons.Filled.RestartAlt, contentDescription = "Начать WWII заново", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // PRESERVED CAMPAIGN CARD: ALEXEY MOROZOV
                val morQuests = morozovSave?.completedQuests()?.size ?: 0
                Surface(
                    color = SlatePanel,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, FieldOlive.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            LocalArtwork(
                                drawableRes = R.drawable.img_hero_morozov_banner,
                                contentDescription = stringResource(R.string.cd_morozov_banner),
                                aspectRatio = 21f / 9f,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color(0xCC121614))
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TacticalBadge(text = "Сохранена", accentColor = FieldOlive)
                                TacticalBadge(text = "Каменский · 42%", accentColor = BrassOchre)
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.morozov_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = MorozovCampaignContent.CAMPAIGN_TITLE,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = FieldOlive,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Отдельное сохранение · Выполнено заданий: $morQuests/${MorozovCampaignContent.quests.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { onOpenCampaign(CampaignId.MOROZOV) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FieldOlive,
                                        contentColor = Color.White,
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_morozov_campaign_button"),
                                ) {
                                    Text(
                                        text = "Продолжить за Алексея",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                OutlinedButton(
                                    onClick = { pendingReset = CampaignId.MOROZOV },
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, FieldBorder),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                    modifier = Modifier.testTag("reset_morozov_button"),
                                ) {
                                    Icon(Icons.Filled.RestartAlt, contentDescription = "Начать Каменск заново", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Historical & Neutrality Note
                Surface(
                    color = TrenchCard,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, FieldBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.HistoryEdu,
                            contentDescription = null,
                            tint = BrassOchre,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.history_notice),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = FieldOlive, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Локальные сохранения разделены: Room БД хранит каждую кампанию отдельно.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FieldOlive,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingReset?.let { target ->
        val name = if (target == CampaignId.WW2_EASTERN_FRONT) {
            "WORLD WAR II — EASTERN FRONT"
        } else {
            "Кампания Алексея Морозова"
        }
        AlertDialog(
            onDismissRequest = { pendingReset = null },
            containerColor = SlatePanel,
            title = { Text("Начать заново?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "Будет сброшен только прогресс кампании «$name». Вторая кампания и её сохранения останутся нетронутыми.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetCampaign(target)
                        pendingReset = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonBanner),
                ) {
                    Text("Сбросить")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingReset = null }) { Text("Отмена") }
            },
        )
    }
}

@Composable
private fun CampaignMetricChip(label: String, modifier: Modifier = Modifier) {
    Surface(
        color = TrenchCard,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, FieldBorder),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        )
    }
}
