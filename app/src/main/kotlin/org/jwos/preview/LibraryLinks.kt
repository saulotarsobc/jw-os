package org.jwos.preview

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

internal object LibraryLinks {
    private const val BASE = "https://www.jw.org/finder?wtlocale=T"
    const val BIBLE = "$BASE&pub=nwtsty&srctype=wol&srcid=share"

    fun meetings(day: LocalDate): String {
        val monday = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return "$BASE&alias=meetings&date=$monday&srcid=share"
    }
}
