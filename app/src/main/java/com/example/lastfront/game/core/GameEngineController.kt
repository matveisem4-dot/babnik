package com.example.lastfront.game.core

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.lastfront.engine.graphics.ActiveExplosionEffect
import com.example.lastfront.engine.graphics.FootprintMarker
import com.example.lastfront.engine.graphics.ProjectedEnemyMarker
import com.example.lastfront.engine.graphics.ProjectedGuidePoint
import com.example.lastfront.engine.graphics.RenderWorldState
import com.example.lastfront.engine.math.Ray
import com.example.lastfront.engine.math.Vec3
import com.example.lastfront.game.abilities.AbilityStateSnapshot
import com.example.lastfront.game.abilities.AbilitySystem
import com.example.lastfront.game.achievements.AchievementManager
import com.example.lastfront.game.achievements.AchievementUnlockNotification
import com.example.lastfront.game.ai.AllySoldier
import com.example.lastfront.game.ai.AnimalSpecies
import com.example.lastfront.game.ai.EnemySoldier
import com.example.lastfront.game.ai.TankEntity
import com.example.lastfront.game.ai.WildlifeEntity
import com.example.lastfront.game.ai.WorldNPC
import com.example.lastfront.game.audio.GameAudioEngine
import com.example.lastfront.game.audio.VoiceManager
import com.example.lastfront.game.combat.ThrownGrenade
import com.example.lastfront.game.combat.WeaponDrawState
import com.example.lastfront.game.combat.WeaponInventory
import com.example.lastfront.game.combat.WeaponType
import com.example.lastfront.game.controls.GameInputState
import com.example.lastfront.game.economy.ItemCatalog
import com.example.lastfront.game.economy.PlayerInventory
import com.example.lastfront.game.economy.ShopConfig
import com.example.lastfront.game.missions.DialogueLine
import com.example.lastfront.game.missions.MissionConfig
import com.example.lastfront.game.missions.MissionRegistry
import com.example.lastfront.game.save.CharacterCampaignSnapshot
import com.example.lastfront.game.save.ControlScheme
import com.example.lastfront.game.save.GameSaveData
import com.example.lastfront.game.save.GraphicsQuality
import com.example.lastfront.game.save.LoadOperationResult
import com.example.lastfront.game.save.MAX_TOTAL_SAVES
import com.example.lastfront.game.save.ProfileStatsData
import com.example.lastfront.game.save.SaveManager
import com.example.lastfront.game.save.SaveOperationResult
import com.example.lastfront.game.save.SaveSlotSummary
import com.example.lastfront.game.save.SaveType
import com.example.lastfront.game.story.AmbientBanterRegistry
import com.example.lastfront.game.story.DecisionOption
import com.example.lastfront.game.story.DecisionRegistry
import com.example.lastfront.game.story.DialogueReply
import com.example.lastfront.game.story.DialogueTreeRegistry
import com.example.lastfront.game.story.EndingSystem
import com.example.lastfront.game.story.NpcConversationState
import com.example.lastfront.game.story.StoryDecision
import com.example.lastfront.game.world.WorldCollision
import com.example.lastfront.game.world.WorldContentRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.cos
import kotlin.math.sin

enum class AppScreen {
    MAIN_MENU,
    NEW_GAME_SLOTS,
    LOAD_GAME,
    PLAYING,
    PAUSED,
    INVENTORY,
    MAP,
    JOURNAL,
    SHOP,
    ACHIEVEMENTS,
    STATISTICS,
    SETTINGS,
    CONTROLS,
    ENDING_SCREEN
}

data class GameUiSnapshot(
    val screen: AppScreen = AppScreen.MAIN_MENU,
    val activeSlot: Int = 1,
    val activeCharacter: PlayableCharacter = PlayableCharacter.ALEXEY,
    val currentChapter: Int = 1,
    val activeMission: MissionConfig = MissionRegistry.getMission(1),
    val currentRegion: RegionId = RegionId.DUBOVKA,
    val health: Float = 100f,
    val maxHealth: Float = 100f,
    val moneyRubles: Int = 600,
    val reputation: Int = 60,
    val weaponName: String = "ППШ-41",
    val isHolstered: Boolean = false,
    val holsteredPistolName: String? = "ТТ-33",
    val slungLongWeaponName: String? = "Винтовка Мосина",
    val ammoInMag: Int = 71,
    val ammoReserve: Int = 213,
    val grenadesCount: Int = 3,
    val isReloading: Boolean = false,
    val isAiming: Boolean = false,
    val isCrouching: Boolean = false,
    val hitMarkerActive: Boolean = false,
    val damageFlashAlpha: Float = 0f,
    val isPlayerDead: Boolean = false,
    val weather: WeatherType = WeatherType.FOG,
    val timeHours: Float = 7.5f,
    val timePhase: TimeOfDayPhase = TimeOfDayPhase.DAWN,
    val subtitle: DialogueLine? = null,
    val interactPrompt: String? = null,
    val toastMessage: String? = null,
    val ability: AbilityStateSnapshot = AbilityStateSnapshot(PlayableCharacter.ALEXEY, false, 0f, 0f, 0, false, ""),
    val activeDecision: StoryDecision? = null,
    val activeShop: ShopConfig? = null,
    val activeConversation: NpcConversationState? = null,
    val activeBuildingInterior: Pair<String, String>? = null,
    val pendingEnding: CampaignEnding? = null,
    val pendingTransitionMessage: String? = null,
    val saveLimitWarning: String? = null,
    val enemiesAlive: Int = 0,
    val totalSavesUsed: Int = 0,
    val slotSummaries: List<SaveSlotSummary> = emptyList(),
    val selectedSlotSaves: List<GameSaveData> = emptyList(),
    val profileStats: ProfileStatsData = ProfileStatsData(),
    val achievementPopup: AchievementUnlockNotification? = null,
    val foundDocuments: Set<String> = emptySet(),
    val foundLetters: Set<String> = emptySet(),
    val foundSecrets: Set<String> = emptySet(),
    val discoveredRegions: Set<String> = setOf("dubovka"),
    val completedMissions: Set<String> = emptySet(),
    val completedSideQuests: Set<String> = emptySet(),
    val decisionsMade: Map<String, String> = emptyMap(),
    val playtimeSeconds: Long = 0L,
    val speedrunSeconds: Long = 0L,
    val defeatedCount: Int = 0,
    val controlScheme: ControlScheme = ControlScheme.TOUCH,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val sensitivity: Float = 1.0f,
    val invertY: Boolean = false,
    val sfxVolume: Float = 0.9f,
    val voiceVolume: Float = 1.0f,
    val musicVolume: Float = 0.7f,
    val isGamepadActive: Boolean = false,
    val isDesktopInputActive: Boolean = false,
    val aimBlend: Float = 0f,
    val enemyMarkers: List<ProjectedEnemyMarker> = emptyList(),
    val guideLinePoints: List<ProjectedGuidePoint> = emptyList(),
    val objectiveEdgeAngleRad: Float? = null,
    val lowHealthBloodAlpha: Float = 0f,
    val isWeaponWheelOpen: Boolean = false,
    val weaponWheelSlices: List<WeaponWheelSlice> = emptyList(),
    val weaponWheelSelectedIndex: Int = 0,
    val isFlashlightOn: Boolean = false
)

data class WeaponWheelSlice(
    val id: String,
    val label: String,
    val subLabel: String,
    val isActive: Boolean = false,
    val isEnabled: Boolean = true
)

class GameEngineController(application: Application) : AndroidViewModel(application) {
    val saveManager = SaveManager(application)
    val achievementManager = AchievementManager(saveManager.loadProfileStats()) { updated ->
        saveManager.saveProfileStats(updated)
    }
    val audioEngine = GameAudioEngine(application)
    val inputState = GameInputState()
    val renderState = RenderWorldState()

    val weaponInventory = WeaponInventory()
    val playerInventory = PlayerInventory()
    val abilitySystem = AbilitySystem()

    private val voiceManager = VoiceManager(application) { line ->
        currentSubtitle = line
    }

    private val _uiState = MutableStateFlow(GameUiSnapshot())
    val uiState: StateFlow<GameUiSnapshot> = _uiState.asStateFlow()

    // Core simulation state
    private var currentScreen = AppScreen.MAIN_MENU
    private var activeSlot = saveManager.lastActiveSlot
    private var activeCharacter = PlayableCharacter.ALEXEY
    private var currentChapter = 1
    private var highestUnlockedChapter = 1
    private var currentMission: MissionConfig = MissionRegistry.getMission(1)
    private var currentRegion = RegionId.DUBOVKA
    private var playerHealth = 100f
    private var playerMaxHealth = 100f
    private var reputation = 60
    private var detentionCount = 0
    private var totalFinesPaid = 0
    private var isPlayerDead = false
    private var playerVelX = 0f
    private var playerVelZ = 0f
    private var verticalVel = 0f
    private var isGrounded = true
    private var coyoteTimer = 0f
    private var landingDipOffset = 0f
    private var landingDipVel = 0f
    private var smoothEyeHeight = 1.65f
    private var hitMarkerTimer = 0f
    private var damageFlashAlpha = 0f
    private var wheelSelectedIndex = 0
    private var playerWalkPhase = 0f
    private var footstepTimer = 0f
    private var footprintTimer = 0f
    private var weatherTimer = 0f
    private var randomEventTimer = 45f
    private var autosaveTimer = 90f
    private var uiSyncTimer = 0f
    private var toastTimer = 0f
    private var toastMessage: String? = null
    private var currentSubtitle: DialogueLine? = null
    private var achievementPopupTimer = 0f
    private var currentAchievementPopup: AchievementUnlockNotification? = null
    private var activeDecision: StoryDecision? = null
    private var activeShop: ShopConfig? = null
    private var activeConversation: NpcConversationState? = null
    private var activeBuildingInterior: Pair<String, String>? = null
    private var ambientBanterTimer = 18f
    private var lowHealthBanterCooldown = 0f
    private var pendingEnding: CampaignEnding? = null
    private var pendingTransitionMessage: String? = null
    private var saveLimitWarning: String? = null

    private var playtimeAccum = 0f
    private var playtimeSeconds = 0L
    private var speedrunSeconds = 0L
    private var isSpeedrunEligible = true
    private var skippedMissionCount = 0
    private var defeatedEnemiesCount = 0
    private var endingReached: CampaignEnding? = null
    private var lastCompletedMissionTitle = "Начало пути"

    private val discoveredRegions = mutableSetOf("dubovka")
    private val decisionsMade = mutableMapOf<String, String>()
    private val npcRelationships = mutableMapOf<String, Int>()
    private val npcMemories = mutableMapOf<String, MutableSet<String>>()
    private val foundDocuments = mutableSetOf<String>()
    private val foundLetters = mutableSetOf<String>()
    private val foundSecrets = mutableSetOf<String>()
    private val completedMissions = mutableSetOf<String>()
    private val completedSideQuests = mutableSetOf<String>()
    private val worldFlags = mutableSetOf<String>()

    // Isolated campaign snapshots
    private var alexeySavedState = CharacterCampaignSnapshot()
    private var wifeSavedState: CharacterCampaignSnapshot? = null
    private var ivanInvSavedState: CharacterCampaignSnapshot? = null
    private var ivanLegacySavedState: CharacterCampaignSnapshot? = null

    private val enemies = mutableListOf<EnemySoldier>()
    private val allies = mutableListOf<AllySoldier>()
    private val tanks = mutableListOf<TankEntity>()
    private val worldNPCs = WorldContentRegistry.createWorldNPCs().toMutableList()
    private val wildlife = mutableListOf<WildlifeEntity>()
    private val thrownGrenades = mutableListOf<ThrownGrenade>()
    private val footprints = mutableListOf<FootprintMarker>()

