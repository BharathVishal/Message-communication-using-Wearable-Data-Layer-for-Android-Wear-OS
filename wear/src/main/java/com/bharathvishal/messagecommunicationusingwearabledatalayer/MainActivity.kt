/**
 *
 * Copyright 2019-2027 Bharath Vishal G.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 **/

package com.bharathvishal.messagecommunicationusingwearabledatalayer

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.wear.ambient.AmbientLifecycleObserver
import androidx.wear.compose.foundation.LocalAmbientModeManager
import androidx.wear.compose.foundation.rememberAmbientModeManager
import com.bharathvishal.messagecommunicationusingwearabledatalayer.ui.MainScreen
import com.bharathvishal.messagecommunicationusingwearabledatalayer.ui.theme.WearAppTheme
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.CapabilityInfo
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity(),
    DataClient.OnDataChangedListener,
    MessageClient.OnMessageReceivedListener,
    CapabilityClient.OnCapabilityChangedListener {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enables Always-on. rememberAmbientModeManager() crashes on watches without the Wear SDK
        // shared library, so those use AmbientLifecycleObserver instead.
        val hasWearSdk = isWearSdkAmbientAvailable()
        if (!hasWearSdk) {
            lifecycle.addObserver(
                AmbientLifecycleObserver(
                    this,
                    object : AmbientLifecycleObserver.AmbientLifecycleCallback {},
                )
            )
        }

        setContent {
            val ambientModeManager = if (hasWearSdk) rememberAmbientModeManager() else null
            CompositionLocalProvider(LocalAmbientModeManager provides ambientModeManager) {
                WearAppTheme {
                    MainScreen(
                        log = viewModel.log,
                        connected = viewModel.connected,
                        connectionCount = viewModel.connectionCount,
                        draft = viewModel.draft,
                        onDraftChange = { viewModel.draft = it },
                        onSend = ::sendMessage,
                    )
                }
            }
        }
    }

    private fun isWearSdkAmbientAvailable(): Boolean = try {
        Class.forName("com.google.wear.services.ambient.AmbientComponentState", false, classLoader)
        true
    } catch (_: ClassNotFoundException) {
        false
    }

    private fun sendMessage() {
        val nodeId = viewModel.mobileNodeId ?: return
        val message = viewModel.draft
        if (message.isEmpty()) {
            Toast.makeText(this, R.string.toast_empty_message, Toast.LENGTH_SHORT).show()
            return
        }

        // Clients are inexpensive to create. (They are cached and shared between GoogleApi instances.)
        Wearable.getMessageClient(this)
            .sendMessage(nodeId, MESSAGE_ITEM_RECEIVED_PATH, message.toByteArray())
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    Log.d(TAG_SEND, "Message sent successfully")
                    viewModel.log.add(LogEntry.Sent(message))
                } else {
                    Log.d(TAG_SEND, "Message failed.")
                }
            }
    }

    override fun onMessageReceived(p0: MessageEvent) {
        Log.d(TAG_MESSAGE_RECEIVED, "Received a message from phone: ${p0.requestId} ${p0.path}")

        when (p0.path) {
            APP_OPEN_WEARABLE_PAYLOAD_PATH -> acknowledgeAppOpen(p0.sourceNodeId)

            MESSAGE_ITEM_RECEIVED_PATH -> {
                viewModel.mobileNodeId = p0.sourceNodeId
                viewModel.connected = true
                viewModel.log.add(
                    LogEntry.Received(String(p0.data, StandardCharsets.UTF_8))
                )
            }
        }
    }

    /** Replies to the phone's connection check to confirm that this app is open. */
    private fun acknowledgeAppOpen(nodeId: String) {
        viewModel.mobileNodeId = nodeId
        Wearable.getMessageClient(this)
            .sendMessage(
                nodeId,
                APP_OPEN_WEARABLE_PAYLOAD_PATH,
                APP_CHECK_PAYLOAD_ACK.toByteArray()
            )
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    Log.d(TAG_MESSAGE_RECEIVED, "Acknowledgement sent successfully")
                    viewModel.connected = true
                    viewModel.connectionCount++
                } else {
                    Log.d(TAG_MESSAGE_RECEIVED, "Acknowledgement failed.")
                }
            }
    }

    override fun onDataChanged(p0: DataEventBuffer) {
    }

    override fun onCapabilityChanged(p0: CapabilityInfo) {
    }

    override fun onPause() {
        super.onPause()
        try {
            Wearable.getDataClient(this).removeListener(this)
            Wearable.getMessageClient(this).removeListener(this)
            Wearable.getCapabilityClient(this).removeListener(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            Wearable.getDataClient(this).addListener(this)
            Wearable.getMessageClient(this).addListener(this)
            Wearable.getCapabilityClient(this)
                .addListener(this, Uri.parse("wear://"), CapabilityClient.FILTER_REACHABLE)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private companion object {
        const val APP_CHECK_PAYLOAD_ACK = "AppOpenWearableACK"
        const val APP_OPEN_WEARABLE_PAYLOAD_PATH = "/APP_OPEN_WEARABLE_PAYLOAD"
        const val MESSAGE_ITEM_RECEIVED_PATH = "/message-item-received"

        const val TAG_MESSAGE_RECEIVED = "receive1"
        const val TAG_SEND = "send1"
    }
}
