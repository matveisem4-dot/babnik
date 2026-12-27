package com.example.lastfront.game.controls

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import kotlin.math.abs

class GameInputState {
    var moveX = 0f
    var moveZ = 0f
    var lookDeltaYaw = 0f
    var lookDeltaPitch = 0f

    var keyForward = false
    var keyBackward = false
    var keyLeft = false
    var keyRight = false
    private var lastHoverX = -1f
    private var lastHoverY = -1f

    var isFiring = false
    var isAiming = false
    var isSprinting = false
    var isCrouching = false
    var isFlashlightOn = false
    @Volatile
    var isGamepadConnected = false
    @Volatile
    var isDesktopInputActive = false

    var triggerReload = false
    var triggerInteract = false
    var triggerGrenade = false
    var triggerJump = false
    var triggerMelee = false
    var triggerAbility = false
    var triggerHolster = false
    var triggerPause = false
    var triggerNextWeapon = false
    var triggerPrevWeapon = false
    var selectWeaponSlot: Int? = null
    @Volatile
    var isWeaponWheelOpen = false
    var weaponWheelStickX = 0f
    var weaponWheelStickY = 0f
    var triggerWheelToggle = false
    var triggerWheelRelease = false

    fun updateKeyboardMoveAxis() {
        moveX = (if (keyRight) 1f else 0f) - (if (keyLeft) 1f else 0f)
        moveZ = (if (keyBackward) 1f else 0f) - (if (keyForward) 1f else 0f)
    }

    fun resetHoverCursor() {
        lastHoverX = -1f
        lastHoverY = -1f
    }

    fun updateHoverMouseDelta(x: Float, y: Float, scale: Float = 0.24f) {
        if (lastHoverX >= 0f && lastHoverY >= 0f) {
            val dx = (x - lastHoverX).coerceIn(-90f, 90f)
            val dy = (y - lastHoverY).coerceIn(-90f, 90f)
            lookDeltaYaw += dx * scale
            lookDeltaPitch += dy * scale
        }
        lastHoverX = x
        lastHoverY = y
    }

    fun setTouchMovement(x: Float, z: Float) {
        moveX = x.coerceIn(-1f, 1f)
        moveZ = z.coerceIn(-1f, 1f)
    }

    fun addTouchLook(deltaYaw: Float, deltaPitch: Float) {
        lookDeltaYaw += deltaYaw
        lookDeltaPitch += deltaPitch
    }

    fun consumeTriggers(
        onReload: () -> Unit,
        onInteract: () -> Unit = {},
        onGrenade: () -> Unit,
        onJump: () -> Unit,
        onMelee: () -> Unit = {},
        onAbility: () -> Unit = {},
        onHolster: () -> Unit = {},
        onPause: () -> Unit = {},
        onNextWeapon: () -> Unit,
        onPrevWeapon: () -> Unit,
        onSelectSlot: (Int) -> Unit
    ) {
        if (triggerReload) { triggerReload = false; onReload() }
        if (triggerInteract) { triggerInteract = false; onInteract() }
        if (triggerGrenade) { triggerGrenade = false; onGrenade() }
        if (triggerJump) { triggerJump = false; onJump() }
        if (triggerMelee) { triggerMelee = false; onMelee() }
        if (triggerAbility) { triggerAbility = false; onAbility() }
        if (triggerHolster) { triggerHolster = false; onHolster() }
        if (triggerPause) { triggerPause = false; onPause() }
        if (triggerNextWeapon) { triggerNextWeapon = false; onNextWeapon() }
        if (triggerPrevWeapon) { triggerPrevWeapon = false; onPrevWeapon() }
        selectWeaponSlot?.let {
            selectWeaponSlot = null
            onSelectSlot(it)
        }
    }
}

object InputHandler {
    // Default bindings matching PS layout:
    // △ = Reload, □ = Interact, ○ = Crouch, × = Jump, Options = Menu, L2 = Aim, R2 = Shoot
    var keyReload = KeyEvent.KEYCODE_BUTTON_Y
    var keyInteract = KeyEvent.KEYCODE_BUTTON_X
    var keyCrouch = KeyEvent.KEYCODE_BUTTON_B
    var keyJump = KeyEvent.KEYCODE_BUTTON_A
    var keyPause = KeyEvent.KEYCODE_BUTTON_START
    var keyGrenade = KeyEvent.KEYCODE_BUTTON_R1
    var keyAbility = KeyEvent.KEYCODE_BUTTON_THUMBR
    var keyWeaponWheel = KeyEvent.KEYCODE_BUTTON_L1
    var keyMelee = KeyEvent.KEYCODE_DPAD_DOWN
    var keyHolster = KeyEvent.KEYCODE_H