    private var usedAlexeyAbilityOnce = false
    private var usedIvanAbilityOnce = false
    private var currentSaveListSlot = 1

    init {
        applySettingsToEngines()
        initWildlife()
        populateRegionEntities(RegionId.DUBOVKA, spawnEnemiesForMission = true)
        renderState.isMenuBackgroundMode = true
        pushUiSnapshot()
    }

    private fun applySettingsToEngines() {
        audioEngine.sfxVolume = saveManager.sfxVolume
        audioEngine.musicVolume = saveManager.musicVolume
        voiceManager.voiceVolume = saveManager.voiceVolume
        renderState.graphicsQuality = saveManager.graphicsQuality
    }

    private fun initWildlife() {
        wildlife.clear()
        var nextId = 1
        // Soaring sky birds
        for (i in 0..4) {
            wildlife.add(
                WildlifeEntity(
                    id = nextId++,
                    pos = Vec3(0f, 12f + i, 0f),
                    centerPos = Vec3((i - 2) * 8f, 12f + i, -6f),
                    isBird = true,
                    angle = i * 1.1f,
                    radius = 14f + i * 2f,
                    speed = 0.35f + i * 0.05f,
                    species = AnimalSpecies.BIRD
                )
            )
        }
        // Huntable ground animals across the open valley (deer, boar, wolf, hare)
        val spawns = listOf(
            Triple(AnimalSpecies.DEER, Vec3(-16f, 0f, 8f), 10f),
            Triple(AnimalSpecies.DEER, Vec3(19f, 0f, -14f), 12f),
            Triple(AnimalSpecies.DEER, Vec3(-26f, 0f, -24f), 14f),
            Triple(AnimalSpecies.BOAR, Vec3(15f, 0f, 12f), 8f),
            Triple(AnimalSpecies.BOAR, Vec3(-22f, 0f, 22f), 11f),
            Triple(AnimalSpecies.WOLF, Vec3(24f, 0f, -28f), 13f),
            Triple(AnimalSpecies.WOLF, Vec3(-32f, 0f, -6f), 12f),
            Triple(AnimalSpecies.HARE, Vec3(9f, 0f, 18f), 6f),
            Triple(AnimalSpecies.HARE, Vec3(-11f, 0f, 12f), 7f)
        )
        for ((idx, entry) in spawns.withIndex()) {
            val (species, center, rad) = entry
            val ang = idx * 0.9f
            val startPos = Vec3(center.x + cos(ang) * rad, 0f, center.z + sin(ang) * rad)
            wildlife.add(
                WildlifeEntity(
                    id = nextId++,
                    pos = startPos,
                    centerPos = center,
                    isBird = false,
                    angle = ang,
                    radius = rad,
                    speed = species.roamSpeed,
                    species = species
                )
            )
        }
    }

    fun setGamepadConnected(connected: Boolean) {
        if (inputState.isGamepadConnected != connected) {
            inputState.isGamepadConnected = connected
            pushUiSnapshot()
        }
    }

    fun setDesktopInputActive(active: Boolean) {
        if (inputState.isDesktopInputActive != active) {
            inputState.isDesktopInputActive = active
            pushUiSnapshot()
        }
    }

    fun toggleFlashlight() {
        inputState.isFlashlightOn = !inputState.isFlashlightOn
        renderState.isFlashlightOn = inputState.isFlashlightOn
        showToast(if (inputState.isFlashlightOn) "Фонарь ВКЛ [L]" else "Фонарь ВЫКЛ [L]")
        pushUiSnapshot()
    }

    // ---- Navigation ----
    fun navigateTo(screen: AppScreen) {
        audioEngine.playUiClick()
        currentScreen = screen
        renderState.isMenuBackgroundMode = screen == AppScreen.MAIN_MENU ||
            screen == AppScreen.NEW_GAME_SLOTS ||
            screen == AppScreen.LOAD_GAME ||
            screen == AppScreen.ACHIEVEMENTS ||
            screen == AppScreen.STATISTICS
        abilitySystem.isCutsceneBlocked = screen != AppScreen.PLAYING || activeDecision != null
        if (screen == AppScreen.LOAD_GAME || screen == AppScreen.PAUSED) {
            currentSaveListSlot = activeSlot
        }
        pushUiSnapshot()
    }

    fun selectSlotToInspect(slotNumber: Int) {
        currentSaveListSlot = slotNumber.coerceIn(1, 3)
        pushUiSnapshot()
    }

    fun clearSaveLimitWarning() {
        saveLimitWarning = null
        pushUiSnapshot()
    }

    fun dismissBuildingInterior() {
        activeBuildingInterior = null
        pushUiSnapshot()
    }

    fun dismissNpcDialogue() {
        activeConversation = null
        pushUiSnapshot()
    }

    fun chooseNpcReply(reply: DialogueReply) {
        val conv = activeConversation ?: return
        val npc = worldNPCs.firstOrNull { it.id == conv.npcId }

        if (reply.reputationDelta != 0) {
            reputation = (reputation + reply.reputationDelta).coerceIn(0, 100)
        }
        if (reply.relationshipDelta != 0 && npc != null) {
            val newRel = ((npcRelationships[npc.id] ?: npc.relationship) + reply.relationshipDelta).coerceIn(0, 100)
            npcRelationships[npc.id] = newRel
            npc.relationship = newRel
        }
        if (reply.grantsRubles > 0) {
            playerInventory.moneyRubles += reply.grantsRubles
            showToast("Получено: +${reply.grantsRubles} ₽")
        }
        reply.memoryTag?.let { tag ->
            npc?.memoryTags?.add(tag)
            npcMemories.getOrPut(conv.npcId) { mutableSetOf() }.add(tag)
        }
        if (reply.healsPlayer) {
            playerHealth = playerMaxHealth
            damageFlashAlpha = 0f
            audioEngine.playUiClick()
            showToast("Перевязка завершена: здоровье 100%")
        }
        if (reply.opensShopId != null) {
            activeConversation = null
            openShop(reply.opensShopId)
            return
        }

        activeConversation = conv.copy(
            relationship = npc?.relationship ?: conv.relationship,
            moodTag = reply.nextMood ?: conv.moodTag,
            currentText = reply.responseText,
            replies = emptyList(),
            isFollowUp = true
        )
        voiceManager.speakImmediate(reply.responseText, conv.speakerName, isRadio = false)
        pushUiSnapshot()
    }

    fun openShop(shopId: String) {
        activeShop = ItemCatalog.getShop(shopId)
        if (activeShop != null) {
            currentScreen = AppScreen.SHOP
            pushUiSnapshot()
        }
    }

    fun closeOverlayToGame() {
        activeShop = null
        activeConversation = null
        activeBuildingInterior = null
        activeDecision = null
        currentScreen = AppScreen.PLAYING
        abilitySystem.isCutsceneBlocked = false
        pushUiSnapshot()
    }

    // ---- New Game / Save / Load ----
    fun startNewGameInSlot(slotNumber: Int) {
        audioEngine.playUiClick()
        activeSlot = slotNumber.coerceIn(1, 3)
        saveManager.lastActiveSlot = activeSlot
        activeCharacter = PlayableCharacter.ALEXEY
        currentChapter = 1
        highestUnlockedChapter = 1
        endingReached = null
        lastCompletedMissionTitle = "Начало пути"
        reputation = 60
        detentionCount = 0
        totalFinesPaid = 0
        playtimeSeconds = 0L
        speedrunSeconds = 0L
        isSpeedrunEligible = true
        skippedMissionCount = 0
        defeatedEnemiesCount = 0
        discoveredRegions.clear(); discoveredRegions.add("dubovka")
        decisionsMade.clear()
        npcRelationships.clear()
        npcMemories.clear()
        foundDocuments.clear()
        foundLetters.clear()
        foundSecrets.clear()
        completedMissions.clear()
        completedSideQuests.clear()
        worldFlags.clear()
        wifeSavedState = null
        ivanInvSavedState = null
        ivanLegacySavedState = null
        playerHealth = 100f
        playerMaxHealth = 100f
        isPlayerDead = false

        weaponInventory.configureDefaultAlexey()
        playerInventory.resetForAlexey()
        abilitySystem.switchCharacter(PlayableCharacter.ALEXEY)

        loadMission(PlayableCharacter.ALEXEY, 1)
        alexeySavedState = captureCharacterSnapshot()

        val result = saveCurrentGame(SaveType.AUTO, "Новая игра — Слот $activeSlot")
        if (result is SaveOperationResult.LimitReached) {
            saveLimitWarning = "Достигнут общий лимит сохранений (${result.currentTotal}/$MAX_TOTAL_SAVES). Освободите место вручную."
        }
        currentScreen = AppScreen.PLAYING
        renderState.isMenuBackgroundMode = false
        showToast("Слот $activeSlot: начата кампания Алексея Морозова")
        pushUiSnapshot()
    }

    fun continueLatestGame() {
        val latest = saveManager.getLatestSave()
        if (latest == null) {
            navigateTo(AppScreen.NEW_GAME_SLOTS)
        } else {
            loadFromSaveData(latest)
        }
    }

    fun loadSpecificSave(slotNumber: Int, saveId: String) {
        when (val res = saveManager.loadSave(slotNumber, saveId)) {
            is LoadOperationResult.Success -> {
                loadFromSaveData(res.save)
                showToast("Сохранение загружено")
            }
            is LoadOperationResult.Corrupted -> showToast("Ошибка: ${res.reason}")
            is LoadOperationResult.NotFound -> showToast("Файл сохранения не найден")
        }
    }

    private fun loadFromSaveData(save: GameSaveData) {
        activeSlot = save.slotNumber
        activeCharacter = save.activeCharacter
        currentChapter = save.currentChapter
        highestUnlockedChapter = save.highestUnlockedChapter
        endingReached = save.endingReached
        lastCompletedMissionTitle = save.lastCompletedMissionTitle
        reputation = save.reputation
        detentionCount = save.detentionCount
        totalFinesPaid = save.totalFinesPaid
        playtimeSeconds = save.playtimeSeconds
        speedrunSeconds = save.speedrunTimerSeconds
        isSpeedrunEligible = save.isSpeedrunEligible
        skippedMissionCount = save.skippedMissionCount
        defeatedEnemiesCount = save.defeatedEnemiesCount
        discoveredRegions.clear(); discoveredRegions.addAll(save.discoveredRegions)
        decisionsMade.clear(); decisionsMade.putAll(save.decisionsMade)
        npcRelationships.clear(); npcRelationships.putAll(save.npcRelationships)
        npcMemories.clear(); save.npcMemories.forEach { (k, v) -> npcMemories[k] = v.toMutableSet() }
        foundDocuments.clear(); foundDocuments.addAll(save.foundDocuments)
        foundLetters.clear(); foundLetters.addAll(save.foundLetters)
        foundSecrets.clear(); foundSecrets.addAll(save.foundSecrets)
        completedMissions.clear(); completedMissions.addAll(save.completedMissions)
        completedSideQuests.clear(); completedSideQuests.addAll(save.completedSideQuests)
        worldFlags.clear(); worldFlags.addAll(save.worldFlags)

        alexeySavedState = save.alexeyState
        wifeSavedState = save.wifeState
        ivanInvSavedState = save.ivanInvestigationState
        ivanLegacySavedState = save.ivanLegacyState

        val activeSnap = when (activeCharacter) {
            PlayableCharacter.ALEXEY -> save.alexeyState
            PlayableCharacter.WIFE -> save.wifeState ?: save.alexeyState
            PlayableCharacter.IVAN_INVESTIGATION -> save.ivanInvestigationState ?: save.alexeyState
            PlayableCharacter.IVAN_LEGACY -> save.ivanLegacyState ?: save.alexeyState
        }
        applyCharacterSnapshot(activeCharacter, activeSnap)
        renderState.worldTimeHours = save.worldTimeHours
        renderState.weatherType = save.weatherType
        currentMission = MissionRegistry.getMissionFor(activeCharacter, currentChapter)
        val region = RegionId.values().firstOrNull { it.id == activeSnap.currentRegionId } ?: currentMission.region
        currentRegion = region
        populateRegionEntities(region, spawnEnemiesForMission = true)

        // Never wipe profile-level achievements when loading an older save!
        achievementManager.syncDisplayStatsFrom(saveManager.loadProfileStats())
        isPlayerDead = false
        currentScreen = AppScreen.PLAYING
        renderState.isMenuBackgroundMode = false
        pushUiSnapshot()
    }

