package com.tk.callblocker.ui.logs

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.ZoneOffset
import java.util.Locale

class TimestampFormatterTest {
    @Test
    fun `should format the epoch as day month year and time in the given zone`() {
        val formatter = TimestampFormatter(Locale.US, ZoneOffset.UTC)

        assertEquals("01/01/1970 00:00:00", formatter.format(0L))
    }

    @Test
    fun `should apply the zone offset when formatting`() {
        val formatter = TimestampFormatter(Locale.US, ZoneOffset.ofHours(-3))

        assertEquals("31/12/1969 21:00:00", formatter.format(0L))
    }
}
