package com.tk.callblocker.ui.logs

import com.tk.callblocker.domain.BlockedCallEntry

fun BlockedCallEntry.toItem(formatter: TimestampFormatter): BlockedCallItem =
    BlockedCallItem(number = number, formattedTimestamp = formatter.format(timestamp))