    fun saveCurrentGame(
        type: SaveType = SaveType.MANUAL,
        label: String = "${type.displayName} — ${activeCharacter.displayName}",
        overwriteSaveId: String? = null
    ): SaveOperationResult {
        syncActiveCharacterSnapshot()
        val data = GameSaveData(
            saveId = overwriteSaveId ?: "",
            slotNumber = activeSlot,
            saveType = type,
            label = label,
            playtimeSeconds = playtimeSeconds,
            speedrunTimerSeconds = speedrunSeconds,
            isSpeedrunEligible = isSpeedrunEligible,
            skippedMissionCount = skippedMissionCount,
            activeCharacter = activeCharacter,
            currentChapter = currentChapter,
            highestUnlockedChapter = highestUnlockedChapter,
            lastCompletedMissionTitle = lastCompletedMissionTitle,
            endingReached = endingReached,
            reputation = reputation,
            detentionCount = detentionCount,
            totalFinesPaid = totalFinesPaid,
            discoveredRegions = discoveredRegions.toSet(),
            decisionsMade = decisionsMade.toMap(),
            npcRelationships = npcRelationships.toMap(),
            npcMemories = npcMemories.mapValues { it.value.toSet() },
            foundDocuments = foundDocuments.toSet(),
            foundLetters = foundLetters.toSet(),
            foundSecrets = foundSecrets.toSet(),
            completedMissions = completedMissions.toSet(),
            completedSideQuests = completedSideQuests.toSet(),
            defeatedEnemiesCount = defeatedEnemiesCount,
            currentRegionId = currentRegion.id,
            worldTimeHours = renderState.worldTimeHours,
            weatherType = renderState.weatherType,
            timePhase = computeTimePhase(renderState.worldTimeHours),
            worldFlags = worldFlags.toSet(),
            alexeyState = alexeySavedState,
            wifeState = wifeSavedState,
            ivanInvestigationState = ivanInvSavedState,
            ivanLegacyState = ivanLegacySavedState
        )
        val res = saveManager.writeSave(data, overwriteSaveId)
        when (res) {
            is SaveOperationResult.Success -> {
                saveLimitWarning = null
                showToast("Сохранено (${res.totalUsed}/$MAX_TOTAL_SAVES)")
            }
            is SaveOperationResult.LimitReached -> {
                saveLimitWarning = "Лимит ${res.maxLimit} сохранений исчерпан (${res.currentTotal}/${res.maxLimit}). Удалите старое сохранение вручную."
                showToast("Лимит 250 сохранений!")
            }
            is SaveOperationResult.InsufficientSpace -> showToast("Недостаточно места на устройстве")
            is SaveOperationResult.Error -> showToast(res.message)
        }
        pushUiSnapshot()
        return res
    }

    fun deleteSave(slotNumber: Int, saveId: String) {
        if (saveManager.deleteSave(slotNumber, saveId)) {
            saveLimitWarning = null
            showToast("Сохранение удалено")
            pushUiSnapshot()
        }
    }

    private fun captureCharacterSnapshot(): CharacterCampaignSnapshot {
        val ab = abilitySystem.getSnapshot()
        return CharacterCampaignSnapshot(
            moneyRubles = playerInventory.moneyRubles,
            health = playerHealth,
            maxHealth = playerMaxHealth,
            weapons = weaponInventory.weapons.map { it.id },
            selectedWeaponId = weaponInventory.activeSlotWeapon.id,
            isHolstered = weaponInventory.areHandsFree,
            ammoInMag = weaponInventory.ammoInMag.mapKeys { it.key.id },
            ammoReserve = weaponInventory.ammoReserve.mapKeys { it.key.id },
            grenadesCount = weaponInventory.grenadesCount,
            inventory = playerInventory.copySnapshotEntries(),
            documents = foundDocuments.toSet(),
            letters = foundLetters.toSet(),
            secrets = foundSecrets.toSet(),
            completedMissions = completedMissions.toSet(),
            completedSideQuests = completedSideQuests.toSet(),
            activeMissionId = currentMission.id,
            currentRegionId = currentRegion.id,
            playerX = renderState.playerPos.x,
            playerY = renderState.playerPos.y,
            playerZ = renderState.playerPos.z,
            playerYaw = renderState.playerYaw,
            abilityActiveRemainingSec = ab.activeRemainingSec,
            abilityCooldownRemainingSec = ab.cooldownRemainingSec,
            wifeMeleeHitCounter = ab.wifeMeleeCounter
        )
    }

    private fun syncActiveCharacterSnapshot() {
        val snap = captureCharacterSnapshot()
        when (activeCharacter) {
            PlayableCharacter.ALEXEY -> alexeySavedState = snap
            PlayableCharacter.WIFE -> wifeSavedState = snap
            PlayableCharacter.IVAN_INVESTIGATION -> ivanInvSavedState = snap
            PlayableCharacter.IVAN_LEGACY -> ivanLegacySavedState = snap
        }
    }

    private fun applyCharacterSnapshot(character: PlayableCharacter, snap: CharacterCampaignSnapshot) {
        playerHealth = snap.health.coerceIn(1f, snap.maxHealth.coerceAtLeast(100f))
        playerMaxHealth = snap.maxHealth.coerceAtLeast(100f)
        weaponInventory.weapons.clear()
        val restoredWeapons = snap.weapons.map { WeaponType.fromId(it) }.ifEmpty {
            if (character == PlayableCharacter.WIFE) listOf(WeaponType.TT33) else listOf(WeaponType.PPSH41, WeaponType.MOSIN, WeaponType.TT33)
        }
        weaponInventory.weapons.addAll(restoredWeapons)
        val selIdx = weaponInventory.weapons.indexOfFirst { it.id == snap.selectedWeaponId }.coerceAtLeast(0)
        weaponInventory.selectedIndex = selIdx
        weaponInventory.drawState = if (snap.isHolstered) WeaponDrawState.HOLSTERED else WeaponDrawState.EQUIPPED
        weaponInventory.drawProgress = if (snap.isHolstered) 0f else 1f
        snap.ammoInMag.forEach { (k, v) -> weaponInventory.ammoInMag[WeaponType.fromId(k)] = v }
        snap.ammoReserve.forEach { (k, v) -> weaponInventory.ammoReserve[WeaponType.fromId(k)] = v }
        weaponInventory.grenadesCount = snap.grenadesCount
        playerInventory.replaceFromSnapshot(snap.moneyRubles, snap.inventory)
        renderState.playerPos.set(snap.playerX, snap.playerY, snap.playerZ)
        renderState.playerYaw = snap.playerYaw
        renderState.activeCharacter = character
        abilitySystem.switchCharacter(
            character = character,
            activeRemaining = snap.abilityActiveRemainingSec,
            cooldownRemaining = snap.abilityCooldownRemainingSec,
            wifeCounter = snap.wifeMeleeHitCounter
        )
    }

    // ---- Mission & Region Loading ----
    private fun loadMission(character: PlayableCharacter, chapter: Int) {
        currentMission = MissionRegistry.getMissionFor(character, chapter)
        currentChapter = chapter
        currentRegion = currentMission.region
        discoveredRegions.add(currentRegion.id)
        renderState.playerPos.set(currentMission.playerStartPos)
        renderState.playerYaw = currentMission.playerStartYaw
        renderState.fogColor = currentMission.fogColor.copyOf()
        renderState.fogStart = currentMission.fogStart
        renderState.fogEnd = currentMission.fogEnd
        renderState.ambientColor = currentMission.ambientColor.copyOf()
        renderState.sunColor = currentMission.sunColor.copyOf()
        renderState.sunDir = currentMission.sunDir.copyOf()
        populateRegionEntities(currentRegion, spawnEnemiesForMission = true)
        voiceManager.clearQueue()
        voiceManager.queueDialogues(currentMission.introDialogues)
    }

    private fun isNpcInRegion(npc: WorldNPC, region: RegionId = currentRegion): Boolean =
        npc.region == region || npc.id == "npc_stranger"

    fun travelToRegion(region: RegionId) {
        currentRegion = region
        discoveredRegions.add(region.id)
        renderState.playerPos.set(0f, 0f, 20f)
        renderState.playerYaw = 180f
        val shouldSpawnEnemies = (!region.isSecret && !region.isCity && region != RegionId.LAKE_GLUKHOE) ||
            region == currentMission.region
        populateRegionEntities(region, spawnEnemiesForMission = shouldSpawnEnemies)
        showToast("Регион: ${region.displayName} (${region.kmX} км, ${region.kmY} км)")
        closeOverlayToGame()
    }

    fun selectChapter(chapter: Int) {
        val allCharMissions = MissionRegistry.getMissionsForCharacter(activeCharacter)
        val clamped = chapter.coerceIn(1, allCharMissions.size)
        if (activeCharacter == PlayableCharacter.ALEXEY && clamped > highestUnlockedChapter) {
            highestUnlockedChapter = clamped
        }
        isPlayerDead = false
        playerHealth = playerMaxHealth
        abilitySystem.isCutsceneBlocked = false
        loadMission(activeCharacter, clamped)
        showToast("Загружена: ${currentMission.title}")
        closeOverlayToGame()
    }

