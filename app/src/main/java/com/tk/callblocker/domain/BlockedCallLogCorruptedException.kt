package com.tk.callblocker.domain

class BlockedCallLogCorruptedException(
    cause: Throwable,
) : RuntimeException("[BlockedCallJsonCodec] stored blocked call log could not be parsed", cause)
