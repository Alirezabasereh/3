package com.finora.app.finance

import com.finora.app.data.Transaction
import java.time.Instant

data class WeekDay(val label: String, val shortLabel: String, val value: Long)
data class CatTotal(val key: String, val amount: Long)

/** Pure helpers of the analytics page (ports of renderWeeklyChart / renderMonthlyReport data parts). */
object AnalyticsLogic {
    // indexed by JS getDay(): 0 = Sunday … 6 = Saturday
    private val FULL = listOf("یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")
    private val SHORT = listOf("ی", "د", "س", "چ", "پ", "ج", "ش")

    /** Saturday → Friday of the current (Gregorian) week, expenses of every month (live + archive). */
    fun weekly(fin: Finance): List<WeekDay> {
        val zone = fin.zone
        val today = Instant.ofEpochMilli(fin.nowMillis).atZone(zone).toLocalDate()
        val jsToday = today.dayOfWeek.value % 7
        val start = today.minusDays(((jsToday + 1) % 7).toLong())
        val expenses = fin.allCombined.filter { it.type == "expense" }
        return (0..6).map { i ->
            val day = start.plusDays(i.toLong())
            val s = day.atStartOfDay(zone).toInstant().toEpochMilli()
            val e = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val js = day.dayOfWeek.value % 7
            WeekDay(FULL[js], SHORT[js], expenses.filter { it.createdAt >= s && it.createdAt < e }.sumOf { it.amount })
        }
    }

    /** Per-category totals (> 0), biggest first. */
    fun categoryTotals(list: List<Transaction>): List<CatTotal> =
        list.groupBy { it.category }
            .map { (k, v) -> CatTotal(k, v.sumOf { it.amount }) }
            .filter { it.amount > 0 }
            .sortedByDescending { it.amount }
}
