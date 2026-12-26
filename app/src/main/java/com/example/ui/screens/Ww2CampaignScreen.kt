package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.Ww2CampaignContent
import com.example.data.local.CampaignSaveEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.model.HistoricalVehicle
import com.example.data.model.MapLocation
import com.example.data.model.StoryChoice
import com.example.data.model.StoryQuest
import com.example.ui.Ww2Tab
import com.example.ui.components.InteractiveTacticalMap
import com.example.ui.components.LocationDetailSheet
import com.example.ui.components.ResourceMeterStrip
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalBadge
import com.example.ui.components.VehicleSortieDialog
import com.example.ui.components.iconForLocationType
import com.example.ui.theme.BrassOchre
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.MedGreen
import com.example.ui.theme.ObsidianMap
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TrenchCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Ww2CampaignScreen(
    save: CampaignSaveEntity,
    journal: List<JournalEntryEntity>,
    activeTab: Ww2Tab,
    onSelectTab: (Ww2Tab) -> Unit,
    onBackToMenu: () -> Unit,
    onTravel: (MapLocation) -> Unit,
    onMakeChoice: (Int, StoryChoice) -> Unit,
    onCompleteQuest: (StoryQuest) -> Unit,
    onCollectArtifact: (String, String, String) -> Unit,
    onCompleteSortie: (HistoricalVehicle, Int, Int, Boolean) -> Unit,
    onLaunchShooter: () -> Unit,
) {
    BackHandler {
        if (activeTab != Ww2Tab.MAP) onSelectTab(Ww2Tab.MAP) else onBackToMenu()
    }

    var selectedLocation by remember { mutableStateOf<MapLocation?>(null) }
    var activeSortieVehicle by remember { mutableStateOf<HistoricalVehicle?>(null) }

    val tabIcons = mapOf(
        Ww2Tab.MAP to Icons.Filled.Map,
        Ww2Tab.CHAPTERS to Icons.Filled.AutoStories,
        Ww2Tab.VEHICLES to Icons.Filled.DirectionsCar,
        Ww2Tab.PEOPLE to Icons.Filled.People,
        Ww2Tab.ARCHIVE to Icons.Filled.HistoryEdu,
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = ObsidianMap,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SlatePanel,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBackToMenu,
                            modifier = Modifier.testTag("ww2_back_to_menu_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = "EASTERN FRONT",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Дмитрий Соколов · Глава ${Ww2CampaignContent.chapters.getOrNull(save.currentChapterIndex)?.romanNumeral ?: "I"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassOchre,
                                maxLines = 1,
                            )
                        }
                    },
                    actions = {
                        androidx.compose.material3.Button(
                            onClick = onLaunchShooter,
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = CrimsonBanner,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.padding(end = 8.dp).testTag("ww2_launch_shooter_button"),
                        ) {
                            Text("3D БОЙ", style = MaterialTheme.typography.labelLarge)
                        }
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SlatePanel,
                        tonalElevation = 0.dp,
                    ) {
                        Ww2Tab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcons[tab] ?: Icons.Filled.Map,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = BrassOchre,
                                    indicatorColor = CrimsonBanner,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("ww2_nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SlatePanel,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Ww2Tab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { onSelectTab(tab) },
                                icon = { Icon(tabIcons[tab] ?: Icons.Filled.Map, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = BrassOchre,
                                    indicatorColor = CrimsonBanner,
                                ),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    // Persistent tactical resource strip
                    ResourceMeterStrip(
                        morale = save.morale,
                        supplies = save.supplies,
                        fuel = save.fuel,
                        medkits = save.medkits,
                        civiliansSaved = save.civiliansSaved,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )

                    when (activeTab) {
                        Ww2Tab.MAP -> Ww2MapTab(
                            save = save,
                            onSelectLocation = { selectedLocation = it },
                        )
                        Ww2Tab.CHAPTERS -> Ww2ChaptersAndQuestsTab(
                            save = save,
                            onMakeChoice = onMakeChoice,
                            onCompleteQuest = onCompleteQuest,
                        )
                        Ww2Tab.VEHICLES -> Ww2VehiclesTab(
                            save = save,
                            onLaunchVehicle = { activeSortieVehicle = it },
                        )
                        Ww2Tab.PEOPLE -> Ww2CharactersTab()
                        Ww2Tab.ARCHIVE -> Ww2ArchiveAndJournalTab(save = save, journal = journal)
                    }
                }
            }
        }
    }

    selectedLocation?.let { loc ->
        val linkedQuest = loc.linkedQuestId?.let { id -> Ww2CampaignContent.quests.find { it.id == id } }
        val linkedArt = loc.linkedArtifactId?.let { id -> Ww2CampaignContent.artifacts.find { it.id == id } }
        val linkedVeh = loc.linkedVehicleId?.let { id -> Ww2CampaignContent.vehicles.find { it.id == id } }
        LocationDetailSheet(
            location = loc,
            isCurrent = save.currentLocationId == loc.id,
            isLiberated = loc.id in save.liberatedLocations(),
            questTitle = linkedQuest?.title,
            questCompleted = linkedQuest?.id in save.completedQuests(),
            artifactTitle = linkedArt?.title,
            artifactCollected = linkedArt?.id in save.collectedArtifacts(),
            vehicleTitle = linkedVeh?.name,
            onDismiss = { selectedLocation = null },
            onTravel = { onTravel(loc) },
            onCompleteQuest = linkedQuest?.let { q -> { onCompleteQuest(q) } },
            onCollectArtifact = linkedArt?.let { a -> { onCollectArtifact(a.id, a.title, a.locationId) } },
            onOpenVehicle = linkedVeh?.let { v -> { activeSortieVehicle = v } },
        )
    }

    activeSortieVehicle?.let { veh ->
        VehicleSortieDialog(
            vehicle = veh,
            availableFuel = save.fuel,
            onDismiss = { activeSortieVehicle = null },
            onComplete = { fuelUsed, hull, repaired ->
                onCompleteSortie(veh, fuelUsed, hull, repaired)
                activeSortieVehicle = null
            },
        )
    }
}

