package com.bharathvishal.messagecommunicationusingwearabledatalayer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

sealed interface LogEntry {
    data class Sent(val text: String) : LogEntry
    data class Received(val text: String) : LogEntry
}

/** Holds the screen state so that it survives configuration changes. */
class MainViewModel : ViewModel() {
    val log = mutableStateListOf<LogEntry>()
    var draft by mutableStateOf("")
    var connected by mutableStateOf(false)

    /** Number of connection checks from the phone that this device has acknowledged. */
    var connectionCount by mutableIntStateOf(0)

    /** Node to send messages to. Set when the phone first contacts this device. */
    var mobileNodeId: String? = null
}
