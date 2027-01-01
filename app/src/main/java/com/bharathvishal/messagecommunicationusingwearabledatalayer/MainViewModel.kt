package com.bharathvishal.messagecommunicationusingwearabledatalayer

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

sealed interface LogEntry {
    data class Sent(val text: String) : LogEntry
    data class Received(val text: String) : LogEntry
    data class Info(@param:StringRes val textRes: Int) : LogEntry
}

/** Holds the screen state so that it survives configuration changes. */
class MainViewModel : ViewModel() {
    val log = mutableStateListOf<LogEntry>()
    var draft by mutableStateOf("")
    var connected by mutableStateOf(false)
    var checking by mutableStateOf(false)

    /** String resource of the last connection check result, or null before the first check. */
    var statusRes by mutableStateOf<Int?>(null)

    /** Node to send messages to. Set when the wearable first contacts this device. */
    var wearableNodeId: String? = null

    /** Written on the main thread and read by the background connection check. */
    @Volatile
    var ackFromWearable: String? = null
}
