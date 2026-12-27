package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CampaignId
import com.example.ui.ActiveScreen
import com.example.ui.MainViewModel
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MorozovCampaignScreen
import com.example.ui.screens.Ww2CampaignScreen
import com.example.ui.theme.LastFrontTheme
import com.example.ui.theme.ObsidianMap

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        setContent {
            LastFrontTheme {
                val activeScreen by viewModel.activeScreen.collectAsStateWithLifecycle()
                val ww2Save by viewModel.ww2Save.collectAsStateWithLifecycle()
                val morozovSave by viewModel.morozovSave.collectAsStateWithLifecycle()
                val ww2Journal by viewModel.ww2Journal.collectAsStateWithLifecycle()
                val morozovJournal by viewModel.morozovJournal.collectAsStateWithLifecycle()
                val ww2Tab by viewModel.ww2Tab.collectAsStateWithLifecycle()
                val morozovTab by viewModel.morozovTab.collectAsStateWithLifecycle()
                val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }
                LaunchedEffect(snackbarMsg) {
                    snackbarMsg?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.consumeSnackbar()
                    }
                }

                Scaffold(
                    containerColor = ObsidianMap,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                ) { _ ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        Crossfade(targetState = activeScreen, label = "screen_transition") { screen ->
                            when (screen) {
                                ActiveScreen.MAIN_MENU -> MainMenuScreen(
                                    ww2Save = ww2Save,
                                    morozovSave = morozovSave,
                                    onOpenCampaign = viewModel::openCampaign,
                                    onOpenShooter = { viewModel.openShooter(CampaignId.WW2_EASTERN_FRONT) },
                                    onResetCampaign = viewModel::resetCampaign,
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                                )
                                ActiveScreen.WW2_CAMPAIGN -> {
                                    ww2Save?.let { save ->
                                        Ww2CampaignScreen(
                                            save = save,
                                            journal = ww2Journal,
                                            activeTab = ww2Tab,
                                            onSelectTab = viewModel::selectWw2Tab,
                                            onBackToMenu = viewModel::backToMenu,
                                            onTravel = { loc ->
                                                viewModel.travelToLocation(CampaignId.WW2_EASTERN_FRONT, loc.id, loc.name)
                                            },
                                            onMakeChoice = { chIdx, choice ->
                                                viewModel.makeChapterChoice(CampaignId.WW2_EASTERN_FRONT, chIdx, choice)
                                            },
                                            onCompleteQuest = { q ->
                                                viewModel.completeQuest(CampaignId.WW2_EASTERN_FRONT, q)
                                            },
                                            onCollectArtifact = { id, title, locId ->
                                                viewModel.collectArtifact(CampaignId.WW2_EASTERN_FRONT, id, title, locId)
                                            },
                                            onCompleteSortie = viewModel::completeVehicleSortie,
                                            onLaunchShooter = { viewModel.openShooter(CampaignId.WW2_EASTERN_FRONT) },
                                        )
                                    }
                                }
                                ActiveScreen.MOROZOV_CAMPAIGN -> {
                                    morozovSave?.let { save ->
                                        MorozovCampaignScreen(
                                            save = save,
                                            journal = morozovJournal,
                                            activeTab = morozovTab,
                                            onSelectTab = viewModel::selectMorozovTab,
                                            onBackToMenu = viewModel::backToMenu,
                                            onTravel = { loc ->
                                                viewModel.travelToLocation(CampaignId.MOROZOV, loc.id, loc.name)
                                            },
                                            onMakeChoice = { chIdx, choice ->
                                                viewModel.makeChapterChoice(CampaignId.MOROZOV, chIdx, choice)
                                            },
                                            onCompleteQuest = { q ->
                                                viewModel.completeQuest(CampaignId.MOROZOV, q)
                                            },
                                            onCollectArtifact = { id, title, locId ->
                                                viewModel.collectArtifact(CampaignId.MOROZOV, id, title, locId)
                                            },
                                            onLaunchShooter = { viewModel.openShooter(CampaignId.MOROZOV) },
                                        )
                                    }
                                }
                                ActiveScreen.SHOOTER -> com.example.ui.screens.ShooterScreen(
                                    onExit = viewModel::exitShooter,
                                    onVictoryReward = viewModel::recordShooterVictory,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
