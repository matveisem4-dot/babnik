package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.MorozovCampaignContent
import com.example.data.content.Ww2CampaignContent
import com.example.data.local.CampaignSaveEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.LastFrontDatabase
import com.example.data.model.CampaignId
import com.example.data.model.HistoricalVehicle
import com.example.data.model.StoryChoice
import com.example.data.model.StoryQuest
import com.example.data.repository.CampaignRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ActiveScreen {
    MAIN_MENU,
    WW2_CAMPAIGN,
    MOROZOV_CAMPAIGN,
    SHOOTER,
}

enum class Ww2Tab(val label: String) {
    MAP("Карта"),
    CHAPTERS("Сюжет"),
    VEHICLES("Техника"),
    PEOPLE("Люди"),
    ARCHIVE("Архив"),
}

enum class MorozovTab(val label: String) {
    MAP("Карта"),
    QUESTS("Задания"),
    INVENTORY("Инвентарь"),
    HERO("Алексей"),
    JOURNAL("Журнал"),
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CampaignRepository(
        LastFrontDatabase.getInstance(application).campaignDao()
    )

    private val _activeScreen = MutableStateFlow(ActiveScreen.MAIN_MENU)
    val activeScreen: StateFlow<ActiveScreen> = _activeScreen.asStateFlow()

    private val _ww2Tab = MutableStateFlow(Ww2Tab.MAP)
    val ww2Tab: StateFlow<Ww2Tab> = _ww2Tab.asStateFlow()

    private val _morozovTab = MutableStateFlow(MorozovTab.MAP)
    val morozovTab: StateFlow<MorozovTab> = _morozovTab.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val ww2Save: StateFlow<CampaignSaveEntity?> = repository.observeSave(CampaignId.WW2_EASTERN_FRONT)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val morozovSave: StateFlow<CampaignSaveEntity?> = repository.observeSave(CampaignId.MOROZOV)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val ww2Journal: StateFlow<List<JournalEntryEntity>> = repository.observeJournal(CampaignId.WW2_EASTERN_FRONT)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val morozovJournal: StateFlow<List<JournalEntryEntity>> = repository.observeJournal(CampaignId.MOROZOV)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    private var shooterReturnScreen: ActiveScreen = ActiveScreen.MAIN_MENU
    private var shooterCampaignId: CampaignId = CampaignId.WW2_EASTERN_FRONT

    fun openCampaign(campaignId: CampaignId) {
        _activeScreen.value = when (campaignId) {
            CampaignId.WW2_EASTERN_FRONT -> ActiveScreen.WW2_CAMPAIGN
            CampaignId.MOROZOV -> ActiveScreen.MOROZOV_CAMPAIGN
        }
    }

    fun openShooter(fromCampaign: CampaignId = CampaignId.WW2_EASTERN_FRONT) {
        shooterReturnScreen = _activeScreen.value
        shooterCampaignId = fromCampaign
        _activeScreen.value = ActiveScreen.SHOOTER
    }

    fun exitShooter() {
        _activeScreen.value = shooterReturnScreen
    }

    fun recordShooterVictory(kills: Int, score: Int) {
        viewModelScope.launch {
            repository.recordShooterVictory(shooterCampaignId, kills, score)
            _snackbarMessage.value = "Фабрика освобождена! +15 мораль, +15 припасы"
        }
    }

    fun backToMenu() {
        _activeScreen.value = ActiveScreen.MAIN_MENU
    }

    fun selectWw2Tab(tab: Ww2Tab) {
        _ww2Tab.value = tab
    }

    fun selectMorozovTab(tab: MorozovTab) {
        _morozovTab.value = tab
    }

    fun resetCampaign(campaignId: CampaignId) {
        viewModelScope.launch {
            repository.resetCampaign(campaignId)
            val label = if (campaignId == CampaignId.WW2_EASTERN_FRONT) {
                "Кампания WWII начата заново. Сохранение Морозова не затронуто."
            } else {
                "Кампания Алексея Морозова начата заново. Сохранение WWII не затронуто."
            }
            _snackbarMessage.value = label
        }
    }

    fun travelToLocation(campaignId: CampaignId, locationId: String, locationName: String) {
        viewModelScope.launch {
            repository.travelToLocation(campaignId, locationId, locationName)
            _snackbarMessage.value = "Переход: $locationName"
        }
    }

    fun makeChapterChoice(campaignId: CampaignId, chapterIndex: Int, choice: StoryChoice) {
        val locationName = if (campaignId == CampaignId.WW2_EASTERN_FRONT) {
            val locId = Ww2CampaignContent.chapters.getOrNull(chapterIndex)?.locationId
            Ww2CampaignContent.locations.find { it.id == locId }?.name ?: "Восточный фронт"
        } else {
            val locId = MorozovCampaignContent.chapters.getOrNull(chapterIndex)?.locationId
            MorozovCampaignContent.locations.find { it.id == locId }?.name ?: "Каменск"
        }
        viewModelScope.launch {
            repository.applyChapterChoice(campaignId, chapterIndex, choice, locationName)
            _snackbarMessage.value = "Решение записано в журнал"
        }
    }

    fun completeQuest(campaignId: CampaignId, quest: StoryQuest) {
        val locationName = if (campaignId == CampaignId.WW2_EASTERN_FRONT) {
            Ww2CampaignContent.locations.find { it.id == quest.locationId }?.name ?: "Сектор"
        } else {
            MorozovCampaignContent.locations.find { it.id == quest.locationId }?.name ?: "Каменск"
        }
        viewModelScope.launch {
            repository.completeQuest(campaignId, quest, locationName)
            _snackbarMessage.value = "Задание выполнено: ${quest.title}"
        }
    }

    fun collectArtifact(campaignId: CampaignId, artifactId: String, title: String, locationId: String) {
        val locationName = if (campaignId == CampaignId.WW2_EASTERN_FRONT) {
            Ww2CampaignContent.locations.find { it.id == locationId }?.name ?: "Архив"
        } else {
            MorozovCampaignContent.locations.find { it.id == locationId }?.name ?: "Каменск"
        }
        viewModelScope.launch {
            repository.collectArtifact(campaignId, artifactId, title, locationName)
            _snackbarMessage.value = "Добавлено в архив: $title"
        }
    }

    fun completeVehicleSortie(
        vehicle: HistoricalVehicle,
        fuelUsed: Int,
        hullRemaining: Int,
        repairedInField: Boolean,
    ) {
        val targetName = Ww2CampaignContent.locations
            .find { it.id == vehicle.targetLocationId }?.name ?: vehicle.routeName
        viewModelScope.launch {
            repository.completeVehicleSortie(vehicle, fuelUsed, hullRemaining, repairedInField, targetName)
            _snackbarMessage.value = "Маршрут завершён: ${vehicle.name} ${vehicle.hullNumber}"
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }
}
