package com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.HydrationUiState
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.SampleData
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.UserProfile
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.EmptyState
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.EntryRow
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.HydraTopBar
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.SectionHeader
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.StatTile
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.WaterProgressRing
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.formatMl
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.theme.AppTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Screen 1 - Home dashboard.
 *
 * Shows today's progress ring, quick-add shortcuts and the latest drinks.
 * Every value comes from the shared ViewModel state, so the dashboard updates
 * the moment a drink is added on the Add screen.
 */
@Composable
fun HomeScreen(
    uiState: HydrationUiState,
    onAddDrink: () -> Unit,
    onQuickAdd: (Int) -> Unit,
    onOpenInsights: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onEntryClick: (Long) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HydraTopBar(
                title = "HydraCare",
                subtitle = "Project 1 · SDG 3 · A206715",
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Profile",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GreetingHeader(name = uiState.profile.name)

            ProgressCard(uiState = uiState)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(
                    onClick = { onQuickAdd(250) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "+250 ml", fontWeight = FontWeight.SemiBold)
                }
                FilledTonalButton(
                    onClick = { onQuickAdd(500) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "+500 ml", fontWeight = FontWeight.SemiBold)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = "${uiState.goalStreak} d",
                    label = "Goal streak",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "${uiState.todayEntries.size}",
                    label = "Drinks today",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = formatMl(uiState.averageDailyMl),
                    label = "Average / day",
                    modifier = Modifier.weight(1f)
                )
            }

            TrainingShortcutCard(uiState = uiState, onOpenInsights = onOpenInsights)

            SectionHeader(
                title = "Today's intake",
                actionLabel = "See all",
                onActionClick = onOpenHistory
            )

            if (uiState.todayEntries.isEmpty()) {
                EmptyState(
                    title = "No drinks yet today",
                    message = "Use the button below or a quick add shortcut to log your first glass."
                )
            } else {
                uiState.todayEntries.take(3).forEach { entry ->
                    EntryRow(entry = entry, onClick = { onEntryClick(entry.id) })
                }
            }

            Button(
                onClick = onAddDrink,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Add a drink", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun GreetingHeader(name: String) {
    val hour = LocalTime.now().hour
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
    val today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM", Locale.ENGLISH))

    Column {
        Text(
            text = "$greeting, $name",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = today,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProgressCard(uiState: HydrationUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WaterProgressRing(
                progress = uiState.progressFraction,
                percent = uiState.progressPercent,
                consumedMl = uiState.todayEffectiveMl,
                goalMl = uiState.goalMl
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
            ) {
                Text(
                    text = uiState.status.title,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (uiState.remainingMl > 0) {
                    "Only ${formatMl(uiState.remainingMl)} left to reach your goal"
                } else {
                    "Daily goal completed — keep sipping water"
                },
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun TrainingShortcutCard(uiState: HydrationUiState, onOpenInsights: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenInsights() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "7d", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Weekly insights", fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${formatMl(uiState.weekTotalMl)} in 7 days · ${uiState.status.title}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(text = "View →", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun HomeScreenPreview() {
    AppTheme {
        HomeScreen(
            uiState = HydrationUiState(entries = SampleData.entries(), profile = UserProfile()),
            onAddDrink = {},
            onQuickAdd = {},
            onOpenInsights = {},
            onOpenHistory = {},
            onOpenProfile = {},
            onEntryClick = {}
        )
    }
}