    private fun populateRegionEntities(region: RegionId, spawnEnemiesForMission: Boolean) {
        enemies.clear()
        allies.clear()
        tanks.clear()
        thrownGrenades.clear()
        renderState.activeExplosions.clear()
        footprints.clear()
        initWildlife()
        if (region == RegionId.LAKE_GLUKHOE || region == RegionId.QUIET_SWAMP || region == RegionId.SOSNOVKA) {
            val extraSpecies = if (region == RegionId.QUIET_SWAMP) AnimalSpecies.WOLF else AnimalSpecies.DEER
            val baseId = 200
            for (k in 0..2) {
                val cx = if (k % 2 == 0) -14f - k * 3f else 14f + k * 3f
                val cz = -8f + k * 7f
                wildlife.add(
                    WildlifeEntity(
                        id = baseId + k,
                        pos = Vec3(cx, 0f, cz),
                        centerPos = Vec3(cx, 0f, cz),
                        isBird = false,
                        angle = k * 1.4f,
                        radius = 10f,
                        speed = extraSpecies.roamSpeed,
                        species = if (k == 1 && region == RegionId.LAKE_GLUKHOE) AnimalSpecies.BOAR else extraSpecies
                    )
                )
            }
        }

        if (spawnEnemiesForMission) {
            val count = when {
                activeCharacter == PlayableCharacter.WIFE && region == RegionId.KAMENSK_CITY -> 2
                activeCharacter == PlayableCharacter.WIFE && region == RegionId.FACTORY_CITY -> 3
                activeCharacter == PlayableCharacter.IVAN_LEGACY && region == RegionId.DUBOVKA -> 3
                activeCharacter == PlayableCharacter.IVAN_LEGACY && region == RegionId.SOSNOVKA -> 3
                region == RegionId.ABANDONED_STATION && activeCharacter == PlayableCharacter.ALEXEY -> 7
                region == RegionId.MOUNTAIN_PASS -> 6
                region == RegionId.NEMAN_BRIDGE -> 6
                region == RegionId.MILITARY_BASE -> 5
                region == RegionId.HYDRO_DAM -> 5
                region == RegionId.ABANDONED_NII -> 5
                region == RegionId.RUDNY_SETTLEMENT -> 4
                region == RegionId.QUIET_SWAMP -> 4
                else -> 4
            }
            for (i in 0 until count) {
                val angle = (i - count / 2f) * 0.5f
                val dist = 14f + (i % 3) * 6f
                val spawnPos = Vec3(sin(angle) * dist, 0f, -dist * 0.65f)
                WorldCollision.resolveEntityPosition(spawnPos, WorldCollision.ENEMY_RADIUS, region, tanks)
                enemies.add(
                    EnemySoldier(
                        id = i + 1,
                        pos = spawnPos,
                        isSniper = (region == RegionId.FACTORY_CITY && i == 0) ||
                            (region == RegionId.MOUNTAIN_PASS && i == 1) ||
                            (region == RegionId.ABANDONED_STATION && i == 2) ||
                            (region == RegionId.HYDRO_DAM && i == 1) ||
                            (region == RegionId.ABANDONED_NII && i == 0) ||
                            (region == RegionId.NEMAN_BRIDGE && i == count - 1),
                        isOfficer = i == count - 1
                    )
                )
            }
        }

        if (activeCharacter != PlayableCharacter.WIFE) {
            val allyPos = Vec3(-3f, 0f, 20f)
            WorldCollision.resolveEntityPosition(allyPos, WorldCollision.ENEMY_RADIUS, region, tanks)
            allies.add(AllySoldier("Сержант Ковалёв", allyPos, followOffset = Vec3(-2.6f, 0f, 2.2f)))
        }
        if (region == RegionId.HEIGHT_194 || region == RegionId.NEMAN_BRIDGE || region == RegionId.MOUNTAIN_PASS) {
            tanks.add(TankEntity(1, Vec3(0f, 0f, -22f), bodyYaw = 0f, isSoviet = false, health = 320f))
        }
        if (region == RegionId.NEMAN_BRIDGE) {
            tanks.add(TankEntity(2, Vec3(-6f, 0f, 8f), bodyYaw = 180f, isSoviet = true, health = 600f))
        }
        WorldCollision.resolveEntityPosition(renderState.playerPos, WorldCollision.PLAYER_RADIUS, region, tanks)

        renderState.currentRegion = region
        renderState.enemies = enemies
        renderState.allies = allies
        renderState.tanks = tanks
        renderState.worldNPCs = worldNPCs.filter { isNpcInRegion(it, region) }
        renderState.wildlife = wildlife
        renderState.grenades = thrownGrenades
        renderState.foundSecrets = foundSecrets
        renderState.footprints = footprints
    }

    // ---- Simulation Tick (called from GLSurfaceView thread) ----
    fun onFrameTick(dt: Float) {
        if (currentScreen != AppScreen.PLAYING) {
            voiceManager.update(dt, audioEngine)
            return
        }

        renderState.isFlashlightOn = inputState.isFlashlightOn

        if (isPlayerDead) return

        // Timers
        playtimeAccum += dt
        if (playtimeAccum >= 1f) {
            playtimeAccum -= 1f
            playtimeSeconds += 1L
            if (activeCharacter == PlayableCharacter.ALEXEY) speedrunSeconds += 1L
            achievementManager.addPlaytime(1L)
        }
        if (hitMarkerTimer > 0f) hitMarkerTimer -= dt
        if (damageFlashAlpha > 0f) damageFlashAlpha = (damageFlashAlpha - dt * 0.72f).coerceAtLeast(0f)
        if (renderState.muzzleFlashIntensity > 0f) {
            renderState.muzzleFlashIntensity = (renderState.muzzleFlashIntensity - dt * 18f).coerceAtLeast(0f)
        }
        if (renderState.explosionLightIntensity > 0f) {
            renderState.explosionLightIntensity = (renderState.explosionLightIntensity - dt * 2.2f).coerceAtLeast(0f)
        }
        if (renderState.cameraShakeIntensity > 0f) {
            renderState.cameraShakeIntensity = (renderState.cameraShakeIntensity - dt * 2.6f).coerceAtLeast(0f)
        }
        val exIter = renderState.activeExplosions.iterator()
        while (exIter.hasNext()) {
            val ex = exIter.next()
            ex.age += dt
            if (ex.age >= ex.duration) exIter.remove()
        }
        if (toastTimer > 0f) {
            toastTimer -= dt
            if (toastTimer <= 0f) toastMessage = null
        }
        if (achievementPopupTimer > 0f) {
            achievementPopupTimer -= dt
            if (achievementPopupTimer <= 0f) currentAchievementPopup = null
        } else {
            achievementManager.pollNextNotification()?.let { notif ->
                currentAchievementPopup = notif
                achievementPopupTimer = 4.2f
                audioEngine.playAchievementUnlocked()
            }
        }

        // Slow natural day/night + dynamic weather cycle (~2 real min per game hour)
        renderState.worldTimeHours = (renderState.worldTimeHours + dt * 0.008f) % 24f
        weatherTimer += dt
        if (weatherTimer >= 140f) {
            weatherTimer = 0f
            val allW = WeatherType.values()
            renderState.weatherType = allW[(allW.indexOf(renderState.weatherType) + 1) % allW.size]
        }

        // Occasional random world event
        randomEventTimer -= dt
        if (randomEventTimer <= 0f) {
            randomEventTimer = 65f
            val evt = WorldContentRegistry.randomEvents.random()
            if (evt.moneyReward > 0) playerInventory.moneyRubles += evt.moneyReward
            if (evt.reputationDelta != 0) reputation = (reputation + evt.reputationDelta).coerceIn(0, 100)
            evt.grantsItemId?.let { playerInventory.addItem(it, 1) }
            showToast("Событие: ${evt.title}")
        }

        // Dynamic ambient squad/radio banter reacting to weather, time, HP and combat
        if (lowHealthBanterCooldown > 0f) lowHealthBanterCooldown -= dt
        ambientBanterTimer -= dt
        if (ambientBanterTimer <= 0f && voiceManager.currentDialogue == null && activeConversation == null) {
            val isLowHp = playerHealth < playerMaxHealth * 0.35f
            if (!isLowHp || lowHealthBanterCooldown <= 0f) {
                val banter = AmbientBanterRegistry.pickBanter(
                    region = currentRegion,
                    weather = renderState.weatherType,
                    timePhase = computeTimePhase(renderState.worldTimeHours),
                    character = activeCharacter,
                    isLowHealth = isLowHp,
                    hasEnemiesAlive = enemies.any { !it.isDead }
                )
                voiceManager.queueDialogue(banter)
                if (isLowHp) lowHealthBanterCooldown = 25f
                ambientBanterTimer = 26f
            } else {
                ambientBanterTimer = 14f
            }
        }

        // Autosave timer
        autosaveTimer -= dt
        if (autosaveTimer <= 0f) {
            autosaveTimer = 95f
            if (saveManager.getTotalSaveCount() < MAX_TOTAL_SAVES - 5) {
                saveCurrentGame(SaveType.AUTO, "Автосохранение — ${currentRegion.displayName}")
            }
        }

        // Input & physics-driven first-person movement
        inputState.consumeTriggers(
            onReload = { if (weaponInventory.startReload()) audioEngine.playReload() },
            onInteract = { performContextInteract() },
            onGrenade = { throwGrenade() },
            onJump = {
                if (isGrounded || coyoteTimer > 0f) {
                    verticalVel = 7.1f
                    isGrounded = false
                    coyoteTimer = 0f
                }
            },
            onMelee = { performMeleeStrike() },
            onAbility = { activateAbility() },
            onHolster = { weaponInventory.toggleHolster() },
            onPause = { navigateTo(AppScreen.PAUSED) },
            onNextWeapon = { weaponInventory.switchNext() },
            onPrevWeapon = { weaponInventory.switchPrev() },
            onSelectSlot = { weaponInventory.requestSwitch(it) }
        )

        // Weapon wheel toggle / selection via L1 / Tab / right stick / D-pad
        if (inputState.triggerWheelToggle) {
            inputState.triggerWheelToggle = false
            if (inputState.isWeaponWheelOpen) closeWeaponWheel(applySelection = true) else openWeaponWheel()
        }
        if (inputState.triggerWheelRelease) {
            inputState.triggerWheelRelease = false
            if (inputState.isWeaponWheelOpen) closeWeaponWheel(applySelection = true)
        }
        if (inputState.isWeaponWheelOpen) {
            val wx = inputState.weaponWheelStickX
            val wy = inputState.weaponWheelStickY
            if (kotlin.math.abs(wx) > 0.35f || kotlin.math.abs(wy) > 0.35f) {
                val slices = buildWeaponWheelSlices()
                if (slices.isNotEmpty()) {
                    var ang = kotlin.math.atan2(wx.toDouble(), (-wy).toDouble()).toFloat()
                    if (ang < 0f) ang += (Math.PI * 2.0).toFloat()
                    val step = (Math.PI * 2.0 / slices.size).toFloat()
                    wheelSelectedIndex = (((ang + step * 0.5f) / step).toInt()) % slices.size
                }
                inputState.weaponWheelStickX = 0f
                inputState.weaponWheelStickY = 0f
            }
            pushUiSnapshot()
            return
        }

        val sens = saveManager.sensitivity
        val invY = if (saveManager.invertY) -1f else 1f
        renderState.playerYaw -= inputState.lookDeltaYaw * sens * 0.18f
        renderState.playerPitch = (renderState.playerPitch - inputState.lookDeltaPitch * sens * 0.16f * invY).coerceIn(-75f, 75f)
        inputState.lookDeltaYaw = 0f
        inputState.lookDeltaPitch = 0f

        val rawX = inputState.moveX
        val rawZ = inputState.moveZ
        val rawMag = kotlin.math.sqrt(rawX * rawX + rawZ * rawZ)
        val normX = if (rawMag > 1f) rawX / rawMag else rawX
        val normZ = if (rawMag > 1f) rawZ / rawMag else rawZ
        val hasMoveInput = rawMag > 0.08f

        val maxSpeed = when {
            inputState.isCrouching -> 3.1f
            weaponInventory.isAiming -> 3.6f
            inputState.isSprinting && hasMoveInput -> 7.6f
            else -> 5.2f
        }
        val yawRad = Math.toRadians(renderState.playerYaw.toDouble())
        val fwdX = sin(yawRad).toFloat()
        val fwdZ = cos(yawRad).toFloat()
        val rightX = -fwdZ
        val rightZ = fwdX
        val wishDirX = fwdX * (-normZ) + rightX * normX
        val wishDirZ = fwdZ * (-normZ) + rightZ * normX
        val targetVelX = wishDirX * maxSpeed
        val targetVelZ = wishDirZ * maxSpeed

        val accelRate = when {
            !isGrounded -> 8.5f
            hasMoveInput -> 26f
            else -> 15f
        }
        val blend = (dt * accelRate).coerceIn(0f, 1f)
        playerVelX += (targetVelX - playerVelX) * blend
        playerVelZ += (targetVelZ - playerVelZ) * blend

        val preX = renderState.playerPos.x
        val preZ = renderState.playerPos.z
        renderState.playerPos.x += playerVelX * dt
        renderState.playerPos.z += playerVelZ * dt
        WorldCollision.resolveEntityPosition(
            renderState.playerPos,
            WorldCollision.PLAYER_RADIUS,
            currentRegion,
            tanks
        )
        // Slide velocity cancellation along blocked walls so corners never stick
        if (kotlin.math.abs(renderState.playerPos.x - (preX + playerVelX * dt)) > 0.004f) playerVelX *= 0.25f
        if (kotlin.math.abs(renderState.playerPos.z - (preZ + playerVelZ * dt)) > 0.004f) playerVelZ *= 0.25f

        val horizontalSpeed = kotlin.math.sqrt(playerVelX * playerVelX + playerVelZ * playerVelZ)
        val isMoving = horizontalSpeed > 0.35f
        renderState.playerSpeedRatio = (horizontalSpeed / 5.4f).coerceIn(0f, 1.35f)
        if (isMoving && isGrounded) {
            playerWalkPhase += dt * (if (inputState.isSprinting) 11.8f else 8.2f)
        } else {
            playerWalkPhase *= (1f - (dt * 6f).coerceAtMost(1f))
        }
        renderState.playerWalkPhase = playerWalkPhase
        renderState.playerIsCrouching = inputState.isCrouching

        // Gravity, jump, coyote-time & harmonic landing dip physics
        if (isGrounded) {
            coyoteTimer = 0.12f
        } else {
            coyoteTimer = (coyoteTimer - dt).coerceAtLeast(0f)
            renderState.playerPos.y += verticalVel * dt
            verticalVel -= 21.5f * dt
            if (renderState.playerPos.y <= 0f) {
                val impactVel = -verticalVel
                renderState.playerPos.y = 0f
                verticalVel = 0f
                isGrounded = true
                if (impactVel > 3.2f) {
                    landingDipVel = -(impactVel * 0.11f).coerceAtMost(0.85f)
                    audioEngine.playFootstep()
                }
            }
        }
        // Damped spring recovery for landing dip
        val springForce = -landingDipOffset * 130f - landingDipVel * 18f
        landingDipVel += springForce * dt
        landingDipOffset = (landingDipOffset + landingDipVel * dt).coerceIn(-0.22f, 0.06f)
        renderState.landingDipOffset = landingDipOffset

        // Smooth eye-height interpolation for crouch
        val targetEyeHeight = if (inputState.isCrouching) 1.04f else 1.65f
        smoothEyeHeight += (targetEyeHeight - smoothEyeHeight) * (dt * 12f).coerceIn(0f, 1f)
        renderState.playerEyeHeight = smoothEyeHeight

        if (isMoving && isGrounded) {
            footstepTimer -= dt
            if (footstepTimer <= 0f) {
                footstepTimer = if (inputState.isSprinting) 0.30f else 0.44f
                audioEngine.playFootstep()
            }
            footprintTimer -= dt
            if (footprintTimer <= 0f) {
                footprintTimer = 0.55f
                footprints.add(FootprintMarker(renderState.playerPos.x, renderState.playerPos.z))
                if (footprints.size > 40) footprints.removeAt(0)
            }
        }
        footprints.forEach { it.life -= dt }
        footprints.removeAll { it.life <= 0f }

        // Weapon & ability updates
        weaponInventory.isAiming = inputState.isAiming
        weaponInventory.update(dt, isMoving, inputState.isSprinting)
        abilitySystem.update(dt)
        renderState.abilityActiveGlow = if (abilitySystem.isActive) 1f else 0f
        renderState.activeWeapon = weaponInventory.currentWeapon
        renderState.drawState = weaponInventory.drawState
        renderState.drawProgress = weaponInventory.drawProgress
        renderState.isReloading = weaponInventory.isReloading
        renderState.reloadProgress = weaponInventory.reloadProgress
        renderState.aimBlend = weaponInventory.aimBlend
        renderState.sprintBlend = weaponInventory.sprintBlend
        renderState.recoilKickZ = weaponInventory.recoilKickZ
        renderState.meleeAnimProgress = (weaponInventory.meleeAnimTimer / 0.28f).coerceIn(0f, 1f)
        renderState.isAiming = weaponInventory.isAiming
        renderState.recoilPitch = weaponInventory.recoilPitch
        renderState.recoilYaw = weaponInventory.recoilYaw
        renderState.bobOffsetX = weaponInventory.bobOffsetX
        renderState.bobOffsetY = weaponInventory.bobOffsetY

        // Continuous fire
        if (inputState.isFiring && weaponInventory.canFire()) {
            firePlayerWeapon()
        }

        // Grenades with wall-bounce collision physics & smoke/spark trail
        val gIter = thrownGrenades.iterator()
        while (gIter.hasNext()) {
            val g = gIter.next()
            if (g.active) {
                renderState.particles.spawnGrenadeTrail(g.pos)
            }
            val exploded = g.update(dt) { gPos ->
                WorldCollision.resolveEntityPosition(gPos, 0.24f, currentRegion, tanks)
            }
            if (exploded) {
                handleExplosion(g.pos, radius = 9.5f, damage = 180f)
                gIter.remove()
            }
        }

        // Enemies AI
        val coverPoints = WorldContentRegistry.buildings.filter { it.region == currentRegion }.map { it.pos }
        for (enemy in enemies) {
            enemy.update(dt, renderState.playerPos, coverPoints) { origin, dir, dmg ->
                renderState.particles.addTracer(origin, origin + dir * 24f)
                if (origin.distanceTo(renderState.playerPos) < 34f && Math.random() < 0.30) {
                    applyDamageToPlayer(dmg)
                }
            }
            if (!enemy.isDead) {
                WorldCollision.resolveEntityPosition(
                    enemy.pos,
                    WorldCollision.ENEMY_RADIUS,
                    currentRegion,
                    tanks
                )
            }
        }

        // Allies AI
        for (ally in allies) {
            ally.update(dt, renderState.playerPos, enemies) { origin, target ->
                renderState.particles.addTracer(origin, target)
            }
            WorldCollision.resolveEntityPosition(
                ally.pos,
                WorldCollision.ENEMY_RADIUS,
                currentRegion,
                tanks
            )
        }

        // Tanks
        for (tank in tanks) {
            if (!tank.isSoviet) {
                tank.update(dt, renderState.playerPos) { cannonTip, target ->
                    renderState.particles.addTracer(cannonTip, target)
                    renderState.particles.spawnExplosion(cannonTip, 14)
                    if (target.distanceTo(renderState.playerPos) < 28f && Math.random() < 0.25) {
                        applyDamageToPlayer(22f)
                    }
                }
            }
        }

        // Living World NPCs & Wildlife
        val npcMaxDist = when (renderState.graphicsQuality) {
            GraphicsQuality.LOW -> 85f
            GraphicsQuality.MEDIUM -> 140f
            GraphicsQuality.HIGH -> 240f
        }
        for (npc in worldNPCs) {
            if (isNpcInRegion(npc) && npc.pos.distanceTo(renderState.playerPos) <= npcMaxDist) {
                npc.updateSchedule(dt, renderState.worldTimeHours, renderState.playerPos, reputation)
            }
        }
        for (w in wildlife) w.update(dt)

        renderState.objectiveTarget = computeObjectiveTarget()
        voiceManager.update(dt, audioEngine)

        uiSyncTimer += dt
        if (uiSyncTimer >= 0.05f) {
            uiSyncTimer = 0f
            pushUiSnapshot()
        }
    }

