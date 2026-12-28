package com.notecalculator.app.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.ui.components.DialogActionRow
import com.notecalculator.app.ui.components.EmptyStateView
import com.notecalculator.app.ui.components.IconActionButton
import com.notecalculator.app.ui.components.NoteDialog
import com.notecalculator.app.ui.components.NoteTextField
import com.notecalculator.app.ui.components.ScreenTopBar
import com.notecalculator.app.ui.theme.NoteTheme
import java.time.ZoneId

/**
 * Chronological history screen with unified top bar, integrated search field, and keyed [LazyColumn].
 */
@Composable
fun HistoryScreen(
    state: HistoryUiState,
    isSharing: Boolean,
    onBack: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSession: (CashSession?) -> Unit,
    onLoadSession: (CashSession) -> Unit,
    onShareSession: (CashSession) -> Unit,
    onDeleteSession: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    var pendingDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val zoneId = remember { ZoneId.systemDefault() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NoteTheme.colors.background)
    ) {
        ScreenTopBar(
            title = strings.history,
            leading = {
                IconActionButton(
                    iconRes = R.drawable.ic_phosphor_arrow_left,
                    contentDescription = strings.back,
                    onClick = onBack,
                    ghost = true
                )
            }
        )
        HistoryBody(
            state = state,
            zoneId = zoneId,
            onSearchQueryChange = onSearchQueryChange,
            onSelectSession = onSelectSession,
            modifier = Modifier.weight(1f)
        )
    }

    HistoryDialogs(
        state = state,
        isSharing = isSharing,
        zoneId = zoneId,
        pendingDeleteId = pendingDeleteId,
        onDismissDetail = { onSelectSession(null) },
        onLoadSession = { session ->
            onSelectSession(null)
            onLoadSession(session)
        },
        onShareSession = onShareSession,
        onRequestDelete = { id -> pendingDeleteId = id },
        onDismissDelete = { pendingDeleteId = null },
        onConfirmDelete = { id ->
            pendingDeleteId = null
            onSelectSession(null)
            onDeleteSession(id)
        }
    )
}

@Composable
private fun HistoryBody(
    state: HistoryUiState,
    zoneId: ZoneId,
    onSearchQueryChange: (String) -> Unit,
    onSelectSession: (CashSession?) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NoteTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = strings.searchHistoryHint,
            imeAction = ImeAction.Search,
            leadingIconRes = R.drawable.ic_phosphor_magnifying_glass,
            trailingIconRes = if (state.searchQuery.isNotEmpty()) R.drawable.ic_phosphor_x else null,
            trailingIconDesc = strings.clearSearch,
            onTrailingIconClick = { onSearchQueryChange("") }
        )
        HistoryContent(
            state = state,
            zoneId = zoneId,
            onSelectSession = onSelectSession,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HistoryContent(
    state: HistoryUiState,
    zoneId: ZoneId,
    onSelectSession: (CashSession?) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    if (state.filteredSessions.isEmpty()) {
        val isEmpty = state.sessions.isEmpty()
        EmptyStateView(
            title = if (isEmpty) strings.emptyHistoryTitle else strings.noSearchMatches,
            message = if (isEmpty) strings.emptyHistoryMessage else null,
            iconRes = if (isEmpty) {
                R.drawable.ic_phosphor_clock_counter_clockwise
            } else {
                R.drawable.ic_phosphor_magnifying_glass
            },
            modifier = modifier
        )
    } else {
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                items = state.filteredSessions,
                key = { session -> session.id },
                contentType = { "session" }
            ) { session ->
                HistorySessionItem(
                    session = session,
                    language = state.settings.language,
                    useBengaliNumerals = state.settings.useBengaliNumerals,
                    zoneId = zoneId,
                    onClick = { onSelectSession(session) }
                )
            }
        }
    }
}

@Composable
private fun HistoryDialogs(
    state: HistoryUiState,
    isSharing: Boolean,
    zoneId: ZoneId,
    pendingDeleteId: Long?,
    onDismissDetail: () -> Unit,
    onLoadSession: (CashSession) -> Unit,
    onShareSession: (CashSession) -> Unit,
    onRequestDelete: (Long) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: (Long) -> Unit
) {
    val strings = NoteTheme.strings
    if (pendingDeleteId == null) {
        state.selectedSession?.let { selected ->
            SessionDetailDialog(
                session = selected,
                language = state.settings.language,
                useBengaliNumerals = state.settings.useBengaliNumerals,
                zoneId = zoneId,
                isSharing = isSharing,
                onDismiss = onDismissDetail,
                onLoad = { onLoadSession(selected) },
                onShare = { onShareSession(selected) },
                onDelete = { onRequestDelete(selected.id) }
            )
        }
    }
    pendingDeleteId?.let { targetId ->
        NoteDialog(title = strings.deleteSessionTitle, onDismiss = onDismissDelete) {
            BasicText(
                text = strings.deleteSessionMessage,
                style = NoteTheme.typography.body.copy(color = NoteTheme.colors.textSecondary)
            )
            DialogActionRow(
                secondaryLabel = strings.cancel,
                onSecondaryClick = onDismissDelete,
                primaryLabel = strings.delete,
                onPrimaryClick = { onConfirmDelete(targetId) },
                destructive = true,
                primaryIconRes = R.drawable.ic_phosphor_trash
            )
        }
    }
}
