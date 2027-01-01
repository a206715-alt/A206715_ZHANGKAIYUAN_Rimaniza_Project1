package com.example.a206715_zhangkaiyuan_rimaniza_project1.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Demo data so that the Insights and History screens already show something
 * meaningful during the VSR recording. Everything else is created live with
 * the "Add drink" form, and nothing is persisted (ViewModel only, as required).
 */
object SampleData {

    fun entries(): List<WaterEntry> {
        var id = 0L
        val now = LocalDateTime.now()

        fun at(daysAgo: Long, hour: Int, minute: Int): Long =
            LocalDate.now()
                .minusDays(daysAgo)
                .atTime(hour, minute)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

        fun minutesAgo(minutes: Long): Long =
            now.minusMinutes(minutes).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        fun entry(timestamp: Long, amount: Int, drink: DrinkType, note: String = ""): WaterEntry =
            WaterEntry(++id, amount, drink, timestamp, note)

        return listOf(
            // Today (relative to the current time so the timestamps stay valid)
            entry(minutesAgo(310), 350, DrinkType.WATER, "After waking up"),
            entry(minutesAgo(185), 250, DrinkType.TEA, "Breakfast tea"),
            entry(minutesAgo(70), 500, DrinkType.WATER, "Lunch break"),

            // Yesterday: goal reached
            entry(at(1, 8, 5), 500, DrinkType.WATER, "Morning"),
            entry(at(1, 11, 20), 350, DrinkType.TEA, "Tea break"),
            entry(at(1, 13, 30), 600, DrinkType.WATER, "After lunch"),
            entry(at(1, 16, 45), 300, DrinkType.JUICE, "Snack"),
            entry(at(1, 19, 40), 850, DrinkType.WATER, "Gym session"),

            // Two days ago: just below the goal
            entry(at(2, 9, 10), 400, DrinkType.WATER, ""),
            entry(at(2, 12, 5), 500, DrinkType.WATER, "Lunch"),
            entry(at(2, 15, 25), 350, DrinkType.COFFEE, "Study session"),
            entry(at(2, 20, 15), 600, DrinkType.WATER, ""),

            // Three days ago: goal reached
            entry(at(3, 8, 0), 500, DrinkType.WATER, ""),
            entry(at(3, 10, 30), 500, DrinkType.WATER, "Lecture"),
            entry(at(3, 13, 0), 400, DrinkType.MILK, "Lunch"),
            entry(at(3, 17, 30), 600, DrinkType.WATER, ""),
            entry(at(3, 21, 0), 600, DrinkType.WATER, "Before bed"),

            // Four days ago
            entry(at(4, 9, 0), 300, DrinkType.WATER, ""),
            entry(at(4, 14, 0), 400, DrinkType.TEA, ""),
            entry(at(4, 20, 0), 400, DrinkType.WATER, "")
        )
    }
}