    private fun computeObjectiveTarget(): Vec3? {
        val pos = renderState.playerPos
        val nearestEnemy = enemies
            .filter { !it.isDead }
            .minByOrNull { it.pos.distanceTo(pos) }
        if (nearestEnemy != null) return nearestEnemy.pos

        val nearestSecret = WorldContentRegistry.secrets
            .filter { it.region == currentRegion && !foundSecrets.contains(it.id) }
            .minByOrNull { it.pos.distanceTo(pos) }
        if (nearestSecret != null) return nearestSecret.pos

        val nearestBuilding = WorldContentRegistry.buildings
            .filter { it.region == currentRegion && it.isEnterable }
            .minByOrNull { it.pos.distanceTo(pos) }
        if (nearestBuilding != null) return nearestBuilding.pos

        return worldNPCs
            .filter { isNpcInRegion(it) && (it.role == NPCRole.ALLY || it.role == NPCRole.STORY || it.role == NPCRole.MERCHANT) }
            .minByOrNull { it.pos.distanceTo(pos) }
            ?.pos
    }

    // ---- Combat Actions ----
    fun firePlayerWeapon() {
        val weapon = weaponInventory.currentWeapon ?: return
        if (!weaponInventory.fire()) return

        audioEngine.playGunshot(weapon)
        renderState.muzzleFlashIntensity = 1.0f

        val spreadScale = weapon.baseSpread * (1f - weaponInventory.aimBlend * 0.72f) * (1f + renderState.playerSpeedRatio * 0.6f)
        val spreadX = (Math.random().toFloat() - 0.5f) * spreadScale
        val spreadY = (Math.random().toFloat() - 0.5f) * spreadScale

        val yawRad = Math.toRadians((renderState.playerYaw + renderState.recoilYaw).toDouble())
        val pitchRad = Math.toRadians((renderState.playerPitch + renderState.recoilPitch).toDouble())
        val dir = Vec3(
            (sin(yawRad) * cos(pitchRad)).toFloat() + spreadX,
            sin(pitchRad).toFloat() + spreadY,
            (cos(yawRad) * cos(pitchRad)).toFloat()
        ).normalized()
        val origin = Vec3(renderState.playerPos.x, renderState.playerPos.y + renderState.playerEyeHeight, renderState.playerPos.z)
        renderState.particles.spawnMuzzleSmoke(origin + dir * 0.7f, dir)
        renderState.particles.addTracer(origin + dir * 0.8f, origin + dir * 45f)

        // Alert nearby enemies by sound
        enemies.forEach { it.alertBySound(renderState.playerPos) }

        val ray = Ray(origin, dir)
        var hitEnemy: EnemySoldier? = null
        var closestDist = 75f
        for (e in enemies) {
            if (e.isDead) continue
            val t = ray.intersectsAABB(e.getAABB())
            if (t != null && t < closestDist) {
                closestDist = t
                hitEnemy = e
            }
        }

        // Check huntable ground animals
        var hitAnimal: WildlifeEntity? = null
        var closestAnimalDist = 75f
        for (w in wildlife) {
            if (w.isDead || w.isBird) continue
            val t = ray.intersectsAABB(w.getAABB())
            if (t != null && t < closestAnimalDist) {
                closestAnimalDist = t
                hitAnimal = w
            }
        }

        if (hitEnemy != null && (hitAnimal == null || closestDist <= closestAnimalDist)) {
            hitMarkerTimer = 0.16f
            val hitPos = origin + dir * closestDist
            renderState.particles.spawnBloodPuff(hitPos)
            hitEnemy.applyKnockback(dir.x, dir.z, if (weapon == WeaponType.MOSIN) 4.4f else 2.2f)
            // NOTE: Gunshots do NOT increment Wife's 10th melee strike counter!
            val defeated = if (abilitySystem.isIvanTwoHitActive()) {
                hitEnemy.takeIvanAbilityHit()
            } else {
                hitEnemy.takeDamage(weapon.damage)
            }
            if (defeated) {
                onEnemyDefeated(hitEnemy)
            }
            return
        }

        if (hitAnimal != null) {
            hitMarkerTimer = 0.16f
            val hitPos = origin + dir * closestAnimalDist
            renderState.particles.spawnBloodPuff(hitPos)
            if (hitAnimal.takeDamage(weapon.damage, renderState.playerPos)) {
                showToast("Добыча: ${hitAnimal.species.displayName}! Подойдите и снимите шкуру.")
            } else {
                showToast("${hitAnimal.species.displayName} ранен!")
            }
            return
        }

        // Check tanks
        for (tank in tanks) {
            if (tank.isDestroyed || tank.isSoviet) continue
            if (ray.intersectsAABB(tank.getAABB()) != null) {
                hitMarkerTimer = 0.16f
                renderState.particles.spawnHitSparks(tank.pos + Vec3(0f, 1.5f, 0f), Vec3(0f, 1f, 0f))
                if (tank.takeDamage(weapon.damage * 0.3f)) {
                    handleExplosion(tank.pos, 10f, 120f)
                }
                return
            }
        }
    }

