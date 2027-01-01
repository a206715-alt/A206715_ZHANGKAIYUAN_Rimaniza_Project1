package com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.HydrationStatus
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.HydrationUiState
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.SampleData
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.UserProfile
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.HydraTopBar
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.StatTile
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.WeeklyBarChart
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.formatMl
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.theme.AppTheme

/**
 * Screen 3 - Calculation / processing.
 *
 * This screen does not store anything: it visualises the values that the
 * ViewModel derives from the entry list (percentage, remaining volume,
 * average, streak) and explains the formula behind the hydration score.
 */
@Composable
fun InsightsScreen(
    uiState: HydrationUiState,
    onBack: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val goalsMet = uiState.last7Days.count { it.totalMl >= uiState.goalMl }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HydraTopBar(
                title = "Weekly insights",
                subtitle = "Screen 3 · Calculation",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusBanner(uiState = uiState)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Today's progress", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    LinearProgressIndicator(
                        progress = { uiState.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${formatMl(uiState.todayEffectiveMl)} of ${formatMl(uiState.goalMl)}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${uiState.progressPercent}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = formatMl(uiState.remainingMl),
                    label = "Still to drink",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = formatMl(uiState.averageDailyMl),
                    label = "Daily average",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "$goalsMet / 7",
                    label = "Goal days",
                    modifier = Modifier.weight(1f)
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Last 7 days",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "dashed = goal",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    WeeklyBarChart(days = uiState.last7Days, goalMl = uiState.goalMl)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Week total: ${formatMl(uiState.weekTotalMl)} · Best day: ${
                            uiState.bestDay?.let { "${it.dayLabel} (${formatMl(it.totalMl)})" } ?: "—"
                        }",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FormulaCard(uiState = uiState)

            RecommendationsCard(uiState = uiState)

            Button(
                onClick = onOpenHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = "Open full history", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun StatusBanner(uiState: HydrationUiState) {
    val container = when (uiState.status) {
        HydrationStatus.COMPLETE, HydrationStatus.OVER -> MaterialTheme.colorScheme.primaryContainer
        HydrationStatus.ALMOST -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val content = when (uiState.status) {
        HydrationStatus.COMPLETE, HydrationStatus.OVER -> MaterialTheme.colorScheme.onPrimaryContainer
        HydrationStatus.ALMOST -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Hydration score",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = content.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${uiState.progressPercent}%",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = content
            )
            Text(
                text = uiState.status.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = content
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = uiState.status.advice, fontSize = 13.sp, color = content)
        }
    }
}

@Composable
private fun FormulaCard(uiState: HydrationUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = "How the numbers are calculated", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            FormulaLine(
                title = "Daily goal",
                formula = "${uiState.profile.weightKg} kg × 35 ml + ${
                    (uiState.profile.activityMinutes / 30.0 * 350).toInt()
                } ml activity = ${formatMl(uiState.goalMl)}"
            )
            FormulaLine(
                title = "Effective water",
                formula = "amount × drink factor (water 100%, coffee 80%, tea 90%)"
            )
            FormulaLine(
                title = "Hydration score",
                formula = "effective water ÷ daily goal × 100 = ${uiState.progressPercent}%"
            )
        }
    }
}

@Composable
private fun FormulaLine(title: String, formula: String) {
    Row {
        Text(
            text = "• ",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Column {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(text = formula, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RecommendationsCard(uiState: HydrationUiState) {
    val tips = buildList {
        if (uiState.remainingMl > 0) {
            add("Drink ${formatMl(uiState.remainingMl)} more today, ideally 250 ml every hour.")
        } else {
            add("You reached your goal. Keep a bottle nearby so the habit continues tomorrow.")
        }
        if (uiState.goalStreak >= 2) {
            add("You are on a ${uiState.goalStreak}-day goal streak. Protect it!")
        } else {
            add("Reach the goal today and tomorrow to build a 2-day streak.")
        }
        add("Coffee and tea still count, but they hydrate a little less than plain water.")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Recommendations", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            tips.forEach { tip ->
                Row {
                    Text(text = "→ ", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                    Text(
                        text = tip,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun InsightsScreenPreview() {
    AppTheme {
        InsightsScreen(
            uiState = HydrationUiState(entries = SampleData.entries(), profile = UserProfile()),
            onBack = {},
            onOpenHistory = {}
        )
    }
}
