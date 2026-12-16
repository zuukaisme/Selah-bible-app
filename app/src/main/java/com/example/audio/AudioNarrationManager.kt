package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class NarrationState(
  val isReady: Boolean = false,
  val isSpeaking: Boolean = false,
  val activeContentId: String? = null,
)

class AudioNarrationManager(context: Context) {
  private val _state = MutableStateFlow(NarrationState())
  val state: StateFlow<NarrationState> = _state.asStateFlow()

  private var tts: TextToSpeech? = null

  init {
    tts = TextToSpeech(context.applicationContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        tts?.language = Locale.US
        tts?.setSpeechRate(0.95f)
        tts?.setOnUtteranceProgressListener(
          object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
              _state.value = _state.value.copy(isSpeaking = true, activeContentId = utteranceId)
            }

            override fun onDone(utteranceId: String?) {
              _state.value = _state.value.copy(isSpeaking = false, activeContentId = null)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
              _state.value = _state.value.copy(isSpeaking = false, activeContentId = null)
            }
          }
        )
        _state.value = _state.value.copy(isReady = true)
      }
    }
  }

  fun toggleSpeak(contentId: String, text: String) {
    val current = _state.value
    if (current.isSpeaking && current.activeContentId == contentId) {
      stop()
      return
    }
    if (!current.isReady) return
    tts?.stop()
    _state.value = current.copy(isSpeaking = true, activeContentId = contentId)
    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, contentId)
  }

  fun stop() {
    tts?.stop()
    _state.value = _state.value.copy(isSpeaking = false, activeContentId = null)
  }

  fun release() {
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}