    fun performMeleeStrike() {
        if (!weaponInventory.triggerMelee()) return
        val origin = Vec3(renderState.playerPos.x, renderState.playerPos.y + 1.2f, renderState.playerPos.z)
        val yawRad = Math.toRadians(renderState.playerYaw.toDouble())
        val fwd = Vec3(sin(yawRad).toFloat(), 0f, cos(yawRad).toFloat())

        val target = enemies.firstOrNull { e ->
            if (e.isDead) return@firstOrNull false
            val toE = e.pos - renderState.playerPos
            toE.length() <= 3.6f && toE.normalized().dot(fwd) > 0.15f
        }

        if (target == null) {
            val animal = wildlife.firstOrNull { w ->
                if (w.isDead || w.isBird) return@firstOrNull false
                val toW = w.pos - renderState.playerPos
                toW.length() <= 3.8f && toW.normalized().dot(fwd) > 0.1f
            }
            if (animal != null) {
                hitMarkerTimer = 0.2f
                audioEngine.playMeleeHit(true)
                renderState.particles.spawnBloodPuff(animal.pos + Vec3(0f, 0.7f, 0f))
                if (animal.takeDamage(45f, renderState.playerPos)) {
                    showToast("Добыча: ${animal.species.displayName}! Подойдите и снимите шкуру.")
                }
                pushUiSnapshot()
                return
            }
            audioEngine.playMeleeHit(false)
            return
        }

        hitMarkerTimer = 0.2f
        val defeated = when {
            activeCharacter == PlayableCharacter.WIFE -> {
                val isTenth = abilitySystem.registerSuccessfulMeleeHit()
                audioEngine.playMeleeHit(isTenth)
                if (isTenth) {
                    achievementManager.unlock("tenth_strike_master", activeSlot)
                    showToast("ДЕСЯТЫЙ УДАР! Враг мгновенно повержен!")
                    target.defeatImmediately()
                } else {
                    showToast("Удар ${abilitySystem.wifeMeleeHitCounter}/10")
                    target.takeDamage(22f)
                }
            }
            abilitySystem.isIvanTwoHitActive() -> {
                audioEngine.playMeleeHit(true)
                target.takeIvanAbilityHit()
            }
            else -> {
                audioEngine.playMeleeHit(false)
                target.takeDamage(40f)
            }
        }
        renderState.particles.spawnHitSparks(target.pos + Vec3(0f, 1.3f, 0f), fwd * -1f)
        if (defeated) onEnemyDefeated(target)
        pushUiSnapshot()
    }

    fun throwGrenade() {
        if (weaponInventory.grenadesCount <= 0) {
            showToast("Нет гранат Ф-1")
            return
        }
        weaponInventory.grenadesCount--
        val yawRad = Math.toRadians(renderState.playerYaw.toDouble())
        val pitchRad = Math.toRadians(renderState.playerPitch.toDouble())
        val dir = Vec3(
            (sin(yawRad) * cos(pitchRad)).toFloat(),
            (sin(pitchRad) + 0.35f).toFloat(),
            (cos(yawRad) * cos(pitchRad)).toFloat()
        ).normalized()
        thrownGrenades.add(
            ThrownGrenade(
                pos = Vec3(renderState.playerPos.x, renderState.playerPos.y + 1.5f, renderState.playerPos.z),
                vel = dir * 13f
            )
        )
        showToast("Граната Ф-1 брошена!")
    }

    private fun handleExplosion(center: Vec3, radius: Float, damage: Float) {
        audioEngine.playExplosion()
        renderState.particles.spawnExplosion(center, 54)
        renderState.activeExplosions.add(ActiveExplosionEffect(pos = Vec3(center.x, center.y, center.z), duration = 1.25f, maxRadius = 6.5f))
        renderState.explosionLightPos.set(center.x, center.y, center.z)
        renderState.explosionLightIntensity = 1.0f
        val distToPlayer = center.distanceTo(renderState.playerPos)
        renderState.cameraShakeIntensity = (1.1f - (distToPlayer / 36f)).coerceIn(0.28f, 1.0f)

        for (e in enemies) {
            val d = e.pos.distanceTo(center)
            if (!e.isDead && d <= radius) {
                val pushDir = (e.pos - center).normalized()
                e.applyKnockback(pushDir.x, pushDir.z, ((radius - d) / radius * 9.5f).coerceIn(2f, 9.5f))
                if (e.takeDamage(damage * (1f - (d / (radius * 1.4f))).coerceIn(0.35f, 1f))) {
                    onEnemyDefeated(e)
                }
            }
        }
        for (w in wildlife) {
            if (!w.isDead && !w.isBird && w.pos.distanceTo(center) <= radius) {
                if (w.takeDamage(damage, center)) {
                    showToast("Добыча: ${w.species.displayName}! Подойдите и снимите шкуру.")
                }
            }
        }
        for (t in tanks) {
            if (!t.isDestroyed && !t.isSoviet && t.pos.distanceTo(center) <= radius) {
                t.takeDamage(damage * 1.4f)
            }
        }
    }

    private fun onEnemyDefeated(enemy: EnemySoldier) {
        defeatedEnemiesCount++
        playerInventory.moneyRubles += 60
        reputation = (reputation + 1).coerceIn(0, 100)
        val remaining = enemies.count { !it.isDead }
        if (remaining > 0 && voiceManager.currentDialogue == null && activeCharacter != PlayableCharacter.WIFE) {
            val line = when (remaining % 3) {
                0 -> DialogueLine("Сержант Ковалёв", "Минус один! Хороший выстрел, держим темп!", 2.8f)
                1 -> DialogueLine("Иван Иванов", "Точно в цель! Осталось ещё $remaining.", 2.8f)
                else -> DialogueLine("Сержант Ковалёв", "Чисто снял! Не сбавляй!", 2.5f)
            }
            voiceManager.queueDialogue(line)
        }
        if (remaining == 0 && enemies.isNotEmpty()) {
            onAllEnemiesClearedInRegion()
        }
    }

    private fun applyDamageToPlayer(dmg: Float) {
        if (abilitySystem.isInvulnerable()) return // Alexey "ПОСЛЕДНИЙ РУБЕЖ"
        val finalDmg = dmg * abilitySystem.incomingDamageMultiplier()
        if (finalDmg <= 0f) return
        playerHealth -= finalDmg
        damageFlashAlpha = 0.95f
        renderState.cameraShakeIntensity = (renderState.cameraShakeIntensity + 0.35f).coerceAtMost(0.85f)
        if (playerHealth <= 0f) {
            playerHealth = 0f
            isPlayerDead = true
            pushUiSnapshot()
        }
    }

    fun respawnAtCheckpoint() {
        isPlayerDead = false
        playerHealth = playerMaxHealth
        renderState.playerPos.set(currentMission.playerStartPos)
        damageFlashAlpha = 0f
        showToast("Возрождение на контрольной точке")
        pushUiSnapshot()
    }

    fun activateAbility() {
        if (abilitySystem.activate()) {
            val isMemory = activeCharacter == PlayableCharacter.ALEXEY
            audioEngine.playAbilityActivate(isMemory)
            if (isMemory) {
                usedAlexeyAbilityOnce = true
                showToast("ПОСЛЕДНИЙ РУБЕЖ — 15 сек. неуязвимости!")
            } else if (activeCharacter.isIvan) {
                usedIvanAbilityOnce = true
                showToast("Я ЕЩЁ СТОЮ — 3 мин. повышенной стойкости и силы!")
            }
            if (usedAlexeyAbilityOnce && usedIvanAbilityOnce) {
                achievementManager.unlock("iron_will", activeSlot)
            }
            pushUiSnapshot()
        } else {
            val snap = abilitySystem.getSnapshot()
            if (activeCharacter == PlayableCharacter.WIFE) {
                showToast("Пассивная способность: каждый 10-й удар ближнего боя!")
            } else if (snap.cooldownRemainingSec > 0f) {
                showToast("Перезарядка: ${snap.cooldownRemainingSec.toInt()} сек.")
            }
        }
    }

    // ---- Interactions: Animals (Skinning), NPCs, Shops, Medpunkts, Safehouses, Buildings, Secrets, Decisions ----
    private fun findNearestInteractablePrompt(): String? {
        val pos = renderState.playerPos
        val carcass = wildlife.firstOrNull {
            it.isDead && !it.isSkinned && !it.isBird && it.pos.distanceTo(pos) < 4.5f
        }
        if (carcass != null) return "[□ / E] Снять шкуру: ${carcass.species.displayName}"

        val secret = WorldContentRegistry.secrets.firstOrNull {
            it.region == currentRegion && !foundSecrets.contains(it.id) && it.pos.distanceTo(pos) < 5.0f
        }
        if (secret != null) return "[□ / E] Осмотреть секрет: ${secret.title}"

        val npc = worldNPCs.firstOrNull { isNpcInRegion(it) && it.pos.distanceTo(pos) < 4.5f }
        if (npc != null) {
            return when {
                npc.shopId != null -> "[□ / E] Магазин: ${npc.name}"
                npc.isHealer -> "[□ / E] Медпункт: ${npc.name}"
                else -> "[□ / E] Поговорить: ${npc.name}"
            }
        }

        val bld = WorldContentRegistry.buildings.firstOrNull {
            it.region == currentRegion && it.isEnterable && it.pos.distanceTo(pos) < 6.0f
        }
        if (bld != null) {
            return when {
                bld.hasMedpunkt -> "[□ / E] Медпункт (Лечение): ${bld.name}"
                bld.hasSafehouse -> "[□ / E] Убежище (Сохранить): ${bld.name}"
                bld.shopId != null -> "[□ / E] Магазин: ${bld.name}"
                else -> "[□ / E] Войти: ${bld.name}"
            }
        }

        val pendingDec = DecisionRegistry.getDecisionsForChapter(currentChapter).firstOrNull {
            !decisionsMade.containsKey(it.id) && it.region == currentRegion
        }
        if (pendingDec != null) return "[□ / E] Решение: ${pendingDec.title}"

        return null
    }

