package com.example.a206715_zhangkaiyuan_rimaniza_project1.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * The kind of drink that the user logs.
 *
 * Not every drink hydrates the same way: coffee and tea contain caffeine which
 * has a mild diuretic effect, so HydraCare converts the raw volume into an
 * "effective" water equivalent volume (hydrationFactor * amount).
 */
enum class DrinkType(val label: String, val hydrationFactor: Float) {
    WATER("Water", 1.00f),
    TEA("Tea", 0.90f),
    COFFEE("Coffee", 0.80f),
    JUICE("Juice", 0.85f),
    MILK("Milk", 0.90f)
}

/**
 * One drink that was logged. All screens read this single model, and only the
 * ViewModel is allowed to create or remove instances of it.
 */
data class WaterEntry(
    val id: Long,
    val amountMl: Int,
    val drink: DrinkType,
    val timestamp: Long,
    val note: String = ""
) {
    /** Volume of water this drink is equivalent to. */
    val effectiveMl: Int get() = (amountMl * drink.hydrationFactor).roundToInt()

    val dateTime: LocalDateTime
        get() = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDateTime()

    val date: LocalDate get() = dateTime.toLocalDate()

    /** e.g. "08:15 AM" */
    val timeLabel: String get() = dateTime.format(TIME_FORMATTER)

    /** e.g. "Wed, 26 Nov 2026" */
    val dateLabel: String get() = dateTime.format(DATE_FORMATTER)

    companion object {
        private val TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
        private val DATE_FORMATTER = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH)
    }
}

/**
 * Profile of the user. The daily water goal is derived from body weight and
 * activity level using a simple, explainable formula (35 ml per kg plus
 * 350 ml for every 30 active minutes), rounded to the nearest 50 ml.
 */
data class UserProfile(
    val name: String = "Zhang Kaiyuan",
    val weightKg: Int = 62,
    val activityMinutes: Int = 30
) {
    val dailyGoalMl: Int
        get() {
            val base = weightKg * 35.0
            val activityBonus = activityMinutes / 30.0 * 350.0
            return (((base + activityBonus) / 50.0).roundToInt() * 50).coerceIn(1500, 4000)
        }
}

/** One bar of the weekly chart. */
data class DayIntake(
    val date: LocalDate,
    val totalMl: Int
) {
    val dayLabel: String get() = date.format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH))

    val shortDate: String get() = date.format(DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH))
}

/** A short, human readable interpretation of today's progress. */
enum class HydrationStatus(val title: String, val advice: String) {
    EMPTY("No entries yet", "Log your first drink to start tracking today."),
    DEHYDRATED("Dehydrated", "You are far below your target. Drink a glass of water now."),
    BEHIND("Behind schedule", "Keep sipping: you still have water left to drink today."),
    ALMOST("Almost there", "You are close to your target. One or two more glasses."),
    COMPLETE("Goal reached", "Excellent. Your body has enough water for today."),
    OVER("Above target", "You drank more than your target. Well done, stay balanced.");

    companion object {
        fun from(percent: Int, hasEntries: Boolean): HydrationStatus = when {
            !hasEntries -> EMPTY
            percent >= 130 -> OVER
            percent >= 100 -> COMPLETE
            percent >= 75 -> ALMOST
            percent >= 40 -> BEHIND
            else -> DEHYDRATED
        }
    }
}

/**
 * The single UI state that every screen observes.
 *
 * It is a plain data class: the list of entries and the profile are the only
 * stored values, every other property is DERIVED from them. That is why the
 * whole app updates automatically as soon as the ViewModel adds an entry.
 */
data class HydrationUiState(
    val entries: List<WaterEntry> = emptyList(),
    val profile: UserProfile = UserProfile()
) {
    val goalMl: Int get() = profile.dailyGoalMl

    private val today: LocalDate get() = LocalDate.now()

    private fun totalOn(date: LocalDate): Int =
        entries.filter { it.date == date }.sumOf { it.effectiveMl }

    val todayEntries: List<WaterEntry> get() = entries.filter { it.date == today }
    val todayTotalMl: Int get() = todayEntries.sumOf { it.amountMl }
    val todayEffectiveMl: Int get() = todayEntries.sumOf { it.effectiveMl }

    val progressPercent: Int
        get() = if (goalMl <= 0) 0 else (todayEffectiveMl * 100.0 / goalMl).roundToInt()

    val progressFraction: Float
        get() = if (goalMl <= 0) 0f else (todayEffectiveMl.toFloat() / goalMl).coerceIn(0f, 1f)

    val remainingMl: Int get() = (goalMl - todayEffectiveMl).coerceAtLeast(0)

    val status: HydrationStatus get() = HydrationStatus.from(progressPercent, todayEntries.isNotEmpty())

    /** Seven bars, oldest first, always ending with today. */
    val last7Days: List<DayIntake>
        get() = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            DayIntake(date, totalOn(date))
        }

    val weekTotalMl: Int get() = last7Days.sumOf { it.totalMl }

    val loggedDays: Int get() = entries.map { it.date }.distinct().size

    val averageDailyMl: Int
        get() = if (loggedDays == 0) 0 else entries.groupBy { it.date }.values.sumOf { day -> day.sumOf { it.effectiveMl } } / loggedDays

    val bestDay: DayIntake? get() = last7Days.maxByOrNull { it.totalMl }?.takeIf { it.totalMl > 0 }

    /** Consecutive days (ending today or yesterday) that reached the goal. */
    val goalStreak: Int
        get() {
            var cursor = today
            if (totalOn(cursor) < goalMl) cursor = cursor.minusDays(1)
            var streak = 0
            while (totalOn(cursor) >= goalMl) {
                streak++
                cursor = cursor.minusDays(1)
            }
            return streak
        }

    val totalEntries: Int get() = entries.size
}
