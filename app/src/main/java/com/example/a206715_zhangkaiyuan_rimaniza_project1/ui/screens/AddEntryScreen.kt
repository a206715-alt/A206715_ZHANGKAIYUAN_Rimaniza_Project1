package com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.DrinkType
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.HydraTopBar
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.drinkColor
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.components.formatMl
import kotlin.math.roundToInt

/**
 * Screen 2 - Form input.
 *
 * The screen owns only its *temporary* form values (remember/rememberSaveable).
 * When the user taps Save, the values are handed to the ViewModel through
 * [onSave]; the ViewModel is the single source of truth.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEntryScreen(
    onBack: () -> Unit,
    onSave: (Int, DrinkType, String) -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf("") }
    var selectedDrink by rememberSaveable { mutableStateOf(DrinkType.WATER) }
    var note by rememberSaveable { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val amount = amountText.toIntOrNull()
    val effectivePreview = (amount ?: 0) * selectedDrink.hydrationFactor

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HydraTopBar(
                title = "Add a drink",
                subtitle = "Screen 2 · Form input",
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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "How much did you drink?",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            amountText = input.filter { it.isDigit() }.take(4)
                            showError = false
                        },
                        label = { Text("Amount") },
                        suffix = { Text("ml") },
                        isError = showError,
                        supportingText = {
                            if (showError) {
                                Text("Enter an amount between 1 and 5000 ml")
                            } else {
                                Text("A standard glass is about 250 ml")
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(150, 250, 350, 500).forEach { quick ->
                            AssistChip(
                                onClick = {
                                    amountText = quick.toString()
                                    showError = false
                                },
                                label = { Text("$quick") }
                            )
                        }
                    }
                }
            }

            Text(
                text = "Drink type",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DrinkType.entries.forEach { drink ->
                    FilterChip(
                        selected = selectedDrink == drink,
                        onClick = { selectedDrink = drink },
                        label = { Text(drink.label) },
                        leadingIcon = if (selectedDrink == drink) {
                            { Icon(imageVector = Icons.Filled.Check, contentDescription = null, modifier = Modifier.height(16.dp)) }
                        } else {
                            null
                        }
                    )
                }
            }

            Text(
                text = "Note (optional)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(60) },
                label = { Text("e.g. After gym") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Live calculation preview -------------------------------------------------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Effective hydration",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (effectivePreview > 0) {
                            "${effectivePreview.roundToInt()} ml of water equivalent"
                        } else {
                            "—"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${selectedDrink.label} counts as ${(selectedDrink.hydrationFactor * 100).roundToInt()}% of its volume.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Button(
                onClick = {
                    val parsed = amountText.toIntOrNull()
                    if (parsed != null && parsed in 1..5000) {
                        onSave(parsed, selectedDrink, note)
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = "Save drink", fontWeight = FontWeight.Bold)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier
                        .background(drinkColor(selectedDrink).copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (effectivePreview > 0) {
                            "Adds ${formatMl((amount ?: 0))} of ${selectedDrink.label.lowercase()} to today's log"
                        } else {
                            "Type an amount to preview the entry"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
