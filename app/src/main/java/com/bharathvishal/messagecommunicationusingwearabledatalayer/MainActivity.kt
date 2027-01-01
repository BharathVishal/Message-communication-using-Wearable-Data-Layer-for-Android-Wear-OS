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

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import com.bharathvishal.messagecommunicationusingwearabledatalayer.ui.MainScreen
import com.bharathvishal.messagecommunicationusingwearabledatalayer.ui.theme.AppTheme
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.CapabilityInfo
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity(),
    DataClient.OnDataChangedListener,
    MessageClient.OnMessageReceivedListener,
    CapabilityClient.OnCapabilityChangedListener {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                MainScreen(
                    log = viewModel.log,
                    status = viewModel.statusRes?.let { stringResource(it) },
                    connected = viewModel.connected,
                    checking = viewModel.checking,
                    draft = viewModel.draft,
                    onDraftChange = { viewModel.draft = it },
                    onCheckWearables = ::checkForWearables,
                    onSend = ::sendMessage,
                )
            }
        }
    }

    private fun sendMessage() {
        val nodeId = viewModel.wearableNodeId ?: return
        val message = viewModel.draft
        if (message.isEmpty()) {
            showToast(R.string.toast_empty_message, Toast.LENGTH_SHORT)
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

    private fun checkForWearables() {
        if (viewModel.checking) return
        viewModel.checking = true
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { findWearable(applicationContext) }
                viewModel.connected = result == ConnectionResult.CONNECTED
                viewModel.statusRes = result.statusRes
                showToast(result.toastRes, Toast.LENGTH_LONG)
            } finally {
                viewModel.checking = false
            }
        }
    }

    /**
     * Pings every connected node and waits up to 700 ms per node for the wearable app to
     * acknowledge. Blocks, so it must be called from a background thread.
     */
    private fun findWearable(context: Context): ConnectionResult {
        var result = ConnectionResult.NOT_PAIRED
        try {
            val nodes = Tasks.await(Wearable.getNodeClient(context).connectedNodes)
            for (node in nodes) {
                try {
                    Tasks.await(
                        Wearable.getMessageClient(context).sendMessage(
                            node.id,
                            APP_OPEN_WEARABLE_PAYLOAD_PATH,
                            APP_CHECK_PAYLOAD.toByteArray()
                        )
                    )
                    result = ConnectionResult.APP_NOT_OPEN

                    for (waitMs in ACK_WAITS_MS) {
                        if (!ackReceived()) Thread.sleep(waitMs)
                        if (ackReceived()) return ConnectionResult.CONNECTED
                    }
                    Log.d(TAG_GET_NODES, "ACK timeout, no message received from the wearable")
                } catch (e: Exception) {
                    Log.d(TAG_GET_NODES, "send message exception", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG_GET_NODES, "Task failed", e)
        }
        return result
    }

    private fun ackReceived() = viewModel.ackFromWearable == APP_CHECK_PAYLOAD_ACK

    override fun onMessageReceived(p0: MessageEvent) {
        val message = String(p0.data, StandardCharsets.UTF_8)
        Log.d(TAG_MESSAGE_RECEIVED, "Received a message from watch: ${p0.requestId} ${p0.path}")

        when (p0.path) {
            APP_OPEN_WEARABLE_PAYLOAD_PATH -> {
                viewModel.wearableNodeId = p0.sourceNodeId
                viewModel.ackFromWearable = message
                viewModel.log.add(LogEntry.Info(R.string.wearable_connected))
            }

            MESSAGE_ITEM_RECEIVED_PATH -> {
                viewModel.wearableNodeId = p0.sourceNodeId
                viewModel.connected = true
                viewModel.log.add(LogEntry.Received(message))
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

    private fun showToast(@StringRes textRes: Int, duration: Int) {
        Toast.makeText(this, textRes, duration).show()
    }

    private enum class ConnectionResult(
        @param:StringRes val statusRes: Int,
        @param:StringRes val toastRes: Int,
    ) {
        CONNECTED(R.string.status_connected, R.string.toast_connected),
        APP_NOT_OPEN(R.string.status_app_not_open, R.string.toast_app_not_open),
        NOT_PAIRED(R.string.status_not_paired, R.string.toast_not_paired),
    }

    private companion object {
        const val APP_CHECK_PAYLOAD = "AppOpenWearable"
        const val APP_CHECK_PAYLOAD_ACK = "AppOpenWearableACK"
        const val APP_OPEN_WEARABLE_PAYLOAD_PATH = "/APP_OPEN_WEARABLE_PAYLOAD"
        const val MESSAGE_ITEM_RECEIVED_PATH = "/message-item-received"

        const val TAG_GET_NODES = "getnodes1"
        const val TAG_MESSAGE_RECEIVED = "receive1"
        const val TAG_SEND = "send1"

        val ACK_WAITS_MS = longArrayOf(100, 250, 350)
    }
}
