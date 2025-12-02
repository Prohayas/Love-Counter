package com.example.lovecounter

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object DateLogic {
    // 1. Calculate total days together
    fun getDaysTogether(startDate: LocalDate): Long {
        return ChronoUnit.DAYS.between(startDate, LocalDate.now())
    }

    // 2. Find the next "Sticky" Monthsary
    // If you started Jan 31, this ensures March 31 is found, even though Feb has no 31st.
    fun getNextMonthsary(startDate: LocalDate): LocalDate {
        val today = LocalDate.now()
        val originalDay = startDate.dayOfMonth

        // Start looking from current month
        var monthsToAdd = 0L
        while (true) {
            val candidateMonth = startDate.plusMonths(monthsToAdd)
            // Logic: Go to the target month, but try to reset the day to the original day
            // If the month is too short (e.g., Feb), clamp it to the last day of that month.
            val maxDayInMonth = candidateMonth.lengthOfMonth()
            val stickyDay = if (originalDay > maxDayInMonth) maxDayInMonth else originalDay

            val candidateDate = LocalDate.of(candidateMonth.year, candidateMonth.month, stickyDay)

            if (candidateDate.isAfter(today) || candidateDate.isEqual(today)) {
                return candidateDate
            }
            monthsToAdd++
        }
    }

    // 3. Find the next anniversary
    fun getNextAnniversary(startDate: LocalDate): LocalDate {
        val today = LocalDate.now()
        val thisYearsAnniversary = startDate.withYear(today.year)
        return if (thisYearsAnniversary.isAfter(today) || thisYearsAnniversary.isEqual(today)) {
            thisYearsAnniversary
        } else {
            thisYearsAnniversary.plusYears(1)
        }
    }
}
