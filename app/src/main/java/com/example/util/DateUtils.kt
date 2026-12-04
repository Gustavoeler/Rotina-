package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    private val ptBr = Locale("pt", "BR")

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return TimeUnit.MILLISECONDS.toDays(cal.timeInMillis)
    }

    /**
     * Returns 1 = Segunda, 2 = Terça, ..., 7 = Domingo
     */
    fun todayDayOfWeekMon1(): Int {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun dayCodeForMon1(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "SEG"
        2 -> "TER"
        3 -> "QUA"
        4 -> "QUI"
        5 -> "SEX"
        6 -> "SAB"
        else -> "DOM"
    }

    fun dayFullNameForMon1(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Segunda-feira"
        2 -> "Terça-feira"
        3 -> "Quarta-feira"
        4 -> "Quinta-feira"
        5 -> "Sexta-feira"
        6 -> "Sábado"
        else -> "Domingo"
    }

    fun epochDayToMillis(epochDay: Long, hour: Int = 9, minute: Int = 0): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = TimeUnit.DAYS.toMillis(epochDay)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun formatEpochDayShort(epochDay: Long): String {
        val today = todayEpochDay()
        return when (epochDay) {
            today -> "Hoje"
            today + 1 -> "Amanhã"
            today - 1 -> "Ontem"
            else -> {
                val sdf = SimpleDateFormat("dd/MM", ptBr)
                sdf.format(Date(TimeUnit.DAYS.toMillis(epochDay)))
            }
        }
    }

    fun formatTodayHeader(): String {
        val sdf = SimpleDateFormat("EEEE, d 'de' MMMM", ptBr)
        val raw = sdf.format(Date())
        return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(ptBr) else it.toString() }
    }

    fun startOfCurrentWeekEpochDay(): Long {
        val today = todayEpochDay()
        val mon1 = todayDayOfWeekMon1()
        return today - (mon1 - 1)
    }

    fun calculateStreak(completedEpochDays: Set<Long>): Int {
        if (completedEpochDays.isEmpty()) return 0
        val today = todayEpochDay()
        var cursor = if (today in completedEpochDays) today else today - 1
        var streak = 0
        while (cursor in completedEpochDays) {
            streak++
            cursor--
        }
        return streak
    }
}
