package com.tk.callblocker.ui.logs

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class TimestampFormatter(
    locale: Locale,
    zoneId: ZoneId,
) {
    private val formatter = DateTimeFormatter.ofPattern(PATTERN, locale).withZone(zoneId)

    fun format(epochMillis: Long): String = formatter.format(Instant.ofEpochMilli(epochMillis))

    private companion object {
        const val PATTERN = "dd/MM/yyyy HH:mm:ss"
    }
}
