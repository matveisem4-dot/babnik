package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.content.Ww2CampaignContent
import com.example.data.local.CampaignSaveEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.model.CharacterRole
import com.example.data.model.HistoricalArtifact
import com.example.data.model.HistoricalVehicle
import com.example.data.model.StoryChoice
import com.example.data.model.StoryQuest
import com.example.ui.components.LocalArtwork
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalBadge
import com.example.ui.theme.ArchiveInk
import com.example.ui.theme.ArchivePaper
import com.example.ui.theme.ArchiveSepia
import com.example.ui.theme.BrassOchre
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.DangerAmber
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.FieldOlive
import com.example.ui.theme.MedGreen
import com.example.ui.theme.PtSerifArchiveFont
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TrenchCard

@Composable
fun Ww2ChaptersAndQuestsTab(
    save: CampaignSaveEntity,
    onMakeChoice: (Int, StoryChoice) -> Unit,
    onCompleteQuest: (StoryQuest) -> Unit,
) {
    val activeChapter = Ww2CampaignContent.chapters.getOrElse(save.currentChapterIndex) {
        Ww2CampaignContent.chapters.last()
    }
    val completedQuests = save.completedQuests()
    val decidedIds = save.decisions()
    val ending = save.unlockedEndingId?.let { id -> Ww2CampaignContent.endings.find { it.id == id } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionHeader(
                title = "Сюжетные главы",
                subtitle = "Последовательная история с моральными решениями и последствиями",
                icon = Icons.Filled.AutoStories,
                accentColor = CrimsonBanner,
            )
        }

        if (ending != null) {
            item {
                Surface(
                    color = ArchivePaper,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, BrassOchre),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        TacticalBadge(text = "Финал открыт", accentColor = CrimsonBanner)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = ending.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = ArchiveInk,
                        )
                        Text(
                            text = ending.conditionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = ArchiveSepia,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = ending.epilogue,
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = PtSerifArchiveFont),
                            color = ArchiveInk,
                        )
                    }
                }
            }
        }

        item {
            Surface(
                color = SlatePanel,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, CrimsonBanner.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TacticalBadge(text = "Глава ${activeChapter.romanNumeral} из V", accentColor = CrimsonBanner)
                        TacticalBadge(text = activeChapter.dateLabel, accentColor = BrassOchre)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = activeChapter.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = activeChapter.narrative,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = TrenchCard,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, BrassOchre.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = activeChapter.emotionalBeat,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PtSerifArchiveFont,
                                fontStyle = FontStyle.Italic,
                            ),
                            color = BrassOchre,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    activeChapter.choices.forEach { choice ->
                        val alreadyChosen = choice.id in decidedIds
                        Surface(
                            color = if (alreadyChosen) FieldOlive.copy(alpha = 0.2f) else TrenchCard,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                1.dp,
                                if (alreadyChosen) MedGreen else BrassOchre.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable(enabled = !alreadyChosen && ending == null) {
                                    onMakeChoice(activeChapter.index, choice)
                                }
                                .testTag("choice_${choice.id}"),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (alreadyChosen) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = if (alreadyChosen) MedGreen else BrassOchre,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = choice.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = choice.consequenceSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(
                title = "Задания (${completedQuests.size}/${Ww2CampaignContent.quests.size})",
                subtitle = "Документы, медицина, связь, сопровождение и разведка",
                icon = Icons.Filled.Assignment,
                accentColor = BrassOchre,
            )
        }

        items(Ww2CampaignContent.quests, key = { it.id }) { quest ->
            val done = quest.id in completedQuests
            Surface(
                color = SlatePanel,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, if (done) MedGreen.copy(alpha = 0.55f) else FieldBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TacticalBadge(
                            text = quest.type.label,
                            accentColor = if (done) MedGreen else BrassOchre,
                        )
                        TacticalBadge(
                            text = if (quest.isMainStory) "Сюжет" else "Поручение",
                            accentColor = if (quest.isMainStory) CrimsonBanner else SignalBlue,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = quest.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = quest.briefing,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Последствия: ${quest.consequence}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    if (done) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MedGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Выполнено и записано в журнал", style = MaterialTheme.typography.labelMedium, color = MedGreen)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onCompleteQuest(quest) },
                            border = BorderStroke(1.dp, BrassOchre),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("complete_quest_${quest.id}"),
                        ) {
                            Text("Выполнить задание", color = BrassOchre)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Ww2VehiclesTab(
    save: CampaignSaveEntity,
    onLaunchVehicle: (HistoricalVehicle) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionHeader(
                title = "Военная техника",
                subtitle = "Советские танки и транспорт · Управляемые маршруты снабжения и прорыва",
                icon = Icons.Filled.DirectionsCar,
                accentColor = SignalBlue,
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, FieldBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box {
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
                                Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC111613)))
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "КВ-2 №418 и Т-34-76 №312",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Text(
                            text = "Доступный запас топлива батальона: ${save.fuel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrassOchre,
                        )
                    }
                }
            }
        }

        items(Ww2CampaignContent.vehicles, key = { it.id }) { vehicle ->
            val isActive = save.activeVehicleId == vehicle.id
            Surface(
                color = SlatePanel,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (isActive) SignalBlue else FieldBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${vehicle.name} ${vehicle.hullNumber}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                if (isActive) TacticalBadge("Активна", accentColor = SignalBlue)
                            }
                            Text(
                                text = "${vehicle.category} · ${vehicle.year}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrassOchre,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = vehicle.roleDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SpecBox("Броня", "${vehicle.armorMm} мм", Modifier.weight(1f))
                        SpecBox("Скорость", "${vehicle.maxSpeedKmh} км/ч", Modifier.weight(1f))
                        SpecBox("Экипаж", "${vehicle.crewCount} чел.", Modifier.weight(1f))
                        SpecBox("Расход", "${vehicle.fuelCost}", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Вооружение: ${vehicle.armament}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Маршрут: ${vehicle.routeName} (${vehicle.routeDistanceKm} км)",
                        style = MaterialTheme.typography.bodySmall,
                        color = SignalBlue,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onLaunchVehicle(vehicle) },
                        enabled = save.fuel >= 6,
                        colors = ButtonDefaults.buttonColors(containerColor = SignalBlue),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().testTag("launch_${vehicle.id}"),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (save.fuel >= 6) "Выехать на маршрут" else "Недостаточно топлива")
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = TrenchCard,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, FieldBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
fun Ww2CharactersTab() {
    val hero = Ww2CampaignContent.hero
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionHeader(
                title = "Главный герой и люди фронта",
                subtitle = "Самостоятельный герой, товарищи, медики, связисты и мирные жители",
                icon = Icons.Filled.People,
                accentColor = BrassOchre,
            )
        }

        // Featured Hero Dossier Card
        item {
            Surface(
                color = SlatePanel,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, BrassOchre.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LocalArtwork(
                            drawableRes = R.drawable.img_hero_ww2_portrait,
                            contentDescription = stringResource(R.string.cd_hero_portrait),
                            aspectRatio = 3f / 4f,
                            modifier = Modifier
                                .width(116.dp)
                                .clip(RoundedCornerShape(6.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            TacticalBadge(text = hero.rank, accentColor = CrimsonBanner)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = hero.fullName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "${hero.age} года · ${hero.birthplace}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrassOchre,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "До войны: ${hero.preWarProfession}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = hero.appearanceNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    DossierLine("Семья", hero.family)
                    DossierLine("Почему пошёл воевать", hero.motivation)
                    DossierLine("Личные переживания", hero.innerConflict)
                    DossierLine("Форма и узнаваемая деталь", "${hero.uniformAndGear} ${hero.distinctiveMarker}")
                }
            }
        }

        items(Ww2CampaignContent.characters.drop(1), key = { it.id }) { person ->
            val roleColor = when (person.role) {
                CharacterRole.OFFICER -> CrimsonBanner
                CharacterRole.MEDIC -> MedGreen
                CharacterRole.SIGNALER -> SignalBlue
                CharacterRole.CIVILIAN -> BrassOchre
                CharacterRole.OPPONENT -> DangerAmber
                else -> FieldOlive
            }
            Surface(
                color = SlatePanel,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, FieldBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TacticalBadge(text = person.role.label, accentColor = roleColor)
                        TacticalBadge(text = "${person.age} лет", accentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${person.fullName} — ${person.callsignOrRank}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = person.unitOrHome,
                        style = MaterialTheme.typography.bodySmall,
                        color = BrassOchre,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(text = person.story, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Внешность: ${person.appearance}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Статус ресурса: ${person.visualSlot}",
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldOlive,
                    )
                }
            }
        }
    }
}

@Composable
private fun DossierLine(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = BrassOchre,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun Ww2ArchiveAndJournalTab(
    save: CampaignSaveEntity,
    journal: List<JournalEntryEntity>,
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Artifacts, 1 = Journal
    var readingArtifact by remember { mutableStateOf<HistoricalArtifact?>(null) }
    val collectedIds = save.collectedArtifacts()

    Column(modifier = Modifier.padding(16.dp)) {
        SectionHeader(
            title = "Исторический архив и журнал",
            subtitle = "Письма, фотографии, военные документы, схемы и хроника решений",
            icon = Icons.Filled.HistoryEdu,
            accentColor = BrassOchre,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                label = { Text("Предметы (${collectedIds.size}/${Ww2CampaignContent.artifacts.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrassOchre, selectedLabelColor = Color(0xFF0F1311)),
                modifier = Modifier.testTag("archive_tab_artifacts"),
            )
            FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                label = { Text("Журнал (${journal.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonBanner, selectedLabelColor = Color.White),
                modifier = Modifier.testTag("archive_tab_journal"),
            )
        }
        Spacer(Modifier.height(10.dp))

        if (mode == 0) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(Ww2CampaignContent.artifacts, key = { it.id }) { art ->
                    val unlocked = art.id in collectedIds
                    Surface(
                        color = if (unlocked) ArchivePaper else SlatePanel,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, if (unlocked) BrassOchre else FieldBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = unlocked) { readingArtifact = art },
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TacticalBadge(
                                    text = art.category.label,
                                    accentColor = if (unlocked) ArchiveSepia else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = art.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) ArchiveSepia else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (unlocked) art.title else "Не найдено (${art.category.label})",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (unlocked) ArchiveInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (unlocked) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = art.excerpt,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = PtSerifArchiveFont),
                                    color = ArchiveInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } else {
                                Text(
                                    text = "Исследуйте локации на карте или выполняйте сюжетные главы.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(journal, key = { it.id }) { entry ->
                    Surface(
                        color = SlatePanel,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, FieldBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = BrassOchre, modifier = Modifier.size(16.dp))
                                TacticalBadge(text = entry.tag, accentColor = BrassOchre)
                                Text(
                                    text = entry.locationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = entry.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    readingArtifact?.let { art ->
        Dialog(onDismissRequest = { readingArtifact = null }) {
            Surface(
                color = ArchivePaper,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(2.dp, ArchiveSepia),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = ArchiveSepia, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${art.category.label.uppercase()} · ${art.dateLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArchiveSepia,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = art.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ArchiveInk,
                    )
                    Text(
                        text = "Источник: ${art.authorOrSource}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArchiveSepia,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = art.excerpt,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = PtSerifArchiveFont),
                        color = ArchiveInk,
                    )
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = Color(0xFFE0D5BE),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = art.historicalContext,
                            style = MaterialTheme.typography.bodySmall,
                            color = ArchiveSepia,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { readingArtifact = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ArchiveInk),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Закрыть документ", color = ArchivePaper)
                    }
                }
            }
        }
    }
}
