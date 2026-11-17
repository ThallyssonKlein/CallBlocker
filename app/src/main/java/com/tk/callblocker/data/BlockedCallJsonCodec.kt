package com.tk.callblocker.data

import com.tk.callblocker.domain.BlockedCallEntry
import com.tk.callblocker.domain.BlockedCallLogCorruptedException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class BlockedCallJsonCodec {
    fun encode(entries: List<BlockedCallEntry>): String {
        val jsonEntries =
            entries.map { entry ->
                JSONObject()
                    .put(FIELD_NUMBER, entry.number)
                    .put(FIELD_TIMESTAMP, entry.timestamp)
            }
        return JSONArray(jsonEntries).toString()
    }

    fun decode(rawJson: String): List<BlockedCallEntry> =
        try {
            val jsonEntries = JSONArray(rawJson)
            (0 until jsonEntries.length()).map { index -> toEntry(jsonEntries.getJSONObject(index)) }
        } catch (e: JSONException) {
            throw BlockedCallLogCorruptedException(e)
        }

    private fun toEntry(jsonEntry: JSONObject) =
        BlockedCallEntry(
            number = jsonEntry.getString(FIELD_NUMBER),
            timestamp = jsonEntry.getLong(FIELD_TIMESTAMP),
        )

    private companion object {
        const val FIELD_NUMBER = "number"
        const val FIELD_TIMESTAMP = "timestamp"
    }
}
