package com.bharathvishal.messagecommunicationusingwearabledatalayer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import androidx.wear.compose.material3.TitleCard
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import com.bharathvishal.messagecommunicationusingwearabledatalayer.LogEntry
import com.bharathvishal.messagecommunicationusingwearabledatalayer.R
import com.bharathvishal.messagecommunicationusingwearabledatalayer.ui.theme.WearAppTheme

@Composable
fun MainScreen(
    log: List<LogEntry>,
    connected: Boolean,
    connectionCount: Int,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    val sendDescription = stringResource(R.string.send_message_to_phone)

    LaunchedEffect(log.size) {
        // Item 0 is the status, so the last message is at index log.size.
        if (log.isNotEmpty()) listState.animateScrollToItem(log.size)
    }

    // The scaffold's own time text scrolls away with the list, so it is replaced by the fixed
    // TimeText drawn after ScreenScaffold.
    AppScaffold(timeText = {}) {
        ScreenScaffold(
            scrollState = listState,
            edgeButton = {
                EdgeButton(
                    onClick = onSend,
                    enabled = connected,
                    modifier = Modifier
                        .semantics { contentDescription = sendDescription }
                        .scrollable(
                            listState,
                            orientation = Orientation.Vertical,
                            reverseDirection = true,
                            overscrollEffect = rememberOverscrollEffect(),
                        ),
                ) {
                    Text(stringResource(R.string.send))
                }
            },
        ) { contentPadding ->
            val layoutDirection = LocalLayoutDirection.current
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = contentPadding.calculateTopPadding()),
            ) {
                // Pinned title. Only the list below it scrolls.
                Text(
                    text = stringResource(R.string.message_log),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .semantics { heading() },
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                TransformingLazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = contentPadding.calculateStartPadding(layoutDirection),
                        end = contentPadding.calculateEndPadding(layoutDirection),
                        bottom = contentPadding.calculateBottomPadding(),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        // Keeps scrolled items from drawing over the title.
                        .clipToBounds(),
                ) {
                    item {
                        StatusChip(connected = connected, connectionCount = connectionCount)
                    }
                    items(log) { entry ->
                        val (labelRes, text) = when (entry) {
                            is LogEntry.Sent -> R.string.sent_to_mobile to entry.text
                            is LogEntry.Received -> R.string.received_from_mobile to entry.text
                        }
                        TitleCard(
                            title = {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .transformedHeight(this, transformationSpec)
                                .minimumVerticalContentPadding(
                                    CardDefaults.minimumVerticalListContentPadding
                                )
                                // Overrides the card's taller default minimum height.
                                .heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            transformation = SurfaceTransformation(transformationSpec),
                        ) {
                            Text(text = text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (connected) {
                        item {
                            MessageField(
                                value = draft,
                                onValueChange = onDraftChange,
                                onSend = onSend,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
        TimeText()
    }
}

/** Connection status, with a badge counting how many times the phone has connected. */
@Composable
private fun StatusChip(connected: Boolean, connectionCount: Int) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    if (connected) R.string.mobile_connected else R.string.mobile_not_connected
                ),
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (connectionCount > 0) {
                val description =
                    stringResource(R.string.connection_count_description, connectionCount)
                Text(
                    text = connectionCount.toString(),
                    modifier = Modifier
                        .semantics { contentDescription = description }
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .widthIn(min = 18.dp)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Wear Material 3 has no text field, so this styles a BasicTextField with theme tokens. */
@Composable
private fun MessageField(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hint = stringResource(R.string.message)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.semantics { contentDescription = hint },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { onSend() }),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.large,
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                innerTextField()
            }
        },
    )
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun MainScreenDisconnectedPreview() {
    WearAppTheme {
        MainScreen(
            log = emptyList(),
            connected = false,
            connectionCount = 0,
            draft = "",
            onDraftChange = {},
            onSend = {},
        )
    }
}

@WearPreviewDevices
@Composable
private fun MainScreenConnectedPreview() {
    WearAppTheme {
        MainScreen(
            log = listOf(LogEntry.Received("Hello watch"), LogEntry.Sent("Hello phone")),
            connected = true,
            connectionCount = 3,
            draft = "",
            onDraftChange = {},
            onSend = {},
        )
    }
}
