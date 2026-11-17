package com.tk.callblocker.data

import com.tk.callblocker.domain.BlockedCallEntry
import com.tk.callblocker.domain.BlockedCallLogCorruptedException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class BlockedCallJsonCodecTest {
    @Test
    fun `should decode the entries that were encoded`() {
        val codec = BlockedCallJsonCodec()
        val entries = listOf(BlockedCallEntry("111", 2L), BlockedCallEntry("222", 1L))

        val decoded = codec.decode(codec.encode(entries))

        assertEquals(entries, decoded)
    }

    @Test
    fun `should decode an empty array as an empty list`() {
        val decoded = BlockedCallJsonCodec().decode("[]")

        assertEquals(emptyList<BlockedCallEntry>(), decoded)
    }

    @ParameterizedTest
    @ValueSource(strings = ["not json", "{}", "[{\"number\":\"111\"}]", "[1]"])
    fun `should throw a corrupted log exception when the json is invalid`(rawJson: String) {
        val codec = BlockedCallJsonCodec()

        assertThrows(BlockedCallLogCorruptedException::class.java) { codec.decode(rawJson) }
    }
}