    fun performContextInteract() {
        val pos = renderState.playerPos
        val carcass = wildlife.firstOrNull {
            it.isDead && !it.isSkinned && !it.isBird && it.pos.distanceTo(pos) < 4.5f
        }
        if (carcass != null) {
            val peltId = carcass.skin()
            if (peltId != null) {
                val added = playerInventory.addItem(peltId, 1)
                val peltDef = ItemCatalog.get(peltId)
                if (added && peltDef != null) {
                    audioEngine.playUiClick()
                    showToast("Снята шкура: ${peltDef.name} (продажа ~${peltDef.sellPrice} ₽)")
                } else {
                    showToast("Инвентарь полон!")
                }
                pushUiSnapshot()
            }
            return
        }

        val secret = WorldContentRegistry.secrets.firstOrNull {
            it.region == currentRegion && !foundSecrets.contains(it.id) && it.pos.distanceTo(pos) < 5.0f
        }
        if (secret != null) {
            foundSecrets.add(secret.id)
            playerInventory.moneyRubles += secret.rewardRubles
            secret.grantsDocumentId?.let { addDocument(it) }
            achievementManager.recordSecretFound(secret.id, foundSecrets, activeSlot)
            showToast("Секрет найден: ${secret.title} (+${secret.rewardRubles} ₽)")
            pushUiSnapshot()
            return
        }

        val npc = worldNPCs.firstOrNull { isNpcInRegion(it) && it.pos.distanceTo(pos) < 4.5f }
        if (npc != null) {
            interactWithNpc(npc)
            return
        }

        val bld = WorldContentRegistry.buildings.firstOrNull {
            it.region == currentRegion && it.isEnterable && it.pos.distanceTo(pos) < 6.0f
        }
        if (bld != null) {
            bld.containsDocumentId?.let { addDocument(it) }
            bld.containsSecretId?.let {
                if (foundSecrets.add(it)) {
                    achievementManager.recordSecretFound(it, foundSecrets, activeSlot)
                }
            }
            when {
                bld.shopId != null -> openShop(bld.shopId)
                bld.hasMedpunkt -> {
                    playerHealth = playerMaxHealth
                    damageFlashAlpha = 0f
                    audioEngine.playUiClick()
                    showToast("${bld.name}: раны обработаны, здоровье 100%!")
                    pushUiSnapshot()
                }
                bld.hasSafehouse -> {
                    playerHealth = (playerHealth + playerMaxHealth * 0.35f).coerceAtMost(playerMaxHealth)
                    damageFlashAlpha = 0f
                    audioEngine.playUiClick()
                    saveCurrentGame(SaveType.CHECKPOINT, "Убежище: ${bld.name}")
                    showToast("Отдых в убежище «${bld.name}» — прогресс сохранён!")
                    pushUiSnapshot()
                }
                else -> {
                    activeBuildingInterior = bld.name to bld.interiorDescription
                    pushUiSnapshot()
                }
            }
            return
        }

        val pendingDec = DecisionRegistry.getDecisionsForChapter(currentChapter).firstOrNull {
            !decisionsMade.containsKey(it.id) && it.region == currentRegion
        }
        if (pendingDec != null) {
            activeDecision = pendingDec
            abilitySystem.isCutsceneBlocked = true
            pushUiSnapshot()
        }
    }

    private fun interactWithNpc(npc: WorldNPC) {
        npc.relationship = npcRelationships[npc.id] ?: npc.relationship
        npcMemories[npc.id]?.let { npc.memoryTags.addAll(it) }

        if (npc.role == NPCRole.GUARD && reputation < 25) {
            val fine = 150
            detentionCount++
            totalFinesPaid += fine
            playerInventory.moneyRubles = (playerInventory.moneyRubles - fine).coerceAtLeast(0)
            reputation = (reputation + 15).coerceIn(0, 100)
            val arrestMsg = "Стой, боец! Поступила жалоба за нарушение порядка. Уплачен штраф $fine ₽. Смотри, чтобы такого больше не повторялось — репутация восстановлена до $reputation."
            activeConversation = NpcConversationState(
                npcId = npc.id,
                speakerName = npc.name,
                roleTitle = DialogueTreeRegistry.roleTitle(npc.role),
                personality = npc.personality,
                relationship = npc.relationship,
                moodTag = "Строго",
                weatherNote = "Пост комендатуры",
                currentText = arrestMsg,
                replies = emptyList(),
                isFollowUp = true
            )
            voiceManager.speakImmediate(arrestMsg, npc.name, isRadio = false)
            pushUiSnapshot()
            return
        }

        val conv = DialogueTreeRegistry.buildConversation(
            npc = npc,
            character = activeCharacter,
            reputation = reputation,
            weather = renderState.weatherType,
            timePhase = computeTimePhase(renderState.worldTimeHours),
            region = currentRegion,
            decisionsMade = decisionsMade,
            worldFlags = worldFlags,
            memories = npcMemories[npc.id] ?: npc.memoryTags
        )
        npc.memoryTags.add("talked_${activeCharacter.id}")
        npcMemories.getOrPut(npc.id) { mutableSetOf() }.add("talked_${activeCharacter.id}")
        activeConversation = conv
        voiceManager.speakImmediate(conv.currentText, npc.name, isRadio = false)
        pushUiSnapshot()
    }

    private fun addDocument(docId: String) {
        val doc = WorldContentRegistry.documents.firstOrNull { it.id == docId } ?: return
        if (doc.category == ItemCategory.LETTER) {
            foundLetters.add(docId)
            playerInventory.addItem("letter_bundle", 1)
        } else if (doc.category == ItemCategory.KEY) {
            playerInventory.addItem(if (docId.contains("vault")) "key_archive" else "key_lonely_house", 1)
        } else {
            foundDocuments.add(docId)
            playerInventory.addItem("doc_bundle", 1)
        }
        achievementManager.recordDocumentFound(docId, foundDocuments, activeSlot)
    }

    fun applyStoryDecision(decision: StoryDecision, option: DecisionOption) {
        decisionsMade[decision.id] = option.id
        reputation = (reputation + option.reputationDelta).coerceIn(0, 100)
        playerInventory.moneyRubles = (playerInventory.moneyRubles + option.moneyDelta).coerceAtLeast(0)
        option.grantsFlag?.let { worldFlags.add(it) }
        option.grantsDocumentId?.let { addDocument(it) }
        option.npcId?.let { id ->
            npcRelationships[id] = ((npcRelationships[id] ?: 50) + option.npcRelationDelta).coerceIn(0, 100)
            worldNPCs.firstOrNull { it.id == id }?.let { npc ->
                npc.relationship = npcRelationships[id] ?: 50
                npc.memoryTags.add("${decision.id}:${option.id}")
            }
        }
        activeDecision = null
        abilitySystem.isCutsceneBlocked = false
        showToast("Решение принято: ${option.consequenceSummary}")

        // Final choice triggers one of the 3 endings!
        if (decision.id == "d30" && activeCharacter == PlayableCharacter.ALEXEY) {
            triggerEndingFromFinalChoice(option.id)
        } else {
            saveCurrentGame(SaveType.CHECKPOINT, "Решение: ${decision.title}")
        }
        pushUiSnapshot()
    }

    private fun onAllEnemiesClearedInRegion() {
        val m = currentMission
        if (!completedMissions.contains(m.id)) {
            completedMissions.add(m.id)
            lastCompletedMissionTitle = m.title
            playerInventory.moneyRubles += m.rewardRubles
            achievementManager.recordMissionCompleted(m.id, m.chapterNumber, activeSlot)
            voiceManager.queueDialogues(m.victoryDialogues)
        }

        val allCharMissions = MissionRegistry.getMissionsForCharacter(activeCharacter)
        if (activeCharacter == PlayableCharacter.ALEXEY && m.chapterNumber >= allCharMissions.size) {
            // Prompt final decision if not yet made
            val finalDec = DecisionRegistry.decisions.firstOrNull { it.id == "d30" }
            if (finalDec != null && !decisionsMade.containsKey("d30")) {
                activeDecision = finalDec
                abilitySystem.isCutsceneBlocked = true
                pushUiSnapshot()
            } else {
                triggerEndingFromFinalChoice(decisionsMade["d30"])
            }
        } else if (m.chapterNumber < allCharMissions.size) {
            val next = m.chapterNumber + 1
            if (activeCharacter == PlayableCharacter.ALEXEY && next > highestUnlockedChapter) {
                highestUnlockedChapter = next
            }
            loadMission(activeCharacter, next)
            saveCurrentGame(SaveType.CHECKPOINT, "Начало: ${currentMission.title}")
            showToast("Миссия пройдена! +${m.rewardRubles} ₽")
        } else {
            // Post-ending campaign finished (Wife or Ivan!)
            achievementManager.recordCampaignCompleted(activeCharacter, activeSlot)
            saveCurrentGame(SaveType.AUTO, "Завершена кампания: ${activeCharacter.displayName}")
            showToast("Кампания «${activeCharacter.displayName}» успешно завершена!")
        }
        pushUiSnapshot()
    }

    /**
     * Evaluates and initiates one of the 3 mandatory endings.
     */
    fun triggerEndingFromFinalChoice(explicitChoiceId: String? = null) {
        val ending = EndingSystem.evaluateEnding(
            decisionsMade = decisionsMade,
            foundDocuments = foundDocuments,
            foundSecrets = foundSecrets,
            reputation = reputation,
            explicitFinalChoice = explicitChoiceId
        )
        endingReached = ending
        val allAlexeyIds = MissionRegistry.missions.map { it.id }.toSet()
        val completedAllAlexey = completedMissions.containsAll(allAlexeyIds)
        achievementManager.recordEnding(
            ending = ending,
            slotNumber = activeSlot,
            completedAllAlexeyMissions = completedAllAlexey,
            skippedMissionCount = skippedMissionCount,
            speedrunEligible = isSpeedrunEligible,
            speedrunSeconds = speedrunSeconds
        )
        syncActiveCharacterSnapshot()
        pendingEnding = ending
        currentScreen = AppScreen.ENDING_SCREEN
        abilitySystem.isCutsceneBlocked = true
        saveCurrentGame(SaveType.CHECKPOINT, "Концовка: ${ending.title}")
        pushUiSnapshot()
    }

    /**
     * Switches to Wife (Bad Ending), Ivan Investigation (Secret Ending), or Ivan Legacy (Good Ending)
     * with strictly verified property transfer rules.
     */
    fun proceedAfterEnding() {
        val ending = pendingEnding ?: return
        syncActiveCharacterSnapshot()
        val transition = EndingSystem.createPostEndingTransition(
            ending = ending,
            alexeySnapshot = alexeySavedState,
            allFoundDocs = foundDocuments,
            allFoundLetters = foundLetters,
            allFoundSecrets = foundSecrets
        )

        activeCharacter = transition.newCharacter
        when (activeCharacter) {
            PlayableCharacter.WIFE -> wifeSavedState = transition.newSnapshot
            PlayableCharacter.IVAN_INVESTIGATION -> ivanInvSavedState = transition.newSnapshot
            PlayableCharacter.IVAN_LEGACY -> ivanLegacySavedState = transition.newSnapshot
            PlayableCharacter.ALEXEY -> {}
        }

        // Strict reset of per-campaign mission progress for the new character!
        completedMissions.clear()
        completedSideQuests.clear()
        if (!transition.inheritsAlexeyGear) {
            foundDocuments.clear()
            foundLetters.clear()
            foundSecrets.clear()
        }

        applyCharacterSnapshot(activeCharacter, transition.newSnapshot)
        loadMission(activeCharacter, 1)
        achievementManager.recordCharacterStarted(activeCharacter, activeSlot)
        pendingEnding = null
        pendingTransitionMessage = transition.openingMonologue
        currentScreen = AppScreen.PLAYING
        abilitySystem.isCutsceneBlocked = false
        renderState.isMenuBackgroundMode = false
        saveCurrentGame(SaveType.AUTO, "Переход: ${activeCharacter.displayName}")
        showToast(transition.openingMonologue)
        pushUiSnapshot()
    }

    fun dismissTransitionBanner() {
        pendingTransitionMessage = null
        pushUiSnapshot()
    }

