package com.notecalculator.app.ui.history

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.ui.components.DialogActionRow
import com.notecalculator.app.ui.components.EmptyStateView
import com.notecalculator.app.ui.components.IconActionButton
import com.notecalculator.app.ui.components.NoteDialog
import com.notecalculator.app.ui.components.NoteTextField
import com.notecalculator.app.ui.theme.NoteTheme
import java.time.ZoneId

/**
 * Chronological history screen backed by a keyed [LazyColumn] and detail modal.
 */
@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onBack: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSession: (CashSession?) -> Unit,
    onLoadSession: (CashSession) -> Unit,
    onShareSession: (CashSession) -> Unit,
    onDeleteSession: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NoteTheme.colors
    var pendingDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val zoneId = remember { ZoneId.systemDefault() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HistoryHeader(onBack = onBack)
        HistorySearchBar(query = state.searchQuery, onQueryChange = onSearchQueryChange)
        if (state.deleteFailed) HistoryErrorBanner()
        HistoryContent(
            state = state,
            zoneId = zoneId,
            onSelectSession = onSelectSession,
            modifier = Modifier.weight(1f)
        )
    }

    HistoryDialogs(
        state = state,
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
private fun HistoryHeader(onBack: () -> Unit) {
    val strings = NoteTheme.strings
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconActionButton(
            iconRes = R.drawable.ic_phosphor_arrow_left,
            contentDescription = strings.back,
            onClick = onBack
        )
        BasicText(
            text = strings.history,
            style = NoteTheme.typography.title.copy(color = NoteTheme.colors.textPrimary)
        )
    }
}

@Composable
private fun HistorySearchBar(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ic_phosphor_magnifying_glass),
            contentDescription = null,
            colorFilter = ColorFilter.tint(NoteTheme.colors.textMuted),
            modifier = Modifier.size(18.dp)
        )
        NoteTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = NoteTheme.strings.searchHistoryHint,
            imeAction = ImeAction.Search,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HistoryErrorBanner() {
    val colors = NoteTheme.colors
    BasicText(
        text = NoteTheme.strings.deleteFailedFeedback,
        style = NoteTheme.typography.bodySmall.copy(color = colors.shortage),
        modifier = Modifier
            .fillMaxWidth()
            .clip(NoteTheme.shapes.input)
            .background(colors.shortageContainer)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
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
        EmptyStateView(
            title = if (state.sessions.isEmpty()) strings.emptyHistoryTitle else strings.noSearchMatches,
            message = if (state.sessions.isEmpty()) strings.emptyHistoryMessage else null,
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
                destructive = true
            )
        }
    }
}
