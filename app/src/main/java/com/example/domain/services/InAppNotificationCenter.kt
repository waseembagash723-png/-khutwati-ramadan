package com.example.domain.services

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class InAppAlertType {
    ADHAN,
    ADHKAR,
    SALAWAT,
    INFO
}

data class InAppAlert(
    val id: Int,
    val title: String,
    val body: String,
    val type: InAppAlertType,
    val notificationId: Int
)

/**
 * In-app frosted glass notification banner center so users always see
 * Adhan, Adhkar, and Salawat alerts inside the app with instant Stop / Dismiss buttons.
 */
object InAppNotificationCenter {

    private val _activeAlert = MutableStateFlow<InAppAlert?>(null)
    val activeAlert: StateFlow<InAppAlert?> = _activeAlert.asStateFlow()

    private var seq = 1

    fun show(
        title: String,
        body: String,
        type: InAppAlertType,
        notificationId: Int
    ) {
        _activeAlert.value = InAppAlert(
            id = seq++,
            title = title,
            body = body,
            type = type,
            notificationId = notificationId
        )
    }

    fun dismiss() {
        _activeAlert.value = null
    }

    fun dismissIfType(type: InAppAlertType) {
        if (_activeAlert.value?.type == type) {
            _activeAlert.value = null
        }
    }
}
