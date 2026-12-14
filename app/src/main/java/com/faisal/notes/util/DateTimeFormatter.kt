package com.faisal.notes.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeFormatter {
    private val timeFmt = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("h:mm a", Locale.getDefault())
    }
    private val dayMonthFmt = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("MMM d", Locale.getDefault())
    }
    private val fullDateFmt = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    }
    private val reminderFmt = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault())
    }

    fun formatTime(timestamp: Long): String = timeFmt.get()!!.format(Date(timestamp))

    fun formatCompactDate(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        if (timestamp <= 0L) return ""
        val calNow = Calendar.getInstance().apply { timeInMillis = now }
        val calTarget = Calendar.getInstance().apply { timeInMillis = timestamp }
        val sameYear = calNow.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR)
        val sameDay = sameYear && calNow.get(Calendar.DAY_OF_YEAR) == calTarget.get(Calendar.DAY_OF_YEAR)
        val yesterday = sameYear && calNow.get(Calendar.DAY_OF_YEAR) - calTarget.get(Calendar.DAY_OF_YEAR) == 1
        return when {
            sameDay -> "Today, ${formatTime(timestamp)}"
            yesterday -> "Yesterday, ${formatTime(timestamp)}"
            sameYear -> "${dayMonthFmt.get()!!.format(Date(timestamp))}, ${formatTime(timestamp)}"
            else -> fullDateFmt.get()!!.format(Date(timestamp))
        }
    }

    fun formatRelativeSync(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        if (timestamp <= 0L) return "Not synced yet"
        val diff = (now - timestamp).coerceAtLeast(0L)
        return when {
            diff < 60_000L -> "Synced just now"
            diff < 3_600_000L -> "Synced ${diff / 60_000L}m ago"
            diff < 86_400_000L -> "Synced ${diff / 3_600_000L}h ago"
            else -> "Synced ${dayMonthFmt.get()!!.format(Date(timestamp))}"
        }
    }

    fun formatReminder(timestamp: Long): String = reminderFmt.get()!!.format(Date(timestamp))

    fun daysLeftInTrash(deletedAt: Long?, retentionMs: Long, now: Long = System.currentTimeMillis()): Int {
        val start = deletedAt ?: now
        val remaining = (start + retentionMs - now).coerceAtLeast(0L)
        return (remaining / 86_400_000L).toInt()
    }
}
