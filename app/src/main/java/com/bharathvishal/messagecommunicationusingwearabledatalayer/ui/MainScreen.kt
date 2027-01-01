package com.bharathvishal.messagecommunicationusingwearabledatalayer.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bharathvishal.messagecommunicationusingwearabledatalayer.LogEntry
import com.bharathvishal.messagecommunicationusingwearabledatalayer.R
import com.bharathvishal.messagecommunicationusingwearabledatalayer.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MainScreen(
    log: List<LogEntry>,
    status: String?,
    connected: Boolean,
    checking: Boolean,
    draft: String,
    onDraftChange: (String) -> Unit,
    onCheckWearables: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val listState = rememberLazyListState()

    LaunchedEffect(log.size) {
        // Item 0 is the header, so the last message is at index log.size.
        if (log.isNotEmpty()) listState.animateScrollToItem(log.size)
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .keepScreenOn()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            ControlPanel(
                status = status,
                connected = connected,
                checking = checking,
                draft = draft,
                onDraftChange = onDraftChange,
                onCheckWearables = onCheckWearables,
                onSend = onSend,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.message_log),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (log.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.message_log_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(log) { entry -> LogItem(entry) }
        }
    }
}

@Composable
private fun LogItem(entry: LogEntry) {
    when (entry) {
        is LogEntry.Info -> Text(
            text = stringResource(entry.textRes),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        is LogEntry.Sent -> MessageBubble(
            text = entry.text,
            label = stringResource(R.string.sent_to_wearable),
            alignment = Alignment.CenterEnd,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        )

        is LogEntry.Received -> MessageBubble(
            text = entry.text,
            label = stringResource(R.string.received_from_wearable),
            alignment = Alignment.CenterStart,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
    }
}

@Composable
private fun MessageBubble(
    text: String,
    label: String,
    alignment: Alignment,
    containerColor: Color,
) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
        Surface(
            modifier = Modifier.widthIn(max = 320.dp),
            shape = MaterialTheme.shapes.largeIncreased,
            color = containerColor,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(text = text, style = MaterialTheme.typography.bodyLarge)
                Text(text = label, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ControlPanel(
    status: String?,
    connected: Boolean,
    checking: Boolean,
    draft: String,
    onDraftChange: (String) -> Unit,
    onCheckWearables: () -> Unit,
    onSend: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.extraLarge.copy(
            bottomStart = CornerSize(0.dp),
            bottomEnd = CornerSize(0.dp),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (status != null) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            AnimatedVisibility(visible = connected) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.message)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                )
            }

            val buttonHeight = ButtonDefaults.MediumContainerHeight
            Button(
                onClick = if (connected) onSend else onCheckWearables,
                shapes = ButtonDefaults.shapesFor(buttonHeight),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = buttonHeight),
                enabled = !checking,
                contentPadding = ButtonDefaults.contentPaddingFor(buttonHeight),
            ) {
                val iconModifier = Modifier.size(ButtonDefaults.iconSizeFor(buttonHeight))
                when {
                    checking -> LoadingIndicator(modifier = iconModifier)
                    connected -> Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        modifier = iconModifier,
                    )

                    else -> Icon(
                        imageVector = Icons.Rounded.Watch,
                        contentDescription = null,
                        modifier = iconModifier,
                    )
                }
                Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(buttonHeight)))
                Text(
                    text = stringResource(
                        when {
                            checking -> R.string.checking_for_wearables
                            connected -> R.string.send_message_alt
                            else -> R.string.check_for_connected_wearables
                        }
                    ),
                    style = ButtonDefaults.textStyleFor(buttonHeight),
                )
            }
        }
    }
}

@Preview(name = "Disconnected", showBackground = true)
@Composable
private fun MainScreenDisconnectedPreview() {
    AppTheme(dynamicColor = false) {
        MainScreen(
            log = emptyList(),
            status = stringResource(R.string.status_not_paired),
            connected = false,
            checking = false,
            draft = "",
            onDraftChange = {},
            onCheckWearables = {},
            onSend = {},
        )
    }
}

@Preview(name = "Connected", showBackground = true)
@Composable
private fun MainScreenConnectedPreview() {
    AppTheme(darkTheme = true, dynamicColor = false) {
        MainScreen(
            log = listOf(
                LogEntry.Info(R.string.wearable_connected),
                LogEntry.Sent("Hello watch"),
                LogEntry.Received("Hello phone"),
            ),
            status = stringResource(R.string.status_connected),
            connected = true,
            checking = false,
            draft = "On my way",
            onDraftChange = {},
            onCheckWearables = {},
            onSend = {},
        )
    }
}
