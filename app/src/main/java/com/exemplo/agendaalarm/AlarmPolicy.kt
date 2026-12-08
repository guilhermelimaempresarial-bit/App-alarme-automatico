package com.exemplo.agendaalarm

import android.content.Context
import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneId

data class AlarmPolicySettings(
    val vacationStart: LocalDate? = null,
    val vacationEnd: LocalDate? = null
)

enum class AlarmBlockReason {
    VACATION,
    HOLIDAY
}

object AlarmPolicy {

    const val PREFERENCES_NAME = "agendaalarm_config"
    const val KEY_VACATION_START = "vacation_start_epoch_day"
    const val KEY_VACATION_END = "vacation_end_epoch_day"

    fun settings(context: Context): AlarmPolicySettings {
        val preferences =
            context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

        return AlarmPolicySettings(
            vacationStart = preferences.getDate(KEY_VACATION_START),
            vacationEnd = preferences.getDate(KEY_VACATION_END)
        )
    }

    fun blockReason(context: Context, alarmTimeMillis: Long): AlarmBlockReason? {
        val alarmDate = Instant.ofEpochMilli(alarmTimeMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return blockReason(alarmDate, settings(context))
    }

    fun blockReason(
        date: LocalDate,
        settings: AlarmPolicySettings
    ): AlarmBlockReason? {
        val start = settings.vacationStart
        val end = settings.vacationEnd
        if (start != null && end != null && !end.isBefore(start) &&
            !date.isBefore(start) && !date.isAfter(end)
        ) {
            return AlarmBlockReason.VACATION
        }

        if (SaoPauloHolidayCalendar.isHoliday(date)) {
            return AlarmBlockReason.HOLIDAY
        }

        return null
    }

    private fun android.content.SharedPreferences.getDate(key: String): LocalDate? {
        if (!contains(key)) return null
        return LocalDate.ofEpochDay(getLong(key, 0L))
    }
}

private object SaoPauloHolidayCalendar {

    private val nationalFixedHolidays = setOf(
        MonthDay.of(1, 1),
        MonthDay.of(4, 21),
        MonthDay.of(5, 1),
        MonthDay.of(9, 7),
        MonthDay.of(10, 12),
        MonthDay.of(11, 2),
        MonthDay.of(11, 15),
        MonthDay.of(11, 20),
        MonthDay.of(12, 25)
    )

    fun isHoliday(date: LocalDate): Boolean {
        val easter = easterSunday(date.year)
        return MonthDay.from(date) in nationalFixedHolidays ||
            date == easter.minusDays(2) ||
            date == easter.plusDays(60) ||
            date.monthValue == 1 && date.dayOfMonth == 25 ||
            date.monthValue == 7 && date.dayOfMonth == 9
    }

    private fun easterSunday(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = (h + l - 7 * m + 114) % 31 + 1
        return LocalDate.of(year, month, day)
    }
}
