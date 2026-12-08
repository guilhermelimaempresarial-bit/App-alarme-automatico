package com.exemplo.agendaalarm

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlarmPolicyTest {

    @Test
    fun blocksNationalAndSaoPauloStateHolidays() {
        val settings = AlarmPolicySettings()

        assertEquals(
            AlarmBlockReason.HOLIDAY,
            AlarmPolicy.blockReason(LocalDate.of(2026, 11, 20), settings)
        )
        assertEquals(
            AlarmBlockReason.HOLIDAY,
            AlarmPolicy.blockReason(LocalDate.of(2026, 7, 9), settings)
        )
        assertNull(AlarmPolicy.blockReason(LocalDate.of(2026, 7, 8), settings))
    }

    @Test
    fun blocksSaoPauloCityAnniversaryAndCorpusChristi() {
        val settings = AlarmPolicySettings()

        assertEquals(
            AlarmBlockReason.HOLIDAY,
            AlarmPolicy.blockReason(LocalDate.of(2026, 1, 25), settings)
        )
        assertEquals(
            AlarmBlockReason.HOLIDAY,
            AlarmPolicy.blockReason(LocalDate.of(2026, 6, 4), settings)
        )
        assertNull(AlarmPolicy.blockReason(LocalDate.of(2026, 6, 3), settings))
    }

    @Test
    fun blocksGoodFridayUsingTheYearSpecificEasterDate() {
        assertEquals(
            AlarmBlockReason.HOLIDAY,
            AlarmPolicy.blockReason(LocalDate.of(2025, 4, 18), AlarmPolicySettings())
        )
        assertNull(
            AlarmPolicy.blockReason(LocalDate.of(2025, 4, 19), AlarmPolicySettings())
        )
    }

    @Test
    fun vacationPeriodIncludesBothDates() {
        val settings = AlarmPolicySettings(
            vacationStart = LocalDate.of(2026, 12, 20),
            vacationEnd = LocalDate.of(2026, 12, 27)
        )

        assertEquals(
            AlarmBlockReason.VACATION,
            AlarmPolicy.blockReason(LocalDate.of(2026, 12, 20), settings)
        )
        assertEquals(
            AlarmBlockReason.VACATION,
            AlarmPolicy.blockReason(LocalDate.of(2026, 12, 27), settings)
        )
        assertNull(AlarmPolicy.blockReason(LocalDate.of(2026, 12, 28), settings))
    }
}