@Composable
private fun Ww2MapTab(
    save: CampaignSaveEntity,
    onSelectLocation: (MapLocation) -> Unit,
) {
    val visited = save.visitedLocations()
    val liberated = save.liberatedLocations()
    val exploredPct = ((visited.size.toFloat() / Ww2CampaignContent.locations.size.toFloat()) * 100f)
        .toInt()
        .coerceIn(0, 100)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            SectionHeader(
                title = "Восточный фронт — Карта сектора",
                subtitle = "Нажмите на метку локации или выберите из списка ниже",
                icon = Icons.Filled.Map,
                accentColor = CrimsonBanner,
            )
        }
        item {
            InteractiveTacticalMap(
                mapDrawableRes = R.drawable.img_eastern_front_map,
                locations = Ww2CampaignContent.locations,
                currentLocationId = save.currentLocationId,
                liberatedLocations = liberated,
                visitedLocations = visited,
                onSelectLocation = onSelectLocation,
                regionLabel = "Сектор: Орлово",
                exploredPercent = exploredPct,
            )
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "ЛОКАЦИИ СЕКТОРА (${Ww2CampaignContent.locations.size})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        items(Ww2CampaignContent.locations, key = { it.id }) { loc ->
            val isCurrent = loc.id == save.currentLocationId
            val isLib = loc.id in liberated
            Surface(
                color = if (isCurrent) TrenchCard else SlatePanel,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(
                    1.dp,
                    when {
                        isCurrent -> CrimsonBanner
                        isLib -> MedGreen.copy(alpha = 0.55f)
                        else -> FieldBorder
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectLocation(loc) }
                    .testTag("list_loc_${loc.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = iconForLocationType(loc.type),
                        contentDescription = loc.type.label,
                        tint = when {
                            isCurrent -> CrimsonBanner
                            isLib -> MedGreen
                            loc.linkedVehicleId != null -> SignalBlue
                            else -> BrassOchre
                        },
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = loc.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${loc.type.label} · ${loc.sectorLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    when {
                        isCurrent -> TacticalBadge("Вы здесь", CrimsonBanner)
                        isLib -> TacticalBadge("Свободна", MedGreen)
                        loc.linkedVehicleId != null -> TacticalBadge("Техника", SignalBlue)
                        loc.linkedQuestId != null -> TacticalBadge("Задание", BrassOchre)
                    }
                }
            }
        }
    }
}
