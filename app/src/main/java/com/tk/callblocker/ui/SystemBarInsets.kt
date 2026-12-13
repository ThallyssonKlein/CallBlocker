package com.tk.callblocker.ui

import android.view.View
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Since targetSdk 35 every screen draws behind the status and navigation bars,
// so each one must pad its own content by the system bar (and display cutout) insets.
fun View.doOnSystemBarInsets(onInsets: (Insets) -> Unit) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { _, windowInsets ->
        onInsets(windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()))
        WindowInsetsCompat.CONSUMED
    }
}
