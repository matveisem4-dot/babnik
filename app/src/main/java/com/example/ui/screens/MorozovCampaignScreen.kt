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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.MorozovCampaignContent
import com.example.data.local.CampaignSaveEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.model.MapLocation
import com.example.data.model.StoryChoice
import com.example.data.model.StoryQuest
import com.example.ui.MorozovTab
import com.example.ui.components.InteractiveTacticalMap
import com.example.ui.components.LocalArtwork
import com.example.ui.components.LocationDetailSheet
import com.example.ui.components.ResourceMeterStrip
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalBadge
import com.example.ui.components.iconForLocationType
import com.example.ui.theme.BrassOchre
import com.example.ui.theme.CrimsonBanner
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.FieldOlive
import com.example.ui.theme.MedGreen
import com.example.ui.theme.ObsidianMap
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TrenchCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorozovCampaignScreen(
    save: CampaignSaveEntity,
    journal: List<JournalEntryEntity>,
    activeTab: MorozovTab,
    onSelectTab: (MorozovTab) -> Unit,
    onBackToMenu: () -> Unit,
    onTravel: (MapLocation) -> Unit,
    onMakeChoice: (Int, StoryChoice) -> Unit,
    onCompleteQuest: (StoryQuest) -> Unit,
    onCollectArtifact: (String, String, String) -> Unit,
    onLaunchShooter: () -> Unit,
) {
    BackHandler {
        if (activeTab != MorozovTab.MAP) onSelectTab(MorozovTab.MAP) else onBackToMenu()
    }

    var selectedLocation by remember { mutableStateOf<MapLocation?>(null) }

    val tabIcons = mapOf(
        MorozovTab.MAP to Icons.Filled.Map,
        MorozovTab.QUESTS to Icons.Filled.Assignment,
        MorozovTab.INVENTORY to Icons.Filled.Backpack,
        MorozovTab.HERO to Icons.Filled.Person,
        MorozovTab.JOURNAL to Icons.Filled.MenuBook,
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = ObsidianMap,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SlatePanel),
                    navigationIcon = {
                        IconButton(
                            onClick = onBackToMenu,
                            modifier = Modifier.testTag("morozov_back_to_menu_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                        }
                    },
                    title = {
                        Column {
                            Text("КАМЕНСКИЙ РУБЕЖ", style = MaterialTheme.typography.titleLarge)
                            Text("Алексей Морозов · Оригинальная кампания", style = MaterialTheme.typography.labelSmall, color = FieldOlive)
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
                            modifier = Modifier.padding(end = 8.dp).testTag("morozov_launch_shooter_button"),
                        ) {
                            Text("3D БОЙ", style = MaterialTheme.typography.labelLarge)
                        }
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = SlatePanel, tonalElevation = 0.dp) {
                        MorozovTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { onSelectTab(tab) },
                                icon = { Icon(tabIcons[tab] ?: Icons.Filled.Map, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = FieldOlive,
                                    indicatorColor = FieldOlive,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(containerColor = SlatePanel, modifier = Modifier.fillMaxHeight()) {
                        MorozovTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { onSelectTab(tab) },
                                icon = { Icon(tabIcons[tab] ?: Icons.Filled.Map, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(selectedIconColor = Color.White, indicatorColor = FieldOlive),
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    ResourceMeterStrip(
                        morale = save.morale,
                        supplies = save.supplies,
                        fuel = save.fuel,
                        medkits = save.medkits,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                    when (activeTab) {
                        MorozovTab.MAP -> LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            item {
                                SectionHeader(
                                    title = "Карта мира — Каменск",
                                    subtitle = "Все оригинальные локации и метки сохранены",
                                    icon = Icons.Filled.Map,
                                    accentColor = FieldOlive,
                                )
                            }
                            item {
                                InteractiveTacticalMap(
                                    mapDrawableRes = R.drawable.img_kamensk_map,
                                    locations = MorozovCampaignContent.locations,
                                    currentLocationId = save.currentLocationId,
                                    liberatedLocations = save.liberatedLocations(),
                                    visitedLocations = save.visitedLocations(),
                                    onSelectLocation = { selectedLocation = it },
                                    aspectRatio = 3f / 2f,
                                    regionLabel = "Регион: Каменский",
                                    exploredPercent = 42,
                                )
                            }
                            items(MorozovCampaignContent.locations, key = { it.id }) { loc ->
                                val isCurrent = loc.id == save.currentLocationId
                                Surface(
                                    color = if (isCurrent) TrenchCard else SlatePanel,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, if (isCurrent) FieldOlive else FieldBorder),
                                    modifier = Modifier.fillMaxWidth().clickable { selectedLocation = loc },
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(iconForLocationType(loc.type), contentDescription = loc.type.label, tint = if (isCurrent) FieldOlive else BrassOchre, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(loc.name, style = MaterialTheme.typography.titleMedium)
                                            Text(loc.type.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if (isCurrent) TacticalBadge("Здесь", FieldOlive)
                                    }
                                }
                            }
                        }

                        MorozovTab.QUESTS -> LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item {
                                SectionHeader("Задания Алексея Морозова", "Оригинальная сюжетная линия сохранена", Icons.Filled.Assignment, FieldOlive)
                            }
                            item {
                                val chapter = MorozovCampaignContent.chapters.first()
                                Surface(
                                    color = SlatePanel,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, FieldOlive),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(chapter.title, style = MaterialTheme.typography.headlineMedium)
                                        Spacer(Modifier.height(6.dp))
                                        Text(chapter.narrative, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(8.dp))
                                        chapter.choices.forEach { choice ->
                                            val chosen = choice.id in save.decisions()
                                            OutlinedButton(
                                                onClick = { onMakeChoice(0, choice) },
                                                enabled = !chosen,
                                                border = BorderStroke(1.dp, if (chosen) MedGreen else BrassOchre),
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                            ) {
                                                Text(choice.label, color = if (chosen) MedGreen else BrassOchre)
                                            }
                                        }
                                    }
                                }
                            }
                            items(MorozovCampaignContent.quests, key = { it.id }) { q ->
                                val done = q.id in save.completedQuests()
                                Surface(color = SlatePanel, shape = RoundedCornerShape(6.dp), border = BorderStroke(1.dp, if (done) MedGreen else FieldBorder), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(q.title, style = MaterialTheme.typography.titleLarge)
                                        Text(q.briefing, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.height(8.dp))
                                        if (done) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MedGreen, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Выполнено", color = MedGreen, style = MaterialTheme.typography.labelMedium)
                                            }
                                        } else {
                                            OutlinedButton(onClick = { onCompleteQuest(q) }, border = BorderStroke(1.dp, FieldOlive)) {
                                                Text("Выполнить", color = FieldOlive)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        MorozovTab.INVENTORY -> LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            item { SectionHeader("Снаряжение Алексея", "Личный рюкзак и припасы региона", Icons.Filled.Backpack, BrassOchre) }
                            items(MorozovCampaignContent.inventory, key = { it.id }) { item ->
                                Surface(color = SlatePanel, shape = RoundedCornerShape(6.dp), border = BorderStroke(1.dp, FieldBorder), modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                                            Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        TacticalBadge("×${item.quantity}", BrassOchre)
                                    }
                                }
                            }
                        }

                        MorozovTab.HERO -> LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item {
                                val hero = MorozovCampaignContent.hero
                                Surface(color = SlatePanel, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, FieldOlive), modifier = Modifier.fillMaxWidth()) {
                                    Column {
                                        LocalArtwork(R.drawable.img_hero_morozov_banner, stringResource(R.string.cd_morozov_banner), aspectRatio = 16f / 9f, modifier = Modifier.fillMaxWidth())
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            TacticalBadge(hero.rank, FieldOlive)
                                            Spacer(Modifier.height(6.dp))
                                            Text(hero.fullName, style = MaterialTheme.typography.headlineLarge)
                                            Text("${hero.age} года · ${hero.birthplace}", style = MaterialTheme.typography.bodySmall, color = BrassOchre)
                                            Spacer(Modifier.height(8.dp))
                                            Text(hero.motivation, style = MaterialTheme.typography.bodyMedium)
                                            Spacer(Modifier.height(6.dp))
                                            Text(hero.uniformAndGear, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }

                        MorozovTab.JOURNAL -> LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            item { SectionHeader("Журнал Каменска", "Сохранения Алексея Морозова", Icons.Filled.MenuBook, CrimsonBanner) }
                            items(journal, key = { it.id }) { entry ->
                                Surface(color = SlatePanel, shape = RoundedCornerShape(6.dp), border = BorderStroke(1.dp, FieldBorder), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        TacticalBadge(entry.tag, FieldOlive)
                                        Spacer(Modifier.height(4.dp))
                                        Text(entry.title, style = MaterialTheme.typography.titleMedium)
                                        Text(entry.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedLocation?.let { loc ->
        val linkedQuest = loc.linkedQuestId?.let { id -> MorozovCampaignContent.quests.find { it.id == id } }
        val linkedArt = loc.linkedArtifactId?.let { id -> MorozovCampaignContent.artifacts.find { it.id == id } }
        LocationDetailSheet(
            location = loc,
            isCurrent = save.currentLocationId == loc.id,
            isLiberated = loc.id in save.liberatedLocations(),
            questTitle = linkedQuest?.title,
            questCompleted = linkedQuest?.id in save.completedQuests(),
            artifactTitle = linkedArt?.title,
            artifactCollected = linkedArt?.id in save.collectedArtifacts(),
            vehicleTitle = null,
            onDismiss = { selectedLocation = null },
            onTravel = { onTravel(loc) },
            onCompleteQuest = linkedQuest?.let { q -> { onCompleteQuest(q) } },
            onCollectArtifact = linkedArt?.let { a -> { onCollectArtifact(a.id, a.title, a.locationId) } },
            onOpenVehicle = null,
        )
    }
}