    fun isGamepadSource(source: Int): Boolean {
        return (source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
    }

    fun isMouseSource(source: Int): Boolean {
        return (source and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE ||
            (source and InputDevice.SOURCE_MOUSE_RELATIVE) == InputDevice.SOURCE_MOUSE_RELATIVE
    }

    fun isGamepadDevice(device: InputDevice?): Boolean {
        if (device == null || device.isVirtual) return false
        return isGamepadSource(device.sources)
    }

    fun hasConnectedGamepad(): Boolean {
        for (id in InputDevice.getDeviceIds()) {
            if (isGamepadDevice(InputDevice.getDevice(id))) return true
        }
        return false
    }

    fun hasPhysicalKeyboardOrMouse(): Boolean {
        for (id in InputDevice.getDeviceIds()) {
            val dev = InputDevice.getDevice(id) ?: continue
            if (dev.isVirtual) continue
            val src = dev.sources
            val hasFullKeyboard = (src and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD &&
                dev.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC
            if (hasFullKeyboard || isMouseSource(src)) return true
        }
        return false
    }

    fun handleKeyEvent(event: KeyEvent, state: GameInputState): Boolean {
        val isDown = event.action == KeyEvent.ACTION_DOWN
        val fromGamepad = isGamepadSource(event.source)
        if (fromGamepad && isDown) {
            state.isGamepadConnected = true
        } else if (!fromGamepad && isDown && (event.source and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD) {
            state.isDesktopInputActive = true
        }

        when (event.keyCode) {
            // Keyboard WASD & Arrow Keys Movement
            KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP -> {
                if (fromGamepad && event.keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                    if (isDown) {
                        if (state.isWeaponWheelOpen) state.weaponWheelStickY = -1f else state.triggerAbility = true
                    }
                    return true
                }
                state.keyForward = isDown
                state.updateKeyboardMoveAxis()
                return true
            }
            KeyEvent.KEYCODE_S -> {
                state.keyBackward = isDown
                state.updateKeyboardMoveAxis()
                return true
            }
            KeyEvent.KEYCODE_A -> {
                state.keyLeft = isDown
                state.updateKeyboardMoveAxis()
                return true
            }
            KeyEvent.KEYCODE_D -> {
                state.keyRight = isDown
                state.updateKeyboardMoveAxis()
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                if (fromGamepad) {
                    if (isDown) {
                        if (state.isWeaponWheelOpen) state.weaponWheelStickY = 1f else state.triggerMelee = true
                    }
                } else {
                    state.keyBackward = isDown
                    state.updateKeyboardMoveAxis()
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                if (fromGamepad) {
                    if (isDown) {
                        if (state.isWeaponWheelOpen) state.weaponWheelStickX = -1f else state.triggerPrevWeapon = true
                    }
                } else {
                    state.keyLeft = isDown
                    state.updateKeyboardMoveAxis()
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (fromGamepad) {
                    if (isDown) {
                        if (state.isWeaponWheelOpen) state.weaponWheelStickX = 1f else state.triggerNextWeapon = true
                    }
                } else {
                    state.keyRight = isDown
                    state.updateKeyboardMoveAxis()
                }
                return true
            }

            // Keyboard Actions
            KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT -> { state.isSprinting = isDown; return true }
            KeyEvent.KEYCODE_C, KeyEvent.KEYCODE_CTRL_LEFT -> { if (isDown) state.isCrouching = !state.isCrouching; return true }
            KeyEvent.KEYCODE_SPACE -> { if (isDown) state.triggerJump = true; return true }
            KeyEvent.KEYCODE_R -> { if (isDown) state.triggerReload = true; return true }
            KeyEvent.KEYCODE_E -> { if (isDown) state.triggerInteract = true; return true }
            KeyEvent.KEYCODE_G -> { if (isDown) state.triggerGrenade = true; return true }
            KeyEvent.KEYCODE_F, KeyEvent.KEYCODE_V -> { if (isDown) state.triggerMelee = true; return true }
            KeyEvent.KEYCODE_Q -> { if (isDown) state.triggerAbility = true; return true }
            KeyEvent.KEYCODE_H -> { if (isDown) state.triggerHolster = true; return true }
            KeyEvent.KEYCODE_L -> { if (isDown) state.isFlashlightOn = !state.isFlashlightOn; return true }
            KeyEvent.KEYCODE_TAB -> { if (isDown) state.triggerWheelToggle = true; return true }
            KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_P -> {
                if (isDown) {
                    if (state.isWeaponWheelOpen) state.triggerWheelRelease = true else state.triggerPause = true
                }
                return true
            }
            KeyEvent.KEYCODE_1 -> { if (isDown) state.selectWeaponSlot = 0; return true }
            KeyEvent.KEYCODE_2 -> { if (isDown) state.selectWeaponSlot = 1; return true }
            KeyEvent.KEYCODE_3 -> { if (isDown) state.selectWeaponSlot = 2; return true }
            KeyEvent.KEYCODE_4 -> { if (isDown) state.selectWeaponSlot = 3; return true }

            // Gamepad (Remappable, PS defaults)
            keyJump -> {
                if (isDown) {
                    if (state.isWeaponWheelOpen) state.triggerWheelRelease = true else state.triggerJump = true
                }
                return true
            }
            keyCrouch -> { if (isDown) state.isCrouching = !state.isCrouching; return true }
            keyInteract -> { if (isDown) state.triggerInteract = true; return true }
            keyReload -> { if (isDown) state.triggerReload = true; return true }
            keyPause -> { if (isDown) state.triggerPause = true; return true }
            keyGrenade -> { if (isDown) state.triggerGrenade = true; return true }
            keyAbility -> { if (isDown) state.triggerAbility = true; return true }
            keyWeaponWheel -> {
                if (isDown) {
                    if (!state.isWeaponWheelOpen && event.repeatCount == 0) state.triggerWheelToggle = true
                } else {
                    if (state.isWeaponWheelOpen) state.triggerWheelRelease = true
                }
                return true
            }
            keyMelee -> {
                if (isDown) {
                    if (state.isWeaponWheelOpen) state.weaponWheelStickY = 1f else state.triggerMelee = true
                }
                return true
            }
            keyHolster -> { if (isDown) state.triggerHolster = true; return true }
            KeyEvent.KEYCODE_BUTTON_R2 -> { state.isFiring = isDown && !state.isWeaponWheelOpen; return true }
            KeyEvent.KEYCODE_BUTTON_L2 -> { state.isAiming = isDown && !state.isWeaponWheelOpen; return true }
            KeyEvent.KEYCODE_BUTTON_THUMBL -> { if (isDown) state.isSprinting = !state.isSprinting; return true }
            KeyEvent.KEYCODE_BUTTON_SELECT -> { if (isDown) state.isFlashlightOn = !state.isFlashlightOn; return true }
        }
        return false
    }

    fun handleCapturedMouseEvent(event: MotionEvent, state: GameInputState): Boolean {
        state.isDesktopInputActive = true
        val dx = event.getAxisValue(MotionEvent.AXIS_X)
        val dy = event.getAxisValue(MotionEvent.AXIS_Y)
        if (state.isWeaponWheelOpen) {
            if (abs(dx) > 0.5f || abs(dy) > 0.5f) {
                state.weaponWheelStickX = dx.coerceIn(-1f, 1f)
                state.weaponWheelStickY = dy.coerceIn(-1f, 1f)
            }
        } else {
            state.lookDeltaYaw += dx * 0.42f
            state.lookDeltaPitch += dy * 0.42f
        }

        if (event.actionMasked == MotionEvent.ACTION_SCROLL) {
            val vScroll = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
            if (vScroll > 0.1f) state.triggerNextWeapon = true
            else if (vScroll < -0.1f) state.triggerPrevWeapon = true
        }

        updateMouseButtons(event, state)
        return true
    }

    fun handleGenericMotionEvent(event: MotionEvent, state: GameInputState): Boolean {
        val fromMouse = isMouseSource(event.source)
        if (fromMouse) {
            state.isDesktopInputActive = true
            when (event.actionMasked) {
                MotionEvent.ACTION_HOVER_MOVE, MotionEvent.ACTION_MOVE -> {
                    val relX = event.getAxisValue(MotionEvent.AXIS_RELATIVE_X)
                    val relY = event.getAxisValue(MotionEvent.AXIS_RELATIVE_Y)
                    if (!state.isWeaponWheelOpen) {
                        if (abs(relX) > 0.01f || abs(relY) > 0.01f) {
                            state.lookDeltaYaw += relX * 0.42f
                            state.lookDeltaPitch += relY * 0.42f
                        } else {
                            state.updateHoverMouseDelta(event.x, event.y, scale = 0.24f)
                        }
                    }
                }
                MotionEvent.ACTION_HOVER_EXIT -> state.resetHoverCursor()
                MotionEvent.ACTION_SCROLL -> {
                    val vScroll = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
                    if (vScroll > 0.1f) state.triggerNextWeapon = true
                    else if (vScroll < -0.1f) state.triggerPrevWeapon = true
                }
            }
            updateMouseButtons(event, state)
            return true
        }

        val fromGamepad = isGamepadSource(event.source)
        if (fromGamepad) {
            state.isGamepadConnected = true
        }

        val lx = event.getAxisValue(MotionEvent.AXIS_X)
        val ly = event.getAxisValue(MotionEvent.AXIS_Y)
        val deadZone = 0.18f

        if (fromGamepad) {
            state.moveX = if (abs(lx) > deadZone) lx else 0f
            state.moveZ = if (abs(ly) > deadZone) ly else 0f
        } else if (abs(lx) > deadZone || abs(ly) > deadZone) {
            state.moveX = if (abs(lx) > deadZone) lx else 0f
            state.moveZ = if (abs(ly) > deadZone) ly else 0f
        }

        val rx = event.getAxisValue(MotionEvent.AXIS_Z)
        val ry = event.getAxisValue(MotionEvent.AXIS_RZ)
        if (state.isWeaponWheelOpen) {
            if (abs(rx) > 0.28f || abs(ry) > 0.28f) {
                state.weaponWheelStickX = rx
                state.weaponWheelStickY = ry
            }
        } else if (abs(rx) > deadZone || abs(ry) > deadZone) {
            state.lookDeltaYaw += (if (abs(rx) > deadZone) rx else 0f) * 3.5f
            state.lookDeltaPitch += (if (abs(ry) > deadZone) ry else 0f) * 3.5f
        }

        val rt = event.getAxisValue(MotionEvent.AXIS_RTRIGGER)
        val lt = event.getAxisValue(MotionEvent.AXIS_LTRIGGER)
        val gas = event.getAxisValue(MotionEvent.AXIS_GAS)
        val brake = event.getAxisValue(MotionEvent.AXIS_BRAKE)
        if (rt > 0.35f || gas > 0.35f) {
            state.isFiring = true
        } else if (!isMouseLMBDown(event)) {
            state.isFiring = false
        }

        state.isAiming = lt > 0.35f || brake > 0.35f || isMouseRMBDown(event)
        return true
    }

    fun updateMouseButtons(event: MotionEvent, state: GameInputState) {
        val btns = event.buttonState
        val lmb = (btns and MotionEvent.BUTTON_PRIMARY) != 0
        val rmb = (btns and MotionEvent.BUTTON_SECONDARY) != 0
        val mmb = (btns and MotionEvent.BUTTON_TERTIARY) != 0
        if (!state.isWeaponWheelOpen) {
            state.isFiring = lmb
            state.isAiming = rmb
            if (event.actionMasked == MotionEvent.ACTION_BUTTON_PRESS && mmb) {
                state.triggerGrenade = true
            }
        }
    }

    private fun isMouseLMBDown(event: MotionEvent): Boolean {
        return (event.buttonState and MotionEvent.BUTTON_PRIMARY) != 0
    }

    private fun isMouseRMBDown(event: MotionEvent): Boolean {
        return (event.buttonState and MotionEvent.BUTTON_SECONDARY) != 0
    }
}