    // ---- Economy & Inventory Actions ----
    fun buyShopItem(itemId: String) {
        val (ok, msg) = playerInventory.buyItem(itemId, reputation, activeCharacter)
        if (ok) {
            val def = ItemCatalog.get(itemId)
            def?.grantsWeapon?.let { weaponInventory.addWeapon(it) }
            def?.ammoType?.let { weaponInventory.addAmmo(it, def.ammoAmount) }
            if ((def?.grenadeAmount ?: 0) > 0) weaponInventory.grenadesCount += def!!.grenadeAmount
            audioEngine.playUiClick()
        }
        showToast(msg)
        pushUiSnapshot()
    }

    fun sellInventoryItem(itemId: String) {
        val (ok, msg) = playerInventory.sellItem(itemId, reputation)
        if (ok) audioEngine.playUiClick()
        showToast(msg)
        pushUiSnapshot()
    }

    fun useMedkitItem(itemId: String) {
        val def = ItemCatalog.get(itemId) ?: return
        if (def.healAmount <= 0f) return
        if (playerHealth >= playerMaxHealth) {
            showToast("Здоровье уже полное")
            return
        }
        if (playerInventory.removeItem(itemId, 1)) {
            playerHealth = (playerHealth + def.healAmount).coerceAtMost(playerMaxHealth)
            audioEngine.playUiClick()
            showToast("Использовано: ${def.name} (+${def.healAmount.toInt()} HP)")
            pushUiSnapshot()
        }
    }

    fun completeSideQuest(questId: String) {
        val sq = MissionRegistry.sideQuests.firstOrNull { it.id == questId } ?: return
        if (completedSideQuests.contains(questId)) return
        completedSideQuests.add(questId)
        playerInventory.moneyRubles += sq.rewardRubles
        reputation = (reputation + sq.reputationReward).coerceIn(0, 100)
        sq.grantsDocumentId?.let { addDocument(it) }
        achievementManager.recordSideQuestCompleted(activeSlot)
        showToast("Задание выполнено: ${sq.title} (+${sq.rewardRubles} ₽)")
        pushUiSnapshot()
    }

    // ---- Settings Actions ----
    fun updateSensitivity(v: Float) { saveManager.sensitivity = v.coerceIn(0.3f, 2.5f); pushUiSnapshot() }
    fun updateInvertY(v: Boolean) { saveManager.invertY = v; pushUiSnapshot() }
    fun updateSfxVolume(v: Float) { saveManager.sfxVolume = v.coerceIn(0f, 1f); audioEngine.sfxVolume = v; pushUiSnapshot() }
    fun updateVoiceVolume(v: Float) { saveManager.voiceVolume = v.coerceIn(0f, 1f); voiceManager.voiceVolume = v; pushUiSnapshot() }
    fun updateMusicVolume(v: Float) { saveManager.musicVolume = v.coerceIn(0f, 1f); audioEngine.musicVolume = v; pushUiSnapshot() }
    fun updateGraphicsQuality(q: GraphicsQuality) { saveManager.graphicsQuality = q; renderState.graphicsQuality = q; pushUiSnapshot() }
    fun updateControlScheme(c: ControlScheme) { saveManager.controlScheme = c; pushUiSnapshot() }
    fun updateAchievementNotifications(enabled: Boolean) {
        achievementManager.setNotificationsEnabled(enabled)
        pushUiSnapshot()
    }

    // ---- L1 Radial Weapon & Gear Wheel ----
    private fun buildWeaponWheelSlices(): List<WeaponWheelSlice> {
        val list = mutableListOf<WeaponWheelSlice>()
        for ((idx, wpn) in weaponInventory.weapons.withIndex()) {
            val mag = weaponInventory.ammoInMag[wpn] ?: 0
            val res = weaponInventory.ammoReserve[wpn] ?: 0
            val active = !weaponInventory.areHandsFree && weaponInventory.selectedIndex == idx
            list.add(WeaponWheelSlice("wpn_$idx", wpn.displayName, "$mag/$res", isActive = active))
        }
        list.add(
            WeaponWheelSlice(
                "holster",
                "Руки свободны",
                if (weaponInventory.areHandsFree) "Убрано" else "Убрать",
                isActive = weaponInventory.areHandsFree
            )
        )
        list.add(
            WeaponWheelSlice(
                "grenade",
                "Граната Ф-1",
                "×${weaponInventory.grenadesCount}",
                isEnabled = weaponInventory.grenadesCount > 0
            )
        )
        val medQty = playerInventory.getQuantity("medkit_army") + playerInventory.getQuantity("medkit_bandages")
        list.add(
            WeaponWheelSlice(
                "medkit",
                "Аптечка",
                "×$medQty",
                isEnabled = medQty > 0
            )
        )
        list.add(WeaponWheelSlice("melee", "Удар", "Ближн. бой"))
        return list
    }

    fun openWeaponWheel() {
        val slices = buildWeaponWheelSlices()
        val currentIdx = slices.indexOfFirst { it.isActive }.coerceAtLeast(0)
        wheelSelectedIndex = currentIdx
        inputState.isWeaponWheelOpen = true
        inputState.isFiring = false
        inputState.isAiming = false
        pushUiSnapshot()
    }

    fun closeWeaponWheel(applySelection: Boolean) {
        if (!inputState.isWeaponWheelOpen) return
        val slices = buildWeaponWheelSlices()
        inputState.isWeaponWheelOpen = false
        if (applySelection && wheelSelectedIndex in slices.indices) {
            applyWeaponWheelChoice(slices[wheelSelectedIndex].id)
        }
        pushUiSnapshot()
    }

    fun selectWeaponWheelSlice(index: Int) {
        val slices = buildWeaponWheelSlices()
        if (index !in slices.indices) return
        wheelSelectedIndex = index
        inputState.isWeaponWheelOpen = false
        applyWeaponWheelChoice(slices[index].id)
        pushUiSnapshot()
    }

    private fun applyWeaponWheelChoice(id: String) {
        when {
            id.startsWith("wpn_") -> {
                val idx = id.removePrefix("wpn_").toIntOrNull() ?: return
                weaponInventory.requestSwitch(idx)
            }
            id == "holster" -> {
                if (!weaponInventory.areHandsFree) weaponInventory.toggleHolster()
            }
            id == "grenade" -> throwGrenade()
            id == "medkit" -> {
                val medId = when {
                    playerInventory.getQuantity("medkit_army") > 0 -> "medkit_army"
                    playerInventory.getQuantity("medkit_bandages") > 0 -> "medkit_bandages"
                    else -> null
                }
                if (medId != null) useMedkitItem(medId) else showToast("Нет аптечек")
            }
            id == "melee" -> performMeleeStrike()
        }
    }

    private fun showToast(msg: String) {
        toastMessage = msg
        toastTimer = 3.2f
    }

    private fun computeTimePhase(hours: Float): TimeOfDayPhase = when {
        hours in 5f..8.5f -> TimeOfDayPhase.DAWN
        hours in 8.5f..17.5f -> TimeOfDayPhase.DAY
        hours in 17.5f..20.5f -> TimeOfDayPhase.SUNSET
        else -> TimeOfDayPhase.NIGHT
    }

    private fun pushUiSnapshot() {
        val w = weaponInventory.currentWeapon
        val selSlotSaves = saveManager.listSavesForSlot(currentSaveListSlot)
        val proj = renderState.hudProjectionRef.get()
        val gamepadActive = inputState.isGamepadConnected ||
            saveManager.controlScheme == ControlScheme.GAMEPAD_PS ||
            saveManager.controlScheme == ControlScheme.GAMEPAD_XBOX
        val desktopActive = inputState.isDesktopInputActive ||
            saveManager.controlScheme == ControlScheme.KEYBOARD
        _uiState.value = GameUiSnapshot(
            screen = currentScreen,
            activeSlot = activeSlot,
            activeCharacter = activeCharacter,
            currentChapter = currentChapter,
            activeMission = currentMission,
            currentRegion = currentRegion,
            health = playerHealth,
            maxHealth = playerMaxHealth,
            moneyRubles = playerInventory.moneyRubles,
            reputation = reputation,
            weaponName = w?.displayName ?: "Свободные руки",
            isHolstered = weaponInventory.areHandsFree,
            holsteredPistolName = weaponInventory.holsteredPistol?.displayName,
            slungLongWeaponName = weaponInventory.slungLongWeapon?.displayName,
            ammoInMag = w?.let { weaponInventory.ammoInMag[it] ?: 0 } ?: 0,
            ammoReserve = w?.let { weaponInventory.ammoReserve[it] ?: 0 } ?: 0,
            grenadesCount = weaponInventory.grenadesCount,
            isReloading = weaponInventory.isReloading,
            isAiming = weaponInventory.isAiming,
            isCrouching = inputState.isCrouching,
            hitMarkerActive = hitMarkerTimer > 0f,
            damageFlashAlpha = damageFlashAlpha,
            isPlayerDead = isPlayerDead,
            weather = renderState.weatherType,
            timeHours = renderState.worldTimeHours,
            timePhase = computeTimePhase(renderState.worldTimeHours),
            subtitle = currentSubtitle,
            interactPrompt = findNearestInteractablePrompt(),
            toastMessage = toastMessage,
            ability = abilitySystem.getSnapshot(),
            activeDecision = activeDecision,
            activeShop = activeShop,
            activeConversation = activeConversation,
            activeBuildingInterior = activeBuildingInterior,
            pendingEnding = pendingEnding,
            pendingTransitionMessage = pendingTransitionMessage,
            saveLimitWarning = saveLimitWarning,
            enemiesAlive = enemies.count { !it.isDead },
            totalSavesUsed = saveManager.getTotalSaveCount(),
            slotSummaries = saveManager.getSlotSummaries(),
            selectedSlotSaves = selSlotSaves,
            profileStats = achievementManager.profileStats,
            achievementPopup = currentAchievementPopup,
            foundDocuments = foundDocuments.toSet(),
            foundLetters = foundLetters.toSet(),
            foundSecrets = foundSecrets.toSet(),
            discoveredRegions = discoveredRegions.toSet(),
            completedMissions = completedMissions.toSet(),
            completedSideQuests = completedSideQuests.toSet(),
            decisionsMade = decisionsMade.toMap(),
            playtimeSeconds = playtimeSeconds,
            speedrunSeconds = speedrunSeconds,
            defeatedCount = defeatedEnemiesCount,
            controlScheme = saveManager.controlScheme,
            graphicsQuality = saveManager.graphicsQuality,
            sensitivity = saveManager.sensitivity,
            invertY = saveManager.invertY,
            sfxVolume = saveManager.sfxVolume,
            voiceVolume = saveManager.voiceVolume,
            musicVolume = saveManager.musicVolume,
            isGamepadActive = gamepadActive,
            isDesktopInputActive = desktopActive,
            aimBlend = weaponInventory.aimBlend,
            enemyMarkers = proj.enemyMarkers,
            guideLinePoints = proj.guideLinePoints,
            objectiveEdgeAngleRad = proj.objectiveEdgeAngleRad,
            lowHealthBloodAlpha = if (playerHealth < playerMaxHealth * 0.48f) {
                ((playerMaxHealth * 0.48f - playerHealth) / (playerMaxHealth * 0.48f)).coerceIn(0f, 0.85f)
            } else 0f,
            isWeaponWheelOpen = inputState.isWeaponWheelOpen,
            weaponWheelSlices = if (inputState.isWeaponWheelOpen) buildWeaponWheelSlices() else emptyList(),
            weaponWheelSelectedIndex = wheelSelectedIndex
        )
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
        voiceManager.release()
    }
}
