package com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.DrinkBadge
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.EmptyState
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.HydraTopBar
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.InfoRow
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.formatLitres
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.formatMl
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.theme.AppTheme
import kotlin.math.roundToInt

/**
 * Screen 5 - Item detail.
 *
 * The entry id arrives as a Navigation Compose argument. The screen does not
 * keep a copy of the entry: it looks it up in the shared ViewModel state, so a
 * deletion (here or on the History screen) is reflected everywhere at once.
 */
@Composable
fun EntryDetailScreen(
    uiState: HydrationUiState,
    entryId: Long,
    onBack: () -> Unit,
    onDelete: (Long) -> Unit
) {
    val entry = uiState.entries.firstOrNull { it.id == entryId }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HydraTopBar(
                title = "Drink details",
                subtitle = "Screen 5 · Item detail",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (entry == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    title = "Entry not found",
                    message = "This drink has already been deleted. Go back to the history list."
                )
            }
        } else {
            val shareOfGoal = (entry.effectiveMl * 100.0 / uiState.goalMl).roundToInt()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DrinkBadge(drink = entry.drink, size = 56.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "+${entry.amountMl} ml",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${entry.drink.label} · ${entry.timeLabel}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = entry.dateLabel,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        InfoRow(label = "Drink type", value = entry.drink.label)
                        InfoRow(label = "Volume", value = formatMl(entry.amountMl))
                        InfoRow(
                            label = "Hydration factor",
                            value = "${(entry.drink.hydrationFactor * 100).roundToInt()} %"
                        )
                        InfoRow(label = "Effective water", value = formatMl(entry.effectiveMl))
                        InfoRow(label = "Date", value = entry.dateLabel)
                        InfoRow(label = "Time", value = entry.timeLabel)
                        InfoRow(
                            label = "Note",
                            value = entry.note.ifBlank { "—" }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Contribution to the daily goal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$shareOfGoal% of ${formatMl(uiState.goalMl)} (${
                                formatLitres(uiState.goalMl)
                            })",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (shareOfGoal / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    }
                }

                Text(
                    text = "Logged in the ViewModel · visible on Home, Insights and History",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Text(text = "Delete this entry", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = "Delete entry?") },
            text = { Text(text = "This drink will be removed from the logged history.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(entryId)
                    }
                ) {
                    Text(text = "Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun EntryDetailPreview() {
    val entries = SampleData.entries()
    AppTheme {
        EntryDetailScreen(
            uiState = HydrationUiState(entries = entries, profile = UserProfile()),
            entryId = entries.first().id,
            onBack = {},
            onDelete = {}
        )
    }
}
