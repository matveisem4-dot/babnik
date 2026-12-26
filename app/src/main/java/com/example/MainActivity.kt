package com.example

import android.content.Context
import android.hardware.input.InputManager
import android.opengl.GLSurfaceView
import android.os.Build
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.lastfront.engine.graphics.LastFrontRenderer
import com.example.lastfront.game.controls.InputHandler
import com.example.lastfront.game.core.AppScreen
import com.example.lastfront.game.core.GameEngineController
import com.example.lastfront.game.core.GameUiSnapshot
import com.example.lastfront.game.save.SaveType
import com.example.lastfront.ui.screens.AchievementsScreen
import com.example.lastfront.ui.screens.ControlsScreen
import com.example.lastfront.ui.screens.EndingTransitionScreen
import com.example.lastfront.ui.screens.GameplayHud
import com.example.lastfront.ui.screens.InventoryScreen
import com.example.lastfront.ui.screens.JournalScreen
import com.example.lastfront.ui.screens.LoadGameScreen
import com.example.lastfront.ui.screens.MainMenuScreen
import com.example.lastfront.ui.screens.MapScreen
import com.example.lastfront.ui.screens.NewGameSlotsScreen
import com.example.lastfront.ui.screens.NpcConversationModal
import com.example.lastfront.ui.screens.PauseMenuOverlay
import com.example.lastfront.ui.screens.SettingsScreen
import com.example.lastfront.ui.screens.ShopScreen
import com.example.lastfront.ui.screens.StatisticsScreen
import com.example.lastfront.ui.screens.StoryDecisionModal
import com.example.ui.theme.FrontAmber
import com.example.ui.theme.FrontParchment
import com.example.ui.theme.FrontSurface
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val controller: GameEngineController by viewModels()
    private var glSurfaceView: GLSurfaceView? = null
    private lateinit var inputManager: InputManager

    private val inputDeviceListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = syncInputDevices()
        override fun onInputDeviceRemoved(deviceId: Int) = syncInputDevices()
        override fun onInputDeviceChanged(deviceId: Int) = syncInputDevices()
    }

    private fun syncInputDevices() {
        controller.setGamepadConnected(InputHandler.hasConnectedGamepad())
        controller.setDesktopInputActive(InputHandler.hasPhysicalKeyboardOrMouse())
    }

    private fun canCapturePointer(ui: GameUiSnapshot): Boolean {
        return ui.screen == AppScreen.PLAYING &&
            ui.isDesktopInputActive &&
            !ui.isGamepadActive &&
            !ui.isWeaponWheelOpen &&
            !ui.isPlayerDead &&
            ui.activeConversation == null &&
            ui.activeDecision == null &&
            ui.activeBuildingInterior == null
    }

    private fun syncPointerCapture(ui: GameUiSnapshot) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val view = glSurfaceView ?: return
        val shouldCapture = canCapturePointer(ui)
        if (shouldCapture) {
            if (!view.hasPointerCapture() && hasWindowFocus()) {
                controller.inputState.resetHoverCursor()
                view.requestFocus()
                view.requestPointerCapture()
            }
        } else if (view.hasPointerCapture()) {
            view.releasePointerCapture()
            controller.inputState.resetHoverCursor()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        inputManager = getSystemService(Context.INPUT_SERVICE) as InputManager
        syncInputDevices()

        setContent {
            MyApplicationTheme {
                val ui by controller.uiState.collectAsState()
                var returnToPause by remember { mutableStateOf(false) }

                LaunchedEffect(
                    ui.screen,
                    ui.isDesktopInputActive,
                    ui.isGamepadActive,
                    ui.isWeaponWheelOpen,
                    ui.isPlayerDead,
                    ui.activeConversation,
                    ui.activeDecision,
                    ui.activeBuildingInterior
                ) {
                    syncPointerCapture(ui)
                }

                BackHandler(
                    enabled = ui.screen != AppScreen.MAIN_MENU ||
                        ui.activeConversation != null ||
                        ui.activeBuildingInterior != null
                ) {
                    when {
                        ui.activeConversation != null -> controller.dismissNpcDialogue()
                        ui.activeBuildingInterior != null -> controller.dismissBuildingInterior()
                        ui.screen == AppScreen.PLAYING -> controller.navigateTo(AppScreen.PAUSED)
                        ui.screen == AppScreen.PAUSED ||
                            ui.screen == AppScreen.INVENTORY ||
                            ui.screen == AppScreen.MAP ||
                            ui.screen == AppScreen.JOURNAL ||
                            ui.screen == AppScreen.SHOP -> controller.closeOverlayToGame()
                        ui.screen == AppScreen.SETTINGS ||
                            ui.screen == AppScreen.CONTROLS ||
                            ui.screen == AppScreen.LOAD_GAME -> {
                            if (returnToPause) {
                                returnToPause = false
                                controller.navigateTo(AppScreen.PAUSED)
                            } else {
                                controller.navigateTo(AppScreen.MAIN_MENU)
                            }
                        }
                        else -> {
                            returnToPause = false
                            controller.navigateTo(AppScreen.MAIN_MENU)
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    // Always-alive real OpenGL ES 2.0 3D scene
                    AndroidView(
                        factory = { ctx ->
                            GLSurfaceView(ctx).apply {
                                setEGLContextClientVersion(2)
                                preserveEGLContextOnPause = true
                                isFocusable = true
                                isFocusableInTouchMode = true
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    setOnCapturedPointerListener(View.OnCapturedPointerListener { _, event ->
                                        if (controller.uiState.value.screen == AppScreen.PLAYING) {
                                            InputHandler.handleCapturedMouseEvent(event, controller.inputState)
                                            true
                                        } else {
                                            false
                                        }
                                    })
                                }
                                setRenderer(LastFrontRenderer(ctx.applicationContext, controller.renderState) { dt ->
                                    controller.onFrameTick(dt)
                                })
                                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                                glSurfaceView = this
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    LastFrontUiHost(
                        controller = controller,
                        returnToPause = returnToPause,
                        onSetReturnToPause = { returnToPause = it },
                        onExit = { finish() }
                    )
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            syncPointerCapture(controller.uiState.value)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            glSurfaceView?.let { if (it.hasPointerCapture()) it.releasePointerCapture() }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val snap = controller.uiState.value
        val currentScreen = snap.screen
        if (event.action == KeyEvent.ACTION_DOWN) {
            if (event.keyCode == KeyEvent.KEYCODE_M || event.keyCode == KeyEvent.KEYCODE_BUTTON_SELECT) {
                if (currentScreen == AppScreen.PLAYING) {
                    controller.navigateTo(AppScreen.MAP)
                    return true
                } else if (currentScreen == AppScreen.MAP) {
                    controller.closeOverlayToGame()
                    return true
                }
            } else if (event.keyCode == KeyEvent.KEYCODE_I) {
                if (currentScreen == AppScreen.PLAYING) {
                    controller.navigateTo(AppScreen.INVENTORY)
                    return true
                } else if (currentScreen == AppScreen.INVENTORY) {
                    controller.closeOverlayToGame()
                    return true
                }
            } else if (event.keyCode == KeyEvent.KEYCODE_J) {
                if (currentScreen == AppScreen.PLAYING) {
                    controller.navigateTo(AppScreen.JOURNAL)
                    return true
                } else if (currentScreen == AppScreen.JOURNAL) {
                    controller.closeOverlayToGame()
                    return true
                }
            }
        }
        if (currentScreen == AppScreen.PLAYING) {
            if (InputHandler.handleKeyEvent(event, controller.inputState)) {
                if (InputHandler.isGamepadSource(event.source)) {
                    controller.setGamepadConnected(true)
                } else if ((event.source and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD) {
                    controller.setDesktopInputActive(true)
                }
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (controller.uiState.value.screen == AppScreen.PLAYING) {
            if (InputHandler.handleGenericMotionEvent(event, controller.inputState)) {
                if (InputHandler.isGamepadSource(event.source)) {
                    controller.setGamepadConnected(true)
                } else if (InputHandler.isMouseSource(event.source)) {
                    controller.setDesktopInputActive(true)
                }
                return true
            }
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        val snap = controller.uiState.value
        if (InputHandler.isMouseSource(ev.source)) {
            controller.setDesktopInputActive(true)
            if (snap.screen == AppScreen.PLAYING) {
                InputHandler.updateMouseButtons(ev, controller.inputState)
                if (ev.actionMasked == MotionEvent.ACTION_MOVE && !snap.isWeaponWheelOpen) {
                    controller.inputState.updateHoverMouseDelta(ev.x, ev.y, scale = 0.24f)
                }
                if (ev.actionMasked == MotionEvent.ACTION_DOWN && ev.y > 160f && canCapturePointer(snap)) {
                    syncPointerCapture(snap)
                }
            }
        } else if ((ev.source and InputDevice.SOURCE_TOUCHSCREEN) == InputDevice.SOURCE_TOUCHSCREEN &&
            ev.actionMasked == MotionEvent.ACTION_DOWN
        ) {
            controller.setDesktopInputActive(false)
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onPause() {
        super.onPause()
        inputManager.unregisterInputDeviceListener(inputDeviceListener)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            glSurfaceView?.let { if (it.hasPointerCapture()) it.releasePointerCapture() }
        }
        glSurfaceView?.onPause()
    }

    override fun onResume() {
        super.onResume()
        syncInputDevices()
        inputManager.registerInputDeviceListener(inputDeviceListener, null)
        glSurfaceView?.onResume()
        syncPointerCapture(controller.uiState.value)
    }
}

@Composable
private fun LastFrontUiHost(
    controller: GameEngineController,
    returnToPause: Boolean,
    onSetReturnToPause: (Boolean) -> Unit,
    onExit: () -> Unit
) {
    val ui by controller.uiState.collectAsState()
    val exitSubScreen: () -> Unit = {
        if (returnToPause) {
            onSetReturnToPause(false)
            controller.navigateTo(AppScreen.PAUSED)
        } else {
            controller.navigateTo(AppScreen.MAIN_MENU)
        }
    }

    when (ui.screen) {
        AppScreen.MAIN_MENU -> MainMenuScreen(
            ui = ui,
            onContinue = {
                onSetReturnToPause(false)
                controller.continueLatestGame()
            },
            onNavigate = {
                onSetReturnToPause(false)
                controller.navigateTo(it)
            },
            onExit = onExit
        )
        AppScreen.NEW_GAME_SLOTS -> NewGameSlotsScreen(
            ui = ui,
            onSelectSlot = { slot ->
                onSetReturnToPause(false)
                controller.startNewGameInSlot(slot)
            },
            onBack = {
                onSetReturnToPause(false)
                controller.navigateTo(AppScreen.MAIN_MENU)
            }
        )
        AppScreen.LOAD_GAME -> LoadGameScreen(
            ui = ui,
            canSaveCurrent = ui.completedMissions.isNotEmpty() || ui.playtimeSeconds > 0L,
            onInspectSlot = { controller.selectSlotToInspect(it) },
            onLoadSave = { slot, id ->
                onSetReturnToPause(false)
                controller.loadSpecificSave(slot, id)
            },
            onDeleteSave = { slot, id -> controller.deleteSave(slot, id) },
            onManualSave = { controller.saveCurrentGame(SaveType.MANUAL) },
            onOverwriteSave = { id -> controller.saveCurrentGame(SaveType.MANUAL, overwriteSaveId = id) },
            onClearLimitWarning = { controller.clearSaveLimitWarning() },
            onBack = exitSubScreen
        )
        AppScreen.ACHIEVEMENTS -> AchievementsScreen(ui = ui) { controller.navigateTo(AppScreen.MAIN_MENU) }
        AppScreen.STATISTICS -> StatisticsScreen(ui = ui) { controller.navigateTo(AppScreen.MAIN_MENU) }
        AppScreen.SETTINGS -> SettingsScreen(
            ui = ui,
            onSensitivity = controller::updateSensitivity,
            onInvertY = controller::updateInvertY,
            onSfx = controller::updateSfxVolume,
            onVoice = controller::updateVoiceVolume,
            onMusic = controller::updateMusicVolume,
            onGraphics = controller::updateGraphicsQuality,
            onAchievementNotif = controller::updateAchievementNotifications,
            onBack = exitSubScreen
        )
        AppScreen.CONTROLS -> ControlsScreen(
            ui = ui,
            onSelectScheme = controller::updateControlScheme,
            onBack = exitSubScreen
        )
        AppScreen.PLAYING -> GameplayHud(
            ui = ui,
            onMoveTouch = { x, z -> controller.inputState.setTouchMovement(x, z) },
            onLookTouch = { dy, dp -> controller.inputState.addTouchLook(dy, dp) },
            onFireToggle = { controller.firePlayerWeapon() },
            onAimToggle = { controller.inputState.isAiming = !controller.inputState.isAiming },
            onReload = { controller.inputState.triggerReload = true },
            onInteract = { controller.performContextInteract() },
            onCrouchToggle = { controller.inputState.isCrouching = !controller.inputState.isCrouching },
            onJump = { controller.inputState.triggerJump = true },
            onMelee = { controller.performMeleeStrike() },
            onGrenade = { controller.throwGrenade() },
            onHolsterToggle = { controller.weaponInventory.toggleHolster() },
            onSwitchWeapon = { controller.weaponInventory.switchNext() },
            onOpenWeaponWheel = { controller.openWeaponWheel() },
            onCloseWeaponWheel = { apply -> controller.closeWeaponWheel(apply) },
            onSelectWheelSlice = { idx -> controller.selectWeaponWheelSlice(idx) },
            onActivateAbility = { controller.activateAbility() },
            onToggleFlashlight = { controller.toggleFlashlight() },
            onOpenScreen = { controller.navigateTo(it) },
            onRespawn = { controller.respawnAtCheckpoint() },
            onDismissTransition = { controller.dismissTransitionBanner() }
        )
        AppScreen.PAUSED -> PauseMenuOverlay(
            ui = ui,
            onResume = {
                onSetReturnToPause(false)
                controller.closeOverlayToGame()
            },
            onSave = { controller.saveCurrentGame(SaveType.MANUAL) },
            onNavigate = { target ->
                onSetReturnToPause(
                    target == AppScreen.SETTINGS ||
                        target == AppScreen.CONTROLS ||
                        target == AppScreen.LOAD_GAME
                )
                controller.navigateTo(target)
            },
            onTriggerEndingPreview = {
                onSetReturnToPause(false)
                controller.triggerEndingFromFinalChoice()
            }
        )
        AppScreen.INVENTORY -> InventoryScreen(
            ui = ui,
            inventory = controller.playerInventory,
            onUseItem = controller::useMedkitItem,
            onSellItem = controller::sellInventoryItem,
            onBack = { controller.closeOverlayToGame() }
        )
        AppScreen.MAP -> MapScreen(
            ui = ui,
            onTravel = controller::travelToRegion,
            onNavigate = { target ->
                onSetReturnToPause(false)
                controller.navigateTo(target)
            },
            onQuickSave = {
                controller.saveCurrentGame(SaveType.MANUAL, "Убежище: ${ui.currentRegion.displayName}")
            },
            onBack = { controller.closeOverlayToGame() }
        )
        AppScreen.JOURNAL -> JournalScreen(
            ui = ui,
            onCompleteSideQuest = controller::completeSideQuest,
            onSelectChapter = controller::selectChapter,
            onBack = { controller.closeOverlayToGame() }
        )
        AppScreen.SHOP -> ShopScreen(
            ui = ui,
            inventory = controller.playerInventory,
            onBuy = controller::buyShopItem,
            onSell = controller::sellInventoryItem,
            onBack = { controller.closeOverlayToGame() }
        )
        AppScreen.ENDING_SCREEN -> EndingTransitionScreen(
            ui = ui,
            onProceed = { controller.proceedAfterEnding() },
            onReturnToMenu = { controller.navigateTo(AppScreen.MAIN_MENU) }
        )
    }

    // Active story decision modal
    ui.activeDecision?.let { decision ->
        StoryDecisionModal(decision = decision, onChoose = controller::applyStoryDecision)
    }

    // Active multi-turn NPC conversation modal
    ui.activeConversation?.let { conversation ->
        NpcConversationModal(
            conversation = conversation,
            onChooseReply = controller::chooseNpcReply,
            onDismiss = controller::dismissNpcDialogue
        )
    }

    // Enterable building interior description modal
    ui.activeBuildingInterior?.let { (title, desc) ->
        AlertDialog(
            onDismissRequest = { controller.dismissBuildingInterior() },
            containerColor = FrontSurface,
            titleContentColor = FrontAmber,
            textContentColor = FrontParchment,
            title = { Text(title, color = FrontAmber) },
            text = { Text(desc, color = FrontParchment) },
            confirmButton = {
                TextButton(onClick = { controller.dismissBuildingInterior() }) {
                    Text("Выйти наружу", color = FrontAmber)
                }
            }
        )
    }
}
