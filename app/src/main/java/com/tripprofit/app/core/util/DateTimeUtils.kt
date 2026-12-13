package com.tripprofit.app.core.util

import java.time.LocalDate
import java.time.ZoneId

/** Epoch milliseconds of today's local midnight. */
fun startOfTodayMillis(zone: ZoneId = ZoneId.systemDefault()): Long =
    LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()
