package com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.HydraTopBar
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.InfoRow
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.WaterDropIcon
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.formatLitres
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.formatMl
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.theme.AppTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Screen 6 - Profile / settings.
 *
 * The profile is part of the same ViewModel state as the entries, so changing
 * the body weight here recalculates the daily goal and immediately changes the
 * percentage shown on Home and Insights (shared state in both directions).
 */
@Composable
fun ProfileScreen(
    uiState: HydrationUiState,
    onBack: () -> Unit,
    onSaveProfile: (String, Int, Int) -> Unit,
    onResetToday: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf(uiState.profile.name) }
    var weight by rememberSaveable { mutableStateOf(uiState.profile.weightKg.toFloat()) }
    var activity by rememberSaveable { mutableStateOf(uiState.profile.activityMinutes.toFloat()) }
    var showResetDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val previewProfile = UserProfile(
        name = name,
        weightKg = weight.roundToInt(),
        activityMinutes = activity.roundToInt()
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            HydraTopBar(
                title = "Profile & goal",
                subtitle = "Screen 6 · Profile",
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaterDropIcon(
                        modifier = Modifier.size(46.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.size(14.dp))
                    Column {
                        Text(
                            text = uiState.profile.name.ifBlank { "HydraCare user" },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "A206715 · SDG 3 hydration tracker",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            Text(
                text = "Your details",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(30) },
                label = { Text("Display name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Body weight: ${weight.roundToInt()} kg",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = weight,
                        onValueChange = { weight = it.roundToInt().toFloat() },
                        valueRange = 30f..120f
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Active minutes per day: ${activity.roundToInt()} min",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = activity,
                        onValueChange = { activity = (it / 5).roundToInt() * 5f },
                        valueRange = 0f..150f
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Calculated daily goal",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = formatMl(previewProfile.dailyGoalMl),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${formatLitres(previewProfile.dailyGoalMl)} · " +
                            "${previewProfile.weightKg} kg × 35 ml + activity bonus",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Button(
                onClick = {
                    onSaveProfile(name, weight.roundToInt(), activity.roundToInt())
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Profile saved. Goal set to ${formatMl(previewProfile.dailyGoalMl)}."
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = "Save profile", fontWeight = FontWeight.Bold)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    InfoRow(label = "Entries stored", value = "${uiState.totalEntries}")
                    InfoRow(label = "Days logged", value = "${uiState.loggedDays}")
                    InfoRow(
                        label = "Goal streak",
                        value = if (uiState.goalStreak == 1) "1 day" else "${uiState.goalStreak} days"
                    )
                }
            }

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(text = "Clear today's log", fontWeight = FontWeight.SemiBold)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "About this project", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "HydraCare supports SDG 3 (Good Health and Well-being). " +
                            "Staying hydrated improves concentration, kidney health and physical performance. " +
                            "The app keeps all data in a ViewModel (no Room, no cloud), exactly as the project brief requires.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(text = "Clear today's log?") },
            text = { Text(text = "All drinks recorded today will be deleted. Previous days stay untouched.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetToday()
                        showResetDialog = false
                        scope.launch { snackbarHostState.showSnackbar("Today's log cleared.") }
                    }
                ) {
                    Text(text = "Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun ProfileScreenPreview() {
    AppTheme {
        ProfileScreen(
            uiState = HydrationUiState(entries = SampleData.entries(), profile = UserProfile()),
            onBack = {},
            onSaveProfile = { _, _, _ -> },
            onResetToday = {}
        )
    }
}
