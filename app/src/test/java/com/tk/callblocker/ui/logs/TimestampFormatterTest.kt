package com.tk.callblocker.ui.logs

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.ZoneOffset
import java.util.Locale

class TimestampFormatterTest {
    @ParameterizedTest
    @CsvSource(
        "pt-BR, '01/01/1970 00:00:00'",
        "en-US, '1/1/70, 12:00:00 AM'",
    )
    fun `should follow the date and time conventions of the locale when formatting`(
        languageTag: String,
        expectedTimestamp: String,
    ) {
        val formatter = TimestampFormatter(Locale.forLanguageTag(languageTag), ZoneOffset.UTC)

        assertEquals(expectedTimestamp, formatter.format(0L))
    }

    @Test
    fun `should shift the time when the zone has an offset`() {
        val formatter = TimestampFormatter(Locale.forLanguageTag("pt-BR"), ZoneOffset.ofHours(-3))

        assertEquals("31/12/1969 21:00:00", formatter.format(0L))
    }
}
