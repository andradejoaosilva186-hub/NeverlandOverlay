package com.neverland.overlay

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.launch

class OverlayViewModel(application: Application, private val repository: OverlayRepository) : AndroidViewModel(application) {

    val infiniteCabalaCount = repository.infiniteCabalaCount
    val sapphiresCount = repository.sapphiresCount
    val notificationsEnabled = repository.notificationsEnabled
    val discreetModeEnabled = repository.discreetModeEnabled
    val eventCount = repository.eventCount

    private val _timerValue = MutableStateFlow(0L)
    val timerValue: StateFlow<Long> = _timerValue

    private var timerJob: Job? = null

    fun startTimer(durationMillis: Long) {
        timerJob?.cancel()
        _timerValue.value = durationMillis
        timerJob = viewModelScope.launch {
            while (_timerValue.value > 0) {
                delay(1000L)
                _timerValue.value -= 1000L
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _timerJob = null
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerValue.value = 0L
        _timerJob = null
    }

    fun incrementInfiniteCabala() {
        viewModelScope.launch {
            repository.incrementInfiniteCabala()
        }
    }

    fun incrementSapphires() {
        viewModelScope.launch {
            repository.incrementSapphires()
        }
    }

    fun resetInfiniteCabala() {
        viewModelScope.launch {
            repository.resetInfiniteCabala()
        }
    }

    fun resetSapphires() {
        viewModelScope.launch {
            repository.resetSapphires()
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }

    fun setDiscreetModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDiscreetModeEnabled(enabled)
        }
    }

    fun simulateEvent() {
        viewModelScope.launch {
            repository.incrementEventCount()
            if (notificationsEnabled.value) {
                showNotification("Evento Simulado", "Um evento foi simulado com sucesso!")
            }
        }
    }

    private fun showNotification(title: String, message: String) {
        val notificationManager = getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "neverland_overlay_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Neverland Overlay Notifications", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Notificações para o Neverland Overlay"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(getApplication<Application>().applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_bubble_placeholder) // Use the bubble icon as notification icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    class Factory(private val application: Application, private val repository: OverlayRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(OverlayViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return OverlayViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
