package com.example.security

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClipboardCountdownState(
    val label: String,
    val secondsRemaining: Int,
    val totalSeconds: Int = AUTO_CLEAR_SECONDS
) {
    companion object {
        const val AUTO_CLEAR_SECONDS = 45
    }
}

class ClipboardSecurityHelper(context: Context) {

    private val clipboardManager =
        context.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var countdownJob: Job? = null

    private val _countdownState = MutableStateFlow<ClipboardCountdownState?>(null)
    val countdownState: StateFlow<ClipboardCountdownState?> = _countdownState.asStateFlow()

    fun copySensitiveText(label: String, secretValue: String) {
        val clip = ClipData.newPlainText(label, secretValue)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        clipboardManager.setPrimaryClip(clip)
        startCountdown(label)
    }

    private fun startCountdown(label: String) {
        countdownJob?.cancel()
        countdownJob = scope.launch {
            for (sec in ClipboardCountdownState.AUTO_CLEAR_SECONDS downTo 1) {
                _countdownState.value = ClipboardCountdownState(
                    label = label,
                    secondsRemaining = sec
                )
                delay(1000L)
            }
            clearClipboardNow()
        }
    }

    fun clearClipboardNow() {
        countdownJob?.cancel()
        countdownJob = null
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                clipboardManager.clearPrimaryClip()
            } else {
                clipboardManager.setPrimaryClip(ClipData.newPlainText("", ""))
            }
        } catch (_: Exception) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("", ""))
        }
        _countdownState.value = null
    }
}
