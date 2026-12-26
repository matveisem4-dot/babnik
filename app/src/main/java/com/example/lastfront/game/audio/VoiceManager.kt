package com.example.lastfront.game.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.lastfront.game.missions.DialogueLine
import java.util.Locale

class VoiceManager(
    context: Context,
    private val onSubtitleChanged: (DialogueLine?) -> Unit
) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var isReleased = false
    private var isInitialized = false
    var voiceVolume = 1.0f

    private val dialogueQueue = ArrayDeque<DialogueLine>()
    private var currentLineTimer = 0f
    var currentDialogue: DialogueLine? = null
        private set

    init {
        mainHandler.post {
            if (!isReleased) {
                try {
                    tts = TextToSpeech(appContext, this)
                } catch (e: Exception) {
                    Log.w("VoiceManager", "TTS unavailable: ${e.message}")
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("ru", "RU"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to default locale if Russian voice data isn't installed
                tts?.setLanguage(Locale.getDefault())
            }
            tts?.setPitch(0.92f) // slightly deeper military commander tone
            tts?.setSpeechRate(1.05f)
            isInitialized = true
        } else {
            Log.w("VoiceManager", "TTS initialization failed status=$status")
        }
    }

    fun queueDialogue(line: DialogueLine) {
        dialogueQueue.addLast(line)
    }

    fun queueDialogues(lines: List<DialogueLine>) {
        dialogueQueue.addAll(lines)
    }

    fun clearQueue() {
        dialogueQueue.clear()
        currentDialogue = null
        currentLineTimer = 0f
        tts?.stop()
        onSubtitleChanged(null)
    }

    fun update(dt: Float, audioEngine: GameAudioEngine? = null) {
        if (currentDialogue != null) {
            currentLineTimer -= dt
            if (currentLineTimer <= 0f) {
                currentDialogue = null
                onSubtitleChanged(null)
            }
        }

        if (currentDialogue == null && dialogueQueue.isNotEmpty()) {
            val next = dialogueQueue.removeFirst()
            currentDialogue = next
            currentLineTimer = next.durationSeconds
            onSubtitleChanged(next)

            if (next.isRadio) {
                audioEngine?.playRadioChirp()
            }

            if (isInitialized && voiceVolume > 0.05f) {
                tts?.speak(next.text, TextToSpeech.QUEUE_FLUSH, null, "dialogue_${System.currentTimeMillis()}")
            }
        }
    }

    fun speakImmediate(text: String, speaker: String = "Штаб", isRadio: Boolean = false) {
        val line = DialogueLine(speaker, text, durationSeconds = 3.2f, isRadio = isRadio)
        currentDialogue = line
        currentLineTimer = line.durationSeconds
        onSubtitleChanged(line)
        if (isInitialized && voiceVolume > 0.05f) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "imm_${System.currentTimeMillis()}")
        }
    }

    fun release() {
        isReleased = true
        mainHandler.removeCallbacksAndMessages(null)
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
