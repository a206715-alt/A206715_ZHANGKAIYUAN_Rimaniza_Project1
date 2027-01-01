package com.example.a206715_zhangkaiyuan_rimaniza_project1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.DrinkType
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.HydrationUiState
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.SampleData
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.UserProfile
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.WaterEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * THE single ViewModel of HydraCare.
 *
 * It owns two pieces of state:
 *   1. the list of logged water entries
 *   2. the user profile (name, weight, activity) that defines the daily goal
 *
 * Both are exposed through one combined [StateFlow] of [HydrationUiState], so
 * every screen that collects `uiState` is updated automatically when data
 * changes on another screen. This is the "shared state" requirement of the
 * project: no Room, no Firebase, only ViewModel state.
 */
class HydrationViewModel : ViewModel() {

    // MutableStateFlow = private, writable version of the state.
    private val _entries = MutableStateFlow(SampleData.entries())
    private val _profile = MutableStateFlow(UserProfile())

    /** Read only snapshot used as the first value emitted to the UI. */
    private fun snapshot(): HydrationUiState = HydrationUiState(
        entries = _entries.value.sortedByDescending { it.timestamp },
        profile = _profile.value
    )

    /**
     * combine() merges the two flows into the single UI state that all screens
     * observe. The stateIn() operator turns it into a hot StateFlow that stops
     * collecting 5 seconds after the last screen stops observing it.
     */
    val uiState: StateFlow<HydrationUiState> =
        combine(_entries, _profile) { entries, profile ->
            HydrationUiState(
                entries = entries.sortedByDescending { it.timestamp },
                profile = profile
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = snapshot()
        )

    // ------------------------------------------------------------------
    // ADD: called by the AddEntry screen, visible immediately on Home,
    // History, Insights and Detail because they share this ViewModel.
    // ------------------------------------------------------------------
    fun addEntry(amountMl: Int, drink: DrinkType, note: String) {
        if (amountMl <= 0) return
        val entry = WaterEntry(
            id = nextId(),
            amountMl = amountMl,
            drink = drink,
            timestamp = System.currentTimeMillis(),
            note = note.trim()
        )
        _entries.update { current -> listOf(entry) + current }
    }

    /** One-tap quick add from the Home screen. */
    fun quickAdd(amountMl: Int) {
        addEntry(amountMl, DrinkType.WATER, "Quick add")
    }

    fun deleteEntry(entryId: Long) {
        _entries.update { current -> current.filterNot { it.id == entryId } }
    }

    fun updateProfile(name: String, weightKg: Int, activityMinutes: Int) {
        _profile.update { current ->
            current.copy(
                name = name.trim().ifEmpty { current.name },
                weightKg = weightKg.coerceIn(30, 150),
                activityMinutes = activityMinutes.coerceIn(0, 180)
            )
        }
    }

    /** Removes only today's entries, used by the Profile screen reset button. */
    fun resetToday() {
        val today = java.time.LocalDate.now()
        _entries.update { current -> current.filterNot { it.date == today } }
    }

    private fun nextId(): Long = (_entries.value.maxOfOrNull { it.id } ?: 0L) + 1L
}
