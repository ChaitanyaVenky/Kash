package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class PayCycleWindow(
    val startMs: Long,
    val endMs: Long,
    val cycleDay: Int,
    val label: String
)

object Formatters {

    private val indianLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()

    fun formatInr(amount: Double, showDecimals: Boolean = true): String {
        val nf = NumberFormat.getCurrencyInstance(indianLocale).apply {
            maximumFractionDigits = if (showDecimals) 2 else 0
            minimumFractionDigits = if (showDecimals && amount % 1.0 != 0.0) 2 else 0
        }
        return nf.format(amount)
    }

    fun formatCompactInr(amount: Double): String {
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 10_000_000 -> String.format(indianLocale, "%s₹%.2fCr", sign, absVal / 10_000_000)
            absVal >= 100_000 -> String.format(indianLocale, "%s₹%.2fL", sign, absVal / 100_000)
            else -> formatInr(amount, showDecimals = false)
        }
    }

    fun formatDateTime(epochMs: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", indianLocale)
        return sdf.format(Date(epochMs))
    }

    fun formatDate(epochMs: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", indianLocale)
        return sdf.format(Date(epochMs))
    }

    fun formatShortDate(epochMs: Long): String {
        val sdf = SimpleDateFormat("dd MMM", indianLocale)
        return sdf.format(Date(epochMs))
    }

    fun formatCardNumberSpaced(pan: String): String {
        val digits = pan.filter { it.isDigit() }
        return digits.chunked(4).joinToString(" ")
    }

    fun formatExpiryInput(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(4)
        return when {
            digits.length <= 2 -> digits
            else -> "${digits.substring(0, 2)}/${digits.substring(2)}"
        }
    }

    fun formatDueLabel(daysUntilDue: Int): String = when {
        daysUntilDue < -1 -> "OVERDUE ${abs(daysUntilDue)}D"
        daysUntilDue == -1 -> "OVERDUE 1D"
        daysUntilDue == 0 -> "DUE TODAY"
        daysUntilDue == 1 -> "DUE TOMORROW"
        else -> "IN ${daysUntilDue}D"
    }

    fun currentMonthKey(epochMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        return sdf.format(Date(epochMs))
    }

    fun startOfCurrentMonthEpochMs(nowMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun dayOfMonth(epochMs: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
        return cal.get(Calendar.DAY_OF_MONTH)
    }

    /**
     * Computes the active paycheck cycle window anchored to [salaryCycleDay] (1..31).
     * Both start date and end date are derived automatically from the salary credited date
     * (e.g. salary on 28th -> cycle runs 28 Nov to 27 Dec).
     * Falls back to calendar month (1st to last day) when [salaryCycleDay] is null.
     */
    fun computePayCycleWindow(
        salaryCycleDay: Int?,
        nowMs: Long = System.currentTimeMillis()
    ): PayCycleWindow {
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val anchorDay = (salaryCycleDay ?: 1).coerceIn(1, 31)

        val startCal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val maxThisMonth = getActualMaximum(Calendar.DAY_OF_MONTH)
            val effectiveDayThisMonth = anchorDay.coerceAtMost(maxThisMonth)
            if (nowCal.get(Calendar.DAY_OF_MONTH) >= effectiveDayThisMonth) {
                set(Calendar.DAY_OF_MONTH, effectiveDayThisMonth)
            } else {
                add(Calendar.MONTH, -1)
                val maxPrevMonth = getActualMaximum(Calendar.DAY_OF_MONTH)
                set(Calendar.DAY_OF_MONTH, anchorDay.coerceAtMost(maxPrevMonth))
            }
        }

        val endCal = (startCal.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
            val maxNextMonth = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, anchorDay.coerceAtMost(maxNextMonth))
            add(Calendar.MILLISECOND, -1)
        }

        val startLabel = formatShortDate(startCal.timeInMillis).uppercase()
        val endLabel = formatShortDate(endCal.timeInMillis).uppercase()
        return PayCycleWindow(
            startMs = startCal.timeInMillis,
            endMs = endCal.timeInMillis,
            cycleDay = anchorDay,
            label = "$startLabel – $endLabel"
        )
    }

    fun daysUntilDue(dueEpochMs: Long, nowMs: Long = System.currentTimeMillis()): Int {
        val todayStart = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val dueStart = Calendar.getInstance().apply {
            timeInMillis = dueEpochMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val diffMs = dueStart - todayStart
        return (diffMs / (24L * 60L * 60L * 1000L)).toInt()
    }

    /**
     * Checks whether a given timestamp falls inside [windowStartDay..windowEndDay]
     * expanded by +/- toleranceDays (default 3 days), supporting month wrap-around like 25..5.
     */
    fun isWithinSalaryWindow(
        timestampMs: Long,
        windowStartDay: Int,
        windowEndDay: Int,
        toleranceDays: Int = 3
    ): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val expandedStart = ((windowStartDay - toleranceDays - 1).mod(daysInMonth)) + 1
        val expandedEnd = ((windowEndDay + toleranceDays - 1).mod(daysInMonth)) + 1

        return if (expandedStart <= expandedEnd) {
            day in expandedStart..expandedEnd
        } else {
            day >= expandedStart || day <= expandedEnd
        }
    }
}
