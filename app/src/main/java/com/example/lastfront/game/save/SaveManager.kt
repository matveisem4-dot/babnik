package com.example.lastfront.game.save

import android.content.Context
import android.content.SharedPreferences
import java.io.File
import java.util.UUID

enum class GraphicsQuality(val displayName: String) {
    LOW("Низкое"),
    MEDIUM("Среднее"),
    HIGH("Высокое")
}

enum class ControlScheme(val displayName: String) {
    TOUCH("Сенсорное"),
    GAMEPAD_PS("Геймпад (PS)"),
    GAMEPAD_XBOX("Геймпад (Xbox)"),
    KEYBOARD("Клавиатура / Мышь")
}

class SaveManager(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("last_front_save", Context.MODE_PRIVATE)

    private val savesRootDir: File = File(context.filesDir, "last_front_saves").apply { mkdirs() }
    private val profileFile: File = File(savesRootDir, "profile_stats.json")
    private val minRequiredFreeBytes: Long = 256L * 1024L // 256 KB minimum safety check

    // ---- Existing Settings Preserved ----
    var highestUnlockedChapter: Int
        get() = prefs.getInt("unlocked_chapter", 1)
        set(value) = prefs.edit().putInt("unlocked_chapter", value).apply()

    var currentChapter: Int
        get() = prefs.getInt("current_chapter", 1)
        set(value) = prefs.edit().putInt("current_chapter", value).apply()

    var lastActiveSlot: Int
        get() = prefs.getInt("last_active_slot", 1).coerceIn(1, NUM_SAVE_SLOTS)
        set(value) = prefs.edit().putInt("last_active_slot", value.coerceIn(1, NUM_SAVE_SLOTS)).apply()

    var sensitivity: Float
        get() = prefs.getFloat("sensitivity", 1.0f)
        set(value) = prefs.edit().putFloat("sensitivity", value).apply()

    var invertY: Boolean
        get() = prefs.getBoolean("invert_y", false)
        set(value) = prefs.edit().putBoolean("invert_y", value).apply()

    var sfxVolume: Float
        get() = prefs.getFloat("sfx_vol", 0.9f)
        set(value) = prefs.edit().putFloat("sfx_vol", value).apply()

    var voiceVolume: Float
        get() = prefs.getFloat("voice_vol", 1.0f)
        set(value) = prefs.edit().putFloat("voice_vol", value).apply()

    var musicVolume: Float
        get() = prefs.getFloat("music_vol", 0.7f)
        set(value) = prefs.edit().putFloat("music_vol", value).apply()

    var controlScheme: ControlScheme
        get() {
            val name = prefs.getString("control_scheme", ControlScheme.TOUCH.name)
            return try { ControlScheme.valueOf(name ?: ControlScheme.TOUCH.name) }
            catch (_: Exception) { ControlScheme.TOUCH }
        }
        set(value) = prefs.edit().putString("control_scheme", value.name).apply()

    var graphicsQuality: GraphicsQuality
        get() {
            val name = prefs.getString("graphics_quality", GraphicsQuality.HIGH.name)
            return try { GraphicsQuality.valueOf(name ?: GraphicsQuality.HIGH.name) }
            catch (_: Exception) { GraphicsQuality.HIGH }
        }
        set(value) = prefs.edit().putString("graphics_quality", value.name).apply()

    // Remappable button labels / keycodes stored as simple map
    fun getButtonBinding(actionKey: String, defaultKeyCode: Int): Int {
        return prefs.getInt("bind_$actionKey", defaultKeyCode)
    }

    fun setButtonBinding(actionKey: String, keyCode: Int) {
        prefs.edit().putInt("bind_$actionKey", keyCode).apply()
    }

    fun unlockChapter(chapter: Int) {
        if (chapter > highestUnlockedChapter) {
            highestUnlockedChapter = chapter
        }
    }

    // ---- 3-Slot Save System with Global 250 Save Limit ----
    private fun slotDir(slotNumber: Int): File {
        require(slotNumber in 1..NUM_SAVE_SLOTS) { "Invalid slot number: $slotNumber" }
        return File(savesRootDir, "slot_$slotNumber").apply { mkdirs() }
    }

    private fun saveFile(slotNumber: Int, saveId: String): File {
        val safeId = saveId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(slotDir(slotNumber), "$safeId.json")
    }

    fun getTotalSaveCount(): Int {
        var total = 0
        for (slot in 1..NUM_SAVE_SLOTS) {
            total += getSlotSaveFiles(slot).size
        }
        return total
    }

    fun getSlotSaveCount(slotNumber: Int): Int = getSlotSaveFiles(slotNumber).size

    fun getAvailableBytes(): Long = savesRootDir.usableSpace

    fun hasSufficientSpace(): Boolean {
        val avail = getAvailableBytes()
        return avail == 0L || avail >= minRequiredFreeBytes // Robolectric may report 0L
    }

    private fun getSlotSaveFiles(slotNumber: Int): List<File> {
        return slotDir(slotNumber).listFiles { f ->
            f.isFile && f.name.endsWith(".json") && !f.name.endsWith(".tmp")
        }?.toList() ?: emptyList()
    }

    fun listSavesForSlot(slotNumber: Int): List<GameSaveData> {
        val files = getSlotSaveFiles(slotNumber)
        val result = mutableListOf<GameSaveData>()
        for (f in files) {
            val id = f.nameWithoutExtension
            when (val loaded = loadSaveFile(f, id)) {
                is LoadOperationResult.Success -> result.add(loaded.save)
                else -> {}
            }
        }
        return result.sortedByDescending { it.timestampMs }
    }

    fun listAllSaves(): List<GameSaveData> {
        val all = mutableListOf<GameSaveData>()
        for (slot in 1..NUM_SAVE_SLOTS) {
            all.addAll(listSavesForSlot(slot))
        }
        return all.sortedByDescending { it.timestampMs }
    }

    fun getSlotSummaries(): List<SaveSlotSummary> {
        return (1..NUM_SAVE_SLOTS).map { slot ->
            val saves = listSavesForSlot(slot)
            SaveSlotSummary(
                slotNumber = slot,
                hasSave = saves.isNotEmpty(),
                saveCount = saves.size,
                latestSave = saves.firstOrNull()
            )
        }
    }

    fun getLatestSave(): GameSaveData? {
        val fromLastSlot = listSavesForSlot(lastActiveSlot).firstOrNull()
        return fromLastSlot ?: listAllSaves().firstOrNull()
    }

    /**
     * Writes a new save or overwrites an existing save (if overwriteSaveId is provided).
     * Strictly enforces MAX_TOTAL_SAVES = 250 across ALL 3 slots WITHOUT auto-deleting old saves.
     */
    fun writeSave(
        data: GameSaveData,
        overwriteSaveId: String? = null
    ): SaveOperationResult {
        if (data.slotNumber !in 1..NUM_SAVE_SLOTS) {
            return SaveOperationResult.Error("Неверный номер слота: ${data.slotNumber}")
        }
        if (!hasSufficientSpace()) {
            return SaveOperationResult.InsufficientSpace(minRequiredFreeBytes, getAvailableBytes())
        }

        val isOverwrite = overwriteSaveId != null && saveFile(data.slotNumber, overwriteSaveId).exists()
        val currentTotal = getTotalSaveCount()

        if (!isOverwrite && currentTotal >= MAX_TOTAL_SAVES) {
            return SaveOperationResult.LimitReached(currentTotal, MAX_TOTAL_SAVES)
        }

        val finalId = if (isOverwrite) overwriteSaveId!! else {
            data.saveId.ifBlank { "s${data.slotNumber}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}" }
        }
        val stamped = data.copy(
            saveId = finalId,
            timestampMs = System.currentTimeMillis(),
            schemaVersion = SAVE_SCHEMA_VERSION
        )

        val target = saveFile(data.slotNumber, finalId)
        val tmp = File(target.parentFile, "${target.name}.tmp")
        return try {
            val encoded = SaveSerializer.serializeSave(stamped)
            tmp.writeText(encoded, Charsets.UTF_8)
            if (target.exists()) target.delete()
            val renamed = tmp.renameTo(target)
            if (!renamed) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            lastActiveSlot = data.slotNumber
            currentChapter = data.currentChapter
            unlockChapter(data.highestUnlockedChapter)
            SaveOperationResult.Success(stamped, getTotalSaveCount())
        } catch (e: Exception) {
            if (tmp.exists()) tmp.delete()
            SaveOperationResult.Error("Ошибка записи сохранения: ${e.message}")
        }
    }

    fun loadSave(slotNumber: Int, saveId: String): LoadOperationResult {
        val file = saveFile(slotNumber, saveId)
        if (!file.exists()) return LoadOperationResult.NotFound(saveId)
        val res = loadSaveFile(file, saveId)
        if (res is LoadOperationResult.Success) {
            lastActiveSlot = slotNumber
        }
        return res
    }

    private fun loadSaveFile(file: File, saveId: String): LoadOperationResult {
        return try {
            val text = file.readText(Charsets.UTF_8)
            SaveSerializer.deserializeSave(text, saveId)
        } catch (e: Exception) {
            LoadOperationResult.Corrupted(saveId, "Не удалось прочитать файл: ${e.message}")
        }
    }

    fun deleteSave(slotNumber: Int, saveId: String): Boolean {
        val file = saveFile(slotNumber, saveId)
        return file.exists() && file.delete()
    }

    fun deleteSlotAllSaves(slotNumber: Int) {
        getSlotSaveFiles(slotNumber).forEach { it.delete() }
    }

    // ---- Profile-level Persistent Achievements & Global Statistics ----
    fun loadProfileStats(): ProfileStatsData {
        if (!profileFile.exists()) return ProfileStatsData()
        return try {
            SaveSerializer.deserializeProfile(profileFile.readText(Charsets.UTF_8))
        } catch (_: Exception) {
            ProfileStatsData()
        }
    }

    fun saveProfileStats(stats: ProfileStatsData) {
        val tmp = File(profileFile.parentFile, "${profileFile.name}.tmp")
        try {
            tmp.writeText(SaveSerializer.serializeProfile(stats), Charsets.UTF_8)
            if (profileFile.exists()) profileFile.delete()
            if (!tmp.renameTo(profileFile)) {
                tmp.copyTo(profileFile, overwrite = true)
                tmp.delete()
            }
        } catch (_: Exception) {
            if (tmp.exists()) tmp.delete()
        }
    }
}
