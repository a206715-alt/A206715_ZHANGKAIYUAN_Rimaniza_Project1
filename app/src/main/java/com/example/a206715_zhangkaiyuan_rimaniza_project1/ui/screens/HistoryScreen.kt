package com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.HydrationUiState
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.SampleData
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.UserProfile
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.WaterEntry
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.EmptyState
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.EntryRow
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.HydraTopBar
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.formatMl
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.theme.AppTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Screen 4 - Summary list.
 *
 * Every drink logged by the user (and every seeded demo drink) is listed here,
 * grouped by day. Tapping a row opens the detail screen; the bin icon deletes
 * the entry through the shared ViewModel.
 */
@Composable
fun HistoryScreen(
    uiState: HydrationUiState,
    onBack: () -> Unit,
    onEntryClick: (Long) -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<WaterEntry?>(null) }
    val grouped = uiState.entries.groupBy { it.date }.toSortedMap(compareByDescending { it })

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HydraTopBar(
                title = "History",
                subtitle = "Screen 4 · Summary list",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (uiState.entries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EmptyState(
                    title = "Nothing logged yet",
                    message = "Add your first drink from the Home screen and it will appear here."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                grouped.forEach { (date, entries) ->
                    item(key = "header-$date") {
                        DateHeader(
                            date = date,
                            totalMl = entries.sumOf { it.effectiveMl },
                            goalMl = uiState.goalMl
                        )
                    }
                    items(items = entries, key = { it.id }) { entry ->
                        EntryRow(
                            entry = entry,
                            onClick = { onEntryClick(entry.id) },
                            onDelete = { pendingDelete = entry }
                        )
                    }
                }
            }
        }
    }

    val entryToDelete = pendingDelete
    if (entryToDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(text = "Delete this drink?") },
            text = {
                Text(
                    text = "${entryToDelete.amountMl} ml ${entryToDelete.drink.label} at " +
                        "${entryToDelete.timeLabel} will be removed from your log."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteEntry(entryToDelete.id)
                        pendingDelete = null
                    }
                ) {
                    Text(text = "Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Composable
private fun DateHeader(date: LocalDate, totalMl: Int, goalMl: Int) {
    val today = LocalDate.now()
    val label = when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "${formatMl(totalMl)} · ${if (totalMl >= goalMl) "goal met" else "below goal"}",
            fontSize = 11.sp,
            color = if (totalMl >= goalMl) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun HistoryScreenPreview() {
    AppTheme {
        HistoryScreen(
            uiState = HydrationUiState(entries = SampleData.entries(), profile = UserProfile()),
            onBack = {},
            onEntryClick = {},
            onDeleteEntry = {}
        )
    }
}
